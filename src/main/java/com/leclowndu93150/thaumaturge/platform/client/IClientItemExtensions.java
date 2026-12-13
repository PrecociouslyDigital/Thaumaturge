package com.leclowndu93150.thaumaturge.platform.client;

import com.leclowndu93150.thaumaturge.platform.component.DyedItemColor;
import com.leclowndu93150.thaumaturge.platform.world.PortArmorMaterial;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.ItemStack;

/**
 * NeoForge's IClientItemExtensions: Forge's, plus the armor layer tints that HumanoidArmorLayerMixin reads. A tint of 0
 * hides the layer.
 */
public interface IClientItemExtensions extends net.minecraftforge.client.extensions.common.IClientItemExtensions {
    /** The color of dyeable layers. Dyeable items use their stored color, or leather brown. */
    default int getDefaultDyeColor(ItemStack stack) {
        return stack.getItem() instanceof DyeableLeatherItem
                ? DyedItemColor.getOrDefault(stack, DyedItemColor.LEATHER_COLOR)
                : 0xFFFFFFFF;
    }

    default int getArmorLayerTintColor(
            ItemStack stack, LivingEntity entity, PortArmorMaterial.Layer layer, int layerIdx, int fallbackColor) {
        return layer.dyeable() ? fallbackColor : 0xFFFFFFFF;
    }
}
