package com.leclowndu93150.thaumaturge.porting;

import static org.openrewrite.java.Assertions.java;

import org.junit.jupiter.api.Test;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;
import org.openrewrite.test.TypeValidation;

class HolderCallToStaticTest implements RewriteTest {
    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipe(new HolderCallToStatic(
                        java.util.List.of("net.minecraft.world.item.ItemStack"),
                        java.util.List.of("get", "getOrDefault", "has", "set", "remove", "update"),
                        "net.minecraft.core.component.DataComponentType",
                        "com.leclowndu93150.thaumaturge.platform.component.Components",
                        "net.minecraft.core.component.DataComponents"))
                .afterTypeValidationOptions(TypeValidation.none())
                .parser(JavaParser.fromJavaVersion().dependsOn(Stubs.COMPONENTS_1_21));
    }

    @Test
    void movesModComponentAccessToComponents() {
        rewriteRun(java(
                """
                import net.minecraft.core.component.DataComponents;
                import net.minecraft.world.item.ItemStack;

                class Wand {
                    int charge(ItemStack stack) {
                        stack.set(Mod.CHARGE, 3);
                        Integer damage = stack.get(DataComponents.DAMAGE);
                        return stack.getOrDefault(Mod.CHARGE_HOLDER, 0) + damage;
                    }
                }
                """,
                """
                import com.leclowndu93150.thaumaturge.platform.component.Components;
                import net.minecraft.core.component.DataComponents;
                import net.minecraft.world.item.ItemStack;

                class Wand {
                    int charge(ItemStack stack) {
                        Components.set(stack, Mod.CHARGE, 3);
                        Integer damage = stack.get(DataComponents.DAMAGE);
                        return Components.getOrDefault(stack, Mod.CHARGE_HOLDER, 0) + damage;
                    }
                }
                """));
    }
}
