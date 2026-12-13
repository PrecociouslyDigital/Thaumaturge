package com.leclowndu93150.thaumaturge.platform.component;

import com.leclowndu93150.thaumaturge.platform.codec.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.leclowndu93150.thaumaturge.platform.util.Codecs;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;

/**
 * DataComponentPatch from 1.21: components to set and components to remove. In JSON a removal is the component id with
 * a leading "!" and an empty object.
 */
public final class DataComponentPatch {
    public static final DataComponentPatch EMPTY = new DataComponentPatch(Map.of());
    private static final Codec<Object> REMOVED =
            MapCodec.unit((Object) Unit.INSTANCE).codec();
    public static final Codec<DataComponentPatch> CODEC = Codecs.dispatchedMap(PatchKey.CODEC, PatchKey::valueCodec)
            .xmap(DataComponentPatch::fromKeys, DataComponentPatch::toKeys);
    public static final StreamCodec<RegistryFriendlyByteBuf, DataComponentPatch> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC);

    private final Map<DataComponentType<?>, Optional<?>> changes;

    private DataComponentPatch(Map<DataComponentType<?>, Optional<?>> changes) {
        this.changes = Collections.unmodifiableMap(changes);
    }

    public static Builder builder() {
        return new Builder();
    }

    /** The value to set, Optional.empty() for a removal, or null when the patch leaves the component alone. */
    @SuppressWarnings("unchecked")
    public <T> Optional<? extends T> get(DataComponentType<? extends T> type) {
        return (Optional<? extends T>) changes.get(type);
    }

    public Set<Map.Entry<DataComponentType<?>, Optional<?>>> entrySet() {
        return changes.entrySet();
    }

    public int size() {
        return changes.size();
    }

    public boolean isEmpty() {
        return changes.isEmpty();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public void applyTo(ItemStack stack) {
        changes.forEach((type, value) -> Components.set(stack, (DataComponentType) type, value.orElse(null)));
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof DataComponentPatch patch && changes.equals(patch.changes);
    }

    @Override
    public int hashCode() {
        return changes.hashCode();
    }

    @Override
    public String toString() {
        return "DataComponentPatch" + changes;
    }

    private static DataComponentPatch fromKeys(Map<PatchKey, Object> keys) {
        Map<DataComponentType<?>, Optional<?>> changes = new LinkedHashMap<>();
        keys.forEach((key, value) -> changes.put(key.type(), key.removed() ? Optional.empty() : Optional.of(value)));
        return new DataComponentPatch(changes);
    }

    private static Map<PatchKey, Object> toKeys(DataComponentPatch patch) {
        Map<PatchKey, Object> keys = new LinkedHashMap<>();
        patch.changes.forEach((type, value) ->
                keys.put(new PatchKey(type, value.isEmpty()), value.isPresent() ? value.get() : Unit.INSTANCE));
        return keys;
    }

    private record PatchKey(DataComponentType<?> type, boolean removed) {
        private static final String REMOVED_PREFIX = "!";
        static final Codec<PatchKey> CODEC = Codec.STRING.comapFlatMap(PatchKey::parse, PatchKey::toString);

        private static DataResult<PatchKey> parse(String key) {
            boolean removed = key.startsWith(REMOVED_PREFIX);
            String id = removed ? key.substring(REMOVED_PREFIX.length()) : key;
            return ResourceLocation.read(id)
                    .flatMap(location -> DataComponentType.byId(location)
                            .map(type -> DataResult.success(new PatchKey(type, removed)))
                            .orElseGet(() -> DataResult.error(() -> "Unknown data component type " + location)));
        }

        @SuppressWarnings("unchecked")
        Codec<Object> valueCodec() {
            return removed ? REMOVED : (Codec<Object>) type.codec();
        }

        @Override
        public String toString() {
            return (removed ? REMOVED_PREFIX : "") + type.id();
        }
    }

    public static final class Builder {
        private final Map<DataComponentType<?>, Optional<?>> changes = new LinkedHashMap<>();

        public <T> Builder set(DataComponentType<T> type, T value) {
            changes.put(type, Optional.of(value));
            return this;
        }

        public Builder remove(DataComponentType<?> type) {
            changes.put(type, Optional.empty());
            return this;
        }

        public Builder set(TypedDataComponent<?> component) {
            changes.put(component.type(), Optional.of(component.value()));
            return this;
        }

        public DataComponentPatch build() {
            return changes.isEmpty() ? EMPTY : new DataComponentPatch(new LinkedHashMap<>(changes));
        }
    }
}
