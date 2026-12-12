package com.leclowndu93150.thaumaturge.platform.mixin;

import com.leclowndu93150.thaumaturge.platform.world.EyeHeights;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityType.Builder.class)
public class EntityTypeBuilderMixin {
    @Inject(method = "build", at = @At("RETURN"))
    private void thaumaturge$bindEyeHeight(String id, CallbackInfoReturnable<EntityType<?>> callback) {
        EyeHeights.bind((EntityType.Builder<?>) (Object) this, callback.getReturnValue());
    }
}
