package com.leclowndu93150.thaumaturge.registry;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.items.IVisDiscountGear;
import com.leclowndu93150.thaumaturge.content.equipment.trim.TrimBonuses;
import com.leclowndu93150.thaumaturge.platform.registries.DeferredRegister;
import com.leclowndu93150.thaumaturge.platform.world.AttributeIds;
import dev.shadowsoffire.attributeslib.impl.PercentBasedAttribute;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TTIds.MODID)
public final class TTAttributes {
    private static final double DEFAULT_ATTACK_DAMAGE = 2.0;
    private static final double MAX_SPELL_DAMAGE = 1024.0;
    private static final double MAX_COOLDOWN_PENALTY = 10.0;

    public static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(BuiltInRegistries.ATTRIBUTE, TTIds.MODID);

    public static final Attribute VIS_DISCOUNT = ATTRIBUTES
            .register(
                    "vis_discount",
                    () -> new PercentBasedAttribute("attributes.thaumaturge.vis_discount", 0, 0, 1).setSyncable(true))
            .value();

    public static final Attribute SPELL_DAMAGE = ATTRIBUTES
            .register(
                    "spell_damage",
                    () -> new PercentBasedAttribute("attributes.thaumaturge.spell_damage", 0, -1, MAX_SPELL_DAMAGE)
                            .setSyncable(true))
            .value();

    public static final Attribute SPELL_COOLDOWN_REDUCTION = ATTRIBUTES
            .register(
                    "spell_cooldown_reduction",
                    () -> new PercentBasedAttribute(
                                    "attributes.thaumaturge.spell_cooldown_reduction", 0, -MAX_COOLDOWN_PENALTY, 1)
                            .setSyncable(true))
            .value();

    private static final float PERCENT = 100.0F;
    private static final Map<EquipmentSlot, ResourceLocation> TRIM_DISCOUNT_IDS = trimDiscountIds();

    private TTAttributes() {}

    public static void register(IEventBus modBus) {
        ATTRIBUTES.register(modBus);
    }

    @SubscribeEvent
    public static void onItemAttributeModifier(ItemAttributeModifierEvent event) {
        addTrimDiscount(event);
        if (event.getItemStack().getItem() instanceof IVisDiscountGear gear) {
            EquipmentSlot appliedSlot = gear.getAppliedSlot(event.getItemStack());
            if (appliedSlot == null || appliedSlot == event.getSlotType()) {
                float contribution = (float) gear.getVisDiscount(event.getItemStack()) / 100;
                if (contribution != 0) {
                    event.addModifier(
                            VIS_DISCOUNT,
                            AttributeIds.modifier(
                                    BuiltInRegistries.ITEM.getKey(
                                            event.getItemStack().getItem()),
                                    contribution,
                                    AttributeModifier.Operation.ADDITION));
                }
            }
        }
    }

    private static void addTrimDiscount(ItemAttributeModifierEvent event) {
        ItemStack stack = event.getItemStack();
        int discount = TrimBonuses.of(stack).visDiscount();
        Equipable equipable = Equipable.get(stack);
        if (discount != 0 && equipable != null && equipable.getEquipmentSlot() == event.getSlotType()) {
            EquipmentSlot slot = equipable.getEquipmentSlot();
            event.addModifier(
                    VIS_DISCOUNT,
                    AttributeIds.modifier(
                            TRIM_DISCOUNT_IDS.get(slot), discount / PERCENT, AttributeModifier.Operation.ADDITION));
        }
    }

    private static Map<EquipmentSlot, ResourceLocation> trimDiscountIds() {
        Map<EquipmentSlot, ResourceLocation> ids = new EnumMap<>(EquipmentSlot.class);
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ids.put(slot, TTIds.rl("trim_vis_discount/" + slot.getName()));
        }
        return ids;
    }

    @SubscribeEvent
    public static void onAttributesCreated(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, VIS_DISCOUNT);
        event.add(EntityType.PLAYER, SPELL_DAMAGE);
        event.add(EntityType.PLAYER, SPELL_COOLDOWN_REDUCTION);
        for (EntityType<? extends LivingEntity> type : event.getTypes()) {
            if (type != EntityType.PLAYER) {
                if (!event.has(type, Attributes.ATTACK_DAMAGE)) {
                    event.add(type, Attributes.ATTACK_DAMAGE, DEFAULT_ATTACK_DAMAGE);
                }
            }
        }
    }
}
