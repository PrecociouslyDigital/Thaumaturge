package com.leclowndu93150.thaumaturge.content.equipment;

import com.leclowndu93150.thaumaturge.platform.component.DataComponentType;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

public final class GearWarp {
    private GearWarp() {}

    public static Item.Properties with(Item.Properties properties, int warp) {
        return properties;
    }

    public static <T> @Nullable T defaultComponent(DataComponentType<T> type, int warp) {
        if (type == TTDataComponents.STACK_WARP.get()) {
            return (T) Integer.valueOf(warp);
        }
        return null;
    }
}
