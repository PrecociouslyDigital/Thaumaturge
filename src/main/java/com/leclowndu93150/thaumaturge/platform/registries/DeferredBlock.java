package com.leclowndu93150.thaumaturge.platform.registries;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.RegistryObject;

/** A {@link DeferredHolder} for a block that is also an {@link ItemLike}. */
public class DeferredBlock<T extends Block> extends DeferredHolder<Block, T> implements ItemLike {
    protected DeferredBlock(ResourceKey<Block> key, RegistryObject<T> object) {
        super(key, object);
    }

    public static <T extends Block> DeferredBlock<T> createBlock(ResourceLocation id) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, id);
        return new DeferredBlock<>(key, RegistryObject.create(id, Registries.BLOCK, id.getNamespace()));
    }

    @Override
    public Item asItem() {
        return get().asItem();
    }

    public ItemStack toStack() {
        return toStack(1);
    }

    public ItemStack toStack(int count) {
        return new ItemStack(get(), count);
    }
}
