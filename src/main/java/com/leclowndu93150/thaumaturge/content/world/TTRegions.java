package com.leclowndu93150.thaumaturge.content.world;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.config.BiomeGenerationCondition;
import com.leclowndu93150.thaumaturge.data.worldgen.biome.TTBiomes;
import com.mojang.datafixers.util.Pair;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import terrablender.api.ModifiedVanillaOverworldBuilder;
import terrablender.api.Region;
import terrablender.api.RegionType;
import terrablender.api.Regions;

/**
 * Places the magical forest and the tainted lands through TerraBlender regions. 1.21 does this with Lithostitched
 * region and biome_injector data, which Lithostitched 1.4 does not read.
 *
 * <p>Lithostitched gives the vanilla region a weight of 100, and TerraBlender gives it 10. The weights here keep
 * 1.21's ratios: 60 becomes 6 and 10 becomes 1.
 */
@Mod.EventBusSubscriber(modid = TTIds.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class TTRegions {
    private static final int MAGICAL_FOREST_WEIGHT = 6;
    private static final int TAINTED_LANDS_WEIGHT = 1;

    private TTRegions() {}

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(TTRegions::register);
    }

    private static void register() {
        if (enabled("magical_forest_region")) {
            boolean forest = enabled("magical_forest");
            boolean caves = enabled("magical_forest_caves");
            Regions.register(new ReplacingRegion("magical_forest", MAGICAL_FOREST_WEIGHT, builder -> {
                if (forest) {
                    builder.replaceBiome(Biomes.FOREST, TTBiomes.MAGICAL_FOREST);
                    builder.replaceBiome(Biomes.FLOWER_FOREST, TTBiomes.MAGICAL_FOREST);
                }
                if (caves) {
                    builder.replaceBiome(Biomes.LUSH_CAVES, TTBiomes.MAGICAL_FOREST_CAVES);
                }
            }));
        }
        if (enabled("tainted_lands")) {
            Regions.register(new ReplacingRegion("tainted_lands", TAINTED_LANDS_WEIGHT, builder -> {
                builder.replaceBiome(Biomes.FOREST, TTBiomes.TAINTED_LANDS);
                builder.replaceBiome(Biomes.FLOWER_FOREST, TTBiomes.TAINTED_LANDS);
                builder.replaceBiome(Biomes.BEACH, TTBiomes.TAINTED_LANDS);
            }));
        }
    }

    /** The same config switches that gate 1.21's Lithostitched data. */
    private static boolean enabled(String biome) {
        return new BiomeGenerationCondition(biome).test(ICondition.IContext.EMPTY);
    }

    /** A copy of the vanilla overworld in which some biomes are replaced. */
    private static final class ReplacingRegion extends Region {
        private final Consumer<ModifiedVanillaOverworldBuilder> replacements;

        ReplacingRegion(String name, int weight, Consumer<ModifiedVanillaOverworldBuilder> replacements) {
            super(TTIds.rl(name), RegionType.OVERWORLD, weight);
            this.replacements = replacements;
        }

        @Override
        public void addBiomes(
                Registry<Biome> registry, Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
            addModifiedVanillaOverworldBiomes(mapper, replacements);
        }
    }
}
