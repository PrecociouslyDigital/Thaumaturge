package com.leclowndu93150.thaumaturge.platform.network;

import com.leclowndu93150.thaumaturge.platform.CurrentRegistries;
import com.leclowndu93150.thaumaturge.platform.client.ClientAccess;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.thread.BlockableEventLoop;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.util.LogicalSidedProvider;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * Carries payloads over one Forge channel. Each packet starts with the payload's type id,
 * which picks the codec and the handler.
 */
final class PayloadChannel {
    private static final Map<ResourceLocation, PayloadChannel> CHANNELS = new HashMap<>();
    private static final Map<ResourceLocation, PayloadChannel> BY_PAYLOAD = new HashMap<>();

    private final String version;
    private final SimpleChannel channel;
    private final Map<ResourceLocation, Entry<?>> entries = new HashMap<>();

    private PayloadChannel(ResourceLocation name, String version) {
        this.version = version;
        this.channel = NetworkRegistry.newSimpleChannel(name, () -> version, version::equals, version::equals);
        channel.messageBuilder(Envelope.class, 0)
                .encoder(this::encode)
                .decoder(this::decode)
                .consumerMainThread(this::handle)
                .add();
    }

    static synchronized PayloadChannel open(ResourceLocation name, String version) {
        PayloadChannel channel = CHANNELS.computeIfAbsent(name, n -> new PayloadChannel(n, version));
        if (!channel.version.equals(version)) {
            throw new IllegalStateException("Channel " + name + " is version " + channel.version + ", not " + version);
        }
        return channel;
    }

    static synchronized PayloadChannel of(CustomPacketPayload payload) {
        PayloadChannel channel = BY_PAYLOAD.get(payload.type().id());
        if (channel == null) {
            throw new IllegalStateException("Payload " + payload.type().id() + " is not registered");
        }
        return channel;
    }

    <T extends CustomPacketPayload> void register(
            CustomPacketPayload.Type<T> type,
            StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
            IPayloadHandler<T> handler,
            PacketFlow flow) {
        @SuppressWarnings("unchecked")
        Entry<T> entry = (Entry<T>) entries.computeIfAbsent(type.id(), id -> new Entry<>(codec));
        synchronized (PayloadChannel.class) {
            BY_PAYLOAD.put(type.id(), this);
        }
        if (entry.handlers.putIfAbsent(flow, handler) != null) {
            throw new IllegalStateException("Payload " + type.id() + " already has a " + flow + " handler");
        }
    }

    void send(net.minecraftforge.network.PacketDistributor.PacketTarget target, CustomPacketPayload payload) {
        channel.send(target, new Envelope(payload));
    }

    void sendToServer(CustomPacketPayload payload) {
        channel.sendToServer(new Envelope(payload));
    }

    private void encode(Envelope envelope, FriendlyByteBuf buf) {
        ResourceLocation id = envelope.payload().type().id();
        buf.writeResourceLocation(id);
        entry(id).encode(new RegistryFriendlyByteBuf(buf, CurrentRegistries.get()), envelope.payload());
    }

    private Envelope decode(FriendlyByteBuf buf) {
        ResourceLocation id = buf.readResourceLocation();
        return new Envelope(entry(id).codec.decode(new RegistryFriendlyByteBuf(buf, CurrentRegistries.get())));
    }

    private void handle(Envelope envelope, Supplier<NetworkEvent.Context> forgeContext) {
        NetworkEvent.Context forge = forgeContext.get();
        PacketFlow flow =
                forge.getDirection().getReceptionSide().isClient() ? PacketFlow.CLIENTBOUND : PacketFlow.SERVERBOUND;
        entry(envelope.payload().type().id()).handle(envelope.payload(), new Context(forge, flow));
    }

    private Entry<?> entry(ResourceLocation id) {
        Entry<?> entry = entries.get(id);
        if (entry == null) {
            throw new IllegalArgumentException("Unknown payload " + id);
        }
        return entry;
    }


    private record Envelope(CustomPacketPayload payload) {}

    private static final class Entry<T extends CustomPacketPayload> {
        final StreamCodec<? super RegistryFriendlyByteBuf, T> codec;
        final Map<PacketFlow, IPayloadHandler<T>> handlers = new EnumMap<>(PacketFlow.class);

        Entry(StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
            this.codec = codec;
        }

        @SuppressWarnings("unchecked")
        void encode(RegistryFriendlyByteBuf buf, CustomPacketPayload payload) {
            codec.encode(buf, (T) payload);
        }

        @SuppressWarnings("unchecked")
        void handle(CustomPacketPayload payload, IPayloadContext context) {
            IPayloadHandler<T> handler = handlers.get(context.flow());
            if (handler == null) {
                throw new IllegalStateException("Payload " + payload.type().id() + " cannot travel " + context.flow());
            }
            handler.handle((T) payload, context);
        }
    }

    private final class Context implements IPayloadContext {
        private final NetworkEvent.Context forge;
        private final PacketFlow flow;

        Context(NetworkEvent.Context forge, PacketFlow flow) {
            this.forge = forge;
            this.flow = flow;
        }

        @Override
        public CompletableFuture<Void> enqueueWork(Runnable task) {
            return CompletableFuture.runAsync(task, mainThread());
        }

        @Override
        public <T> CompletableFuture<T> enqueueWork(Supplier<T> task) {
            return CompletableFuture.supplyAsync(task, mainThread());
        }

        @Override
        public Player player() {
            return flow == PacketFlow.SERVERBOUND ? forge.getSender() : ClientAccess.player();
        }

        @Override
        public void reply(CustomPacketPayload payload) {
            channel.reply(new Envelope(payload), forge);
        }

        @Override
        public PacketFlow flow() {
            return flow;
        }

        private BlockableEventLoop<?> mainThread() {
            return LogicalSidedProvider.WORKQUEUE.get(
                    flow == PacketFlow.CLIENTBOUND ? LogicalSide.CLIENT : LogicalSide.SERVER);
        }
    }
}
