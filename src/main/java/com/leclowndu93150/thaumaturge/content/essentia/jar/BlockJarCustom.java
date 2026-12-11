package com.leclowndu93150.thaumaturge.content.essentia.jar;

import com.leclowndu93150.thaumaturge.registry.TTBlockEntities;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class BlockJarCustom extends AbstractBlockJar {

    private final int capacity;
    private final ResourceLocation sideTexture;
    private final ResourceLocation topTexture;
    private final ResourceLocation bottomTexture;

    public BlockJarCustom(
            Properties properties,
            int capacity,
            ResourceLocation sideTexture,
            ResourceLocation topTexture,
            ResourceLocation bottomTexture) {
        super(properties);
        this.capacity = capacity;
        this.sideTexture = sideTexture;
        this.topTexture = topTexture;
        this.bottomTexture = bottomTexture;
    }

    @Override
    public BlockEntityType<AbstractBlockEntityJar> jarType() {
        return TTBlockEntities.JAR.get();
    }

    @Override
    public int jarCapacity() {
        return capacity;
    }

    @Override
    public ResourceLocation jarSideTexture() {
        return sideTexture;
    }

    @Override
    public ResourceLocation jarTopTexture() {
        return topTexture;
    }

    @Override
    public ResourceLocation jarBottomTexture() {
        return bottomTexture;
    }
}
