package com.leclowndu93150.thaumaturge.platform.crafting;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.level.Level;

/**
 * CustomRecipe from 1.21: a special crafting recipe that takes a CraftingInput and has no id of its own. The id comes
 * from RecipeIds, which SimpleCraftingRecipeSerializer fills. The grid reaches the recipe untrimmed, so the remaining
 * items line up with the crafting slots.
 */
public abstract class CustomRecipe extends net.minecraft.world.item.crafting.CustomRecipe {
    protected CustomRecipe(CraftingBookCategory category) {
        super(RecipeIds.UNKNOWN, category);
    }

    public abstract boolean matches(CraftingInput input, Level level);

    public abstract ItemStack assemble(CraftingInput input, HolderLookup.Provider registries);

    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        return super.getRemainingItems(input);
    }

    @Override
    public final boolean matches(CraftingContainer container, Level level) {
        return matches(CraftingInput.untrimmed(container), level);
    }

    @Override
    public final ItemStack assemble(CraftingContainer container, RegistryAccess registries) {
        return assemble(CraftingInput.untrimmed(container), (HolderLookup.Provider) registries);
    }

    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public final ItemStack getResultItem(RegistryAccess registries) {
        return getResultItem((HolderLookup.Provider) registries);
    }

    @Override
    public final NonNullList<ItemStack> getRemainingItems(CraftingContainer container) {
        return getRemainingItems(CraftingInput.untrimmed(container));
    }

    @Override
    public ResourceLocation getId() {
        return RecipeIds.of(this);
    }
}
