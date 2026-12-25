#!/usr/bin/env bash
# Moves upstream's 1.21.1 resources to the 1.20.1 layout.
# Usage: porting/resources.sh <tree root>
set -euo pipefail

porting_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
tree="$(cd "${1:?usage: resources.sh <tree root>}" && pwd)"

# 1.21 made these data folders singular. Each pair is "1.21 name:1.20.1 name".
renames=(
    recipe:recipes
    loot_table:loot_tables
    structure:structures
    advancement:advancements
    function:functions
    item_modifier:item_modifiers
    predicate:predicates
    tags/block:tags/blocks
    tags/item:tags/items
    tags/entity_type:tags/entity_types
    tags/fluid:tags/fluids
    tags/game_event:tags/game_events
)

for data_root in "$tree"/src/*/resources/data; do
    [[ -d "$data_root" ]] || continue
    for namespace in "$data_root"/*/; do
        for pair in "${renames[@]}"; do
            from="$namespace${pair%%:*}"
            to="$namespace${pair##*:}"
            [[ -d "$from" ]] || continue
            mkdir -p "$(dirname "$to")"
            if [[ -d "$to" ]]; then
                cp -R "$from"/. "$to"/
                rm -rf "$from"
            else
                mv "$from" "$to"
            fi
        done
    done
done

python3 -I - "$tree" <<'PY'
import json, pathlib, re, sys

tree = pathlib.Path(sys.argv[1])

# Forge 1.20.1 mods share tags under forge:, where 1.21 uses c:. Most paths stay the same. These differ.
C_TO_FORGE = {
    "bricks/nether": "ingots/nether_brick",
    "cobblestones": "cobblestone",
    "glass_blocks": "glass",
    "gravels": "gravel",
    "gunpowders": "gunpowder",
    "leathers": "leather",
    "netherracks": "netherrack",
    "obsidians/normal": "obsidian",
    "sands": "sand",
    "slime_balls": "slimeballs",
    "stones": "stone",
    "strings": "string",
}


# c: tags with no forge: twin map to a vanilla tag (C_TO_VANILLA) or are replaced by a list of items (C_TO_ITEMS).
C_TO_VANILLA = {
    "music_discs": "minecraft:music_discs",
}
COLORS = ["white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple",
          "blue", "brown", "green", "red", "black"]
C_TO_ITEMS = {
    "buds": ["minecraft:small_amethyst_bud", "minecraft:medium_amethyst_bud", "minecraft:large_amethyst_bud"],
    "clusters": ["minecraft:amethyst_cluster"],
    "concrete_powders": [f"minecraft:{c}_concrete_powder" for c in COLORS],
    "concretes": [f"minecraft:{c}_concrete" for c in COLORS],
    "glazed_terracottas": [f"minecraft:{c}_glazed_terracotta" for c in COLORS],
    "obsidians/crying": ["minecraft:crying_obsidian"],
    "shulker_boxes": ["minecraft:shulker_box"] + [f"minecraft:{c}_shulker_box" for c in COLORS],
}


def forge_tag(value):
    if isinstance(value, str):
        for prefix, forge_prefix in (("#c:", "#forge:"), ("c:", "forge:")):
            if value.startswith(prefix):
                path = value[len(prefix):]
                if path in C_TO_VANILLA:
                    return prefix[:-2] + C_TO_VANILLA[path]
                return forge_prefix + C_TO_FORGE.get(path, path)
    return value


def items_for(value):
    if isinstance(value, str) and value.startswith("#c:"):
        return C_TO_ITEMS.get(value[len("#c:"):])
    return None


def retag(node):
    if isinstance(node, dict):
        out = {}
        for k, v in node.items():
            for key in items_for(k) or [forge_tag(k)]:
                out[key] = retag(v)
        return out
    if isinstance(node, list):
        return [item for v in node for item in (items_for(v) or [retag(v)])]
    return forge_tag(node)


for data_root in tree.glob("src/*/resources/data"):
    c_root = data_root / "c"
    if c_root.is_dir():
        for source in sorted(c_root.rglob("*")):
            target = data_root / "forge" / source.relative_to(c_root)
            if source.is_file():
                target.parent.mkdir(parents=True, exist_ok=True)
                source.replace(target)
        for d in sorted(c_root.rglob("*"), reverse=True):
            d.rmdir()
        c_root.rmdir()
    for path in data_root.rglob("*.json"):
        text = path.read_text()
        if '"c:' not in text and '"#c:' not in text:
            continue
        data = retag(json.loads(text))
        # A tag file fails to load when one entry is missing. Other mods' forge: tags may not exist, so those entries
        # become optional.
        if "/tags/" in path.as_posix() and isinstance(data, dict) and "values" in data:
            data["values"] = [{"id": v, "required": False} if isinstance(v, str) and v.startswith("#forge:") else v
                              for v in data["values"]]
        path.write_text(json.dumps(data, indent=2) + "\n")

# Forge 47 names these NeoForge ids under forge:. The ForgeModelLoaders recipe in porting.yml maps the loaders in Java.
NEOFORGE_TO_FORGE = {
    "neoforge:composite": "forge:composite",
    "neoforge:mod_loaded": "forge:mod_loaded",
    "neoforge:separate_transforms": "forge:separate_transforms",
}


def forge_ids(node):
    if isinstance(node, dict):
        return {NEOFORGE_TO_FORGE.get(k, k): forge_ids(v) for k, v in node.items()}
    if isinstance(node, list):
        return [forge_ids(v) for v in node]
    return NEOFORGE_TO_FORGE.get(node, node) if isinstance(node, str) else node


# Forge 47 reads "conditions" on recipes and advancements and "forge:conditions" on datapack registry entries.
# Loot tables have no load conditions.
def conditions_key(path):
    parts = path.parts
    kind = parts[parts.index("data") + 2] if "data" in parts else None
    return "conditions" if kind in ("recipes", "advancements") else "forge:conditions"


for path in tree.glob("src/*/resources/**/*.json"):
    text = path.read_text()
    if '"neoforge:' in text:
        data = forge_ids(json.loads(text))
        if isinstance(data, dict) and "neoforge:conditions" in data:
            key = conditions_key(path)
            data = {(key if k == "neoforge:conditions" else k): v for k, v in data.items()}
        path.write_text(json.dumps(data, indent=2) + "\n")

# Apothic Enchanting reads data/<ns>/apothic_enchanting/enchanting_stats with a "blocks" list. Apotheosis 7, its
# 1.20.1 counterpart, reads data/<ns>/enchanting_stats with one "block" or "tag" per file.
for stats_dir in tree.glob("src/*/resources/data/*/apothic_enchanting/enchanting_stats"):
    target_dir = stats_dir.parent.parent / "enchanting_stats"
    target_dir.mkdir(parents=True, exist_ok=True)
    for source in sorted(stats_dir.glob("*.json")):
        data = json.loads(source.read_text())
        blocks = data.pop("blocks")
        entries = blocks if isinstance(blocks, list) else [blocks]
        for index, entry in enumerate(entries):
            key = ("tag", entry[1:]) if entry.startswith("#") else ("block", entry)
            name = source.stem if len(entries) == 1 else f"{source.stem}_{index}"
            out = {key[0]: key[1], **data}
            (target_dir / f"{name}.json").write_text(json.dumps(out, indent=2) + "\n")
        source.unlink()
    stats_dir.rmdir()
    if not any(stats_dir.parent.iterdir()):
        stats_dir.parent.rmdir()

# 1.21 item predicates put one item or tag in "items" and nest enchantments under "predicates".
# 1.20.1 predicates use an "items" list or a "tag", and an "enchantments" list whose entries have an "enchantment".
def item_predicate(predicate):
    items = predicate.get("items")
    if isinstance(items, str):
        if items.startswith("#"):
            del predicate["items"]
            predicate["tag"] = items[1:]
        else:
            predicate["items"] = [items]
    enchantments = predicate.pop("predicates", {}).get("minecraft:enchantments")
    if enchantments is not None:
        predicate["enchantments"] = [
            {("enchantment" if k == "enchantments" else k): v for k, v in entry.items()} for entry in enchantments]


def match_tools(node):
    if isinstance(node, dict):
        if node.get("condition") == "minecraft:match_tool" and "predicate" in node:
            item_predicate(node["predicate"])
        for value in node.values():
            match_tools(value)
    elif isinstance(node, list):
        for value in node:
            match_tools(value)


for path in tree.glob("src/main/resources/data/*/loot_tables/**/*.json"):
    data = json.loads(path.read_text())
    before = json.dumps(data)
    match_tools(data)
    if json.dumps(data) != before:
        path.write_text(json.dumps(data, indent=2) + "\n")

# 1.20.1 only binds a shader's vertex attributes when its JSON lists them. 1.21 dropped the list.
VANILLA_ATTRIBUTES = {
    "particle": ["Position", "UV0", "Color", "UV2"],
    "rendertype_entity_translucent_emissive": ["Position", "Color", "UV0", "UV1", "UV2", "Normal"],
}


def vertex_attributes(shader_dir, vertex):
    if ":" not in vertex:
        return VANILLA_ATTRIBUTES[vertex]
    source = (shader_dir / f"{vertex.split(':')[1]}.vsh").read_text()
    return re.findall(r"^in \w+ (\w+);", source, re.MULTILINE)


for path in tree.glob("src/main/resources/assets/*/shaders/core/*.json"):
    shader = json.loads(path.read_text())
    shader["attributes"] = vertex_attributes(path.parent, shader["vertex"])
    path.write_text(json.dumps(shader, indent=2) + "\n")

for mcmeta in tree.glob("src/*/resources/**/pack.mcmeta"):
    meta = json.loads(mcmeta.read_text())
    meta["pack"]["pack_format"] = 15
    meta["pack"].pop("supported_formats", None)
    mcmeta.write_text(json.dumps(meta, indent=2) + "\n")

for config in tree.glob("src/main/resources/*.mixins.json"):
    mixins = json.loads(config.read_text())
    mixins["compatibilityLevel"] = "JAVA_17"
    mixins["refmap"] = config.name.removesuffix(".mixins.json") + ".refmap.json"
    # Mixins whose class the transform dropped (see dropped.txt) leave the config too.
    package_dir = tree / "src/main/java" / mixins["package"].replace(".", "/")
    for side in ("mixins", "client", "server"):
        if side in mixins:
            mixins[side] = [m for m in mixins[side] if (package_dir / (m.replace(".", "/") + ".java")).exists()]
    config.write_text(json.dumps(mixins, indent=2) + "\n")
PY

meta_inf="$tree/src/main/resources/META-INF"
rm -f "$meta_inf/neoforge.mods.toml"
cp "$porting_dir/mods.toml" "$meta_inf/mods.toml"
