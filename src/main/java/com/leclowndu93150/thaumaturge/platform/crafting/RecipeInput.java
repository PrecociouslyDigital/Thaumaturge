package com.leclowndu93150.thaumaturge.platform.crafting;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * RecipeInput from 1.21: a read-only list of stacks. 1.20.1 recipes take a Container, so this is a Container whose
 * mutators do nothing. A mod input type that implements it works as a 1.20.1 recipe container.
 */
public interface RecipeInput extends Container {
    @Override
    ItemStack getItem(int index);

    int size();

    @Override
    default boolean isEmpty() {
        for (int i = 0; i < size(); i++) {
            if (!getItem(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    default int getContainerSize() {
        return size();
    }

    @Override
    default ItemStack removeItem(int index, int count) {
        return ItemStack.EMPTY;
    }

    @Override
    default ItemStack removeItemNoUpdate(int index) {
        return ItemStack.EMPTY;
    }

    @Override
    default void setItem(int index, ItemStack stack) {}

    @Override
    default void setChanged() {}

    @Override
    default boolean stillValid(Player player) {
        return true;
    }

    @Override
    default void clearContent() {}
}
