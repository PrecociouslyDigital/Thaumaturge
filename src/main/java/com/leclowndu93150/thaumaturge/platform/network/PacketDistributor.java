package com.leclowndu93150.thaumaturge.platform.network;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.network.PacketDistributor.PacketTarget;
import org.jetbrains.annotations.Nullable;

/** Sends payloads. Each method sends every payload it is given to the same players. */
public final class PacketDistributor {
    private PacketDistributor() {}

    public static void sendToServer(CustomPacketPayload payload, CustomPacketPayload... payloads) {
        PayloadChannel channel = PayloadChannel.get();
        channel.sendToServer(payload);
        for (CustomPacketPayload extra : payloads) {
            channel.sendToServer(extra);
        }
    }

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload, CustomPacketPayload... payloads) {
        send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player), payload, payloads);
    }

    public static void sendToAllPlayers(CustomPacketPayload payload, CustomPacketPayload... payloads) {
        send(net.minecraftforge.network.PacketDistributor.ALL.noArg(), payload, payloads);
    }

    public static void sendToPlayersInDimension(
            ServerLevel level, CustomPacketPayload payload, CustomPacketPayload... payloads) {
        send(net.minecraftforge.network.PacketDistributor.DIMENSION.with(level::dimension), payload, payloads);
    }

    /** Sends to every player in the level within {@code radius} blocks of the point, except {@code excluded}. */
    public static void sendToPlayersNear(
            ServerLevel level,
            @Nullable ServerPlayer excluded,
            double x,
            double y,
            double z,
            double radius,
            CustomPacketPayload payload,
            CustomPacketPayload... payloads) {
        double radiusSquared = radius * radius;
        for (ServerPlayer player : level.players()) {
            if (player != excluded && player.distanceToSqr(x, y, z) < radiusSquared) {
                sendToPlayer(player, payload, payloads);
            }
        }
    }

    public static void sendToPlayersTrackingEntity(
            Entity entity, CustomPacketPayload payload, CustomPacketPayload... payloads) {
        send(net.minecraftforge.network.PacketDistributor.TRACKING_ENTITY.with(() -> entity), payload, payloads);
    }

    public static void sendToPlayersTrackingEntityAndSelf(
            Entity entity, CustomPacketPayload payload, CustomPacketPayload... payloads) {
        send(
                net.minecraftforge.network.PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity),
                payload,
                payloads);
    }

    public static void sendToPlayersTrackingChunk(
            ServerLevel level, ChunkPos chunk, CustomPacketPayload payload, CustomPacketPayload... payloads) {
        send(
                net.minecraftforge.network.PacketDistributor.TRACKING_CHUNK.with(
                        () -> level.getChunk(chunk.x, chunk.z)),
                payload,
                payloads);
    }

    private static void send(PacketTarget target, CustomPacketPayload payload, CustomPacketPayload... payloads) {
        PayloadChannel channel = PayloadChannel.get();
        channel.send(target, payload);
        for (CustomPacketPayload extra : payloads) {
            channel.send(target, extra);
        }
    }
}
