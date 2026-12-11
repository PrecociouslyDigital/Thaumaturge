package com.leclowndu93150.thaumaturge.network;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.codec.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.leclowndu93150.thaumaturge.platform.codec.VanillaStreamCodecs;
import com.leclowndu93150.thaumaturge.platform.network.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ClientboundAspectGainPayload(ResourceLocation aspect, int amount) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ClientboundAspectGainPayload> TYPE =
            new CustomPacketPayload.Type<>(TTIds.rl("aspect_gain"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundAspectGainPayload> STREAM_CODEC =
            StreamCodec.composite(
                    VanillaStreamCodecs.RESOURCE_LOCATION,
                    ClientboundAspectGainPayload::aspect,
                    ByteBufCodecs.VAR_INT,
                    ClientboundAspectGainPayload::amount,
                    ClientboundAspectGainPayload::new);

    @Override
    public CustomPacketPayload.Type<ClientboundAspectGainPayload> type() {
        return TYPE;
    }
}
