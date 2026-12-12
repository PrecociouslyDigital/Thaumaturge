#!/usr/bin/env bash
# Merges one burn-down batch branch into the current branch, leaving out the files named after the batch.
# The left-out files keep their pre-merge state and come back in a later round.
#
# Usage: porting/merge-batch.sh <round dir> <batch> [file to leave out...]
#   MODEL_TAG overrides the model tag in the branch name (default glm-5.3-flash).
set -euo pipefail

porting_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
checkout="$(cd "$porting_dir/.." && pwd)"
round="$(cd "${1:?usage: merge-batch.sh <round dir> <batch> [file...]}" && pwd)"
batch="${2:?usage: merge-batch.sh <round dir> <batch> [file...]}"
shift 2
round_name="$(basename "$round")"
branch="burndown/$round_name/$batch-${MODEL_TAG:-glm-5.3-flash}"

git -C "$checkout" merge -q --no-ff --no-commit "$branch"
message="Merge burn-down batch $round_name/$batch"
if [[ $# -gt 0 ]]; then
    for file in "$@"; do
        git -C "$checkout" checkout HEAD -- "$file"
    done
    message="$message without $(printf '%s\n' "$@" | xargs -n1 basename | paste -sd' ' -)"
fi
git -C "$checkout" commit -q -m "$message" -m "Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>"
echo "$message"
