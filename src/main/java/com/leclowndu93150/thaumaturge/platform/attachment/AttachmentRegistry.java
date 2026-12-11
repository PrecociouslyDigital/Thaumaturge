package com.leclowndu93150.thaumaturge.platform.attachment;

import java.util.Optional;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/** Looks attachment types up in the registry that {@code DeferredRegister.makeRegistry} creates for them. */
final class AttachmentRegistry {
    private AttachmentRegistry() {}

    static Optional<AttachmentType<?>> find(ResourceLocation id) {
        return Optional.ofNullable(registry().get(id));
    }

    static AttachmentType<?> get(ResourceLocation id) {
        return find(id).orElseThrow(() -> new IllegalArgumentException("Unknown attachment type " + id));
    }

    static ResourceLocation id(AttachmentType<?> type) {
        ResourceLocation id = registry().getKey(type);
        if (id == null) {
            throw new IllegalStateException("Attachment type is not registered");
        }
        return id;
    }

    @SuppressWarnings("unchecked")
    private static Registry<AttachmentType<?>> registry() {
        Registry<?> registry = BuiltInRegistries.REGISTRY.get(AttachmentType.REGISTRY_KEY.location());
        if (registry == null) {
            throw new IllegalStateException("The attachment type registry does not exist yet");
        }
        return (Registry<AttachmentType<?>>) registry;
    }
}
