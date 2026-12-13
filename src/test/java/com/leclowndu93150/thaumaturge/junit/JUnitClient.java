package com.leclowndu93150.thaumaturge.junit;

import com.leclowndu93150.thaumaturge.TTIds;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Runs the {@link ClientTest} tests in a dev client once the title screen opens, then exits. The runJunitClient Gradle
 * task starts the client with the test classes, and the client's exit status reports the result. Other client runs
 * do not set thaumaturge.junit.classes, so this does nothing there.
 */
@Mod.EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT)
public final class JUnitClient {
    private static boolean started;

    private JUnitClient() {}

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (started
                || !(event.getScreen() instanceof TitleScreen)
                || System.getProperty("thaumaturge.junit.classes") == null) {
            return;
        }
        started = true;
        JUnitRun.Summary summary = JUnitRun.run();
        System.out.println("JUnit client run: " + (summary.succeeded() ? "passed" : summary.describe()));
        System.exit(summary.succeeded() ? 0 : 1);
    }
}
