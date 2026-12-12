#!/usr/bin/env bash
# Lists the fields, types and supertypes that a batch's diff adds. Run it from the batch's worktree.
# A batch that adds any goes to mainline review before it merges, because new state can change behaviour
# while still compiling. The POC's eldritch portal batch swapped vanilla's Portal handling for a tick counter.
#
# Usage: porting/new-state.sh <batch.files> <base commit>
#   Prints one line per addition and exits 1 when there is any.
set -uo pipefail

tree="$(git rev-parse --show-toplevel)"
files="${1:?usage: new-state.sh <batch.files> <base commit>}"
base="${2:?usage: new-state.sh <batch.files> <base commit>}"

field='^[[:space:]]*((public|protected|private|static|final|volatile|transient)[[:space:]]+)*(public|protected|private|static)[[:space:]]+[A-Za-z_][][:alnum:]_<>?,. []*[[:space:]]+([A-Za-z_][[:alnum:]_]*)[[:space:]]*((=.*)?;|=)[[:space:]]*$'
type='(class|record|enum|interface)[[:space:]]+[A-Z][[:alnum:]_]*'
header='(class|record|enum|interface)[[:space:]]+[A-Z][[:alnum:]_]*.*(extends|implements)[[:space:]].*'

diff="$(git -C "$tree" diff -U0 "$base" -- $(cat "$files"))"
added="$(grep -E '^\+[^+]' <<< "$diff" | cut -c2-)"
removed="$(grep -E '^-[^-]' <<< "$diff" | cut -c2-)"

# Prints "field NAME" and "type NAME" for each declaration in the lines on stdin.
names() {
    local lines
    lines="$(cat)"
    sed -nE "s/$field/field \4/p" <<< "$lines"
    grep -oE "$type" <<< "$lines" | sed -E 's/^(class|record|enum|interface)[[:space:]]+/type /'
}
new="$(comm -23 <(names <<< "$added" | sort -u) <(names <<< "$removed" | sort -u))"
supertypes="$(comm -23 <(grep -oE "$header" <<< "$added" | sed -E 's/[[:space:]]*[{][[:space:]]*$//' | sort -u) \
    <(grep -oE "$header" <<< "$removed" | sed -E 's/[[:space:]]*[{][[:space:]]*$//' | sort -u) | sed 's/^/supertypes /')"

report="$(printf '%s\n%s\n' "$new" "$supertypes" | grep .)"
[[ -z "$report" ]] && exit 0
echo "$report"
exit 1
