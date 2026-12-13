package com.leclowndu93150.thaumaturge.platform.mixin;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Exposes {@code Entity.getBlockJumpFactor}, which is protected. */
@Mixin(Entity.class)
public interface EntityJumpFactorInvoker {
    @Invoker("getBlockJumpFactor")
    float thaumaturge$getBlockJumpFactor();
}
