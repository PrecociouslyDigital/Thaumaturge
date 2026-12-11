#!/usr/bin/env bash
# Runs one burn-down batch with a small model in its own worktree and branch.
#
# Usage: porting/worker.sh <round dir> <batch name> [model]
#   The model defaults to openrouter/z-ai/glm-5.3-flash. The batch branch starts at the current
#   1.20.1 commit. The agent gets two attempts. A passing batch is committed on its branch.
#   The result is pass, review (passes, but new-state.sh found new fields, types or supertypes) or fail.
#   Appends "batch, model, result, attempts, cost in USD, seconds" to <round dir>/results.tsv.
#   The agent has no shell. worker-tools.ts gives it the api and check tools in place of api.sh and check-batch.sh.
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
# Parallel workers share the repository, so a worktree command can lose a race for its lock. Retry a few times.
for try in 1 2 3 4 5; do
    git -C "$checkout" worktree remove --force "$work" 2> /dev/null || true
    git -C "$checkout" branch -D "$branch" 2> /dev/null || true
    git -C "$checkout" worktree add -q -b "$branch" "$work" "$base" && break
    (( try == 5 )) && exit 1
    sleep $(( RANDOM % 5 + 1 ))
done

rules="$(cat <<EOF
You are porting a Minecraft mod from NeoForge 1.21.1 to Forge 1.20.1. Your working directory is a git worktree of the mod.

Fix the compiler errors in the files listed below so that they compile against Forge 1.20.1.

Rules:
- Edit only the files listed under "Files". Do not create files.
- Keep the code's behaviour. Do not delete logic to make an error go away.
- Do not add comments, TODO, FIXME, throw new UnsupportedOperationException() or @SuppressWarnings.
- Use the read, edit, grep, find and ls tools to work on the code.
- The api tool prints the 1.20.1 signatures of a class, for example net.minecraft.world.level.block.Block.
- The check tool compiles the mod and prints any errors left in your files. It prints PASS when you are done.
- When a cookbook entry matches an error, follow it exactly.
- Errors in files outside your batch are not your concern.
- Stop when the check tool prints PASS.
EOF
)"

run_agent() {
    local prompt="$1" attempt="$2"
    (cd "$work" && PORTING_DIR="$porting_dir" PORTING_BATCH_FILES="$files" PORTING_BASE="$base" \
        perl -e 'alarm shift; exec @ARGV' 1800 \
        pi -p --no-session --mode json --no-extensions --no-mcp --no-context-files --no-skills --no-prompt-templates \
        -e "$porting_dir/worker-tools.ts" --tools read,edit,grep,find,ls,api,check \
        --model "$model" "$prompt" < /dev/null > "$log.attempt$attempt.jsonl" 2>&1) || true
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
    run_agent "$prompt"$'\n\n'"Your first attempt left the worktree in its current state. The check tool then reported:"$'\n\n'"$(cat "$log.check1.txt")"$'\n\nFix these problems.' 2
done

if [[ "$result" == pass ]]; then
    if ! (cd "$work" && "$porting_dir/new-state.sh" "$files" "$base") > "$log.new-state.txt"; then
        result=review
    fi
    git -C "$work" add -A
    git -C "$work" commit -q -m "Burn down $batch of $round_name with $model_tag" \
        -m "Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>"
fi
printf '%s\t%s\t%s\t%s\t%s\t%s\n' "$batch" "$model_tag" "$result" "$attempt" \
    "$(cost_of "$log".attempt*.jsonl)" "$((SECONDS - start))" >> "$round/results.tsv"
echo "$batch $model_tag $result after $attempt attempt(s)"
