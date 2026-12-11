package com.leclowndu93150.thaumaturge.content.world.tree;

import com.leclowndu93150.thaumaturge.TTIds;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.grower.AbstractTreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

public final class TTTreeGrowers {
    public static final ResourceKey<ConfiguredFeature<?, ?>> GREATWOOD_TREE_GROWN =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, TTIds.rl("greatwood_tree_grown"));
    public static final ResourceKey<ConfiguredFeature<?, ?>> SILVERWOOD_TREE_GROWN =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, TTIds.rl("silverwood_tree_grown"));

    public static final AbstractTreeGrower GREATWOOD = new AbstractTreeGrower() {
        @Override
        protected ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource random, boolean hasFlowers) {
            return hasFlowers ? null : GREATWOOD_TREE_GROWN;
        }
    };
    public static final AbstractTreeGrower SILVERWOOD = new AbstractTreeGrower() {
        @Override
        protected ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource random, boolean hasFlowers) {
            return SILVERWOOD_TREE_GROWN;
        }
    };

    private TTTreeGrowers() {}

    public static void touch() {}
}
