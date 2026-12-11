package com.leclowndu93150.thaumaturge.platform.attachment;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.CurrentRegistries;
import com.leclowndu93150.thaumaturge.platform.client.ClientAttachments;
import com.leclowndu93150.thaumaturge.platform.codec.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.leclowndu93150.thaumaturge.platform.codec.VanillaStreamCodecs;
import com.leclowndu93150.thaumaturge.platform.network.CustomPacketPayload;
import com.leclowndu93150.thaumaturge.platform.network.PacketDistributor;
import com.leclowndu93150.thaumaturge.platform.network.PayloadRegistrar;
import io.netty.buffer.Unpooled;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.common.capabilities.ICapabilityProvider;

/** Sends attachment values that have a sync codec to the players allowed to see them. */
public final class AttachmentSync {
    private static final ResourceLocation CHANNEL = ResourceLocation.fromNamespaceAndPath(TTIds.MODID, "attachments");

    private AttachmentSync() {}

    public static void registerPayload() {
        PayloadRegistrar.forChannel(CHANNEL, "1")
                .playToClient(
                        Payload.TYPE, Payload.STREAM_CODEC, (payload, context) -> ClientAttachments.apply(payload));
    }

    static void send(ICapabilityProvider holder, AttachmentType<?> type) {
        if (type.syncTo == null) {
            throw new IllegalArgumentException("Attachment " + type.id() + " has no sync codec");
        }
        for (ServerPlayer player : candidates(holder)) {
            sendTo(holder, type, player);
        }
    }

    /** Sends every synced value of the holder that the player may see. */
    static void sendAll(ICapabilityProvider holder, ServerPlayer player) {
        for (AttachmentType<?> type :
                List.copyOf(Attachments.storage(holder).values().keySet())) {
            if (type.syncTo != null) {
                sendTo(holder, type, player);
            }
        }
    }

    private static <T> void sendTo(ICapabilityProvider holder, AttachmentType<T> type, ServerPlayer player) {
        if (!type.syncTo.test(holder, player)) {
            return;
        }
        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), CurrentRegistries.get());
        type.syncCodec.encode(buf, Attachments.getData(holder, type));
        byte[] data = new byte[buf.readableBytes()];
        buf.readBytes(data);
        PacketDistributor.sendToPlayer(player, new Payload(Target.of(holder), targetId(holder), type.id(), data));
    }

    private static List<ServerPlayer> candidates(ICapabilityProvider holder) {
        if (holder instanceof Entity entity && entity.level() instanceof ServerLevel level) {
            return level.players();
        }
        if (holder instanceof LevelChunk chunk && chunk.getLevel() instanceof ServerLevel level) {
            return level.getChunkSource().chunkMap.getPlayers(chunk.getPos(), false);
        }
        if (holder instanceof ServerLevel level) {
            return level.players();
        }
        return List.of();
    }

    private static long targetId(ICapabilityProvider holder) {
        if (holder instanceof Entity entity) {
            return entity.getId();
        }
        if (holder instanceof LevelChunk chunk) {
            return chunk.getPos().toLong();
        }
        return 0;
    }

    public enum Target {
        ENTITY,
        CHUNK,
        LEVEL;

        static Target of(ICapabilityProvider holder) {
            if (holder instanceof Entity) {
                return ENTITY;
            }
            if (holder instanceof LevelChunk) {
                return CHUNK;
            }
            if (holder instanceof Level) {
                return LEVEL;
            }
            throw new IllegalArgumentException(holder + " cannot sync attachments");
        }
    }

    /** One attachment value for one holder, encoded with the type's sync codec. */
    public record Payload(Target target, long targetId, ResourceLocation attachment, byte[] data)
            implements CustomPacketPayload {
        static final Type<Payload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(TTIds.MODID, "attachment"));
        static final StreamCodec<RegistryFriendlyByteBuf, Payload> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.idMapper(i -> Target.values()[i], Target::ordinal),
                Payload::target,
                ByteBufCodecs.VAR_LONG,
                Payload::targetId,
                VanillaStreamCodecs.RESOURCE_LOCATION,
                Payload::attachment,
                ByteBufCodecs.BYTE_ARRAY,
                Payload::data,
                Payload::new);

        @Override
        public Type<Payload> type() {
            return TYPE;
        }

        public ChunkPos chunk() {
            return new ChunkPos(targetId);
        }

        /** Decodes the value and stores it on the holder. Runs on the client. */
        @SuppressWarnings("unchecked")
        public void applyTo(ICapabilityProvider holder) {
            AttachmentType<Object> type = (AttachmentType<Object>) AttachmentRegistry.get(attachment);
            RegistryFriendlyByteBuf buf =
                    new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(data), CurrentRegistries.get());
            Attachments.storage(holder).set(type, type.syncCodec.decode(buf));
        }
    }
}
