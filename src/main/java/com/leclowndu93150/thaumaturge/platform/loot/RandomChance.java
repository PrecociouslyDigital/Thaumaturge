package com.leclowndu93150.thaumaturge.platform.loot;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.leclowndu93150.thaumaturge.TTIds;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * LootItemRandomChanceCondition.randomChance(NumberProvider) from 1.21. 1.20.1's condition takes a fixed chance, so
 * this one is registered as thaumaturge:random_chance.
 */
public record RandomChance(NumberProvider chance) implements LootItemCondition {
    private static final DeferredRegister<LootItemConditionType> TYPES =
            DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, TTIds.MODID);
    public static final RegistryObject<LootItemConditionType> TYPE =
            TYPES.register("random_chance", () -> new LootItemConditionType(new Serializer()));

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
    }

    public static LootItemCondition.Builder randomChance(NumberProvider chance) {
        return () -> new RandomChance(chance);
    }

    @Override
    public LootItemConditionType getType() {
        return TYPE.get();
    }

    @Override
    public boolean test(LootContext context) {
        return context.getRandom().nextFloat() < chance.getFloat(context);
    }

    private static final class Serializer implements net.minecraft.world.level.storage.loot.Serializer<RandomChance> {
        @Override
        public void serialize(JsonObject json, RandomChance condition, JsonSerializationContext context) {
            json.add("chance", context.serialize(condition.chance));
        }

        @Override
        public RandomChance deserialize(JsonObject json, JsonDeserializationContext context) {
            return new RandomChance(GsonHelper.getAsObject(json, "chance", context, NumberProvider.class));
        }
    }
}
