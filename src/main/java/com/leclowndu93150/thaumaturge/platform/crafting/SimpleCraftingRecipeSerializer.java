package com.leclowndu93150.thaumaturge.platform.crafting;

import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;

/** SimpleCraftingRecipeSerializer from 1.21, whose factory takes only the category. It records each recipe's id. */
public class SimpleCraftingRecipeSerializer<T extends CraftingRecipe>
        extends net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer<T> {
    public SimpleCraftingRecipeSerializer(Factory<T> factory) {
        super((id, category) -> RecipeIds.assign(factory.create(category), id));
    }

    @FunctionalInterface
    public interface Factory<T extends CraftingRecipe> {
        T create(CraftingBookCategory category);
    }
}
