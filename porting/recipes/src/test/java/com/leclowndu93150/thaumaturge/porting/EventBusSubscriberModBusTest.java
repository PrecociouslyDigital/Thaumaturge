package com.leclowndu93150.thaumaturge.porting;

import static org.openrewrite.java.Assertions.java;

import org.junit.jupiter.api.Test;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;
import org.openrewrite.test.TypeValidation;

class EventBusSubscriberModBusTest implements RewriteTest {
    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipe(new EventBusSubscriberModBus())
                .afterTypeValidationOptions(TypeValidation.none())
                .parser(JavaParser.fromJavaVersion().dependsOn(Stubs.EVENT_BUS_21_1));
    }

    @Test
    void movesModBusListenersToTheModBus() {
        rewriteRun(java(
                """
                import net.neoforged.bus.api.SubscribeEvent;
                import net.neoforged.fml.common.EventBusSubscriber;

                @EventBusSubscriber(modid = "thaumaturge")
                class Payloads {
                    @SubscribeEvent
                    static void register(RegisterThings event) {}
                }
                """,
                """
                import net.neoforged.bus.api.SubscribeEvent;
                import net.neoforged.fml.common.EventBusSubscriber;

                @EventBusSubscriber(modid = "thaumaturge", bus = EventBusSubscriber.Bus.MOD)
                class Payloads {
                    @SubscribeEvent
                    static void register(RegisterThings event) {}
                }
                """));
    }

    @Test
    void busFollowsTheAnnotationWhenItMovesToForge() {
        rewriteRun(
                spec -> spec.recipes(
                        new EventBusSubscriberModBus(),
                        new org.openrewrite.java.ChangeType(
                                "net.neoforged.fml.common.EventBusSubscriber",
                                "net.minecraftforge.fml.common.Mod$EventBusSubscriber",
                                null)),
                java(
                        """
                        import net.neoforged.bus.api.SubscribeEvent;
                        import net.neoforged.fml.common.EventBusSubscriber;

                        @EventBusSubscriber(modid = "thaumaturge")
                        class Payloads {
                            @SubscribeEvent
                            static void register(RegisterThings event) {}
                        }
                        """,
                        """
                        import net.minecraftforge.fml.common.Mod;
                        import net.neoforged.bus.api.SubscribeEvent;

                        @Mod.EventBusSubscriber(modid = "thaumaturge", bus = Mod.EventBusSubscriber.Bus.MOD)
                        class Payloads {
                            @SubscribeEvent
                            static void register(RegisterThings event) {}
                        }
                        """));
    }

    @Test
    void leavesGameAndMixedSubscribersAlone() {
        rewriteRun(
                java(
                        """
                        import net.neoforged.bus.api.SubscribeEvent;
                        import net.neoforged.fml.common.EventBusSubscriber;

                        @EventBusSubscriber(modid = "thaumaturge")
                        class Ticks {
                            @SubscribeEvent
                            static void tick(GameTick event) {}
                        }
                        """),
                java(
                        """
                        import net.neoforged.bus.api.SubscribeEvent;
                        import net.neoforged.fml.common.EventBusSubscriber;

                        @EventBusSubscriber(modid = "thaumaturge")
                        class Both {
                            @SubscribeEvent
                            static void register(RegisterThings event) {}

                            @SubscribeEvent
                            static void tick(GameTick event) {}
                        }
                        """));
    }
}
