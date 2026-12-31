package com.leclowndu93150.thaumaturge.content.spell.action;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

final class LaunchFallTest {
    private static final double LAUNCH_Y = 64.0;

    @Test
    void landingAtOrAboveTheLaunchHeightIsFree() {
        for (double landingY = LAUNCH_Y; landingY <= LAUNCH_Y + 20.0; landingY += 0.5) {
            assertEquals(0.0F, LaunchFall.limitedDistance(30.0F, LAUNCH_Y, landingY));
        }
    }

    @Test
    void landingBelowCountsOnlyTheDropUnderTheLaunchHeight() {
        for (float fallen = 0.0F; fallen <= 40.0F; fallen += 2.5F) {
            for (double drop = 0.0; drop <= 40.0; drop += 2.5) {
                float limited = LaunchFall.limitedDistance(fallen, LAUNCH_Y, LAUNCH_Y - drop);
                assertTrue(limited <= fallen);
                assertEquals(Math.min(fallen, (float) drop), limited);
            }
        }
    }
}
