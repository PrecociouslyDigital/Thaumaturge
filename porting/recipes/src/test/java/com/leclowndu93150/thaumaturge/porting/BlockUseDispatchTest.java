package com.leclowndu93150.thaumaturge.porting;

import static org.openrewrite.java.Assertions.java;

import org.junit.jupiter.api.Test;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;
import org.openrewrite.test.TypeValidation;

class BlockUseDispatchTest implements RewriteTest {
    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipe(new BlockUseDispatch())
                .afterTypeValidationOptions(TypeValidation.none())
                .parser(JavaParser.fromJavaVersion().dependsOn(Stubs.BLOCK_USE_1_21));
    }

    @Test
    void addsUseToTheFirstModBlockAndLeavesItsSubclassAlone() {
        rewriteRun(
                java(
                        """
                        package mod;

                        import net.minecraft.world.InteractionHand;
                        import net.minecraft.world.ItemInteractionResult;
                        import net.minecraft.world.level.block.Block;

                        public class Pedestal extends Block {
                            @Override
                            protected ItemInteractionResult useItemOn(Object stack, Object state, Object level, Object pos, Object player, InteractionHand hand, Object hit) {
                                if (stack == null) {
                                    return ItemInteractionResult.SUCCESS;
                                }
                                return super.useItemOn(stack, state, level, pos, player, hand, hit);
                            }
                        }
                        """,
                        """
                        package mod;

                        import com.leclowndu93150.thaumaturge.platform.world.BlockInteractions;
                        import net.minecraft.core.BlockPos;
                        import net.minecraft.world.InteractionHand;
                        import net.minecraft.world.InteractionResult;
                        import net.minecraft.world.ItemInteractionResult;
                        import net.minecraft.world.entity.player.Player;
                        import net.minecraft.world.level.Level;
                        import net.minecraft.world.level.block.Block;
                        import net.minecraft.world.level.block.state.BlockState;
                        import net.minecraft.world.phys.BlockHitResult;

                        public class Pedestal extends Block {
                            protected ItemInteractionResult useItemOn(Object stack, Object state, Object level, Object pos, Object player, InteractionHand hand, Object hit) {
                                if (stack == null) {
                                    return ItemInteractionResult.SUCCESS;
                                }
                                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
                            }

                            @Override
                            public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
                                return BlockInteractions.use(this::useItemOn, BlockInteractions.DEFAULT_NO_ITEM_USE, state, level, pos, player, hand, hit);
                            }
                        }
                        """),
                java(
                        """
                        package mod;

                        import net.minecraft.world.InteractionHand;
                        import net.minecraft.world.ItemInteractionResult;

                        public class GoldPedestal extends Pedestal {
                            @Override
                            protected ItemInteractionResult useItemOn(Object stack, Object state, Object level, Object pos, Object player, InteractionHand hand, Object hit) {
                                return ItemInteractionResult.SUCCESS;
                            }
                        }
                        """));
    }
}
