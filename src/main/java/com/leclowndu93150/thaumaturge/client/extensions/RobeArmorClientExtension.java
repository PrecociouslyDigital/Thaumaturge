package com.leclowndu93150.thaumaturge.client.extensions;

import com.leclowndu93150.thaumaturge.platform.client.IClientItemExtensions;
import net.minecraft.world.item.ItemStack;

final class RobeArmorClientExtension implements IClientItemExtensions {
    static final int DEFAULT_DYE_COLOR = 0xFF6A3880;

    @Override
    public int getDefaultDyeColor(ItemStack stack) {
        return DEFAULT_DYE_COLOR;
    }
}
