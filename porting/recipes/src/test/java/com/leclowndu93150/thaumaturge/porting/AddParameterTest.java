package com.leclowndu93150.thaumaturge.porting;

import static org.openrewrite.java.Assertions.java;

import org.junit.jupiter.api.Test;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RewriteTest;
import org.openrewrite.test.TypeValidation;

class AddParameterTest implements RewriteTest {
    @Test
    void appendsParameterAndPassesItToSuper() {
        rewriteRun(
                spec -> spec.recipe(new AddParameter("vanilla.Mob finalizeSpawn(int, String)", "vanilla.Tag", "tag", "null"))
                        .afterTypeValidationOptions(TypeValidation.none())
                        .parser(JavaParser.fromJavaVersion().dependsOn(
                                "package vanilla; public class Tag {}",
                                "package vanilla; public class Mob { public Object finalizeSpawn(int level, String data) { return data; } }")),
                java(
                        """
                        import vanilla.Mob;

                        class Pech extends Mob {
                            @Override
                            public Object finalizeSpawn(int level, String data) {
                                return super.finalizeSpawn(level, data);
                            }

                            void spawn(Mob other) {
                                other.finalizeSpawn(1, "x");
                            }
                        }
                        """,
                        """
                        import vanilla.Mob;
                        import vanilla.Tag;

                        class Pech extends Mob {
                            @Override
                            public Object finalizeSpawn(int level, String data, Tag tag) {
                                return super.finalizeSpawn(level, data, tag);
                            }

                            void spawn(Mob other) {
                                other.finalizeSpawn(1, "x", null);
                            }
                        }
                        """));
    }
}
