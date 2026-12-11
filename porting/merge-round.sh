#!/usr/bin/env bash
# Merges a round's passing batch branches into the current branch and lists the ones that need review.
#
# Usage: porting/merge-round.sh <round dir>
#   Reads <round dir>/results.tsv. A "pass" batch merges. A "review" batch passed check-batch.sh but adds
#   fields, types or supertypes, so its diff needs a mainline read; merge it by hand after that.
set -euo pipefail

porting_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
checkout="$(cd "$porting_dir/.." && pwd)"
round="$(cd "${1:?usage: merge-round.sh <round dir>}" && pwd)"
round_name="$(basename "$round")"

while IFS=$'\t' read -r batch model result _; do
    branch="burndown/$round_name/$batch-$model"
    case "$result" in
        pass)
            git -C "$checkout" merge -q --no-ff -m "Merge burn-down batch $round_name/$batch" \
                -m "Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>" "$branch"
            echo "merged $branch"
            ;;
        review)
            echo "review $branch: $(tr '\n' ' ' < "$round/$batch-$model.new-state.txt")"
            ;;
    esac
done < "$round/results.tsv"
