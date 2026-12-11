package com.leclowndu93150.thaumaturge.client.color;

import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.platform.component.Components;
import com.leclowndu93150.thaumaturge.platform.util.ColorMath;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.world.item.ItemStack;

public final class AspectColorTint implements ItemColor {
    private static final int FALLBACK = 0xFFFFFF;
    private static final int WHITE = 0xFFFFFFFF;

    @Override
    public int getColor(ItemStack stack, int tintIndex) {
        if (tintIndex == 0) {
            return WHITE;
        }
        AspectList list = Components.get(stack, TTDataComponents.ASPECTS.get());
        if (list == null || list.isEmpty()) {
            return ColorMath.opaque(FALLBACK);
        }
        AspectInstance first = list.entries().get(0);
        return ColorMath.opaque(first.aspect().value().color());
    }
}
