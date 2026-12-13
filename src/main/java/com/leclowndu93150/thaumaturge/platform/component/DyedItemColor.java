package com.leclowndu93150.thaumaturge.platform.component;

import net.minecraft.world.item.ItemStack;

/** DyedItemColor from 1.21. 1.20.1 keeps a dye color in the stack's display.color tag, for any item. */
public final class DyedItemColor {
    public static final int LEATHER_COLOR = 0xFFA06540;

    private static final String DISPLAY = "display";
    private static final String COLOR = "color";

    private DyedItemColor() {}

    /** The stored color as opaque ARGB, or the fallback when the stack has none. */
    public static int getOrDefault(ItemStack stack, int fallback) {
        var display = stack.getTagElement(DISPLAY);
        return display != null && display.contains(COLOR, 99) ? 0xFF000000 | display.getInt(COLOR) : fallback;
    }
}
