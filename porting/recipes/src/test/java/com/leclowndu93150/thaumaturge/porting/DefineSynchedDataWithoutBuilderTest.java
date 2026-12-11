package com.leclowndu93150.thaumaturge.porting;

import static org.openrewrite.java.Assertions.java;

import org.junit.jupiter.api.Test;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;
import org.openrewrite.test.TypeValidation;

class DefineSynchedDataWithoutBuilderTest implements RewriteTest {
    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipe(new DefineSynchedDataWithoutBuilder())
                .afterTypeValidationOptions(TypeValidation.none())
                .parser(JavaParser.fromJavaVersion().dependsOn(Stubs.ENTITY_1_21));
    }

    @Test
    void definesOnEntityData() {
        rewriteRun(java(
                """
                import net.minecraft.network.syncher.SynchedEntityData;
                import net.minecraft.world.entity.Entity;

                class Wisp extends Entity {
                    @Override
                    protected void defineSynchedData(SynchedEntityData.Builder builder) {
                        super.defineSynchedData(builder);
                        builder.define(1, "a");
                        builder.define(2, "b").define(3, "c");
                    }
                }
                """,
                """
                import net.minecraft.network.syncher.SynchedEntityData;
                import net.minecraft.world.entity.Entity;

                class Wisp extends Entity {
                    @Override
                    protected void defineSynchedData() {
                        super.defineSynchedData();
                        this.entityData.define(1, "a");
                        this.entityData.define(2, "b");
                        this.entityData.define(3, "c");
                    }
                }
                """));
    }

    @Test
    void leavesOtherMethodsAlone() {
        rewriteRun(java(
                """
                import net.minecraft.network.syncher.SynchedEntityData;
                import net.minecraft.world.entity.Entity;

                class Wisp extends Entity {
                    void setUp(SynchedEntityData.Builder builder) {
                        builder.define(1, "a");
                    }
                }
                """));
    }
}
