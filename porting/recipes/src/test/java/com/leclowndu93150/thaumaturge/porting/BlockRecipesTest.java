package com.leclowndu93150.thaumaturge.porting;

import static org.openrewrite.java.Assertions.java;

import org.junit.jupiter.api.Test;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;
import org.openrewrite.test.TypeValidation;

class BlockRecipesTest implements RewriteTest {
    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipes(new BlockCodecRemoval(), new BlockMethodsPublic())
                .afterTypeValidationOptions(TypeValidation.none())
                .parser(JavaParser.fromJavaVersion().dependsOn(Stubs.BLOCK_1_21));
    }

    @Test
    void removesCodecAndWidensOnlyWhat1201DeclaresPublic() {
        rewriteRun(java(
                """
                import com.mojang.serialization.MapCodec;
                import net.minecraft.world.level.block.Block;

                class BlockTaintSoil extends Block {
                    public static final MapCodec<BlockTaintSoil> CODEC = simpleCodec(p -> new BlockTaintSoil());

                    @Override
                    protected MapCodec<BlockTaintSoil> codec() {
                        return CODEC;
                    }

                    @Override
                    protected boolean isRandomlyTicking(Object state) {
                        return true;
                    }

                    @Override
                    protected void createBlockStateDefinition(Object builder) {}

                    protected void helper() {}
                }
                """,
                """
                import net.minecraft.world.level.block.Block;

                class BlockTaintSoil extends Block {
                    @Override
                    public boolean isRandomlyTicking(Object state) {
                        return true;
                    }

                    @Override
                    protected void createBlockStateDefinition(Object builder) {}

                    protected void helper() {}
                }
                """));
    }

    @Test
    void keepsCodecFieldThatOtherCodeReads() {
        rewriteRun(java(
                """
                import com.mojang.serialization.MapCodec;
                import net.minecraft.world.level.block.Block;

                class BlockTable extends Block {
                    public static final MapCodec<BlockTable> CODEC = simpleCodec(p -> new BlockTable());
                    static final Object ALIAS = CODEC;

                    @Override
                    protected MapCodec<BlockTable> codec() {
                        return CODEC;
                    }
                }
                """,
                """
                import com.mojang.serialization.MapCodec;
                import net.minecraft.world.level.block.Block;

                class BlockTable extends Block {
                    public static final MapCodec<BlockTable> CODEC = simpleCodec(p -> new BlockTable());
                    static final Object ALIAS = CODEC;
                }
                """));
    }
}
