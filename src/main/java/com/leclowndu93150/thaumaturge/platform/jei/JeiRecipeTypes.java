package com.leclowndu93150.thaumaturge.platform.jei;

import com.leclowndu93150.thaumaturge.platform.crafting.RecipeHolder;
import mezz.jei.api.recipe.RecipeType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;

/** JEI 19's RecipeType factories for recipe holders, which JEI 15 lacks. */
public final class JeiRecipeTypes {
    private JeiRecipeTypes() {}

    public static <R extends Recipe<?>> RecipeType<RecipeHolder<R>> createFromVanilla(
            net.minecraft.world.item.crafting.RecipeType<R> vanillaType) {
        return createRecipeHolderType(BuiltInRegistries.RECIPE_TYPE.getKey(vanillaType));
    }

    @SuppressWarnings("unchecked")
    public static <R extends Recipe<?>> RecipeType<RecipeHolder<R>> createRecipeHolderType(ResourceLocation uid) {
        return new RecipeType<>(uid, (Class<? extends RecipeHolder<R>>) (Class<?>) RecipeHolder.class);
    }
}
