package com.leclowndu93150.thaumaturge.client.golem;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.golem.seals.ClientSealHolder;
import com.leclowndu93150.thaumaturge.network.ClientboundSealChunkPayload;
import com.leclowndu93150.thaumaturge.network.ClientboundSealPayload;
import com.leclowndu93150.thaumaturge.platform.network.IPayloadContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

@Mod.EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT)
public final class SealClientHandler {
    private SealClientHandler() {}

    public static void handle(ClientboundSealPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (payload.seal().isPresent()) {
                ClientSealHolder.put(payload.seal().get());
            } else {
                ClientSealHolder.remove(payload.pos());
            }
        });
    }

    public static void handleChunk(ClientboundSealChunkPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientSealHolder.replaceChunk(payload.chunk(), payload.seals()));
    }

    @SubscribeEvent
    public static void onChunkUnload(ChunkEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            ClientSealHolder.forgetChunk(event.getChunk().getPos());
        }
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) {
            ClientSealHolder.clear();
        }
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientSealHolder.clear();
    }
}
