package com.leclowndu93150.thaumaturge.platform.capabilities;

import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.capabilities.Capability;
import org.jspecify.annotations.Nullable;

/** An entity capability. One backed by a Forge capability is also visible to other mods through Forge. */
public final class EntityCapability<T, C> {
    private final ResourceLocation name;
    private final Class<T> typeClass;
    private final Class<C> contextClass;
    private final @Nullable Capability<T> forge;

    EntityCapability(ResourceLocation name, Class<T> typeClass, Class<C> contextClass, @Nullable Capability<T> forge) {
        this.name = name;
        this.typeClass = typeClass;
        this.contextClass = contextClass;
        this.forge = forge;
    }

    public static <T, C> EntityCapability<T, C> create(
            ResourceLocation name, Class<T> typeClass, Class<C> contextClass) {
        return new EntityCapability<>(name, typeClass, contextClass, null);
    }

    public static <T> EntityCapability<T, Void> createVoid(ResourceLocation name, Class<T> typeClass) {
        return create(name, typeClass, Void.class);
    }

    public static <T> EntityCapability<T, @Nullable Direction> createSided(ResourceLocation name, Class<T> typeClass) {
        return create(name, typeClass, Direction.class);
    }

    public ResourceLocation name() {
        return name;
    }

    public Class<T> typeClass() {
        return typeClass;
    }

    public Class<C> contextClass() {
        return contextClass;
    }

    @Nullable
    Capability<T> forge() {
        return forge;
    }
}
