package com.leclowndu93150.thaumaturge.registry;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.spell.item.SpellPartIngredient;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.eventbus.api.IEventBus;

public final class TTIngredientTypes {
    private TTIngredientTypes() {}

    public static void register(IEventBus modBus) {
        CraftingHelper.register(TTIds.rl("focus_element"), SpellPartIngredient.SERIALIZER);
    }
}
