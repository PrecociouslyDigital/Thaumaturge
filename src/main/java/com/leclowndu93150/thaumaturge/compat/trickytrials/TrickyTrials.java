package com.leclowndu93150.thaumaturge.compat.trickytrials;

import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.fml.ModList;

/** Optional "1.21 update | Tricky Trials", which backports wind charges. */
public final class TrickyTrials {
    public static final String MODID = "tricky_trials";
    private static final ResourceLocation WIND_BURST = ResourceLocation.fromNamespaceAndPath(MODID, "wind_burst");

    private TrickyTrials() {}

    /** The wind burst sound, present only when Tricky Trials is installed. */
    public static Optional<SoundEvent> windBurst() {
        return BuiltInRegistries.SOUND_EVENT.getOptional(WIND_BURST);
    }

    /** Location of the sound that {@code TTSounds.BREEZE_WIND_CHARGE_BURST} plays. */
    public static ResourceLocation breezeWindChargeBurstSound() {
        return ModList.get().isLoaded(MODID) ? WIND_BURST : SoundEvents.ENDER_DRAGON_FLAP.getLocation();
    }
}
