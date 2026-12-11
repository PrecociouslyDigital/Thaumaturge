package com.leclowndu93150.thaumaturge.platform.network;

/** Handles a received payload. */
@FunctionalInterface
public interface IPayloadHandler<T extends CustomPacketPayload> {
    void handle(T payload, IPayloadContext context);
}
