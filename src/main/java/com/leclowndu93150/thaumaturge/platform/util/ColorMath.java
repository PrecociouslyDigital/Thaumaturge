package com.leclowndu93150.thaumaturge.platform.util;

import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

/** The FastColor.ARGB32 helpers that 1.21 added. */
public final class ColorMath {
    private ColorMath() {}

    public static int color(int alpha, int rgb) {
        return alpha << 24 | rgb & 0xFFFFFF;
    }

    public static int opaque(int rgb) {
        return 0xFF000000 | rgb;
    }

    public static int colorFromFloat(float alpha, float red, float green, float blue) {
        return FastColor.ARGB32.color(channel(alpha), channel(red), channel(green), channel(blue));
    }

    private static int channel(float value) {
        return Mth.floor(value * 255.0F);
    }
}
