package com.leclowndu93150.thaumaturge.client.eldritch;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.network.ClientboundReliquaryViewPayload;
import com.leclowndu93150.thaumaturge.platform.network.IPayloadContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

@Mod.EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT)
public final class ReliquaryViewClientHandler {
    private ReliquaryViewClientHandler() {}

    public static void handle(ClientboundReliquaryViewPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ReliquaryViewHolder.put(payload.pos(), payload.view()));
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ReliquaryViewHolder.clear();
    }

    @SubscribeEvent
    public static void onRespawn(ClientPlayerNetworkEvent.Clone event) {
        ReliquaryViewHolder.clear();
    }
}
