package com.leclowndu93150.thaumaturge.platform.mixin;

import com.leclowndu93150.thaumaturge.platform.registries.DeferredHolder;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * ItemStack.is(Holder) compares the holder with the item's own holder by identity. A DeferredHolder is a different
 * object, so {@code stack.is(TTItems.X)} was always false. Upstream expects it to match, as it does on NeoForge, so a
 * DeferredHolder is compared through the registry's own holder.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackHolderMixin {
    @Shadow
    public abstract Item getItem();

    @Inject(method = "is(Lnet/minecraft/core/Holder;)Z", at = @At("HEAD"), cancellable = true)
    private void thaumaturge$compareDeferredHolder(Holder<Item> holder, CallbackInfoReturnable<Boolean> callback) {
        if (holder instanceof DeferredHolder<?, ?> deferred) {
            callback.setReturnValue(getItem().builtInRegistryHolder() == deferred.getDelegate());
        }
    }
}
