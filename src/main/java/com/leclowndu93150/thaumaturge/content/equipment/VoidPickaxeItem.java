package com.leclowndu93150.thaumaturge.content.equipment;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import com.leclowndu93150.thaumaturge.platform.component.DataComponentType;
import com.leclowndu93150.thaumaturge.platform.component.DefaultComponents;

public final class VoidPickaxeItem extends PickaxeItem implements DefaultComponents {
    public VoidPickaxeItem(Properties properties) {
        super(TTMaterials.TOOL_VOID, 1, -2.8F, properties);
    }

    @Override
    public <T> @Nullable T defaultComponent(DataComponentType<T> type) {
        return GearWarp.defaultComponent(type, VoidGearItem.VOID_GEAR_WARP);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (!level.isClientSide()) {
            VoidGearItem.selfRepairTick(stack, entity);
        }
    }
}
