package com.leclowndu93150.thaumaturge.platform.mixin;

import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Item.class)
public interface ItemRenderPropertiesAccessor {
    @Accessor(value = "renderProperties", remap = false)
    void thaumaturge$setRenderProperties(Object properties);
}
