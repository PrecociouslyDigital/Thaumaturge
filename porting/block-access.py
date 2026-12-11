"""Lists the vanilla block methods that 1.21.1 declares protected and 1.20.1 declares public.

Usage: block-access.py <javap> <1.21.1 jar> <1.20.1 jar>

Prints one "class#method/arity" line per method, for every class under net.minecraft.world.level.block.
A method counts as declared where its nearest declaration in the class's own hierarchy is, so a method
that 1.20.1 moved from BlockBehaviour to Block still resolves. BlockMethodsPublic reads the output from
its resources.
"""

import re
import subprocess
import sys
import zipfile

PACKAGE = "net/minecraft/world/level/block/"
HEADER = re.compile(r"^(?:\w+ )*(?:class|interface) ([\w.$]+)(?:<.*?>)?(?: extends ([\w.$]+))?")
METHOD = re.compile(r"^  (public|protected) (?:[\w<>?,.\[\]$ &]+ )?([\w$]+)\((.*)\)")


def arity(params):
    if not params.strip():
        return 0
    depth, count = 0, 1
    for ch in params:
        if ch == "<":
            depth += 1
        elif ch == ">":
            depth -= 1
        elif ch == "," and depth == 0:
            count += 1
    return count


def read(javap, jar):
    with zipfile.ZipFile(jar) as z:
        names = [n[:-6].replace("/", ".") for n in z.namelist()
                 if n.startswith(PACKAGE) and n.endswith(".class") and "$" not in n]
    out = subprocess.run([javap, "-cp", jar, "-protected", *names], capture_output=True, text=True).stdout
    classes, current = {}, None
    for line in out.splitlines():
        h = HEADER.match(line)
        if h:
            current = {"super": h.group(2), "methods": {}}
            classes[h.group(1)] = current
            continue
        m = METHOD.match(line)
        if m and current is not None:
            current["methods"].setdefault(f"{m.group(2)}/{arity(m.group(3))}", m.group(1))
    return classes


def access(classes, name, key):
    while name in classes:
        found = classes[name]["methods"].get(key)
        if found:
            return found
        name = classes[name]["super"]
    return None


def main(javap, jar21, jar20):
    new, old = read(javap, jar21), read(javap, jar20)
    lines = set()
    for name in new:
        seen, cls = set(), name
        while cls in new:
            seen.update(new[cls]["methods"])
            cls = new[cls]["super"]
        for key in seen:
            if access(new, name, key) == "protected" and access(old, name, key) == "public":
                lines.add(f"{name}#{key}")
    print("\n".join(sorted(lines)))


if __name__ == "__main__":
    if len(sys.argv) != 4:
        sys.exit(__doc__)
    main(*sys.argv[1:])
