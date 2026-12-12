package com.leclowndu93150.thaumaturge.platform.component;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * A block entity that keeps part of its state in item components, as 1.21 block entities do. Placing the block reads
 * them from the stack, and saving the block entity to a stack writes them. The platform mixins call these hooks.
 */
public interface ImplicitComponents {
    default void collectImplicitComponents(DataComponentMap.Builder components) {}

    default void applyImplicitComponents(DataComponentInput components) {}

    default void removeComponentsFromTag(CompoundTag tag) {}

    static void applyFromStack(BlockEntity blockEntity, ItemStack stack) {
        if (blockEntity instanceof ImplicitComponents holder) {
            holder.applyImplicitComponents(DataComponentInput.of(stack));
            blockEntity.setChanged();
        }
    }

    static void saveToStack(BlockEntity blockEntity, ItemStack stack) {
        if (blockEntity instanceof ImplicitComponents holder) {
            CompoundTag saved = BlockItem.getBlockEntityData(stack);
            if (saved != null) {
                holder.removeComponentsFromTag(saved);
            }
            collect(blockEntity).applyTo(stack);
        }
    }

    static DataComponentMap collect(BlockEntity blockEntity) {
        DataComponentMap.Builder components = DataComponentMap.builder();
        if (blockEntity instanceof ImplicitComponents holder) {
            holder.collectImplicitComponents(components);
        }
        return components.build();
    }
}
