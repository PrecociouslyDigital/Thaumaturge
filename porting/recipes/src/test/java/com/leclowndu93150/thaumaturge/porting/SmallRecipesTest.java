package com.leclowndu93150.thaumaturge.porting;

import static org.openrewrite.java.Assertions.java;

import org.junit.jupiter.api.Test;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RewriteTest;
import org.openrewrite.test.TypeValidation;

class SmallRecipesTest implements RewriteTest {
    @Test
    void readsRenderStateConstantsThroughTheShim() {
        rewriteRun(
                spec -> spec.recipe(new ChangeStaticFieldOwner(
                                "net.minecraft.client.renderer.RenderStateShard", "mod.RenderStateShards"))
                        .afterTypeValidationOptions(TypeValidation.none())
                        .parser(JavaParser.fromJavaVersion().dependsOn(
                                "package net.minecraft.client.renderer; public class RenderStateShard { public static final Object NO_CULL = null; }")),
                java(
                        """
                        import net.minecraft.client.renderer.RenderStateShard;

                        class Types {
                            Object cull = RenderStateShard.NO_CULL;
                        }
                        """,
                        """
                        import mod.RenderStateShards;
                        import net.minecraft.client.renderer.RenderStateShard;

                        class Types {
                            Object cull = RenderStateShards.NO_CULL;
                        }
                        """));
    }

    @Test
    void marksCancellableEventsWithTheAnnotation() {
        rewriteRun(
                spec -> spec.recipe(new CancelableEvents())
                        .afterTypeValidationOptions(TypeValidation.none())
                        .parser(JavaParser.fromJavaVersion().dependsOn(
                                "package net.neoforged.bus.api; public abstract class Event {}",
                                "package net.neoforged.bus.api; public interface ICancellableEvent {}")),
                java(
                        """
                        import net.neoforged.bus.api.Event;
                        import net.neoforged.bus.api.ICancellableEvent;

                        public final class SpellNodeEvent extends Event implements ICancellableEvent {
                        }
                        """,
                        """
                        import net.minecraftforge.eventbus.api.Cancelable;
                        import net.neoforged.bus.api.Event;

                        @Cancelable
                        public final class SpellNodeEvent extends Event {
                        }
                        """));
    }
}
