package com.leclowndu93150.thaumaturge.api.aspect;

import com.leclowndu93150.thaumaturge.platform.CurrentRegistries;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;

/** Aspects from the running game's registry. Item components are stored as NBT, so tests must store registered aspects. */
public final class LiveAspects {
    private LiveAspects() {}

    public static Holder<IAspect> holder(ResourceKey<IAspect> key) {
        return CurrentRegistries.get().registryOrThrow(IAspect.REGISTRY_KEY).getHolderOrThrow(key);
    }
}
