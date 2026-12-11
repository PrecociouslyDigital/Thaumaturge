package com.leclowndu93150.thaumaturge.platform.capabilities;

import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.items.IItemHandler;
import org.jspecify.annotations.Nullable;

/** NeoForge's built-in capabilities, each backed by its Forge 47 counterpart. */
public final class Capabilities {
    private Capabilities() {}

    private static ResourceLocation id(String path) {
        return new ResourceLocation("neoforge", path);
    }

    public static final class ItemHandler {
        public static final BlockCapability<IItemHandler, @Nullable Direction> BLOCK = new BlockCapability<>(
                id("item_handler"), IItemHandler.class, Direction.class, ForgeCapabilities.ITEM_HANDLER);
        public static final EntityCapability<IItemHandler, Void> ENTITY = new EntityCapability<>(
                id("item_handler"), IItemHandler.class, Void.class, ForgeCapabilities.ITEM_HANDLER);
        public static final EntityCapability<IItemHandler, @Nullable Direction> ENTITY_AUTOMATION =
                new EntityCapability<>(
                        id("item_handler_automation"),
                        IItemHandler.class,
                        Direction.class,
                        ForgeCapabilities.ITEM_HANDLER);
        public static final ItemCapability<IItemHandler, Void> ITEM = new ItemCapability<>(
                id("item_handler"), IItemHandler.class, Void.class, ForgeCapabilities.ITEM_HANDLER);

        private ItemHandler() {}
    }

    public static final class FluidHandler {
        public static final BlockCapability<IFluidHandler, @Nullable Direction> BLOCK = new BlockCapability<>(
                id("fluid_handler"), IFluidHandler.class, Direction.class, ForgeCapabilities.FLUID_HANDLER);
        public static final EntityCapability<IFluidHandler, @Nullable Direction> ENTITY = new EntityCapability<>(
                id("fluid_handler"), IFluidHandler.class, Direction.class, ForgeCapabilities.FLUID_HANDLER);
        public static final ItemCapability<IFluidHandlerItem, Void> ITEM = new ItemCapability<>(
                id("fluid_handler"), IFluidHandlerItem.class, Void.class, ForgeCapabilities.FLUID_HANDLER_ITEM);

        private FluidHandler() {}
    }

    public static final class EnergyStorage {
        public static final BlockCapability<IEnergyStorage, @Nullable Direction> BLOCK =
                new BlockCapability<>(id("energy"), IEnergyStorage.class, Direction.class, ForgeCapabilities.ENERGY);
        public static final EntityCapability<IEnergyStorage, @Nullable Direction> ENTITY =
                new EntityCapability<>(id("energy"), IEnergyStorage.class, Direction.class, ForgeCapabilities.ENERGY);
        public static final ItemCapability<IEnergyStorage, Void> ITEM =
                new ItemCapability<>(id("energy"), IEnergyStorage.class, Void.class, ForgeCapabilities.ENERGY);

        private EnergyStorage() {}
    }
}
