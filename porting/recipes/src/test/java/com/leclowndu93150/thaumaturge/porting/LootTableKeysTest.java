package com.leclowndu93150.thaumaturge.porting;

import static org.openrewrite.java.Assertions.java;

import org.junit.jupiter.api.Test;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RewriteTest;
import org.openrewrite.test.TypeValidation;

class LootTableKeysTest implements RewriteTest {
    /** Variable types still name ResourceKey, so its import stays; spotless removes it in the transform. */
    @Test
    void keysBecomeLocations() {
        rewriteRun(
                spec -> spec.recipe(new LootTableKeys())
                        .afterTypeValidationOptions(TypeValidation.none())
                        .parser(JavaParser.fromJavaVersion().dependsOn(
                                "package net.minecraft.resources; public class ResourceLocation { public static Object CODEC; }",
                                "package net.minecraft.resources; public class ResourceKey<T> { public static <T> ResourceKey<T> create(ResourceKey<?> r, ResourceLocation l) { return null; } public static <T> Object codec(ResourceKey<?> r) { return null; } public ResourceLocation location() { return null; } }",
                                "package net.minecraft.world.level.storage.loot; public class LootTable {}",
                                "package net.minecraft.core.registries; import net.minecraft.resources.ResourceKey; public class Registries { public static ResourceKey<Object> LOOT_TABLE; }")),
                java(
                        """
                        import java.util.Optional;
                        import net.minecraft.core.registries.Registries;
                        import net.minecraft.resources.ResourceKey;
                        import net.minecraft.resources.ResourceLocation;
                        import net.minecraft.world.level.storage.loot.LootTable;

                        class Tables {
                            static final ResourceKey<LootTable> BAG = ResourceKey.create(Registries.LOOT_TABLE, new ResourceLocation());
                            static final Object CODEC = ResourceKey.codec(Registries.LOOT_TABLE);
                            Optional<ResourceKey<LootTable>> loot;

                            ResourceLocation id() {
                                return BAG.location();
                            }
                        }
                        """,
                        """
                        import java.util.Optional;
                        import net.minecraft.resources.ResourceKey;
                        import net.minecraft.resources.ResourceLocation;

                        class Tables {
                            static final ResourceLocation BAG = new ResourceLocation();
                            static final Object CODEC = ResourceLocation.CODEC;
                            Optional<ResourceLocation> loot;

                            ResourceLocation id() {
                                return BAG;
                            }
                        }
                        """));
    }
}
