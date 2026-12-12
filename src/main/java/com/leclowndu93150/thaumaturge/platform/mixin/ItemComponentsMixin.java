package com.leclowndu93150.thaumaturge.platform.mixin;

import com.leclowndu93150.thaumaturge.platform.component.ItemComponents;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Item.class)
public class ItemComponentsMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void thaumaturge$bindComponents(Item.Properties properties, CallbackInfo callback) {
        ItemComponents.bind((Item) (Object) this, properties);
    }
}
