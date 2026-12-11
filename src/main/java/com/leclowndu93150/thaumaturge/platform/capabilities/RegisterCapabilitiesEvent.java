package com.leclowndu93150.thaumaturge.platform.capabilities;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.event.IModBusEvent;

/** Posted on the mod bus during common setup, after the registries freeze. */
public final class RegisterCapabilitiesEvent extends Event implements IModBusEvent {
    public <T, C, BE extends BlockEntity> void registerBlockEntity(
            BlockCapability<T, C> capability,
            BlockEntityType<BE> type,
            ICapabilityProvider<? super BE, C, T> provider) {
        CapabilityLookups.registerBlockEntity(capability, type, provider);
    }

    public <T, C> void registerBlock(
            BlockCapability<T, C> capability, IBlockCapabilityProvider<T, C> provider, Block... blocks) {
        for (Block block : blocks) {
            CapabilityLookups.registerBlock(capability, block, provider);
        }
    }

    public <T, C> void registerItem(
            ItemCapability<T, C> capability, ICapabilityProvider<ItemStack, C, T> provider, ItemLike... items) {
        for (ItemLike item : items) {
            CapabilityLookups.registerItem(capability, item.asItem(), provider);
        }
    }

    public <T, C, E extends Entity> void registerEntity(
            EntityCapability<T, C> capability, EntityType<E> type, ICapabilityProvider<? super E, C, T> provider) {
        CapabilityLookups.registerEntity(capability, type, provider);
    }

    public boolean isBlockRegistered(BlockCapability<?, ?> capability, Block block) {
        return CapabilityLookups.isBlockRegistered(capability, block);
    }

    public boolean isItemRegistered(ItemCapability<?, ?> capability, ItemLike item) {
        return CapabilityLookups.isItemRegistered(capability, item.asItem());
    }

    public boolean isEntityRegistered(EntityCapability<?, ?> capability, EntityType<?> type) {
        return CapabilityLookups.isEntityRegistered(capability, type);
    }
}
