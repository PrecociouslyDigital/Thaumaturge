package com.leclowndu93150.thaumaturge.porting;

import static org.openrewrite.java.Assertions.java;

import org.junit.jupiter.api.Test;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RewriteTest;
import org.openrewrite.test.TypeValidation;

class ChangeSupertypeTest implements RewriteTest {
    @Test
    void changesOnlyTheImplementsClause() {
        rewriteRun(
                spec -> spec.recipe(new ChangeSupertype("vanilla.Recipe", "mod.PortRecipe"))
                        .afterTypeValidationOptions(TypeValidation.none())
                        .parser(JavaParser.fromJavaVersion().dependsOn(
                                "package vanilla; public interface Recipe<C> {}",
                                "package vanilla; public class Input {}")),
                java(
                        """
                        import java.util.List;
                        import vanilla.Input;
                        import vanilla.Recipe;

                        class Crucible implements Recipe<Input> {
                            List<Recipe<?>> others;
                        }
                        """,
                        """
                        import java.util.List;

                        import mod.PortRecipe;
                        import vanilla.Input;
                        import vanilla.Recipe;

                        class Crucible implements PortRecipe<Input> {
                            List<Recipe<?>> others;
                        }
                        """));
    }

    @Test
    void changesAnonymousClasses() {
        rewriteRun(
                spec -> spec.recipe(new ChangeSupertype("vanilla.Serializer", "mod.PortSerializer"))
                        .afterTypeValidationOptions(TypeValidation.none())
                        .parser(JavaParser.fromJavaVersion().dependsOn("package vanilla; public interface Serializer<T> {}")),
                java(
                        """
                        import vanilla.Serializer;

                        class Dust {
                            static final Serializer<Dust> SERIALIZER = new Serializer<>() {};
                        }
                        """,
                        """
                        import mod.PortSerializer;
                        import vanilla.Serializer;

                        class Dust {
                            static final Serializer<Dust> SERIALIZER = new PortSerializer<>() {};
                        }
                        """));
    }
}
