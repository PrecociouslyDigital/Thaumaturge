package com.leclowndu93150.thaumaturge.platform.crafting;

import java.util.List;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/** RecipeManager lookups that return holders, as in 1.21. */
public final class Recipes {
    private Recipes() {}

    public static <C extends Container, T extends Recipe<C>> Optional<RecipeHolder<T>> getRecipeFor(
            RecipeManager manager, RecipeType<T> type, C input, Level level) {
        return manager.getRecipeFor(type, input, level).map(RecipeHolder::of);
    }

    public static <C extends Container, T extends Recipe<C>> List<RecipeHolder<T>> getRecipesFor(
            RecipeManager manager, RecipeType<T> type, C input, Level level) {
        return manager.getRecipesFor(type, input, level).stream()
                .map(RecipeHolder::of)
                .toList();
    }

    public static <C extends Container, T extends Recipe<C>> List<RecipeHolder<T>> getAllRecipesFor(
            RecipeManager manager, RecipeType<T> type) {
        return manager.getAllRecipesFor(type).stream().map(RecipeHolder::of).toList();
    }

    public static Optional<RecipeHolder<?>> byKey(RecipeManager manager, ResourceLocation id) {
        return manager.byKey(id).map(RecipeHolder::of);
    }
}
