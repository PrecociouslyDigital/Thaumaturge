package com.leclowndu93150.thaumaturge.platform.crafting;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;

/**
 * A recipe written against 1.21's Recipe: assemble and getResultItem take a HolderLookup.Provider, and the id comes
 * from RecipeIds. The defaults answer 1.20.1's versions of those methods.
 */
public interface PortRecipe<C extends Container> extends Recipe<C> {
    ItemStack assemble(C input, HolderLookup.Provider registries);

    ItemStack getResultItem(HolderLookup.Provider registries);

    @Override
    default ItemStack assemble(C input, RegistryAccess registries) {
        return assemble(input, (HolderLookup.Provider) registries);
    }

    @Override
    default ItemStack getResultItem(RegistryAccess registries) {
        return getResultItem((HolderLookup.Provider) registries);
    }

    @Override
    default ResourceLocation getId() {
        return RecipeIds.of(this);
    }
}
