package com.leclowndu93150.thaumaturge.platform.mixin;

import com.leclowndu93150.thaumaturge.platform.data.BootstrapOps;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Holder.Reference.class)
public class HolderReferenceMixin<T> {
    @Inject(method = "canSerializeIn", at = @At("HEAD"), cancellable = true)
    private void thaumaturge$serializeForBootstrap(HolderOwner<T> owner, CallbackInfoReturnable<Boolean> callback) {
        if (owner == (Object) BootstrapOps.OWNER) {
            callback.setReturnValue(true);
        }
    }
}
