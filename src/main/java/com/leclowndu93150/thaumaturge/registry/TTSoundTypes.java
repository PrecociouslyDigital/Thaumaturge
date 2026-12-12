package com.leclowndu93150.thaumaturge.registry;

import java.util.function.Supplier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.SoundType;

public final class TTSoundTypes {
    public static final SoundType GORE = deferred(0.5F, 1.0F, TTSounds.GORE::value);

    public static final SoundType CRYSTAL = deferred(0.5F, 1.0F, TTSounds.CRYSTAL::value);

    public static final SoundType JAR = deferred(0.5F, 1.0F, TTSounds.JAR::value);

    public static final SoundType URN = deferred(0.5F, 1.5F, TTSounds.URNBREAK::value);

    private TTSoundTypes() {}

    private static SoundType deferred(float volume, float pitch, Supplier<SoundEvent> sound) {
        return new DeferredSoundType(volume, pitch, sound);
    }

    private static final class DeferredSoundType extends SoundType {
        private final Supplier<SoundEvent> sound;

        private DeferredSoundType(float volume, float pitch, Supplier<SoundEvent> sound) {
            super(volume, pitch, null, null, null, null, null);
            this.sound = sound;
        }

        @Override
        public SoundEvent getBreakSound() {
            return sound.get();
        }

        @Override
        public SoundEvent getStepSound() {
            return sound.get();
        }

        @Override
        public SoundEvent getPlaceSound() {
            return sound.get();
        }

        @Override
        public SoundEvent getHitSound() {
            return sound.get();
        }

        @Override
        public SoundEvent getFallSound() {
            return sound.get();
        }
    }
}
