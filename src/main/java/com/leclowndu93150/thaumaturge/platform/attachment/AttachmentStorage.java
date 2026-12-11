package com.leclowndu93150.thaumaturge.platform.attachment;

import com.leclowndu93150.thaumaturge.platform.CurrentRegistries;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DynamicOps;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/** Every attachment value of one holder, kept as one Forge capability. */
final class AttachmentStorage implements ICapabilitySerializable<CompoundTag> {
    private static final Logger LOGGER = LogUtils.getLogger();
    static final Capability<AttachmentStorage> CAPABILITY = CapabilityManager.get(new CapabilityToken<>() {});

    private final ICapabilityProvider holder;
    private final Map<AttachmentType<?>, Object> values = new IdentityHashMap<>();
    private final LazyOptional<AttachmentStorage> self = LazyOptional.of(() -> this);

    AttachmentStorage(ICapabilityProvider holder) {
        this.holder = holder;
    }

    @SuppressWarnings("unchecked")
    <T> T get(AttachmentType<T> type) {
        return (T) values.computeIfAbsent(type, t -> type.defaultValue.apply(holder));
    }

    @SuppressWarnings("unchecked")
    <T> Optional<T> existing(AttachmentType<T> type) {
        return Optional.ofNullable((T) values.get(type));
    }

    @SuppressWarnings("unchecked")
    <T> @Nullable T set(AttachmentType<T> type, @Nullable T value) {
        return (T) (value == null ? values.remove(type) : values.put(type, value));
    }

    boolean has(AttachmentType<?> type) {
        return values.containsKey(type);
    }

    Map<AttachmentType<?>, Object> values() {
        return values;
    }

    /** Copies the values a respawned player keeps: all of them for a return from the End, else the copyOnDeath ones. */
    void copyFrom(AttachmentStorage original, boolean death) {
        CompoundTag saved = original.serializeNBT();
        AttachmentStorage scratch = new AttachmentStorage(holder);
        scratch.deserializeNBT(saved);
        scratch.values.forEach((type, value) -> {
            if (!death || type.copyOnDeath) {
                values.put(type, value);
            }
        });
    }

    @Override
    public <C> LazyOptional<C> getCapability(Capability<C> capability, @Nullable Direction side) {
        return CAPABILITY.orEmpty(capability, self);
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        values.forEach((type, value) -> save(tag, type, value));
        return tag;
    }

    @SuppressWarnings("unchecked")
    private static <T> void save(CompoundTag tag, AttachmentType<T> type, Object value) {
        if (type.codec == null || !type.shouldSerialize.test((T) value)) {
            return;
        }
        type.codec
                .encodeStart(ops(), (T) value)
                .resultOrPartial(error -> LOGGER.error("Cannot save attachment {}: {}", type.id(), error))
                .ifPresent(encoded -> tag.put(type.id().toString(), encoded));
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        for (String key : tag.getAllKeys()) {
            Optional<AttachmentType<?>> type = AttachmentRegistry.find(ResourceLocation.parse(key));
            if (type.isEmpty() || type.get().codec == null) {
                LOGGER.warn("Dropping unknown attachment {}", key);
                continue;
            }
            load(type.get(), tag.get(key));
        }
    }

    private <T> void load(AttachmentType<T> type, Tag encoded) {
        type.codec
                .parse(ops(), encoded)
                .resultOrPartial(error -> LOGGER.error("Cannot load attachment {}: {}", type.id(), error))
                .ifPresent(value -> values.put(type, value));
    }

    private static DynamicOps<Tag> ops() {
        return CurrentRegistries.find()
                .<DynamicOps<Tag>>map(registries -> RegistryOps.create(NbtOps.INSTANCE, registries))
                .orElse(NbtOps.INSTANCE);
    }
}
