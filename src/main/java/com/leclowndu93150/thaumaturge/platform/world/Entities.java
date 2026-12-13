package com.leclowndu93150.thaumaturge.platform.world;

import net.minecraft.core.RegistryAccess;
import net.minecraft.world.entity.Entity;

/** 1.21 entity methods that 1.20.1 lacks. */
public final class Entities {
    private Entities() {}

    public static RegistryAccess registryAccess(Entity entity) {
        return entity.level().registryAccess();
    }
}
