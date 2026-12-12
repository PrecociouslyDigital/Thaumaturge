package com.leclowndu93150.thaumaturge.content.recipe;

import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.content.recipe.crucible.CrucibleRecipe;
import com.leclowndu93150.thaumaturge.content.recipe.crucible.CrucibleRecipeInput;
import com.leclowndu93150.thaumaturge.content.recipe.workbench.ArcaneCraftingInput;
import com.leclowndu93150.thaumaturge.content.recipe.workbench.ArcaneCraftingRecipe;
import com.leclowndu93150.thaumaturge.platform.crafting.RecipeHolder;
import com.leclowndu93150.thaumaturge.platform.crafting.Recipes;
import com.leclowndu93150.thaumaturge.registry.TTRecipeTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public final class ThaumaturgeCraftingManager {

    public static @Nullable ArcaneCraftingRecipe findMatchingArcaneRecipe(
            Level level, ArcaneCraftingInput input, Player player) {
        return Recipes.getAllRecipesFor(level.getRecipeManager(), TTRecipeTypes.ARCANE.get()).stream()
                .filter(r -> r.value().matches(input, level))
                .filter(r -> r.value().doesPassGate(player))
                .findFirst()
                .map(RecipeHolder::value)
                .orElse(null);
    }

    public static @Nullable CrucibleRecipe findMatchingCrucibleRecipe(
            ServerLevel level, Player player, AspectList aspects, ItemStack lastDrop) {
        int highest = 0;
        CrucibleRecipe out = null;

        CrucibleRecipeInput input = new CrucibleRecipeInput(lastDrop, aspects);
        for (RecipeHolder<CrucibleRecipe> holder :
                Recipes.getAllRecipesFor(level.getRecipeManager(), TTRecipeTypes.CRUCIBLE.get())) {
            CrucibleRecipe recipe = holder.value();

            if (player != null && recipe.matches(input, level) && recipe.doesPassGate(player)) {
                int result = recipe.aspects().totalAmount();
                if (result > highest) {
                    highest = result;
                    out = recipe;
                }
            }
        }

        return out;
    }
}
