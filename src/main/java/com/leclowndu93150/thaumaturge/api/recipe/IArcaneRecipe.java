package com.leclowndu93150.thaumaturge.api.recipe;

import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.platform.crafting.PortRecipe;

/**
 *
 * @since 1.0.0
 */
public interface IArcaneRecipe extends ResearchGated, PortRecipe<IArcaneCraftingInput> {
    int visCost();

    AspectList crystalCost();
}
