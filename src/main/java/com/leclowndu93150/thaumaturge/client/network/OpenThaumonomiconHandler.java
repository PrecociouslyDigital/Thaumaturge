package com.leclowndu93150.thaumaturge.client.network;

import com.leclowndu93150.thaumaturge.client.screen.research.ThaumonomiconBrowserScreen;
import com.leclowndu93150.thaumaturge.network.ClientboundOpenThaumonomiconPayload;
import com.leclowndu93150.thaumaturge.platform.network.IPayloadContext;
import net.minecraft.client.Minecraft;

public final class OpenThaumonomiconHandler {
    private OpenThaumonomiconHandler() {}

    public static void handle(ClientboundOpenThaumonomiconPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> Minecraft.getInstance().setScreen(ThaumonomiconBrowserScreen.reopen()));
    }
}
