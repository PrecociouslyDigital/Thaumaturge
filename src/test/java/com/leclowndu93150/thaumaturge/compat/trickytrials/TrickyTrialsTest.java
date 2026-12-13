package com.leclowndu93150.thaumaturge.compat.trickytrials;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.leclowndu93150.thaumaturge.registry.TTSounds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.fml.ModList;
import org.junit.jupiter.api.Test;

/** Runs with and without Tricky Trials: `./gradlew runJunit -PwithTrickyTrials` installs it. */
class TrickyTrialsTest {
    private static boolean installed() {
        return ModList.get().isLoaded(TrickyTrials.MODID);
    }

    @Test
    void windBurstSoundIsPresentExactlyWhenTheModIsInstalled() {
        assertEquals(installed(), TrickyTrials.windBurst().isPresent());
    }

    @Test
    void breezeWindChargeBurstPlaysTheWindBurstOrTheDragonFlap() {
        ResourceLocation expected = installed()
                ? ResourceLocation.fromNamespaceAndPath(TrickyTrials.MODID, "wind_burst")
                : SoundEvents.ENDER_DRAGON_FLAP.getLocation();
        assertEquals(expected, TTSounds.BREEZE_WIND_CHARGE_BURST.value().getLocation());
    }
}
