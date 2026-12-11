package com.leclowndu93150.thaumaturge.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.equipment.hover.HoverManager;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.leclowndu93150.thaumaturge.platform.network.CustomPacketPayload;
import com.leclowndu93150.thaumaturge.platform.network.IPayloadContext;
import net.minecraft.server.level.ServerPlayer;

public record ServerboundToggleHoverPayload() implements CustomPacketPayload {
    public static final ServerboundToggleHoverPayload INSTANCE = new ServerboundToggleHoverPayload();

    public static final Type<ServerboundToggleHoverPayload> TYPE = new Type<>(TTIds.rl("toggle_hover"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundToggleHoverPayload> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    public static void handle(ServerboundToggleHoverPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                HoverManager.toggle(player);
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
