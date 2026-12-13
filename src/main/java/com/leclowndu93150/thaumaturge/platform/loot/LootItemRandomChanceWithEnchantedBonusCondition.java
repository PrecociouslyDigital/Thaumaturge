package com.leclowndu93150.thaumaturge.platform.loot;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.leclowndu93150.thaumaturge.TTIds;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * LootItemRandomChanceWithEnchantedBonusCondition from 1.21: one chance without the enchantment, and a level-based
 * chance with it. Registered as thaumaturge:random_chance_with_enchanted_bonus. Looting reads Forge's looting level,
 * which LootingLevelEvent can change; other enchantments read the killer's level.
 */
public record LootItemRandomChanceWithEnchantedBonusCondition(
        float unenchantedChance, LevelBasedValue enchantedChance, Holder<Enchantment> enchantment)
        implements LootItemCondition {
    private static final DeferredRegister<LootItemConditionType> TYPES =
            DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, TTIds.MODID);
    public static final RegistryObject<LootItemConditionType> TYPE =
            TYPES.register("random_chance_with_enchanted_bonus", () -> new LootItemConditionType(new Serializer()));

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
    }

    @Override
    public LootItemConditionType getType() {
        return TYPE.get();
    }

    @Override
    public boolean test(LootContext context) {
        int level = level(context);
        float chance = level > 0 ? enchantedChance.calculate(level) : unenchantedChance;
        return context.getRandom().nextFloat() < chance;
    }

    private int level(LootContext context) {
        if (enchantment.value() == Enchantments.MOB_LOOTING) {
            return context.getLootingModifier();
        }
        Entity killer = context.getParamOrNull(LootContextParams.KILLER_ENTITY);
        return killer instanceof LivingEntity living
                ? EnchantmentHelper.getEnchantmentLevel(enchantment.value(), living)
                : 0;
    }

    private static final class Serializer
            implements net.minecraft.world.level.storage.loot.Serializer<
                    LootItemRandomChanceWithEnchantedBonusCondition> {
        @Override
        public void serialize(
                JsonObject json,
                LootItemRandomChanceWithEnchantedBonusCondition condition,
                JsonSerializationContext context) {
            json.addProperty("unenchanted_chance", condition.unenchantedChance);
            json.add(
                    "enchanted_chance",
                    LevelBasedValue.CODEC
                            .encodeStart(JsonOps.INSTANCE, condition.enchantedChance)
                            .getOrThrow(false, error -> {}));
            json.addProperty(
                    "enchantment",
                    BuiltInRegistries.ENCHANTMENT
                            .getKey(condition.enchantment.value())
                            .toString());
        }

        @Override
        public LootItemRandomChanceWithEnchantedBonusCondition deserialize(
                JsonObject json, JsonDeserializationContext context) {
            ResourceLocation id = new ResourceLocation(GsonHelper.getAsString(json, "enchantment"));
            return new LootItemRandomChanceWithEnchantedBonusCondition(
                    GsonHelper.getAsFloat(json, "unenchanted_chance"),
                    LevelBasedValue.CODEC
                            .parse(JsonOps.INSTANCE, json.get("enchanted_chance"))
                            .getOrThrow(false, error -> {}),
                    BuiltInRegistries.ENCHANTMENT.getHolderOrThrow(
                            net.minecraft.resources.ResourceKey.create(Registries.ENCHANTMENT, id)));
        }
    }
}
