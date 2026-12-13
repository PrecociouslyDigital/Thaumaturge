package com.leclowndu93150.thaumaturge.data.recipe.builders;

import com.leclowndu93150.thaumaturge.platform.data.AdvancementHolder;
import com.leclowndu93150.thaumaturge.platform.data.RecipeOutput;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.RequirementsStrategy;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.data.recipes.FinishedRecipe;
import java.util.function.Consumer;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public abstract class SimpleRecipeBuilder implements RecipeBuilder {
    protected final ItemStack result;
    protected boolean showNotification = true;

    protected final Map<String, CriterionTriggerInstance> criteria = new LinkedHashMap<>();
    protected final RecipeCategory category;

    public SimpleRecipeBuilder(ItemStack result, RecipeCategory category) {
        this.result = result;
        this.category = category;
    }

    @Override
    public SimpleRecipeBuilder unlockedBy(String name, CriterionTriggerInstance criterion) {
        this.criteria.put(name, criterion);
        return this;
    }

    @Override
    public SimpleRecipeBuilder group(@Nullable String group) {
        return this;
    }

    public SimpleRecipeBuilder showNotification(boolean showNotification) {
        this.showNotification = showNotification;
        return this;
    }

    @Override
    public Item getResult() {
        return this.result.getItem();
    }

    public void save(RecipeOutput output) {
        save(output, defaultId());
    }

    public void save(RecipeOutput output, String id) {
        save(output, ResourceLocation.parse(id));
    }

    public abstract void save(RecipeOutput output, ResourceLocation id);

    /** 1.20.1's RecipeBuilder entry point. The recipe provider always writes through a RecipeOutput. */
    @Override
    public final void save(Consumer<FinishedRecipe> writer, ResourceLocation id) {
        if (!(writer instanceof RecipeOutput output)) {
            throw new IllegalArgumentException("Mod recipes are written through a RecipeOutput");
        }
        save(output, id);
    }

    protected ResourceLocation defaultId() {
        return RecipeBuilder.getDefaultRecipeId(getResult());
    }

    protected @Nullable AdvancementHolder buildAdvancement(RecipeOutput output, ResourceLocation id) {
        if (this.criteria.isEmpty()) {
            return null;
        }
        Advancement.Builder builder = output.advancement()
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(id))
                .rewards(AdvancementRewards.Builder.recipe(id))
                .requirements(RequirementsStrategy.OR);
        this.criteria.forEach((name, criterion) -> builder.addCriterion(name, criterion));
        return AdvancementHolder.of(builder, id.withPrefix("recipes/" + this.category.getFolderName() + "/"));
    }
}
