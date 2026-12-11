package com.leclowndu93150.thaumaturge.platform.registries.datamaps;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.client.ClientAccess;
import com.leclowndu93150.thaumaturge.platform.codec.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.leclowndu93150.thaumaturge.platform.codec.VanillaStreamCodecs;
import com.leclowndu93150.thaumaturge.platform.network.CustomPacketPayload;
import com.leclowndu93150.thaumaturge.platform.network.PacketDistributor;
import com.leclowndu93150.thaumaturge.platform.network.PayloadRegistrar;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.OnDatapackSyncEvent;
import org.slf4j.Logger;

/** Sends each synced data map to clients when they join and after each reload. */
public final class DataMapSync {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation CHANNEL = new ResourceLocation(TTIds.MODID, "data_maps");

    private DataMapSync() {}

    public static void registerPayload() {
        PayloadRegistrar.forChannel(CHANNEL, "1")
                .playToClient(
                        Payload.TYPE,
                        Payload.STREAM_CODEC,
                        (payload, context) -> context.enqueueWork(() ->
                                ClientAccess.registryAccess().ifPresent(registries -> apply(payload, registries))));
    }

    static void send(OnDatapackSyncEvent event) {
        RegistryAccess registries = event.getPlayerList().getServer().registryAccess();
        List<ServerPlayer> players = event.getPlayer() != null
                ? List.of(event.getPlayer())
                : event.getPlayerList().getPlayers();
        for (DataMapType<?, ?> type : DataMaps.types().values()) {
            if (type.networkCodec() == null) {
                continue;
            }
            Payload payload = new Payload(type.id(), encode(type, registries));
            players.forEach(player -> PacketDistributor.sendToPlayer(player, payload));
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> CompoundTag encode(DataMapType<?, T> type, RegistryAccess registries) {
        Codec<T> codec = type.networkCodec();
        CompoundTag values = new CompoundTag();
        DataMaps.values(type)
                .forEach((key, value) ->
                        values.put(key.location().toString(), DataMaps.encodeForNetwork(codec, (T) value, registries)));
        return values;
    }

    private static void apply(Payload payload, RegistryAccess registries) {
        DataMapType<?, ?> type = DataMaps.types().get(payload.mapId());
        if (type == null || type.networkCodec() == null) {
            LOGGER.warn("Server sent data map {}, which this client does not know", payload.mapId());
            return;
        }
        DataMaps.replace(type, decode(type, payload.values(), registries));
        MinecraftForge.EVENT_BUS.post(
                new DataMapsUpdatedEvent(registries, type.registryKey(), DataMapsUpdatedEvent.UpdateCause.CLIENT_SYNC));
    }

    private static <R, T> Map<ResourceKey<?>, Object> decode(
            DataMapType<R, T> type, CompoundTag values, RegistryAccess registries) {
        RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, registries);
        Map<ResourceKey<?>, Object> decoded = new HashMap<>();
        for (String key : values.getAllKeys()) {
            type.networkCodec()
                    .parse(ops, values.get(key))
                    .resultOrPartial(error -> LOGGER.error("Data map {} entry {}: {}", type.id(), key, error))
                    .ifPresent(value ->
                            decoded.put(ResourceKey.create(type.registryKey(), new ResourceLocation(key)), value));
        }
        return decoded;
    }

    record Payload(ResourceLocation mapId, CompoundTag values) implements CustomPacketPayload {
        static final Type<Payload> TYPE = new Type<>(new ResourceLocation(TTIds.MODID, "data_map"));
        static final StreamCodec<RegistryFriendlyByteBuf, Payload> STREAM_CODEC = StreamCodec.composite(
                VanillaStreamCodecs.RESOURCE_LOCATION,
                Payload::mapId,
                ByteBufCodecs.COMPOUND_TAG,
                Payload::values,
                Payload::new);

        @Override
        public Type<Payload> type() {
            return TYPE;
        }
    }
}
