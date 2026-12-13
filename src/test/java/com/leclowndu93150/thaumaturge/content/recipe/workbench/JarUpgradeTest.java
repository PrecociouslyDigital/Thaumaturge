package com.leclowndu93150.thaumaturge.content.recipe.workbench;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.aspect.LiveAspects;
import com.leclowndu93150.thaumaturge.api.essentia.EssentiaList;
import com.leclowndu93150.thaumaturge.api.recipe.IArcaneCraftingInput;
import com.leclowndu93150.thaumaturge.platform.component.Components;
import com.leclowndu93150.thaumaturge.platform.component.DataComponents;
import com.leclowndu93150.thaumaturge.platform.crafting.Recipes;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.junit.jupiter.api.Test;

class JarUpgradeTest {
    @Test
    void arcaneUpgradePreservesContentsLabelAndNameWithoutChangingInput() {
        ResourceKey<IAspect> key =
                ResourceKey.create(IAspect.REGISTRY_KEY, ResourceLocation.fromNamespaceAndPath("thaumaturge", "aer"));
        ItemStack jar = new ItemStack(TTItems.JAR_NORMAL.get(), 3);
        EssentiaList contents = new EssentiaList(AspectList.EMPTY.add(LiveAspects.holder(key), 48));
        Components.set(jar, TTDataComponents.ESSENTIA_CONTENTS, contents);
        Components.set(jar, TTDataComponents.ASPECT_FILTER, key);
        Components.set(jar, DataComponents.CUSTOM_NAME, Component.literal("Air supply"));
        IArcaneCraftingInput input = mock(IArcaneCraftingInput.class);
        when(input.size()).thenReturn(2);
        when(input.getItem(0)).thenReturn(ItemStack.EMPTY);
        when(input.getItem(1)).thenReturn(jar);
        ItemStack template = new ItemStack(TTItems.JAR_VOID.get());
        ArcaneShapelessCraftingRecipe recipe = new ArcaneShapelessCraftingRecipe(
                "", 50, Optional.empty(), AspectList.EMPTY, template, List.of(Ingredient.of(TTItems.JAR_NORMAL)));

        ItemStack result = Recipes.assemble(recipe, input, null);

        assertTrue(result.is(TTItems.JAR_VOID));
        assertEquals(1, result.getCount());
        assertEquals(contents, Components.get(result, TTDataComponents.ESSENTIA_CONTENTS));
        assertEquals(key, Components.get(result, TTDataComponents.ASPECT_FILTER));
        assertEquals(
                Components.get(jar, DataComponents.CUSTOM_NAME), Components.get(result, DataComponents.CUSTOM_NAME));
        assertEquals(3, jar.getCount());
        assertNull(Components.get(template, TTDataComponents.ESSENTIA_CONTENTS));
    }
}
