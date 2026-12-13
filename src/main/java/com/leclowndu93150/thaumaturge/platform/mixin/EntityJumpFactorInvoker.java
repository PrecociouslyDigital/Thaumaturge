package com.leclowndu93150.thaumaturge.platform.mixin;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** 1.21 scales jump strength by the block jump factor, which 1.20.1 keeps protected. */
@Mixin(Entity.class)
public interface EntityJumpFactorInvoker {
    @Invoker("getBlockJumpFactor")
    float thaumaturge$getBlockJumpFactor();
}
