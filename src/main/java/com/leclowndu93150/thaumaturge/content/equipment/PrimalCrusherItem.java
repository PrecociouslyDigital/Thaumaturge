package com.leclowndu93150.thaumaturge.content.equipment;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.leclowndu93150.thaumaturge.platform.component.DataComponentType;
import com.leclowndu93150.thaumaturge.platform.component.DefaultComponents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class PrimalCrusherItem extends Item implements DefaultComponents {
    private static final int CRUSHER_WARP = 2;
    private static final float ATTACK_DAMAGE = 3.5F;
    private static final float ATTACK_SPEED = -2.8F;

    private final Multimap<Attribute, AttributeModifier> attackModifiers;

    public PrimalCrusherItem(Properties properties) {
        super(properties);
        attackModifiers = ImmutableMultimap.of(
                Attributes.ATTACK_DAMAGE,
                new AttributeModifier(
                        BASE_ATTACK_DAMAGE_UUID,
                        "Tool modifier",
                        ATTACK_DAMAGE + TTMaterials.TOOL_PRIMAL_VOID.getAttackDamageBonus(),
                        AttributeModifier.Operation.ADDITION),
                Attributes.ATTACK_SPEED,
                new AttributeModifier(
                        BASE_ATTACK_SPEED_UUID, "Tool modifier", ATTACK_SPEED, AttributeModifier.Operation.ADDITION));
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        return slot == EquipmentSlot.MAINHAND ? attackModifiers : super.getDefaultAttributeModifiers(slot);
    }

    @Override
    public <T> @Nullable T defaultComponent(DataComponentType<T> type) {
        return GearWarp.defaultComponent(type, CRUSHER_WARP);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (mines(state)) {
            return TTMaterials.TOOL_PRIMAL_VOID.getSpeed();
        }
        return super.getDestroySpeed(stack, state);
    }

    @Override
    public boolean isCorrectToolForDrops(BlockState state) {
        if (mines(state)) {
            return true;
        }
        return !state.requiresCorrectToolForDrops();
    }

    private static boolean mines(BlockState state) {
        return state.is(BlockTags.MINEABLE_WITH_PICKAXE) || state.is(BlockTags.MINEABLE_WITH_SHOVEL);
    }

    @Override
    public int getEnchantmentValue(ItemStack stack) {
        return TTMaterials.TOOL_PRIMAL_VOID.getEnchantmentValue();
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
        return TTMaterials.TOOL_PRIMAL_VOID.getRepairIngredient().test(repairCandidate);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (!level.isClientSide()) {
            VoidGearItem.selfRepairTick(stack, entity);
        }
    }
}
