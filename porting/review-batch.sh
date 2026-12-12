#!/usr/bin/env bash
# Prints what a mainline reviewer needs for one burn-down batch: its result, what new-state.sh found, the diff
# lines that declare it, and how many removed lines touch a pattern that a recipe or shim now owns.
#
# Usage: porting/review-batch.sh <round dir> <batch> [model tag]
#   Edit owned_patterns when a recipe takes over a pattern.
set -euo pipefail

round="$(cd "${1:?usage: review-batch.sh <round dir> <batch> [model tag]}" && pwd)"
batch="${2:?usage: review-batch.sh <round dir> <batch> [model tag]}"
model="${3:-glm-5.3-flash}"
branch="burndown/$(basename "$round")/$batch-$model"
owned_patterns='SavedData|AttributeModifier\(|removeModifier|IEntityWithComplexSpawn|ICancellableEvent|RenderStateShard\.|TransparentBlock|RegisterClientExtensionsEvent|EntityTickEvent|registerFluidType|eyeHeight|IMenuTypeExtension|findRespawnPosition|chunk\.status|ColorParticleOption|ParticleOptions|writeToNetwork|RecipeHolder|RecipeInput|CraftingInput|Ingredient\.CODEC|RegistryFriendlyByteBuf|DataComponents\.|PotionContents|DataComponentPatch|DataComponentPredicate|DataComponentMap|DataComponentInput|ImplicitComponents|ItemEnchantments|applyComponents'

echo "== $batch: $(awk -v b="$batch" '$1==b{print $3, "after", $4, "attempt(s)"}' "$round/results.tsv")"
diff="$(git diff "$branch~1" "$branch")"
echo "files: $(git diff --name-only "$branch~1" "$branch" | wc -l | tr -d ' ')"
echo "removed lines touching owned patterns: $(grep -E '^-[^-]' <<< "$diff" | grep -cE "$owned_patterns" || true)"
state="$round/$batch-$model.new-state.txt"
if [[ -s "$state" ]]; then
    echo "new state:"
    sed 's/^/  /' "$state"
    names="$(awk '{print $2}' "$state" | grep -E '^[A-Za-z_]' | sort -u | paste -sd'|' -)"
    [[ -n "$names" ]] && grep -E '^\+[^+]' <<< "$diff" | grep -E "\b($names)\b" | grep -vE '^\+\s*(import|//)' | head -20 | cut -c1-170 | sed 's/^/  /'
fi
