package com.leclowndu93150.thaumaturge.debug.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.leclowndu93150.thaumaturge.platform.network.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.HitResult;

public record ClientboundRaycastDebugPayload(HitResult result) implements CustomPacketPayload {

    public static final Type<ClientboundRaycastDebugPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(TTIds.MODID, "debug/raycast_result"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundRaycastDebugPayload> STREAM_CODEC =
            StreamCodec.composite(
                    HitResultStreamCodecs.HIT_RESULT,
                    ClientboundRaycastDebugPayload::result,
                    ClientboundRaycastDebugPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
