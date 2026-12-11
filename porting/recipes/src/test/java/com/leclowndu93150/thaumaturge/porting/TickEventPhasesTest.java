package com.leclowndu93150.thaumaturge.porting;

import static org.openrewrite.java.Assertions.java;

import org.junit.jupiter.api.Test;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;
import org.openrewrite.test.TypeValidation;

class TickEventPhasesTest implements RewriteTest {
    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipe(new TickEventPhases())
                .afterTypeValidationOptions(TypeValidation.none())
                .parser(JavaParser.fromJavaVersion().dependsOn(Stubs.TICK_EVENTS_21_1));
    }

    @Test
    void postListenerChecksForTheEndPhase() {
        rewriteRun(java(
                """
                import net.neoforged.bus.api.SubscribeEvent;
                import net.neoforged.neoforge.event.tick.LevelTickEvent;

                class Ticks {
                    @SubscribeEvent
                    static void tick(LevelTickEvent.Post event) {
                        use(event.getLevel());
                    }

                    static void use(Object level) {}
                }
                """,
                """
                import net.minecraftforge.event.TickEvent;
                import net.neoforged.bus.api.SubscribeEvent;

                class Ticks {
                    @SubscribeEvent
                    static void tick(TickEvent.LevelTickEvent event) {
                        if (event.phase != TickEvent.Phase.END) {
                            return;
                        }
                        use(event.level);
                    }

                    static void use(Object level) {}
                }
                """));
    }

    @Test
    void preListenerChecksForTheStartPhaseAndReadsThePlayerField() {
        rewriteRun(java(
                """
                import net.neoforged.bus.api.SubscribeEvent;
                import net.neoforged.neoforge.event.tick.PlayerTickEvent;

                class Ticks {
                    @SubscribeEvent
                    static void tick(PlayerTickEvent.Pre event) {
                        Object player = event.getEntity();
                    }
                }
                """,
                """
                import net.minecraftforge.event.TickEvent;
                import net.neoforged.bus.api.SubscribeEvent;

                class Ticks {
                    @SubscribeEvent
                    static void tick(TickEvent.PlayerTickEvent event) {
                        if (event.phase != TickEvent.Phase.START) {
                            return;
                        }
                        Object player = event.player;
                    }
                }
                """));
    }

    @Test
    void leavesOtherListenersAlone() {
        rewriteRun(java(
                """
                import net.neoforged.bus.api.SubscribeEvent;
                import net.neoforged.neoforge.event.tick.LevelTickEvent;

                class Ticks {
                    @SubscribeEvent
                    static void tick(LevelTickEvent event) {}
                }
                """));
    }
}
