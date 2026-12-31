package com.leclowndu93150.thaumaturge.client.render.blockentity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.leclowndu93150.thaumaturge.content.eldritch.altar.AltarEyes;
import com.leclowndu93150.thaumaturge.junit.ClientTest;
import org.junit.jupiter.api.Test;

@ClientTest
final class EldritchCapRendererTest {
    @Test
    void capsPersistedEyeCountsAtTheRenderedMaximum() {
        assertEquals(0, AltarEyes.unsided(0).count());
        assertEquals(4, AltarEyes.unsided(4).count());
        assertEquals(4, AltarEyes.unsided(9).count());
    }
}
