package com.leclowndu93150.thaumaturge.api.research.scan;

import com.leclowndu93150.thaumaturge.content.world.LoadedChunks;
import com.leclowndu93150.thaumaturge.platform.capabilities.Capabilities;
import com.leclowndu93150.thaumaturge.platform.capabilities.CapabilityLookups;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;
import net.minecraftforge.items.IItemHandler;
import org.jspecify.annotations.Nullable;

final class ScanInventories {
    private ScanInventories() {}

    static boolean hasInventory(Player player, ScanTarget target) {
        return !handlers(player, target).isEmpty() || container(player, target) != null;
    }

    static List<ItemStack> contents(Player player, ScanTarget target) {
        Set<ItemStack> stacks = ItemStackLinkedSet.createTypeAndTagSet();
        List<IItemHandler> handlers = handlers(player, target);
        for (IItemHandler handler : handlers) {
            for (int slot = 0; slot < handler.getSlots(); slot++) {
                ItemStack stack = handler.getStackInSlot(slot);
                if (!stack.isEmpty()) {
                    stacks.add(stack.copy());
                }
            }
        }
        Container container = container(player, target);
        if (handlers.isEmpty() && container != null) {
            for (int slot = 0; slot < container.getContainerSize(); slot++) {
                ItemStack stack = container.getItem(slot);
                if (!stack.isEmpty()) {
                    stacks.add(stack.copy());
                }
            }
        }
        return List.copyOf(stacks);
    }

    private static List<IItemHandler> handlers(Player player, ScanTarget target) {
        Set<IItemHandler> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        List<IItemHandler> handlers = new ArrayList<>();
        addHandler(player, target, null, seen, handlers);
        for (Direction side : Direction.values()) {
            addHandler(player, target, side, seen, handlers);
        }
        return handlers;
    }

    private static void addHandler(
            Player player,
            ScanTarget target,
            @Nullable Direction side,
            Set<IItemHandler> seen,
            List<IItemHandler> handlers) {
        IItemHandler handler = null;
        if (target instanceof ScannedBlock block) {
            handler = LoadedChunks.contains(player.level(), block.pos())
                    ? CapabilityLookups.getCapability(player.level(), Capabilities.ItemHandler.BLOCK, block.pos(), side)
                    : null;
        } else if (target instanceof ScannedEntity scanned) {
            handler = side == null
                    ? CapabilityLookups.getCapability(scanned.entity(), Capabilities.ItemHandler.ENTITY)
                    : null;
        }
        if (handler != null && seen.add(handler)) {
            handlers.add(handler);
        }
    }

    private static @Nullable Container container(Player player, ScanTarget target) {
        Object candidate = null;
        if (target instanceof ScannedBlock block) {
            candidate = LoadedChunks.contains(player.level(), block.pos())
                    ? player.level().getBlockEntity(block.pos())
                    : null;
        } else if (target instanceof ScannedEntity scanned) {
            candidate = scanned.entity();
        }
        return candidate instanceof Container container ? container : null;
    }
}
