#!/usr/bin/env bash
# Runs one burn-down batch with a small model in its own worktree and branch.
#
# Usage: porting/worker.sh <round dir> <batch name> [model]
#   The model defaults to openrouter/z-ai/glm-5.3-flash. The batch branch starts at the current
#   1.20.1 commit. The agent gets two attempts. A passing batch is committed on its branch.
#   Appends "batch, model, result, attempts, cost in USD, seconds" to <round dir>/results.tsv.
set -euo pipefail

porting_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
checkout="$(cd "$porting_dir/.." && pwd)"
cache="${PORTING_CACHE:-$HOME/.cache/thaumaturge-porting}"
round="$(cd "${1:?usage: worker.sh <round dir> <batch name> [model]}" && pwd)"
batch="${2:?usage: worker.sh <round dir> <batch name> [model]}"
model="${3:-openrouter/z-ai/glm-5.3-flash}"
model_tag="${model##*/}"
round_name="$(basename "$round")"
branch="burndown/$round_name/$batch-$model_tag"
work="$cache/workers/$round_name-$batch-$model_tag"
files="$round/$batch.files"
log="$round/$batch-$model_tag"

base="$(git -C "$checkout" rev-parse HEAD)"
git -C "$checkout" worktree remove --force "$work" 2> /dev/null || true
git -C "$checkout" branch -D "$branch" 2> /dev/null || true
git -C "$checkout" worktree add -q -b "$branch" "$work" "$base"

rules="$(cat <<EOF
You are porting a Minecraft mod from NeoForge 1.21.1 to Forge 1.20.1. Your working directory is a git worktree of the mod.

Fix the compiler errors in the files listed below so that they compile against Forge 1.20.1.

Rules:
- Edit only the files listed under "Files". Do not create files.
- Keep the code's behaviour. Do not delete logic to make an error go away.
- Do not add comments, TODO, FIXME, throw new UnsupportedOperationException() or @SuppressWarnings.
- Do not write scripts or helper programs. Use the read, edit, grep, find and ls tools to work.
- Use bash only for these two commands:
  - porting/api.sh <fully.qualified.ClassName> prints the 1.20.1 signatures of a class, for example porting/api.sh net.minecraft.world.level.block.Block
  - porting/check-batch.sh $files $base checks your work. It compiles the mod and prints any errors left in your files. It prints PASS when you are done.
- When a cookbook entry matches an error, follow it exactly.
- Errors in files outside your batch are not your concern.
- Stop when check-batch.sh prints PASS.
EOF
)"

run_agent() {
    local prompt="$1" attempt="$2"
    (cd "$work" && perl -e 'alarm shift; exec @ARGV' 1800 \
        pi -p --no-session --mode json --no-extensions --no-context-files --no-skills --no-prompt-templates \
        --tools read,edit,bash,grep,find,ls --model "$model" "$prompt" < /dev/null > "$log.attempt$attempt.jsonl" 2>&1) || true
}

cost_of() {
    python3 -I -c '
import json, sys
total = 0.0
for path in sys.argv[1:]:
    for line in open(path, errors="replace"):
        try:
            event = json.loads(line)
        except ValueError:
            continue
        if event.get("type") == "message_end" and event["message"].get("role") == "assistant":
            total += event["message"].get("usage", {}).get("cost", {}).get("total", 0)
print(f"{total:.4f}")' "$@"
}

start=$SECONDS
attempt=1
prompt="$rules"$'\n\n'"$(cat "$round/$batch.md")"
run_agent "$prompt" 1
result=fail
while true; do
    if (cd "$work" && "$porting_dir/check-batch.sh" "$files" "$base") > "$log.check$attempt.txt" 2>&1; then
        result=pass
        break
    fi
    (( attempt >= 2 )) && break
    attempt=2
    run_agent "$prompt"$'\n\n'"Your first attempt left the worktree in its current state. check-batch.sh then reported:"$'\n\n'"$(cat "$log.check1.txt")"$'\n\nFix these problems.' 2
done

if [[ "$result" == pass ]]; then
    git -C "$work" add -A
    git -C "$work" commit -q -m "Burn down $batch of $round_name with $model_tag" \
        -m "Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>"
fi
printf '%s\t%s\t%s\t%s\t%s\t%s\n' "$batch" "$model_tag" "$result" "$attempt" \
    "$(cost_of "$log".attempt*.jsonl)" "$((SECONDS - start))" >> "$round/results.tsv"
echo "$batch $model_tag $result after $attempt attempt(s)"
