#!/usr/bin/env bash
# Runs worker.sh on every batch of a round, a few at a time.
#
# Usage: porting/run-round.sh <round dir> [parallel workers] [model] [batch...]
#   Defaults to 6 workers, the default model, and every batch-NNN.md in the round.
#   Prints one line per finished batch. results.tsv in the round collects the outcomes.
set -euo pipefail

porting_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
round="$(cd "${1:?usage: run-round.sh <round dir> [parallel] [model] [batch...]}" && pwd)"
parallel="${2:-6}"
model="${3:-openrouter/z-ai/glm-5.3-flash}"
shift $(( $# < 3 ? $# : 3 ))

if [[ $# -gt 0 ]]; then
    batches=("$@")
else
    batches=()
    for task in "$round"/batch-*.md; do
        batches+=("$(basename "$task" .md)")
    done
fi

printf '%s\n' "${batches[@]}" \
    | xargs -P "$parallel" -I{} "$porting_dir/worker.sh" "$round" {} "$model" 2>&1 \
    | grep --line-buffered -E 'pass|review|fail'
