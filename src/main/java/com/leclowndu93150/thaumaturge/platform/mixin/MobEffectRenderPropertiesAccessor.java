package com.leclowndu93150.thaumaturge.platform.mixin;

import net.minecraft.world.effect.MobEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MobEffect.class)
public interface MobEffectRenderPropertiesAccessor {
    @Accessor(value = "effectRenderer", remap = false)
    void thaumaturge$setRenderProperties(Object properties);
}
