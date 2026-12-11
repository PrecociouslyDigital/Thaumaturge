#!/usr/bin/env bash
# Compiles the 1.20.1 checkout and writes one task file per batch of files with errors.
#
# Usage: porting/burndown.sh <round dir> [path prefix...]
#   With prefixes, only files under them are batched. Writes <round dir>/batch-NNN.md (the task)
#   and batch-NNN.files (the files the batch may edit). Files listed in mainline.txt are skipped unless
#   PORTING_MAINLINE points elsewhere, for example PORTING_MAINLINE=/dev/null for a compat round.
set -euo pipefail

porting_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
checkout="$(cd "$porting_dir/.." && pwd)"
round="${1:?usage: burndown.sh <round dir> [path prefix...]}"
shift
mkdir -p "$round"

echo "errors: $("$porting_dir/compile.sh" "$checkout" "$round/compile")"
errors="$round/compile/errors.tsv"
if [[ $# -gt 0 ]]; then
    pattern="$(printf '^%s|' "$@")"
    grep -E "${pattern%|}" "$errors" > "$round/selected.tsv" || true
    errors="$round/selected.tsv"
fi
python3 -I "$porting_dir/errors.py" batches "$errors" "$round"
