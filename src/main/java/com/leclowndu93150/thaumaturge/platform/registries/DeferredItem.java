package com.leclowndu93150.thaumaturge.platform.registries;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.registries.RegistryObject;

/** A {@link DeferredHolder} for a item that is also an {@link ItemLike}. */
public class DeferredItem<T extends Item> extends DeferredHolder<Item, T> implements ItemLike {
    protected DeferredItem(ResourceKey<Item> key, RegistryObject<T> object) {
        super(key, object);
    }

    public static <T extends Item> DeferredItem<T> createItem(ResourceLocation id) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id);
        return new DeferredItem<>(key, RegistryObject.create(id, Registries.ITEM, id.getNamespace()));
    }

    @Override
    public Item asItem() {
        return get();
    }

    public ItemStack toStack() {
        return toStack(1);
    }

    public ItemStack toStack(int count) {
        return new ItemStack(get(), count);
    }
}
