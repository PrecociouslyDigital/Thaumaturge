package com.leclowndu93150.thaumaturge.client.model.connected;

import com.leclowndu93150.thaumaturge.TTIds;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.neoforged.neoforge.client.event.ModelEvent;

@Mod.EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ConnectedModelRegistration {
    private ConnectedModelRegistration() {}

    @SubscribeEvent
    public static void onRegisterGeometryLoaders(ModelEvent.RegisterGeometryLoaders event) {
        event.register(ConnectedSheetModel.TYPE, new ConnectedModelLoader<>(ConnectedSheetModel.CODEC));
        event.register(ConnectedCornersModel.TYPE, new ConnectedModelLoader<>(ConnectedCornersModel.CODEC));
        event.register(ConnectedStairsModel.TYPE, new ConnectedModelLoader<>(ConnectedStairsModel.CODEC));
    }
}
