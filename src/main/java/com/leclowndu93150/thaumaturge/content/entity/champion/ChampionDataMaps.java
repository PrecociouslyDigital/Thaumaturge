package com.leclowndu93150.thaumaturge.content.entity.champion;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.registries.datamaps.DataMapType;
import com.leclowndu93150.thaumaturge.platform.registries.datamaps.RegisterDataMapTypesEvent;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TTIds.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ChampionDataMaps {
    public static final DataMapType<EntityType<?>, Integer> CHAMPION_WHITELIST = DataMapType.builder(
                    TTIds.rl("champion_whitelist"), Registries.ENTITY_TYPE, Codec.intRange(0, 100))
            .build();

    private ChampionDataMaps() {}

    @SubscribeEvent
    public static void onRegister(RegisterDataMapTypesEvent event) {
        event.register(CHAMPION_WHITELIST);
    }
}
