package com.leclowndu93150.thaumaturge.platform.world;

import com.leclowndu93150.thaumaturge.platform.mixin.ItemRarityAccessor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

/** Sets an item's rarity after it is built, as 1.21's ModifyDefaultComponentsEvent can for the RARITY component. */
public final class ItemRarity {
    private ItemRarity() {}

    public static void set(Item item, Rarity rarity) {
        ((ItemRarityAccessor) item).thaumaturge$setRarity(rarity);
    }
}
