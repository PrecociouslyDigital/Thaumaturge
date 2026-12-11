package com.leclowndu93150.thaumaturge.platform.mixin;

import net.minecraftforge.fluids.FluidType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(FluidType.class)
public interface FluidTypeRenderPropertiesAccessor {
    @Accessor(value = "renderProperties", remap = false)
    void thaumaturge$setRenderProperties(Object properties);
}
