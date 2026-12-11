#!/usr/bin/env bash
# Checks an agent's work on one batch. Run it from the batch's worktree.
#
# Usage: porting/check-batch.sh <batch.files> <base commit>
#   Exits 0 when the diff passes every rule and the batch's files compile. Prints each problem otherwise.
set -uo pipefail

porting_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
tree="$(git rev-parse --show-toplevel)"
files="${1:?usage: check-batch.sh <batch.files> <base commit>}"
base="${2:?usage: check-batch.sh <batch.files> <base commit>}"
problems=0
problem() { echo "REJECT: $*"; problems=$((problems + 1)); }

changed="$( (git -C "$tree" diff --name-only "$base"; git -C "$tree" ls-files --others --exclude-standard) | sort -u)"
while IFS= read -r path; do
    [[ -z "$path" ]] && continue
    grep -qxF "$path" "$files" || problem "$path is not in the batch"
    [[ "$path" == */thaumaturge/platform/* ]] && problem "$path is under platform/"
done <<< "$changed"

added="$(git -C "$tree" diff "$base" -- $(cat "$files") | grep -E '^\+[^+]' | cut -c2-)"
removed="$(git -C "$tree" diff "$base" -- $(cat "$files") | grep -E '^-[^-]' | cut -c2-)"
grep -nE 'TODO|FIXME|UnsupportedOperationException|@SuppressWarnings' <<< "$added" | sed 's/^/  /' | grep . \
    && problem "adds TODO, FIXME, UnsupportedOperationException or @SuppressWarnings"
grep -nE '^\s*(//|/\*|\*)' <<< "$added" | sed 's/^/  /' | grep . && problem "adds comments"

# Lines that count toward "deleted logic": not imports, blank lines, lone braces, @Override, or block codecs.
substantive() { grep -vE '^\s*(import |@Override\s*$|[{}();]*\s*$)|MapCodec|codec\(\)|CODEC' | grep -c . ; }
plus="$(substantive <<< "$added")"
minus="$(substantive <<< "$removed")"
(( minus > plus + 10 )) && problem "removes $minus lines of code but adds $plus"

out="$(mktemp -d)"
"$porting_dir/compile.sh" "$tree" "$out" > /dev/null
remaining="$(grep -F -f "$files" "$out/errors.tsv")"
if [[ -n "$remaining" ]]; then
    problem "$(wc -l <<< "$remaining" | tr -d ' ') compile errors remain in the batch"
    cut -f1,2,3,4 <<< "$remaining" | sed 's/^/  /'
fi
rm -rf "$out"

if (( problems > 0 )); then
    exit 1
fi
echo "PASS"
