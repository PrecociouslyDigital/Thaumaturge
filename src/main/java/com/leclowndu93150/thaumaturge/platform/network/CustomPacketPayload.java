package com.leclowndu93150.thaumaturge.platform.network;

import net.minecraft.resources.ResourceLocation;

/** A mod packet. Its {@link Type} names it on the wire. */
public interface CustomPacketPayload {
    Type<? extends CustomPacketPayload> type();

    record Type<T extends CustomPacketPayload>(ResourceLocation id) {}
}
