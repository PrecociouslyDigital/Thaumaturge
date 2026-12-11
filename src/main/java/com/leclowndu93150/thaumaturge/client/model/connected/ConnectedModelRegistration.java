package com.leclowndu93150.thaumaturge.client.model.connected;

import com.leclowndu93150.thaumaturge.TTIds;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ConnectedModelRegistration {
    private ConnectedModelRegistration() {}

    @SubscribeEvent
    public static void onRegisterGeometryLoaders(ModelEvent.RegisterGeometryLoaders event) {
        event.register(ConnectedSheetModel.TYPE.toString(), new ConnectedModelLoader<>(ConnectedSheetModel.CODEC));
        event.register(ConnectedCornersModel.TYPE.toString(), new ConnectedModelLoader<>(ConnectedCornersModel.CODEC));
        event.register(ConnectedStairsModel.TYPE.toString(), new ConnectedModelLoader<>(ConnectedStairsModel.CODEC));
    }
}
