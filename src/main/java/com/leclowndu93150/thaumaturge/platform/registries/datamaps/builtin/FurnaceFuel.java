package com.leclowndu93150.thaumaturge.platform.registries.datamaps.builtin;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.ExtraCodecs;

/** NeoForge's furnace fuel data map value: the burn time in ticks. */
public record FurnaceFuel(int burnTime) {
    public static final Codec<FurnaceFuel> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    ExtraCodecs.POSITIVE_INT.fieldOf("burn_time").forGetter(FurnaceFuel::burnTime))
            .apply(instance, FurnaceFuel::new));
}
