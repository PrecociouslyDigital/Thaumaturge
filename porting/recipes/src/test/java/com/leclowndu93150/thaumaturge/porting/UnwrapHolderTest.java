package com.leclowndu93150.thaumaturge.porting;

import static org.openrewrite.java.Assertions.java;

import org.junit.jupiter.api.Test;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;
import org.openrewrite.test.TypeValidation;

class UnwrapHolderTest implements RewriteTest {
    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipe(new UnwrapHolder("net.minecraft.world.effect.MobEffect"))
                .afterTypeValidationOptions(TypeValidation.none())
                .parser(JavaParser.fromJavaVersion().dependsOn(
                        "package net.minecraft.core; public interface Holder<T> { T value(); }",
                        "package net.minecraft.world.effect; public class MobEffect {}",
                        """
                        package net.minecraft.world.effect;
                        import net.minecraft.core.Holder;
                        public class MobEffectInstance {
                            public MobEffectInstance(Holder<MobEffect> effect, int duration) {}
                            public Holder<MobEffect> getEffect() { return null; }
                        }
                        """,
                        """
                        package mod;
                        public class DeferredHolder<R, T extends R> implements net.minecraft.core.Holder<R> {
                            public R value() { return null; }
                        }
                        """,
                        """
                        package mod;
                        import net.minecraft.world.effect.MobEffect;
                        public class Effects {
                            public static DeferredHolder<MobEffect, MobEffect> WARD;
                        }
                        """));
    }

    @Test
    void usesEffectsInPlaceOfHolders() {
        rewriteRun(java(
                """
                package mod;

                import net.minecraft.core.Holder;
                import net.minecraft.world.effect.MobEffect;
                import net.minecraft.world.effect.MobEffectInstance;

                class Wards {
                    Holder<MobEffect> current = Effects.WARD;

                    MobEffectInstance apply(int ticks) {
                        return new MobEffectInstance(Effects.WARD, ticks);
                    }

                    boolean isWard(MobEffectInstance instance) {
                        MobEffect effect = instance.getEffect().value();
                        return instance.getEffect() == Effects.WARD && effect != null;
                    }
                }
                """,
                """
                package mod;

                import net.minecraft.core.Holder;
                import net.minecraft.world.effect.MobEffect;
                import net.minecraft.world.effect.MobEffectInstance;

                class Wards {
                    MobEffect current = Effects.WARD.value();

                    MobEffectInstance apply(int ticks) {
                        return new MobEffectInstance(Effects.WARD.value(), ticks);
                    }

                    boolean isWard(MobEffectInstance instance) {
                        MobEffect effect = instance.getEffect();
                        return instance.getEffect() == Effects.WARD.value() && effect != null;
                    }
                }
                """));
    }
}
