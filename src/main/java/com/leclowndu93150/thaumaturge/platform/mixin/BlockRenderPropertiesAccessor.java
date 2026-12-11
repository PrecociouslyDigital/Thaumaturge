package com.leclowndu93150.thaumaturge.platform.mixin;

import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Block.class)
public interface BlockRenderPropertiesAccessor {
    @Accessor(value = "renderProperties", remap = false)
    void thaumaturge$setRenderProperties(Object properties);
}
