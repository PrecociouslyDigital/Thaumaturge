package com.leclowndu93150.thaumaturge.content.equipment.trim;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.world.ItemRarity;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod.EventBusSubscriber(modid = TTIds.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class TrimTemplateRarity {
    private TrimTemplateRarity() {}

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        ItemRarity.set(TTItems.ARCANE_ARMOR_TRIM_SMITHING_TEMPLATE.get(), Rarity.UNCOMMON);
        ItemRarity.set(TTItems.OCCULT_ARMOR_TRIM_SMITHING_TEMPLATE.get(), Rarity.RARE);
    }
}
