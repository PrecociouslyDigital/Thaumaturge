package com.leclowndu93150.thaumaturge.platform.world;

import com.leclowndu93150.thaumaturge.platform.mixin.SimpleContainerAccessor;
import net.minecraft.core.NonNullList;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

/** SimpleContainer.getItems from 1.21: the container's own item list, not a copy. */
public final class SimpleContainers {
    private SimpleContainers() {}

    public static NonNullList<ItemStack> getItems(SimpleContainer container) {
        return ((SimpleContainerAccessor) container).thaumaturge$items();
    }
}
