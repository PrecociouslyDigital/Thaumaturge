package com.leclowndu93150.thaumaturge.platform.network;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.world.entity.player.Player;

/** What a payload handler knows about the packet it is handling. */
public interface IPayloadContext {
    /** Runs the task on the receiving side's main thread. */
    CompletableFuture<Void> enqueueWork(Runnable task);

    <T> CompletableFuture<T> enqueueWork(Supplier<T> task);

    /** The sender on the server. The local player on the client. */
    Player player();

    void reply(CustomPacketPayload payload);

    PacketFlow flow();
}
