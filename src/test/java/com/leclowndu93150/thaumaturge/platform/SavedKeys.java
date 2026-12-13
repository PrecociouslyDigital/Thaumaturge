package com.leclowndu93150.thaumaturge.platform;

import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.nbt.CompoundTag;

/** The keys a block entity saved, without the ForgeCaps tag that Forge adds when a capability is attached. */
public final class SavedKeys {
    private SavedKeys() {}

    public static Set<String> of(CompoundTag saved) {
        return saved.getAllKeys().stream()
                .filter(key -> !key.equals("ForgeCaps"))
                .collect(Collectors.toSet());
    }
}
