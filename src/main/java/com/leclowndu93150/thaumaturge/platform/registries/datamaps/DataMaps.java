package com.leclowndu93150.thaumaturge.platform.registries.datamaps;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.datafixers.util.Either;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Loads, stores and syncs data maps. The server reads the JSON files on reload and resolves #tag keys once tags are
 * bound. Synced maps go to each client as one payload per map.
 */
public final class DataMaps {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<ResourceLocation, DataMapType<?, ?>> TYPES = new LinkedHashMap<>();
    private static final Map<DataMapType<?, ?>, Map<ResourceKey<?>, Object>> VALUES = new ConcurrentHashMap<>();
    private static volatile Map<DataMapType<?, ?>, List<JsonObject>> pendingFiles = Map.of();

    private DataMaps() {}

    static synchronized void register(DataMapType<?, ?> type) {
        if (TYPES.putIfAbsent(type.id(), type) != null) {
            throw new IllegalStateException("Data map " + type.id() + " is registered twice");
        }
    }

    public static void init(IEventBus gameBus) {
        gameBus.addListener((AddReloadListenerEvent event) -> event.addListener(new Loader()));
        gameBus.addListener((TagsUpdatedEvent event) -> {
            if (event.getUpdateCause() == TagsUpdatedEvent.UpdateCause.SERVER_DATA_LOAD) {
                resolve(event.getRegistryAccess());
            }
        });
        gameBus.addListener((OnDatapackSyncEvent event) -> DataMapSync.send(event));
    }

    @SuppressWarnings("unchecked")
    public static <R, T> @Nullable T getData(Holder<R> holder, DataMapType<R, T> type) {
        Map<ResourceKey<?>, Object> values = VALUES.get(type);
        if (values == null) {
            return null;
        }
        return holder.unwrapKey().map(key -> (T) values.get(key)).orElse(null);
    }

    static Map<ResourceLocation, DataMapType<?, ?>> types() {
        return TYPES;
    }

    static Map<ResourceKey<?>, Object> values(DataMapType<?, ?> type) {
        return VALUES.getOrDefault(type, Map.of());
    }

    static void replace(DataMapType<?, ?> type, Map<ResourceKey<?>, Object> values) {
        VALUES.put(type, Map.copyOf(values));
    }

    static String folder(ResourceLocation registry) {
        return "data_maps/" + (registry.getNamespace().equals("minecraft") ? "" : registry.getNamespace() + "/")
                + registry.getPath();
    }

    private static void resolve(RegistryAccess registries) {
        Map<DataMapType<?, ?>, List<JsonObject>> files = pendingFiles;
        RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, registries);
        Set<ResourceKey<? extends Registry<?>>> updated = new LinkedHashSet<>();
        for (DataMapType<?, ?> type : TYPES.values()) {
            replace(type, resolve(type, files.getOrDefault(type, List.of()), registries, ops));
            updated.add(type.registryKey());
        }
        for (ResourceKey<? extends Registry<?>> registry : updated) {
            MinecraftForge.EVENT_BUS.post(
                    new DataMapsUpdatedEvent(registries, registry, DataMapsUpdatedEvent.UpdateCause.SERVER_RELOAD));
        }
    }

    private static <R, T> Map<ResourceKey<?>, Object> resolve(
            DataMapType<R, T> type, List<JsonObject> files, RegistryAccess registries, RegistryOps<JsonElement> ops) {
        Registry<R> registry = registries.registryOrThrow(type.registryKey());
        Map<ResourceKey<R>, T> values = new HashMap<>();
        Map<ResourceKey<R>, Either<TagKey<R>, ResourceKey<R>>> sources = new HashMap<>();
        for (JsonObject file : files) {
            if (file.has("replace") && file.get("replace").getAsBoolean()) {
                values.clear();
                sources.clear();
            }
            if (file.has("values")) {
                for (Map.Entry<String, JsonElement> entry :
                        file.getAsJsonObject("values").entrySet()) {
                    Either<TagKey<R>, ResourceKey<R>> source = source(type, entry.getKey());
                    decode(type.codec(), ops, entry.getValue())
                            .resultOrPartial(
                                    error -> LOGGER.error("Data map {} entry {}: {}", type.id(), entry.getKey(), error))
                            .ifPresent(decoded -> keys(registry, source).forEach(key -> {
                                T previous = values.get(key);
                                T value = decoded.value();
                                values.put(
                                        key,
                                        previous == null || decoded.replace()
                                                ? value
                                                : type.merger()
                                                        .merge(registry, sources.get(key), previous, source, value));
                                sources.put(key, source);
                            }));
                }
            }
            if (file.has("remove")) {
                for (JsonElement removal : file.getAsJsonArray("remove")) {
                    remove(type, registry, ops, removal, values);
                }
            }
        }
        Map<ResourceKey<?>, Object> result = new HashMap<>();
        result.putAll(values);
        return result;
    }

    /** A removal is a key, or {"key": ..., "remover": ...} for a data map that removes part of a value. */
    private static <R, T> void remove(
            DataMapType<R, T> type,
            Registry<R> registry,
            RegistryOps<JsonElement> ops,
            JsonElement removal,
            Map<ResourceKey<R>, T> values) {
        if (!(removal instanceof JsonObject object)) {
            keys(registry, source(type, removal.getAsString())).forEach(values::remove);
            return;
        }
        Either<TagKey<R>, ResourceKey<R>> source =
                source(type, object.get("key").getAsString());
        Codec<? extends DataMapValueRemover<R, T>> removerCodec = type.remover();
        if (removerCodec == null || !object.has("remover")) {
            keys(registry, source).forEach(values::remove);
            return;
        }
        removerCodec
                .parse(ops, object.get("remover"))
                .resultOrPartial(error -> LOGGER.error("Data map {} remover: {}", type.id(), error))
                .ifPresent(remover -> {
                    for (ResourceKey<R> key : keys(registry, source)) {
                        T value = values.get(key);
                        if (value != null) {
                            remover.remove(value, registry, source, registry.getOrThrow(key))
                                    .ifPresentOrElse(kept -> values.put(key, kept), () -> values.remove(key));
                        }
                    }
                });
    }

    private record Entry<T>(T value, boolean replace) {}

    /**
     * An entry is either {"value": ..., "replace": ...} or the value itself.
     * The wrapped form is tried first, as in NeoForge.
     */
    private static <T> DataResult<Entry<T>> decode(Codec<T> codec, RegistryOps<JsonElement> ops, JsonElement json) {
        if (json instanceof JsonObject object && object.has("value")) {
            boolean replace = object.has("replace") && object.get("replace").getAsBoolean();
            DataResult<Entry<T>> wrapped =
                    codec.parse(ops, object.get("value")).map(value -> new Entry<>(value, replace));
            if (wrapped.result().isPresent()) {
                return wrapped;
            }
        }
        return codec.parse(ops, json).map(value -> new Entry<>(value, false));
    }

    private static <R> Either<TagKey<R>, ResourceKey<R>> source(DataMapType<R, ?> type, String key) {
        return key.startsWith("#")
                ? Either.left(TagKey.create(type.registryKey(), new ResourceLocation(key.substring(1))))
                : Either.right(ResourceKey.create(type.registryKey(), new ResourceLocation(key)));
    }

    private static <R> List<ResourceKey<R>> keys(Registry<R> registry, Either<TagKey<R>, ResourceKey<R>> source) {
        return source.map(
                tag -> {
                    List<ResourceKey<R>> keys = new ArrayList<>();
                    registry.getTagOrEmpty(tag)
                            .forEach(holder -> holder.unwrapKey().ifPresent(keys::add));
                    return keys;
                },
                List::of);
    }

    static <T> Tag encodeForNetwork(Codec<T> codec, T value, RegistryAccess registries) {
        return codec.encodeStart(RegistryOps.create(NbtOps.INSTANCE, registries), value)
                .getOrThrow(false, error -> {});
    }

    /** Reads every pack's files in order. Values resolve later, because tags bind after the reload. */
    private static final class Loader extends SimplePreparableReloadListener<Map<DataMapType<?, ?>, List<JsonObject>>> {
        @Override
        protected Map<DataMapType<?, ?>, List<JsonObject>> prepare(ResourceManager resources, ProfilerFiller profiler) {
            Map<DataMapType<?, ?>, List<JsonObject>> files = new HashMap<>();
            for (DataMapType<?, ?> type : TYPES.values()) {
                ResourceLocation path = new ResourceLocation(
                        type.id().getNamespace(),
                        folder(type.registryKey().location()) + "/" + type.id().getPath() + ".json");
                List<JsonObject> stack = new ArrayList<>();
                for (Resource resource : resources.getResourceStack(path)) {
                    try (Reader reader = resource.openAsReader()) {
                        stack.add(JsonParser.parseReader(reader).getAsJsonObject());
                    } catch (Exception e) {
                        LOGGER.error("Could not read data map file {} from {}", path, resource.sourcePackId(), e);
                    }
                }
                files.put(type, stack);
            }
            return files;
        }

        @Override
        protected void apply(
                Map<DataMapType<?, ?>, List<JsonObject>> files, ResourceManager resources, ProfilerFiller profiler) {
            pendingFiles = files;
        }
    }
}
