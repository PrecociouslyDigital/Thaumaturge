package com.leclowndu93150.thaumaturge.platform.capabilities;

import org.jspecify.annotations.Nullable;

@FunctionalInterface
public interface ICapabilityProvider<O, C, T> {
    @Nullable
    T getCapability(O object, C context);
}
