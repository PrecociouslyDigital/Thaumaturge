"""Parse javac errors out of a Gradle log and summarise them.

Usage:
  errors.py parse <javac.log> <repo root>     prints one TSV row per error
  errors.py summary <errors.tsv> [top N]      prints counts by package, file and pattern
  errors.py batches <errors.tsv> <out dir>    writes one task file per batch of files (see burndown.sh)
  errors.py samples <errors.tsv> <regex> [N]  prints the source line of up to N errors whose "message | symbol" matches

TSV columns: file (relative to repo root), line, message, symbol, location.
"""

import collections
import os
import pathlib
import re
import sys

ERROR = re.compile(r"^(/.*\.java):(\d+): error: (.*)$")
DETAIL = re.compile(r"^\s+(symbol|location):\s+(.*)$")
JAVA_ROOT = "src/main/java/com/leclowndu93150/thaumaturge/"


def parse(log_path, root):
    root = str(pathlib.Path(root).resolve()) + "/"
    current = None
    after_caret = False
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
            after_caret = False
            continue
        if current is None:
            continue
        if raw.strip() == "^":
            after_caret = True
            continue
        d = DETAIL.match(raw)
        if d:
            current[d.group(1)] = d.group(2).strip()
        elif after_caret and raw.startswith("  "):
            # javac explains some errors on the lines after the caret, such as "attempting to assign weaker access".
            current["message"] += "; " + raw.strip()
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


COOKBOOK = pathlib.Path(__file__).with_name("cookbook.md")
# PORTING_MAINLINE=/dev/null lets a round batch files that are normally left to the mainline model, such as compat.
MAINLINE = pathlib.Path(os.environ.get("PORTING_MAINLINE", pathlib.Path(__file__).with_name("mainline.txt")))
BATCH_SIZE = 20


def cookbook_entries():
    """Each entry starts with '## ' and has a 'Matches:' line holding a regex over 'message | symbol'."""
    entries = []
    for block in re.split(r"(?m)^(?=## )", COOKBOOK.read_text()):
        m = re.search(r"(?m)^Matches: `(.+)`$", block)
        if block.startswith("## ") and m:
            entries.append((re.compile(m.group(1)), block.strip()))
    return entries


def mainline_prefixes():
    lines = MAINLINE.read_text().splitlines() if MAINLINE.exists() else []
    return [line.split("#")[0].strip() for line in lines if line.split("#")[0].strip()]


def batches(tsv_path, out_dir):
    rows = [line.split("\t") for line in pathlib.Path(tsv_path).read_text().splitlines() if line]
    skip = mainline_prefixes()
    by_file = collections.defaultdict(list)
    for row in rows:
        if not any(row[0].startswith(prefix) for prefix in skip):
            by_file[row[0]].append(row)
    by_package = collections.defaultdict(list)
    for path in sorted(by_file):
        by_package[str(pathlib.Path(path).parent)].append(path)

    groups, current = [], []
    for package in sorted(by_package):
        files = by_package[package]
        if current and len(current) + len(files) > BATCH_SIZE:
            groups.append(current)
            current = []
        for start in range(0, len(files), BATCH_SIZE):
            chunk = files[start : start + BATCH_SIZE]
            if len(chunk) == BATCH_SIZE:
                groups.append(chunk)
            else:
                current += chunk
    if current:
        groups.append(current)

    entries = cookbook_entries()
    out = pathlib.Path(out_dir)
    out.mkdir(parents=True, exist_ok=True)
    for number, files in enumerate(groups, 1):
        name = f"batch-{number:03d}"
        errors = [row for path in files for row in by_file[path]]
        matched = [text for pattern, text in entries if any(pattern.search(f"{r[2]} | {r[3]}") for r in errors)]
        (out / f"{name}.files").write_text("\n".join(files) + "\n")
        lines = [f"# {name}", "", "## Files", ""] + [f"- {path}" for path in files]
        lines += ["", "## Compiler errors", ""]
        for path in files:
            lines.append(f"### {path}")
            for row in by_file[path]:
                detail = "; ".join(x for x in (row[3] and f"symbol: {row[3]}", row[4] and f"location: {row[4]}") if x)
                lines.append(f"- line {row[1]}: {row[2]}" + (f" ({detail})" if detail else ""))
            lines.append("")
        lines += ["## Cookbook entries for these errors", ""] + (matched or ["None match. Fix from the 1.20.1 API."])
        (out / f"{name}.md").write_text("\n".join(lines) + "\n")
    print(f"{len(groups)} batches, {sum(len(g) for g in groups)} files, {sum(len(by_file[p]) for g in groups for p in g)} errors")


def samples(tsv_path, regex, limit):
    pattern = re.compile(regex)
    rows = [line.split("\t") for line in pathlib.Path(tsv_path).read_text().splitlines() if line]
    shown = 0
    for row in rows:
        if shown >= limit or not pattern.search(f"{row[2]} | {row[3]}"):
            continue
        source = pathlib.Path(row[0]).read_text(errors="replace").splitlines()
        print(f"{row[0].removeprefix(JAVA_ROOT)}:{row[1]}: {source[int(row[1]) - 1].strip()}")
        shown += 1


if __name__ == "__main__":
    command = sys.argv[1]
    if command == "parse":
        parse(sys.argv[2], sys.argv[3])
    elif command == "batches":
        batches(sys.argv[2], sys.argv[3])
    elif command == "samples":
        samples(sys.argv[2], sys.argv[3], int(sys.argv[4]) if len(sys.argv) > 4 else 5)
    elif command == "summary":
        summary(sys.argv[2], int(sys.argv[3]) if len(sys.argv) > 3 else 40)
    else:
        sys.exit(__doc__)
