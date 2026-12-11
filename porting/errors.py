"""Parse javac errors out of a Gradle log and summarise them.

Usage:
  errors.py parse <gradle.log> <repo root>   prints one TSV row per error
  errors.py summary <errors.tsv> [top N]      prints counts by package, file and pattern

TSV columns: file (relative to repo root), line, message, symbol, location.
"""

import collections
import pathlib
import re
import sys

ERROR = re.compile(r"^(/.*\.java):(\d+): error: (.*)$")
DETAIL = re.compile(r"^\s+(symbol|location):\s+(.*)$")
JAVA_ROOT = "src/main/java/com/leclowndu93150/thaumaturge/"


def parse(log_path, root):
    root = str(pathlib.Path(root).resolve()) + "/"
    current = None
    rows = []
    for raw in pathlib.Path(log_path).read_text(errors="replace").splitlines():
        m = ERROR.match(raw)
        if m:
            current = {
                "file": m.group(1).removeprefix(root),
                "line": m.group(2),
                "message": m.group(3).strip(),
                "symbol": "",
                "location": "",
            }
            rows.append(current)
            continue
        d = DETAIL.match(raw)
        if d and current is not None:
            current[d.group(1)] = d.group(2).strip()
    for row in rows:
        print("\t".join(v.replace("\t", " ") for v in row.values()))


def package_of(path):
    rel = path.removeprefix(JAVA_ROOT)
    parts = rel.split("/")
    return "/".join(parts[:2]) if len(parts) > 2 else parts[0]


def pattern_of(message, symbol):
    """Collapses an error into a pattern key that groups the same fix together."""
    if message == "cannot find symbol":
        kind, _, name = symbol.partition(" ")
        name = re.sub(r"\(.*\)", "(..)", name)
        return f"cannot find symbol: {kind} {name}"
    m = re.match(r"package (\S+) does not exist", message)
    if m:
        return f"package does not exist: {m.group(1)}"
    message = re.sub(r"\b[a-z_$][\w$]*\.(?=[A-Z])", "", message)
    message = re.sub(r"'[^']*'", "'..'", message)
    return message[:160]


def summary(tsv_path, top):
    rows = [line.split("\t") for line in pathlib.Path(tsv_path).read_text().splitlines() if line]
    files = collections.Counter(r[0] for r in rows)
    packages = collections.Counter(package_of(r[0]) for r in rows)
    patterns = collections.Counter(pattern_of(r[2], r[3]) for r in rows)
    print(f"errors {len(rows)}  files {len(files)}")
    for title, counter in (("packages", packages), ("files", files), ("patterns", patterns)):
        print(f"\n== {title}")
        for key, count in counter.most_common(top):
            print(f"{count:6d}  {key}")


if __name__ == "__main__":
    command = sys.argv[1]
    if command == "parse":
        parse(sys.argv[2], sys.argv[3])
    elif command == "summary":
        summary(sys.argv[2], int(sys.argv[3]) if len(sys.argv) > 3 else 40)
    else:
        sys.exit(__doc__)
