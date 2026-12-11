package com.leclowndu93150.thaumaturge.client.network;

import com.leclowndu93150.thaumaturge.client.aura.ClientAuraCache;
import com.leclowndu93150.thaumaturge.network.ClientboundAuraSnapshotPayload;
import com.leclowndu93150.thaumaturge.platform.network.IPayloadContext;
import net.minecraft.world.level.ChunkPos;

public final class AuraSnapshotClientHandler {
    private AuraSnapshotClientHandler() {}

    public static void handle(ClientboundAuraSnapshotPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> ClientAuraCache.put(
                new ChunkPos(payload.chunkX(), payload.chunkZ()), payload.base(), payload.vis(), payload.flux()));
    }
}
