package com.leclowndu93150.thaumaturge.content.essentia.jar;

import com.leclowndu93150.thaumaturge.registry.TTBlockEntities;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class BlockJarCreative extends AbstractBlockJar {

    public BlockJarCreative(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<BlockEntityJarCreative> jarType() {
        return TTBlockEntities.JAR_CREATIVE.get();
    }
}
