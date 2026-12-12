package com.leclowndu93150.thaumaturge.platform.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jetbrains.annotations.Nullable;

/**
 * Mob.equip from 1.21: rolls an equipment loot table and puts each item in the slot it belongs to. 1.20.1 has no
 * equipment loot context, so the roll uses the selector context, which has the same parameters.
 */
public final class MobEquipment {
    private MobEquipment() {}

    public static void equip(Mob mob, ResourceLocation table, Map<EquipmentSlot, Float> dropChances) {
        if (!(mob.level() instanceof ServerLevel level)) {
            return;
        }
        LootTable loot = level.getServer().getLootData().getLootTable(table);
        if (loot == LootTable.EMPTY) {
            return;
        }
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, mob.position())
                .withParameter(LootContextParams.THIS_ENTITY, mob)
                .create(LootContextParamSets.SELECTOR);
        List<EquipmentSlot> filled = new ArrayList<>();
        for (ItemStack stack : loot.getRandomItems(params)) {
            EquipmentSlot slot = slotFor(stack, filled);
            if (slot != null) {
                mob.setItemSlot(slot, stack);
                Float chance = dropChances.get(slot);
                if (chance != null) {
                    mob.setDropChance(slot, chance);
                }
                filled.add(slot);
            }
        }
    }

    private static @Nullable EquipmentSlot slotFor(ItemStack stack, List<EquipmentSlot> filled) {
        if (stack.isEmpty()) {
            return null;
        }
        EquipmentSlot slot = Mob.getEquipmentSlotForItem(stack);
        if (!filled.contains(slot)) {
            return slot;
        }
        if (slot == EquipmentSlot.MAINHAND && !filled.contains(EquipmentSlot.OFFHAND)) {
            return EquipmentSlot.OFFHAND;
        }
        return null;
    }
}
