package com.leclowndu93150.thaumaturge.platform.registries;

import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/** The options a mod registry accepts. {@link DeferredRegister#makeRegistry} turns them into a Forge registry. */
public final class RegistryBuilder<T> {
    boolean sync;

    @Nullable
    ResourceLocation defaultKey;

    int maxId = Integer.MAX_VALUE - 1;

    public RegistryBuilder<T> sync(boolean sync) {
        this.sync = sync;
        return this;
    }

    public RegistryBuilder<T> defaultKey(ResourceLocation key) {
        this.defaultKey = key;
        return this;
    }

    public RegistryBuilder<T> maxId(int maxId) {
        this.maxId = maxId;
        return this;
    }

    net.minecraftforge.registries.RegistryBuilder<T> toForge() {
        net.minecraftforge.registries.RegistryBuilder<T> forge =
                new net.minecraftforge.registries.RegistryBuilder<T>().hasTags().setMaxID(maxId);
        if (!sync) {
            forge.disableSync();
        }
        if (defaultKey != null) {
            forge.setDefaultKey(defaultKey);
        }
        return forge;
    }
}
