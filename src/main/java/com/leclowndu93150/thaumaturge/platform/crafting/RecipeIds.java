package com.leclowndu93150.thaumaturge.platform.crafting;

import com.leclowndu93150.thaumaturge.TTIds;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;

/** 1.21 recipes have no id of their own. PortRecipeSerializer records the id each recipe was loaded under. */
public final class RecipeIds {
    /** 1.21's Registries.RECIPE. 1.20.1 keeps recipes in the RecipeManager, not a registry, so this key names ids only. */
    public static final ResourceKey<Registry<Recipe<?>>> REGISTRY =
            ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("recipe"));

    static final ResourceLocation UNKNOWN = new ResourceLocation(TTIds.MODID, "unknown_recipe");
    private static final Map<Recipe<?>, ResourceLocation> IDS = Collections.synchronizedMap(new WeakHashMap<>());

    private RecipeIds() {}

    public static <T extends Recipe<?>> T assign(T recipe, ResourceLocation id) {
        IDS.put(recipe, id);
        return recipe;
    }

    public static ResourceLocation of(Recipe<?> recipe) {
        return IDS.getOrDefault(recipe, UNKNOWN);
    }
}
