package com.leclowndu93150.thaumaturge.porting;

import static org.openrewrite.java.Assertions.java;

import org.junit.jupiter.api.Test;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;
import org.openrewrite.test.TypeValidation;

class TooltipLevelTest implements RewriteTest {
    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipeFromResources("com.leclowndu93150.thaumaturge.porting.TooltipLevel")
                .afterTypeValidationOptions(TypeValidation.none())
                .parser(JavaParser.fromJavaVersion().dependsOn(
                        "package net.minecraft.world.item; public class ItemStack {}",
                        "package net.minecraft.world.item; public class TooltipFlag {}",
                        """
                        package net.minecraft.world.item;
                        public class Item {
                            public interface TooltipContext { Object level(); }
                            public void appendHoverText(ItemStack stack, TooltipContext context, java.util.List<Object> tooltip, TooltipFlag flag) {}
                        }
                        """));
    }

    @Test
    void keepsTheContextForBodiesThatUseIt() {
        rewriteRun(java(
                """
                import java.util.List;
                import net.minecraft.world.item.Item;
                import net.minecraft.world.item.ItemStack;
                import net.minecraft.world.item.TooltipFlag;

                class Wand extends Item {
                    @Override
                    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Object> tooltip, TooltipFlag flag) {
                        tooltip.add(context.level());
                        super.appendHoverText(stack, context, tooltip, flag);
                    }
                }
                """,
                """
                import java.util.List;

                import com.leclowndu93150.thaumaturge.platform.world.TooltipContext;
                import net.minecraft.world.item.Item;
                import net.minecraft.world.item.ItemStack;
                import net.minecraft.world.item.TooltipFlag;
                import net.minecraft.world.level.Level;

                class Wand extends Item {
                    @Override
                    public void appendHoverText(ItemStack stack, Level tooltipLevel, List<Object> tooltip, TooltipFlag flag) {
                        TooltipContext context = TooltipContext.of(tooltipLevel);
                        tooltip.add(context.level());
                        super.appendHoverText(stack, context.level(), tooltip, flag);
                    }
                }
                """));
    }
}
