package com.leclowndu93150.thaumaturge.junit;

import com.leclowndu93150.thaumaturge.TTIds;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * Runs the JUnit suite as one game test, so the tests run in a loaded game. The runJunit Gradle task starts a game
 * test server with the test classes, and the server's exit status reports the result.
 */
@GameTestHolder(TTIds.MODID)
@PrefixGameTestTemplate(false)
public final class JUnitGameTest {
    private JUnitGameTest() {}

    @GameTest(template = "junit_empty")
    public static void junit(GameTestHelper helper) {
        JUnitRun.Summary summary = JUnitRun.run();
        if (!summary.succeeded()) {
            helper.fail(summary.describe());
        }
        helper.succeed();
    }
}
