package com.leclowndu93150.thaumaturge.platform.loot;

import com.leclowndu93150.thaumaturge.platform.component.Components;
import com.leclowndu93150.thaumaturge.platform.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.SetNbtFunction;

/**
 * SetComponentsFunction from 1.21, for data generation. Components live in the stack tag, so the function becomes
 * vanilla's SetNbtFunction with the tag that setting the component produces.
 */
public final class SetComponentsFunction {
    private SetComponentsFunction() {}

    public static <T> LootItemConditionalFunction.Builder<?> setComponent(DataComponentType<T> type, T value) {
        ItemStack probe = new ItemStack(Items.STONE);
        Components.set(probe, type, value);
        return SetNbtFunction.setTag(probe.getOrCreateTag());
    }
}
