package com.leclowndu93150.thaumaturge.porting;

import static org.openrewrite.java.Assertions.java;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.openrewrite.java.JavaParser;
import org.openrewrite.test.RecipeSpec;
import org.openrewrite.test.RewriteTest;
import org.openrewrite.test.TypeValidation;

class DropParameterTest implements RewriteTest {
    private static final String BE = "net.minecraft.world.level.block.entity.BlockEntity";
    private static final String NBT = "(net.minecraft.nbt.CompoundTag, net.minecraft.core.HolderLookup$Provider)";

    @Override
    public void defaults(RecipeSpec spec) {
        spec.recipes(
                        new DropParameter(BE + " saveAdditional" + NBT, 1, null, null,
                                "CurrentRegistries.get()", List.of("com.example.CurrentRegistries")),
                        new DropParameter(BE + " loadAdditional" + NBT, 1, "load", true,
                                "CurrentRegistries.get()", List.of("com.example.CurrentRegistries")),
                        new DropParameter(BE + " getUpdateTag(net.minecraft.core.HolderLookup$Provider)", 0, null, null,
                                null, null))
                .afterTypeValidationOptions(TypeValidation.none())
                .parser(JavaParser.fromJavaVersion().dependsOn(Stubs.BLOCK_ENTITY_1_21));
    }

    @Test
    void dropsTheProviderAndKeepsUsesWorking() {
        rewriteRun(java(
                """
                import net.minecraft.core.HolderLookup;
                import net.minecraft.nbt.CompoundTag;
                import net.minecraft.world.level.block.entity.BlockEntity;

                class Jar extends BlockEntity {
                    @Override
                    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
                        super.saveAdditional(tag, registries);
                        write(tag, registries);
                    }

                    @Override
                    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
                        super.loadAdditional(tag, registries);
                    }

                    @Override
                    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
                        return super.getUpdateTag(registries);
                    }

                    static void write(CompoundTag tag, HolderLookup.Provider registries) {}
                }
                """,
                """
                import com.example.CurrentRegistries;
                import net.minecraft.core.HolderLookup;
                import net.minecraft.nbt.CompoundTag;
                import net.minecraft.world.level.block.entity.BlockEntity;

                class Jar extends BlockEntity {
                    @Override
                    protected void saveAdditional(CompoundTag tag) {
                        HolderLookup.Provider registries = CurrentRegistries.get();
                        super.saveAdditional(tag);
                        write(tag, registries);
                    }

                    @Override
                    public void load(CompoundTag tag) {
                        super.load(tag);
                    }

                    @Override
                    public CompoundTag getUpdateTag() {
                        return super.getUpdateTag();
                    }

                    static void write(CompoundTag tag, HolderLookup.Provider registries) {}
                }
                """));
    }
}
