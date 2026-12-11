package com.leclowndu93150.thaumaturge.platform.mixin;

import com.leclowndu93150.thaumaturge.platform.event.EntityTickEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientLevel.class)
public class ClientLevelEntityTickMixin {
    @WrapOperation(
            method = "tickNonPassenger",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;tick()V"))
    private void thaumaturge$fireEntityTick(Entity entity, Operation<Void> tick) {
        EntityTickEvent.around(entity, () -> tick.call(entity));
    }

    @WrapOperation(
            method = "tickPassenger",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;rideTick()V"))
    private void thaumaturge$firePassengerTick(Entity passenger, Operation<Void> rideTick) {
        EntityTickEvent.around(passenger, () -> rideTick.call(passenger));
    }
}
