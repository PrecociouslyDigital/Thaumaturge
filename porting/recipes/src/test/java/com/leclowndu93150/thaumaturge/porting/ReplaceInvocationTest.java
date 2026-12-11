package com.leclowndu93150.thaumaturge.porting;

import static org.openrewrite.java.Assertions.java;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.openrewrite.test.RewriteTest;
import org.openrewrite.test.TypeValidation;

class ReplaceInvocationTest implements RewriteTest {
    @Test
    void repeatsASimpleReceiverAndSkipsOthers() {
        rewriteRun(
                spec -> spec.recipe(new ReplaceInvocation(
                                "java.util.List getLast()", "{select}.get({select}.size() - 1)", null, true))
                        .afterTypeValidationOptions(TypeValidation.none()),
                java(
                        """
                        import java.util.List;

                        class Path {
                            List<String> steps;

                            String last() {
                                return steps.getLast();
                            }

                            String lastMade() {
                                return List.of("a").getLast();
                            }
                        }
                        """,
                        """
                        import java.util.List;

                        class Path {
                            List<String> steps;

                            String last() {
                                return steps.get(steps.size() - 1);
                            }

                            String lastMade() {
                                return List.of("a").getLast();
                            }
                        }
                        """));
    }

    @Test
    void importsATypeTheTemplateNames() {
        rewriteRun(
                spec -> spec.recipe(new ReplaceInvocation(
                                "java.lang.Math clamp(..)",
                                "Mth.clamp({0}, {1}, {2})",
                                List.of("net.minecraft.util.Mth"),
                                null))
                        .afterTypeValidationOptions(TypeValidation.none()),
                java(
                        """
                        class Bounds {
                            int clamp(int value) {
                                return Math.clamp(value, 0, 10);
                            }
                        }
                        """,
                        """
                        import net.minecraft.util.Mth;

                        class Bounds {
                            int clamp(int value) {
                                return Mth.clamp(value, 0, 10);
                            }
                        }
                        """));
    }
}
