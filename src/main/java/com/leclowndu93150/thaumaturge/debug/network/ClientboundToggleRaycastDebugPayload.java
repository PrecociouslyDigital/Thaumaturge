package com.leclowndu93150.thaumaturge.debug.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.leclowndu93150.thaumaturge.platform.network.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ClientboundToggleRaycastDebugPayload() implements CustomPacketPayload {
    public static final ClientboundToggleRaycastDebugPayload INSTANCE = new ClientboundToggleRaycastDebugPayload();

    public static final Type<ClientboundToggleRaycastDebugPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TTIds.MODID, "debug/toggle_raycast"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundToggleRaycastDebugPayload> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
