package com.leclowndu93150.thaumaturge.content.spell.action;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.effect.MobEffect;

public final class EffectRespite {
    private final Map<MobEffect, Long> endsAt = new HashMap<>();

    public boolean protectsFrom(MobEffect effect, long gameTime) {
        return gameTime < endsAt.getOrDefault(effect, 0L);
    }

    public void begin(MobEffect effect, long end) {
        endsAt.put(effect, end);
    }
}
