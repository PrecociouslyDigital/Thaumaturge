package com.leclowndu93150.thaumaturge.platform.world;

import com.leclowndu93150.thaumaturge.platform.CurrentRegistries;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;
import org.jspecify.annotations.Nullable;

/** SavedData.Factory from 1.21. 1.20.1's DimensionDataStorage takes the loader and constructor separately. */
public record SavedDataFactory<T extends SavedData>(
        Supplier<T> constructor,
        BiFunction<CompoundTag, HolderLookup.Provider, T> deserializer,
        @Nullable DataFixTypes type) {
    public static <T extends SavedData> T computeIfAbsent(
            DimensionDataStorage storage, SavedDataFactory<T> factory, String name) {
        return storage.computeIfAbsent(
                tag -> factory.deserializer().apply(tag, CurrentRegistries.get()), factory.constructor(), name);
    }
}
