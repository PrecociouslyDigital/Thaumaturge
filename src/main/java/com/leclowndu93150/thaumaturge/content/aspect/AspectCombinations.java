package com.leclowndu93150.thaumaturge.content.aspect;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.Nullable;

public final class AspectCombinations {

    private AspectCombinations() {}

    public static @Nullable Holder<IAspect> result(
            HolderLookup.Provider registries, Holder<IAspect> first, Holder<IAspect> second) {
        for (Holder.Reference<IAspect> candidate :
                registries.lookupOrThrow(IAspect.REGISTRY_KEY).listElements().toList()) {
            List<Holder<IAspect>> components = candidate.value().components();
            if (components.size() != 2) {
                continue;
            }
            Optional<ResourceKey<IAspect>> firstKey = first.unwrapKey();
            Optional<ResourceKey<IAspect>> secondKey = second.unwrapKey();
            if (firstKey.isEmpty() || secondKey.isEmpty()) {
                continue;
            }
            boolean direct =
                    components.get(0).is(firstKey.get()) && components.get(1).is(secondKey.get());
            boolean swapped =
                    components.get(0).is(secondKey.get()) && components.get(1).is(firstKey.get());
            if (direct || swapped) {
                return candidate;
            }
        }
        return null;
    }
}
