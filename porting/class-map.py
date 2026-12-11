"""Pairs each NeoForge type the mod imports with the Forge 47 types of the same simple name.

Usage:
  class-map.py <java source root> <1.20.1 classpath file> > class-map.tsv
  class-map.py --yaml <java source root> <1.20.1 classpath file> > renames.yml
      prints a ChangeType entry for each type whose Forge 47 name is the NeoForge name under net.minecraftforge,
      except types that porting.yml already points at a shim

Columns: NeoForge type, import count, best Forge 47 match (empty when none), other matches.
The best match shares the most trailing package segments once net.neoforged.neoforge reads as net.minecraftforge.
Review every row by hand before it goes into the ForgeImports recipe.
"""

import collections
import pathlib
import re
import sys
import zipfile

IMPORT = re.compile(r"^import (net\.neoforged\.[\w.]+);", re.M)
SHIMMED = re.compile(r"oldFullyQualifiedTypeName: (net\.neoforged\.[\w.$]+)")


def used_types(source_root):
    counts = collections.Counter()
    for path in pathlib.Path(source_root).rglob("*.java"):
        counts.update(IMPORT.findall(path.read_text(errors="replace")))
    return counts


def forge_index(classpath_file):
    index = collections.defaultdict(set)
    for jar in pathlib.Path(classpath_file).read_text().strip().split(":"):
        if not jar.endswith(".jar") or not pathlib.Path(jar).exists():
            continue
        with zipfile.ZipFile(jar) as archive:
            for name in archive.namelist():
                if not name.endswith(".class") or "$" in name.rsplit("/", 1)[-1]:
                    continue
                fqn = name[: -len(".class")].replace("/", ".")
                if fqn.startswith(("net.minecraftforge.", "net.minecraft.")):
                    index[fqn.rsplit(".", 1)[-1]].add(fqn)
    return index


def score(neo, candidate):
    wanted = neo.replace("net.neoforged.neoforge.", "net.minecraftforge.").replace("net.neoforged.", "net.minecraftforge.")
    a, b = wanted.split(".")[::-1], candidate.split(".")[::-1]
    shared = 0
    for x, y in zip(a, b):
        if x != y:
            break
        shared += 1
    return shared


def renamed(neo):
    return neo.replace("net.neoforged.neoforge.", "net.minecraftforge.").replace("net.neoforged.", "net.minecraftforge.")


def outer_type(fqn):
    parts = fqn.split(".")
    first_type = next(i for i, part in enumerate(parts) if part[:1].isupper())
    return ".".join(parts[: first_type + 1])


def main():
    yaml = sys.argv[1] == "--yaml"
    args = sys.argv[2:] if yaml else sys.argv[1:]
    used = used_types(args[0])
    index = forge_index(args[1])
    if yaml:
        shimmed = set(SHIMMED.findall(pathlib.Path(__file__).with_name("recipes").joinpath(
                "src/main/resources/META-INF/rewrite/porting.yml").read_text()))
        for neo in sorted({outer_type(neo) for neo in used} - shimmed):
            if renamed(neo) in index.get(neo.rsplit(".", 1)[-1], ()):
                print("  - org.openrewrite.java.ChangeType:")
                print(f"      oldFullyQualifiedTypeName: {neo}")
                print(f"      newFullyQualifiedTypeName: {renamed(neo)}")
        return
    for neo, count in used.most_common():
        outer = neo.split(".")
        # Imports of nested types name the outer class first, for example ...Capabilities.ItemHandler.
        simple = next((part for part in outer if part[:1].isupper()), outer[-1])
        candidates = sorted(index.get(simple, ()), key=lambda c: -score(neo, c))
        best = candidates[0] if candidates else ""
        print(f"{neo}\t{count}\t{best}\t{' '.join(candidates[1:4])}")


if __name__ == "__main__":
    main()
