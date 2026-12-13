package com.leclowndu93150.thaumaturge.platform.crafting;

import com.leclowndu93150.thaumaturge.platform.component.Components;
import com.leclowndu93150.thaumaturge.platform.component.DataComponentPatch;
import com.leclowndu93150.thaumaturge.platform.component.DataComponentType;
import java.util.Arrays;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.common.crafting.CompoundIngredient;
import net.minecraftforge.common.crafting.PartialNBTIngredient;
import net.minecraftforge.common.crafting.StrictNBTIngredient;

/**
 * NeoForge's DataComponentIngredient over Forge's NBT ingredients. Components live in the stack tag, so a partial
 * match becomes a PartialNBTIngredient and a strict match a StrictNBTIngredient per item.
 */
public final class DataComponentIngredient {
    private DataComponentIngredient() {}

    public static <T> Ingredient of(boolean strict, DataComponentType<T> type, T value, ItemLike... items) {
        return of(strict, stack -> Components.set(stack, type, value), items);
    }

    public static Ingredient of(boolean strict, DataComponentPatch patch, ItemLike... items) {
        return of(strict, patch::applyTo, items);
    }

    private static Ingredient of(boolean strict, Consumer<ItemStack> components, ItemLike... items) {
        ItemStack probe = new ItemStack(items[0]);
        components.accept(probe);
        CompoundTag tag = probe.getOrCreateTag();
        if (!strict) {
            return PartialNBTIngredient.of(tag, items);
        }
        return CompoundIngredient.of(Arrays.stream(items)
                .map(item -> {
                    ItemStack stack = new ItemStack(item);
                    stack.setTag(tag.copy());
                    return StrictNBTIngredient.of(stack);
                })
                .toArray(Ingredient[]::new));
    }
}
