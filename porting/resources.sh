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
import json, pathlib, sys

tree = pathlib.Path(sys.argv[1])

for mcmeta in tree.glob("src/*/resources/**/pack.mcmeta"):
    meta = json.loads(mcmeta.read_text())
    meta["pack"]["pack_format"] = 15
    meta["pack"].pop("supported_formats", None)
    mcmeta.write_text(json.dumps(meta, indent=2) + "\n")

for config in tree.glob("src/main/resources/*.mixins.json"):
    mixins = json.loads(config.read_text())
    mixins["compatibilityLevel"] = "JAVA_17"
    mixins["refmap"] = config.name.removesuffix(".mixins.json") + ".refmap.json"
    config.write_text(json.dumps(mixins, indent=2) + "\n")
PY

meta_inf="$tree/src/main/resources/META-INF"
rm -f "$meta_inf/neoforge.mods.toml"
cp "$porting_dir/mods.toml" "$meta_inf/mods.toml"
