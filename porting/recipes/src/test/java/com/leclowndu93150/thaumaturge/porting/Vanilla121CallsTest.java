package com.leclowndu93150.thaumaturge.porting;

import static org.openrewrite.java.Assertions.java;

import org.junit.jupiter.api.Test;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;
import org.openrewrite.test.TypeValidation;

class Vanilla121CallsTest implements RewriteTest {
    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipeFromResources("com.leclowndu93150.thaumaturge.porting.Vanilla121Calls")
                .afterTypeValidationOptions(TypeValidation.none())
                .parser(JavaParser.fromJavaVersion().dependsOn(
                        "package net.minecraft.tags; public class TagKey<T> {}",
                        """
                        package net.neoforged.neoforge.common;
                        public class Tags {
                            public static class Items { public static final net.minecraft.tags.TagKey<Object> LEATHERS = null; }
                        }
                        """,
                        "package net.minecraft.world.item; public class Items { public static final Object STICK = null; }"));
    }

    @Test
    void renamesATagWithoutImportingItsOwner() {
        rewriteRun(java(
                """
                import net.minecraft.world.item.Items;
                import net.neoforged.neoforge.common.Tags;

                class Recipes {
                    Object[] inputs = {Tags.Items.LEATHERS, Items.STICK};
                }
                """,
                """
                import net.minecraft.world.item.Items;
                import net.neoforged.neoforge.common.Tags;

                class Recipes {
                    Object[] inputs = {Tags.Items.LEATHER, Items.STICK};
                }
                """));
    }
}
