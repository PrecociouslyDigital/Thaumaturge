package com.leclowndu93150.thaumaturge.platform.component;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.enchantment.Enchantment;

/** ItemEnchantments from 1.21: enchantment levels. 1.20.1 has Enchantment objects where 1.21 has holders. */
public final class ItemEnchantments {
    public static final ItemEnchantments EMPTY = new ItemEnchantments(Map.of(), true);
    private static final Codec<Map<Enchantment, Integer>> LEVELS_CODEC =
            Codec.unboundedMap(BuiltInRegistries.ENCHANTMENT.byNameCodec(), ExtraCodecs.intRange(1, 255));
    private static final Codec<ItemEnchantments> FULL_CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    LEVELS_CODEC.fieldOf("levels").forGetter(enchantments -> enchantments.levels),
                    Codec.BOOL
                            .optionalFieldOf("show_in_tooltip", true)
                            .forGetter(enchantments -> enchantments.showInTooltip))
            .apply(instance, ItemEnchantments::new));
    public static final Codec<ItemEnchantments> CODEC = Codec.either(FULL_CODEC, LEVELS_CODEC)
            .xmap(either -> either.map(full -> full, levels -> new ItemEnchantments(levels, true)), Either::left);

    private final Map<Enchantment, Integer> levels;
    private final boolean showInTooltip;

    public ItemEnchantments(Map<Enchantment, Integer> levels, boolean showInTooltip) {
        this.levels = Map.copyOf(levels);
        this.showInTooltip = showInTooltip;
    }

    public int getLevel(Enchantment enchantment) {
        return levels.getOrDefault(enchantment, 0);
    }

    public Set<Enchantment> keySet() {
        return levels.keySet();
    }

    public Set<Map.Entry<Enchantment, Integer>> entrySet() {
        return levels.entrySet();
    }

    public int size() {
        return levels.size();
    }

    public boolean isEmpty() {
        return levels.isEmpty();
    }

    public boolean showInTooltip() {
        return showInTooltip;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ItemEnchantments enchantments
                && levels.equals(enchantments.levels)
                && showInTooltip == enchantments.showInTooltip;
    }

    @Override
    public int hashCode() {
        return levels.hashCode() * 31 + Boolean.hashCode(showInTooltip);
    }

    @Override
    public String toString() {
        return "ItemEnchantments" + levels;
    }

    public static final class Mutable {
        private final Map<Enchantment, Integer> levels;
        private final boolean showInTooltip;

        public Mutable(ItemEnchantments enchantments) {
            this.levels = new LinkedHashMap<>(enchantments.levels);
            this.showInTooltip = enchantments.showInTooltip;
        }

        public void set(Enchantment enchantment, int level) {
            if (level <= 0) {
                levels.remove(enchantment);
            } else {
                levels.put(enchantment, Math.min(level, 255));
            }
        }

        public void upgrade(Enchantment enchantment, int level) {
            if (level > 0) {
                levels.merge(enchantment, Math.min(level, 255), Math::max);
            }
        }

        public int getLevel(Enchantment enchantment) {
            return levels.getOrDefault(enchantment, 0);
        }

        public Set<Enchantment> keySet() {
            return levels.keySet();
        }

        public ItemEnchantments toImmutable() {
            return new ItemEnchantments(levels, showInTooltip);
        }
    }
}
