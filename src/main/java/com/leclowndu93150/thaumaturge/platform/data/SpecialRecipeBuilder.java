package com.leclowndu93150.thaumaturge.platform.data;

import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Recipe;

/** SpecialRecipeBuilder from 1.21: writes a special recipe, built for the MISC category, with no advancement. */
public final class SpecialRecipeBuilder {
    private final Function<CraftingBookCategory, ? extends Recipe<?>> factory;

    private SpecialRecipeBuilder(Function<CraftingBookCategory, ? extends Recipe<?>> factory) {
        this.factory = factory;
    }

    public static SpecialRecipeBuilder special(Function<CraftingBookCategory, ? extends Recipe<?>> factory) {
        return new SpecialRecipeBuilder(factory);
    }

    public void save(RecipeOutput output, String id) {
        save(output, new ResourceLocation(id));
    }

    public void save(RecipeOutput output, ResourceLocation id) {
        output.accept(id, factory.apply(CraftingBookCategory.MISC), null);
    }
}
