package com.leclowndu93150.thaumaturge.platform.network;

import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;

/** Registers payload types, with a codec and handler for each direction they travel. */
public final class PayloadRegistrar {
    private final PayloadChannel channel;

    PayloadRegistrar(PayloadChannel channel) {
        this.channel = channel;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar playToClient(
            CustomPacketPayload.Type<T> type,
            StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
            IPayloadHandler<T> handler) {
        channel.register(type, codec, handler, PacketFlow.CLIENTBOUND);
        return this;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar playToServer(
            CustomPacketPayload.Type<T> type,
            StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
            IPayloadHandler<T> handler) {
        channel.register(type, codec, handler, PacketFlow.SERVERBOUND);
        return this;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar playBidirectional(
            CustomPacketPayload.Type<T> type,
            StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
            IPayloadHandler<T> handler) {
        channel.register(type, codec, handler, PacketFlow.CLIENTBOUND);
        channel.register(type, codec, handler, PacketFlow.SERVERBOUND);
        return this;
    }
}
