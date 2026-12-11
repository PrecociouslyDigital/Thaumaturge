package com.leclowndu93150.thaumaturge.platform.world;

import net.minecraft.world.item.ArmorItem;

/** ArmorItem.Type.getDurability from 1.21. The base values are vanilla's, the same in both versions. */
public final class ArmorDurability {
    private ArmorDurability() {}

    public static int of(ArmorItem.Type type, int factor) {
        int base =
                switch (type) {
                    case HELMET -> 11;
                    case CHESTPLATE -> 16;
                    case LEGGINGS -> 15;
                    case BOOTS -> 13;
                };
        return base * factor;
    }
}
