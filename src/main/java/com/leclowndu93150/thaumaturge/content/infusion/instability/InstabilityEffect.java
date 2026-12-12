package com.leclowndu93150.thaumaturge.content.infusion.instability;

import com.leclowndu93150.thaumaturge.registry.TTInstabilityEffects;
import com.mojang.serialization.Codec;
import net.minecraft.util.ExtraCodecs;

public interface InstabilityEffect {
    Codec<InstabilityEffect> CODEC = ExtraCodecs.lazyInitializedCodec(() -> TTInstabilityEffects.registry()
            .byNameCodec()
            .dispatch("type", InstabilityEffect::type, type -> type.codec().codec()));

    InstabilityEffectType<?> type();

    void apply(InstabilityContext context);
}
