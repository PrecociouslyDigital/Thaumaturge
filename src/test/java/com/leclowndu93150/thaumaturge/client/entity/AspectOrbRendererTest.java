package com.leclowndu93150.thaumaturge.client.entity;

import static org.junit.jupiter.api.Assertions.assertSame;

import com.leclowndu93150.thaumaturge.client.render.TTRenderTypes;
import com.leclowndu93150.thaumaturge.client.render.aspect.ParticleTextures;
import com.leclowndu93150.thaumaturge.junit.ClientTest;
import org.junit.jupiter.api.Test;

@ClientTest
final class AspectOrbRendererTest {
    @Test
    void selectsAspectBlendModeAndFallsBackToAdditiveForUnusualValues() {
        assertSame(TTRenderTypes.fxTranslucent(ParticleTextures.ORB_GLOW), AspectOrbRenderer.renderTypeForBlend(771));
        assertSame(
                TTRenderTypes.fxAlphaAdditiveBlurred(ParticleTextures.ORB_GLOW),
                AspectOrbRenderer.renderTypeForBlend(1));
        assertSame(
                TTRenderTypes.fxAlphaAdditiveBlurred(ParticleTextures.ORB_GLOW),
                AspectOrbRenderer.renderTypeForBlend(0));
    }
}
