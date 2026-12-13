package com.leclowndu93150.thaumaturge.platform.registries.datamaps;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

/**
 * NeoForge's DataMapProvider: writes data map files in the format {@link DataMaps} reads, under
 * data/&lt;namespace&gt;/data_maps/&lt;registry&gt;/&lt;map&gt;.json.
 */
public abstract class DataMapProvider implements DataProvider {
    private final PackOutput packOutput;
    private final CompletableFuture<HolderLookup.Provider> lookupProvider;
    private final Map<DataMapType<?, ?>, Builder<?, ?>> builders = new LinkedHashMap<>();

    protected DataMapProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        this.packOutput = packOutput;
        this.lookupProvider = lookupProvider;
    }

    protected abstract void gather(HolderLookup.Provider provider);

    @Override
    public String getName() {
        return "Data Maps: " + getClass().getSimpleName();
    }

    @SuppressWarnings("unchecked")
    public <T, R> Builder<T, R> builder(DataMapType<R, T> type) {
        return (Builder<T, R>) builders.computeIfAbsent(type, key -> new Builder<>(type));
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        return lookupProvider.thenCompose(provider -> {
            builders.clear();
            gather(provider);
            RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, provider);
            List<CompletableFuture<?>> writes = new ArrayList<>();
            builders.forEach(
                    (type, builder) -> writes.add(DataProvider.saveStable(cache, builder.toJson(ops), path(type))));
            return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
        });
    }

    private Path path(DataMapType<?, ?> type) {
        ResourceLocation id = type.id();
        return packOutput
                .getOutputFolder(PackOutput.Target.DATA_PACK)
                .resolve(id.getNamespace())
                .resolve(DataMaps.folder(type.registryKey().location()))
                .resolve(id.getPath() + ".json");
    }

    public static class Builder<T, R> {
        private final DataMapType<R, T> type;
        private final Map<String, Entry<T>> values = new LinkedHashMap<>();
        private final List<String> removed = new ArrayList<>();
        private boolean replace;

        protected Builder(DataMapType<R, T> type) {
            this.type = type;
        }

        public Builder<T, R> add(ResourceKey<R> key, T value, boolean replace) {
            values.put(key.location().toString(), new Entry<>(value, replace));
            return this;
        }

        public Builder<T, R> add(ResourceLocation id, T value, boolean replace) {
            values.put(id.toString(), new Entry<>(value, replace));
            return this;
        }

        public Builder<T, R> add(Holder<R> holder, T value, boolean replace) {
            return add(holder.unwrapKey().orElseThrow(), value, replace);
        }

        public Builder<T, R> add(TagKey<R> tag, T value, boolean replace) {
            values.put("#" + tag.location(), new Entry<>(value, replace));
            return this;
        }

        public Builder<T, R> remove(ResourceLocation id) {
            removed.add(id.toString());
            return this;
        }

        public Builder<T, R> remove(TagKey<R> tag) {
            removed.add("#" + tag.location());
            return this;
        }

        public Builder<T, R> replace(boolean replace) {
            this.replace = replace;
            return this;
        }

        public Builder<T, R> build() {
            return this;
        }

        JsonObject toJson(RegistryOps<JsonElement> ops) {
            JsonObject file = new JsonObject();
            if (replace) {
                file.addProperty("replace", true);
            }
            JsonObject entries = new JsonObject();
            values.forEach((key, entry) -> {
                JsonElement value = type.codec().encodeStart(ops, entry.value()).getOrThrow(false, error -> {});
                if (entry.replace()) {
                    JsonObject wrapped = new JsonObject();
                    wrapped.addProperty("replace", true);
                    wrapped.add("value", value);
                    entries.add(key, wrapped);
                } else {
                    entries.add(key, value);
                }
            });
            file.add("values", entries);
            if (!removed.isEmpty()) {
                JsonArray removals = new JsonArray();
                removed.forEach(removals::add);
                file.add("remove", removals);
            }
            return file;
        }

        private record Entry<T>(T value, boolean replace) {}
    }
}
