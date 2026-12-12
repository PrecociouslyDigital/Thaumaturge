package com.leclowndu93150.thaumaturge.porting;

import static org.openrewrite.java.Assertions.java;

import org.junit.jupiter.api.Test;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RewriteTest;
import org.openrewrite.test.TypeValidation;

class ImplicitComponentHoldersTest implements RewriteTest {
    private static final String BLOCK_ENTITY = """
            package net.minecraft.world.level.block.entity;
            public class BlockEntity {
                protected void applyImplicitComponents(Object components) {}
                public void collectImplicitComponents(Object components) {}
            }
            """;

    @Test
    void implementsHolderAndDropsVanillaSuperCalls() {
        rewriteRun(
                spec -> spec.recipe(new ImplicitComponentHolders())
                        .afterTypeValidationOptions(TypeValidation.none())
                        .parser(JavaParser.fromJavaVersion().dependsOn(BLOCK_ENTITY)),
                java(
                        """
                        import net.minecraft.world.level.block.entity.BlockEntity;

                        class Jar extends BlockEntity {
                            int amount;

                            @Override
                            protected void applyImplicitComponents(Object components) {
                                super.applyImplicitComponents(components);
                                amount = 1;
                            }
                        }

                        class BrainJar extends Jar {
                            @Override
                            protected void applyImplicitComponents(Object components) {
                                super.applyImplicitComponents(components);
                                amount = 2;
                            }
                        }
                        """,
                        """
                        import com.leclowndu93150.thaumaturge.platform.component.ImplicitComponents;
                        import net.minecraft.world.level.block.entity.BlockEntity;

                        class Jar extends BlockEntity implements ImplicitComponents {
                            int amount;

                            @Override
                            public void applyImplicitComponents(Object components) {
                                amount = 1;
                            }
                        }

                        class BrainJar extends Jar implements ImplicitComponents {
                            @Override
                            public void applyImplicitComponents(Object components) {
                                super.applyImplicitComponents(components);
                                amount = 2;
                            }
                        }
                        """));
    }
}
