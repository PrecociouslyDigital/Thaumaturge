package com.leclowndu93150.thaumaturge.platform.registries.datamaps.builtin;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;

/** NeoForge's strippable data map value: the block an axe strips this block into. */
public record Strippable(Block strippedBlock) {
    public static final Codec<Strippable> CODEC =
            RecordCodecBuilder.create(instance -> instance.group(BuiltInRegistries.BLOCK
                            .byNameCodec()
                            .fieldOf("stripped_block")
                            .forGetter(Strippable::strippedBlock))
                    .apply(instance, Strippable::new));
}
