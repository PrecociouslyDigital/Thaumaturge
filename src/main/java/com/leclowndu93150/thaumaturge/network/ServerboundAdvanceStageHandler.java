package com.leclowndu93150.thaumaturge.network;

import com.leclowndu93150.thaumaturge.content.research.ResearchManager;
import com.leclowndu93150.thaumaturge.platform.network.IPayloadContext;
import net.minecraft.server.level.ServerPlayer;

public final class ServerboundAdvanceStageHandler {
    private ServerboundAdvanceStageHandler() {}

    public static void handle(ServerboundAdvanceStagePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                ResearchManager.advanceStage(player, payload.research());
            }
        });
    }
}
