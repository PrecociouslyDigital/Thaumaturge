package com.leclowndu93150.thaumaturge.platform.crafting;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.leclowndu93150.thaumaturge.platform.CurrentRegistries;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/** RecipeManager lookups that return holders, as in 1.21. */
public final class Recipes {
    /**
     * Recipe.CODEC from 1.21. Only recipes with a PortRecipeSerializer have a codec on 1.20.1. Other recipes encode
     * as a summary of their ingredients and result, and do not decode.
     */
    public static final Codec<Recipe<?>> CODEC =
            BuiltInRegistries.RECIPE_SERIALIZER.byNameCodec().dispatch(Recipe::getSerializer, Recipes::codec);

    private static final Codec<Recipe<?>> SUMMARY = new Codec<>() {
        @Override
        public <T> DataResult<Pair<Recipe<?>, T>> decode(DynamicOps<T> ops, T input) {
            return DataResult.error(() -> "Only recipes with a PortRecipeSerializer decode");
        }

        @Override
        public <T> DataResult<T> encode(Recipe<?> recipe, DynamicOps<T> ops, T prefix) {
            JsonArray ingredients = new JsonArray();
            recipe.getIngredients().forEach(ingredient -> ingredients.add(ingredient.toJson()));
            JsonObject summary = new JsonObject();
            summary.add("ingredients", ingredients);
            return ItemStack.CODEC
                    .encodeStart(JsonOps.INSTANCE, getResultItem(recipe, CurrentRegistries.get()))
                    .map(result -> {
                        summary.add("result", result);
                        return JsonOps.INSTANCE.convertTo(ops, summary);
                    });
        }
    };

    private Recipes() {}

    private static Codec<? extends Recipe<?>> codec(RecipeSerializer<?> serializer) {
        return serializer instanceof PortRecipeSerializer<?> port ? port.codec().codec() : SUMMARY;
    }

    public static <C extends Container, T extends Recipe<C>> Optional<RecipeHolder<T>> getRecipeFor(
            RecipeManager manager, RecipeType<T> type, C input, Level level) {
        return manager.getRecipeFor(type, input, level).map(RecipeHolder::of);
    }

    public static <C extends Container, T extends Recipe<C>> List<RecipeHolder<T>> getRecipesFor(
            RecipeManager manager, RecipeType<T> type, C input, Level level) {
        return manager.getRecipesFor(type, input, level).stream()
                .map(RecipeHolder::of)
                .toList();
    }

    public static <C extends Container, T extends Recipe<C>> List<RecipeHolder<T>> getAllRecipesFor(
            RecipeManager manager, RecipeType<T> type) {
        return manager.getAllRecipesFor(type).stream().map(RecipeHolder::of).toList();
    }

    public static Optional<RecipeHolder<?>> byKey(RecipeManager manager, ResourceLocation id) {
        return manager.byKey(id).map(RecipeHolder::of);
    }

    public static List<RecipeHolder<?>> getRecipes(RecipeManager manager) {
        return manager.getRecipes().stream()
                .<RecipeHolder<?>>map(RecipeHolder::of)
                .toList();
    }

    /** Recipe.getResultItem with 1.21's registry argument. Vanilla 1.20.1 recipes need a RegistryAccess. */
    public static ItemStack getResultItem(Recipe<?> recipe, HolderLookup.Provider registries) {
        return recipe.getResultItem(registryAccess(registries));
    }

    public static <C extends Container> ItemStack assemble(
            Recipe<C> recipe, C input, HolderLookup.Provider registries) {
        return recipe.assemble(input, registryAccess(registries));
    }

    private static RegistryAccess registryAccess(HolderLookup.Provider registries) {
        return registries instanceof RegistryAccess access ? access : CurrentRegistries.get();
    }
}
