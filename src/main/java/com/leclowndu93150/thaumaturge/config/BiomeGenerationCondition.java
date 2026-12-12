package com.leclowndu93150.thaumaturge.config;

import com.google.gson.JsonObject;
import com.leclowndu93150.thaumaturge.TTIds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.IConditionSerializer;
import net.minecraftforge.eventbus.api.IEventBus;

public record BiomeGenerationCondition(String biome) implements ICondition {
    private static final ResourceLocation ID = new ResourceLocation(TTIds.MODID, "biome_generation");

    public static void register(IEventBus bus) {
        CraftingHelper.register(new IConditionSerializer<BiomeGenerationCondition>() {
            @Override
            public void write(JsonObject json, BiomeGenerationCondition condition) {
                json.addProperty("biome", condition.biome);
            }

            @Override
            public BiomeGenerationCondition read(JsonObject json) {
                return new BiomeGenerationCondition(GsonHelper.getAsString(json, "biome"));
            }

            @Override
            public ResourceLocation getID() {
                return ID;
            }
        });
    }

    @Override
    public boolean test(IContext context) {
        return switch (biome) {
            case "magical_forest" -> ThaumaturgeCommonConfig.GENERATE_MAGICAL_FOREST.get();
            case "magical_forest_caves" -> ThaumaturgeCommonConfig.GENERATE_MAGICAL_FOREST_CAVES.get();
            case "magical_forest_region" ->
                ThaumaturgeCommonConfig.GENERATE_MAGICAL_FOREST.get()
                        || ThaumaturgeCommonConfig.GENERATE_MAGICAL_FOREST_CAVES.get();
            case "tainted_lands" -> ThaumaturgeCommonConfig.GENERATE_TAINTED_LANDS.get();
            default -> false;
        };
    }

    @Override
    public ResourceLocation getID() {
        return ID;
    }
}
