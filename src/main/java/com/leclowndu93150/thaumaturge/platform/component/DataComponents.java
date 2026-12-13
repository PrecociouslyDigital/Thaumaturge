package com.leclowndu93150.thaumaturge.platform.component;

import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import org.jetbrains.annotations.Nullable;

/**
 * The vanilla components the mod uses, read from and written to the tag keys 1.20.1 keeps them in. Vanilla components
 * missing here have no 1.20.1 counterpart that a stack's tag holds, such as TOOL or FOOD.
 */
public final class DataComponents {
    public static final DataComponentType<Integer> DAMAGE =
            DataComponentType.vanilla("damage", ExtraCodecs.NON_NEGATIVE_INT, new ComponentStorage<>() {
                @Override
                public @Nullable Integer get(ItemStack stack) {
                    return stack.isDamageableItem() ? stack.getDamageValue() : null;
                }

                @Override
                public void set(ItemStack stack, Integer value) {
                    stack.setDamageValue(value);
                }

                @Override
                public void remove(ItemStack stack) {
                    stack.removeTagKey(ItemStack.TAG_DAMAGE);
                }
            });

    public static final DataComponentType<Component> CUSTOM_NAME =
            DataComponentType.vanilla("custom_name", ExtraCodecs.COMPONENT, new ComponentStorage<>() {
                @Override
                public @Nullable Component get(ItemStack stack) {
                    return stack.hasCustomHoverName() ? stack.getHoverName() : null;
                }

                @Override
                public void set(ItemStack stack, Component value) {
                    stack.setHoverName(value);
                }

                @Override
                public void remove(ItemStack stack) {
                    stack.resetHoverName();
                }
            });

    public static final DataComponentType<PotionContents> POTION_CONTENTS =
            DataComponentType.vanilla("potion_contents", PotionContents.CODEC, new ComponentStorage<>() {
                @Override
                public @Nullable PotionContents get(ItemStack stack) {
                    return PotionContents.read(stack);
                }

                @Override
                public void set(ItemStack stack, PotionContents value) {
                    PotionContents.write(stack, value);
                }

                @Override
                public void remove(ItemStack stack) {
                    PotionContents.clear(stack);
                }
            });

    public static final DataComponentType<ItemEnchantments> STORED_ENCHANTMENTS =
            DataComponentType.vanilla("stored_enchantments", ItemEnchantments.CODEC, new ComponentStorage<>() {
                @Override
                public @Nullable ItemEnchantments get(ItemStack stack) {
                    CompoundTag tag = stack.getTag();
                    if (tag == null || !tag.contains(EnchantedBookItem.TAG_STORED_ENCHANTMENTS)) {
                        return null;
                    }
                    return new ItemEnchantments(
                            EnchantmentHelper.deserializeEnchantments(EnchantedBookItem.getEnchantments(stack)), true);
                }

                @Override
                public void set(ItemStack stack, ItemEnchantments value) {
                    remove(stack);
                    for (Map.Entry<Enchantment, Integer> entry : value.entrySet()) {
                        EnchantedBookItem.addEnchantment(
                                stack, new EnchantmentInstance(entry.getKey(), entry.getValue()));
                    }
                }

                @Override
                public void remove(ItemStack stack) {
                    stack.removeTagKey(EnchantedBookItem.TAG_STORED_ENCHANTMENTS);
                }
            });

    private static final Map<ResourceLocation, DataComponentType<?>> BY_ID = Stream.<DataComponentType<?>>of(
                    DAMAGE, CUSTOM_NAME, POTION_CONTENTS, STORED_ENCHANTMENTS)
            .collect(Collectors.toUnmodifiableMap(DataComponentType::id, Function.identity()));

    private DataComponents() {}

    static Optional<DataComponentType<?>> find(ResourceLocation id) {
        return Optional.ofNullable(BY_ID.get(id));
    }
}
