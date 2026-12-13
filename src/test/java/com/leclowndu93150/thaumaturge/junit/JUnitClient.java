package com.leclowndu93150.thaumaturge.junit;

import com.leclowndu93150.thaumaturge.TTIds;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Runs the {@link ClientTest} tests in a dev client once the first screen opens, then exits with the result as its
 * status. The first screen is the title screen, or the accessibility onboarding screen when the game directory has no
 * options.txt. Only runJunitClient sets thaumaturge.junit.classes, so other client runs ignore this.
 */
@Mod.EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT)
public final class JUnitClient {
    private static boolean started;

    private JUnitClient() {}

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (started
                || !(event.getScreen() instanceof TitleScreen
                        || event.getScreen() instanceof AccessibilityOnboardingScreen)
                || System.getProperty("thaumaturge.junit.classes") == null) {
            return;
        }
        started = true;
        JUnitRun.Summary summary = JUnitRun.run();
        System.out.println("JUnit client run: " + (summary.succeeded() ? "passed" : summary.describe()));
        System.exit(summary.succeeded() ? 0 : 1);
    }
}
