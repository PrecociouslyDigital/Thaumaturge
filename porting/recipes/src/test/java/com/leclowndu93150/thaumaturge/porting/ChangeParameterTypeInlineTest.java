package com.leclowndu93150.thaumaturge.porting;

import static org.openrewrite.java.Assertions.java;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RewriteTest;
import org.openrewrite.test.TypeValidation;

class ChangeParameterTypeInlineTest implements RewriteTest {
    @Test
    void wrapsEachUseInAConstructorThatDelegates() {
        rewriteRun(
                spec -> spec.recipe(new ChangeParameterType(
                                "*..* <constructor>(int, net.RegistryBuf)",
                                1,
                                "net.Buf",
                                "buffer",
                                "RegistryBuf.of({param})",
                                "{arg}",
                                null,
                                true,
                                List.of("net.RegistryBuf")))
                        .afterTypeValidationOptions(TypeValidation.none())
                        .parser(JavaParser.fromJavaVersion().dependsOn(
                                "package net; public class Buf {}",
                                "package net; public class RegistryBuf extends Buf { public static RegistryBuf of(Buf b) { return null; } public int readPos() { return 0; } }")),
                java(
                        """
                        import net.RegistryBuf;

                        class Menu {
                            Menu(int id, int pos) {}

                            Menu(int id, RegistryBuf data) {
                                this(id, data.readPos());
                            }
                        }
                        """,
                        """
                        import net.Buf;
                        import net.RegistryBuf;

                        class Menu {
                            Menu(int id, int pos) {}

                            Menu(int id, Buf data) {
                                this(id, RegistryBuf.of(data).readPos());
                            }
                        }
                        """));
    }
}
