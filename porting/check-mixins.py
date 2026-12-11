"""Checks that each mixin's targets exist in the 1.20.1 classes.

Usage: check-mixins.py <javap> <classpath file> <mixin source dir>

For every mixin it reads @Mixin targets, the method names in method = "..." and the members named in
@At(target = "L...;name(...)") and @Accessor/@Invoker, then looks them up with javap -p. It prints one line per
name that the target class does not declare. A name with a descriptor is matched by name only, so a changed
descriptor needs a human read. Mixins whose target class is missing from the classpath (other mods') are listed too.
"""

import pathlib
import re
import subprocess
import sys

MIXIN = re.compile(r"@Mixin\s*\(\s*(?:value\s*=\s*)?\{?([^)}]*)\}?")
CLASS_LITERAL = re.compile(r"([\w.$]+)\.class")
TARGETS = re.compile(r'targets\s*=\s*\{?\s*"([^"]+)"')
METHOD = re.compile(r'method\s*=\s*\{?\s*"([^"]+)"')
AT_TARGET = re.compile(r'target\s*=\s*"L([\w/$]+);([\w<>$]+)')
ACCESSOR = re.compile(r'@(Accessor|Invoker)\s*\(\s*(?:value\s*=\s*)?"([^"]+)"')
ACCESSOR_BARE = re.compile(r"@(Accessor|Invoker)(?:\s*\(\s*\))?\s+[\w<>\[\], ?]+\s+(\w+)\s*\(")
IMPORT = re.compile(r"^import\s+([\w.]+);", re.M)


def members(javap, classpath, cls, cache):
    if cls not in cache:
        out = subprocess.run([javap, "-cp", classpath, "-p", cls], capture_output=True, text=True)
        if out.returncode != 0:
            cache[cls] = None
        else:
            names = set(re.findall(r"([\w$<>]+)\(", out.stdout)) | set(re.findall(r"\s([\w$]+);", out.stdout))
            names.add("<init>")
            cache[cls] = names
    return cache[cls]


def resolve(simple, source):
    for imp in IMPORT.findall(source):
        if imp.endswith("." + simple.split(".")[0]):
            return imp + simple[len(simple.split(".")[0]):].replace(".", "$")
    return simple


def accessor_name(kind, method):
    for prefix in ("get", "set", "is", "call", "invoke"):
        if method.startswith(prefix) and len(method) > len(prefix):
            rest = method[len(prefix):]
            return rest[0].lower() + rest[1:]
    return method


def main(javap, classpath_file, root):
    classpath = pathlib.Path(classpath_file).read_text().strip()
    cache = {}
    problems = 0
    for path in sorted(pathlib.Path(root).rglob("*.java")):
        source = path.read_text()
        m = MIXIN.search(source)
        if not m:
            continue
        targets = [resolve(c, source) for c in CLASS_LITERAL.findall(m.group(1))]
        targets += [t.replace("/", ".") for t in TARGETS.findall(source)]
        name = path.relative_to(root)
        known = [members(javap, classpath, t, cache) for t in targets]
        for target, names in zip(targets, known):
            if names is None:
                print(f"{name}: target class {target} not on the 1.20.1 classpath")
                problems += 1
        available = set().union(*[k for k in known if k])
        if not available:
            continue
        for method in METHOD.findall(source):
            short = method.split("(")[0]
            if short not in available:
                print(f"{name}: method {method} not in {', '.join(targets)}")
                problems += 1
        for owner, member in AT_TARGET.findall(source):
            cls = owner.replace("/", ".")
            names = members(javap, classpath, cls, cache)
            if names is None:
                print(f"{name}: @At target class {cls} not on the 1.20.1 classpath")
                problems += 1
            elif member not in names:
                print(f"{name}: @At target {cls}.{member} does not exist")
                problems += 1
        for kind, value in ACCESSOR.findall(source):
            if value not in available:
                print(f"{name}: @{kind} {value} not in {', '.join(targets)}")
                problems += 1
        for kind, method in ACCESSOR_BARE.findall(source):
            member = accessor_name(kind, method)
            if member not in available:
                print(f"{name}: @{kind} {method} (member {member}) not in {', '.join(targets)}")
                problems += 1
    print(f"{problems} problems")


if __name__ == "__main__":
    if len(sys.argv) != 4:
        sys.exit(__doc__)
    main(*sys.argv[1:])
