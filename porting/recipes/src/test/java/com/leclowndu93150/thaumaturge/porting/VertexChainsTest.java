package com.leclowndu93150.thaumaturge.porting;

import static org.openrewrite.java.Assertions.java;

import org.junit.jupiter.api.Test;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;
import org.openrewrite.test.TypeValidation;

class VertexChainsTest implements RewriteTest {
    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipeFromResources("com.leclowndu93150.thaumaturge.porting.VertexChains")
                .afterTypeValidationOptions(TypeValidation.none())
                .parser(JavaParser.fromJavaVersion().dependsOn(Stubs.VERTEX_1_21));
    }

    @Test
    void endsEachChainAndRenamesItsCalls() {
        rewriteRun(java(
                """
                import com.mojang.blaze3d.vertex.PoseStack;
                import com.mojang.blaze3d.vertex.VertexConsumer;

                class Quad {
                    void draw(VertexConsumer buffer, PoseStack.Pose pose) {
                        buffer.addVertex(pose, 0, 1, 0).setColor(255, 255, 255, 255).setUv(0, 0).setLight(15).setNormal(pose, 0, 1, 0);
                        buffer.addVertex(1, 1, 0).setColor(255, 0, 0, 255);
                    }
                }
                """,
                """
                import com.mojang.blaze3d.vertex.PoseStack;
                import com.mojang.blaze3d.vertex.VertexConsumer;

                class Quad {
                    void draw(VertexConsumer buffer, PoseStack.Pose pose) {
                        buffer.vertex(pose.pose(), 0, 1, 0).color(255, 255, 255, 255).uv(0, 0).uv2(15).normal(pose.normal(), 0, 1, 0).endVertex();
                        buffer.vertex(1, 1, 0).color(255, 0, 0, 255).endVertex();
                    }
                }
                """));
    }

    @Test
    void putsColorFirstWhenTheVertexHasANormal() {
        rewriteRun(java(
                """
                import com.mojang.blaze3d.vertex.PoseStack;
                import com.mojang.blaze3d.vertex.VertexConsumer;

                class Quad {
                    void draw(VertexConsumer buffer, PoseStack.Pose pose) {
                        buffer.addVertex(pose, 0, 1, 0).setUv(0, 0).setLight(15).setNormal(pose, 0, 1, 0).setOverlay(0).setColor(255, 255, 255, 255);
                    }
                }
                """,
                """
                import com.mojang.blaze3d.vertex.PoseStack;
                import com.mojang.blaze3d.vertex.VertexConsumer;

                class Quad {
                    void draw(VertexConsumer buffer, PoseStack.Pose pose) {
                        buffer.vertex(pose.pose(), 0, 1, 0).color(255, 255, 255, 255).uv(0, 0).overlayCoords(0).uv2(15).normal(pose.normal(), 0, 1, 0).endVertex();
                    }
                }
                """));
    }

    @Test
    void putsUvFirstWhenTheVertexHasNoNormal() {
        rewriteRun(java(
                """
                import com.mojang.blaze3d.vertex.VertexConsumer;

                class Quad {
                    void draw(VertexConsumer buffer) {
                        buffer.addVertex(0, 1, 0).setColor(255, 255, 255, 255).setUv(0, 0).setLight(15);
                    }
                }
                """,
                """
                import com.mojang.blaze3d.vertex.VertexConsumer;

                class Quad {
                    void draw(VertexConsumer buffer) {
                        buffer.vertex(0, 1, 0).uv(0, 0).color(255, 255, 255, 255).uv2(15).endVertex();
                    }
                }
                """));
    }
}
