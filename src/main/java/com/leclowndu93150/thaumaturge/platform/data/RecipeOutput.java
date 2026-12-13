package com.leclowndu93150.thaumaturge.platform.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.leclowndu93150.thaumaturge.platform.crafting.PortRecipeSerializer;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.conditions.ICondition;
import org.jetbrains.annotations.Nullable;

/**
 * RecipeOutput from 1.21. It is also 1.20.1's recipe consumer, so vanilla 1.20.1 recipe builders write to it. A mod
 * recipe passed to {@link #accept(ResourceLocation, Recipe, AdvancementHolder, ICondition...)} is written with its
 * serializer's codec.
 */
public interface RecipeOutput extends Consumer<FinishedRecipe> {
    void accept(
            ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement, ICondition... conditions);

    default Advancement.Builder advancement() {
        return Advancement.Builder.recipeAdvancement().parent(RecipeBuilder.ROOT_RECIPE_ADVANCEMENT);
    }

    /** Writes every recipe through this output with the given load conditions added. */
    default RecipeOutput withConditions(ICondition... added) {
        RecipeOutput parent = this;
        return new RecipeOutput() {
            @Override
            public void accept(FinishedRecipe recipe) {
                parent.accept(new ConditionalRecipe(recipe, added));
            }

            @Override
            public void accept(
                    ResourceLocation id,
                    Recipe<?> recipe,
                    @Nullable AdvancementHolder advancement,
                    ICondition... conditions) {
                parent.accept(
                        id,
                        recipe,
                        advancement,
                        Stream.concat(Stream.of(added), Stream.of(conditions)).toArray(ICondition[]::new));
            }

            @Override
            public Advancement.Builder advancement() {
                return parent.advancement();
            }
        };
    }

    /**
     * Writes recipes with this exact result stack. 1.20.1's builders take only an item, while Forge reads a result
     * object with a count and NBT.
     */
    default RecipeOutput withResult(ItemStack result) {
        RecipeOutput parent = this;
        return new RecipeOutput() {
            @Override
            public void accept(FinishedRecipe recipe) {
                parent.accept(new ResultRecipe(recipe, result));
            }

            @Override
            public void accept(
                    ResourceLocation id,
                    Recipe<?> recipe,
                    @Nullable AdvancementHolder advancement,
                    ICondition... conditions) {
                parent.accept(id, recipe, advancement, conditions);
            }

            @Override
            public Advancement.Builder advancement() {
                return parent.advancement();
            }
        };
    }

    /** Wraps 1.20.1's writer. Mod recipes encode with registry access, because their codecs refer to registry entries. */
    static RecipeOutput of(Consumer<FinishedRecipe> writer, HolderLookup.Provider registries) {
        DynamicOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, registries);
        return new RecipeOutput() {
            @Override
            public void accept(FinishedRecipe recipe) {
                writer.accept(recipe);
            }

            @Override
            public void accept(
                    ResourceLocation id,
                    Recipe<?> recipe,
                    @Nullable AdvancementHolder advancement,
                    ICondition... conditions) {
                writer.accept(new ConditionalRecipe(new CodecRecipe(id, recipe, advancement, ops), conditions));
            }
        };
    }

    /** A mod recipe written with its serializer's codec. */
    record CodecRecipe(
            ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement, DynamicOps<JsonElement> ops)
            implements FinishedRecipe {
        @Override
        public void serializeRecipeData(JsonObject json) {
            for (Map.Entry<String, JsonElement> entry : encode().entrySet()) {
                json.add(entry.getKey(), entry.getValue());
            }
        }

        @SuppressWarnings("unchecked")
        private JsonObject encode() {
            if (!(recipe.getSerializer() instanceof PortRecipeSerializer<?> serializer)) {
                throw new IllegalArgumentException(
                        "Recipe " + id + " has no codec serializer: " + recipe.getSerializer());
            }
            return ((PortRecipeSerializer<Recipe<?>>) serializer)
                    .codec()
                    .codec()
                    .encodeStart(ops, recipe)
                    .getOrThrow(false, error -> {})
                    .getAsJsonObject();
        }

        @Override
        public ResourceLocation getId() {
            return id;
        }

        @Override
        public RecipeSerializer<?> getType() {
            return recipe.getSerializer();
        }

        @Override
        public @Nullable JsonObject serializeAdvancement() {
            return advancement == null ? null : advancement.builder().serializeToJson();
        }

        @Override
        public @Nullable ResourceLocation getAdvancementId() {
            return advancement == null ? null : advancement.id();
        }
    }

    /** A vanilla recipe whose "result" is replaced by an item object with count and NBT. */
    record ResultRecipe(FinishedRecipe recipe, ItemStack result) implements FinishedRecipe {
        @Override
        public void serializeRecipeData(JsonObject json) {
            recipe.serializeRecipeData(json);
            JsonObject stack = new JsonObject();
            stack.addProperty(
                    "item", BuiltInRegistries.ITEM.getKey(result.getItem()).toString());
            if (result.getCount() > 1) {
                stack.addProperty("count", result.getCount());
            }
            if (result.getTag() != null) {
                stack.addProperty("nbt", result.getTag().toString());
            }
            json.add("result", stack);
        }

        @Override
        public ResourceLocation getId() {
            return recipe.getId();
        }

        @Override
        public RecipeSerializer<?> getType() {
            return recipe.getType();
        }

        @Override
        public @Nullable JsonObject serializeAdvancement() {
            return recipe.serializeAdvancement();
        }

        @Override
        public @Nullable ResourceLocation getAdvancementId() {
            return recipe.getAdvancementId();
        }
    }

    /** A recipe that loads only when its conditions hold, written under Forge's "forge:conditions" key. */
    record ConditionalRecipe(FinishedRecipe recipe, ICondition[] conditions) implements FinishedRecipe {
        @Override
        public void serializeRecipeData(JsonObject json) {
            recipe.serializeRecipeData(json);
            if (conditions.length > 0) {
                json.add("forge:conditions", CraftingHelper.serialize(conditions));
            }
        }

        @Override
        public ResourceLocation getId() {
            return recipe.getId();
        }

        @Override
        public RecipeSerializer<?> getType() {
            return recipe.getType();
        }

        @Override
        public @Nullable JsonObject serializeAdvancement() {
            return recipe.serializeAdvancement();
        }

        @Override
        public @Nullable ResourceLocation getAdvancementId() {
            return recipe.getAdvancementId();
        }
    }
}
