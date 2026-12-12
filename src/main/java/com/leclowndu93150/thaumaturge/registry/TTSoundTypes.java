package com.leclowndu93150.thaumaturge.registry;

import net.minecraft.world.level.block.SoundType;
import net.minecraftforge.common.util.ForgeSoundType;

public final class TTSoundTypes {
    public static final SoundType GORE = new ForgeSoundType(
            0.5F,
            1.0F,
            TTSounds.GORE::value,
            TTSounds.GORE::value,
            TTSounds.GORE::value,
            TTSounds.GORE::value,
            TTSounds.GORE::value);

    public static final SoundType CRYSTAL = new ForgeSoundType(
            0.5F,
            1.0F,
            TTSounds.CRYSTAL::value,
            TTSounds.CRYSTAL::value,
            TTSounds.CRYSTAL::value,
            TTSounds.CRYSTAL::value,
            TTSounds.CRYSTAL::value);

    public static final SoundType JAR = new ForgeSoundType(
            0.5F,
            1.0F,
            TTSounds.JAR::value,
            TTSounds.JAR::value,
            TTSounds.JAR::value,
            TTSounds.JAR::value,
            TTSounds.JAR::value);

    public static final SoundType URN = new ForgeSoundType(
            0.5F,
            1.5F,
            TTSounds.URNBREAK::value,
            TTSounds.URNBREAK::value,
            TTSounds.URNBREAK::value,
            TTSounds.URNBREAK::value,
            TTSounds.URNBREAK::value);

    private TTSoundTypes() {}
}
