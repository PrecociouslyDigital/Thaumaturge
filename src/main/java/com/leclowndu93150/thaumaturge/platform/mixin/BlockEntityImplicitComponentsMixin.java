package com.leclowndu93150.thaumaturge.platform.mixin;

import com.leclowndu93150.thaumaturge.platform.component.ImplicitComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntity.class)
public class BlockEntityImplicitComponentsMixin {
    @Inject(method = "saveToItem", at = @At("RETURN"))
    private void thaumaturge$saveImplicitComponents(ItemStack stack, CallbackInfo ci) {
        ImplicitComponents.saveToStack((BlockEntity) (Object) this, stack);
    }
}
