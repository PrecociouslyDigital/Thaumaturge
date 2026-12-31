package com.leclowndu93150.thaumaturge.registry;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.entity.loot.DifficultyValue;
import com.leclowndu93150.thaumaturge.content.entity.loot.LabyrinthBoundCondition;
import com.leclowndu93150.thaumaturge.content.entity.loot.NoNearbyKinCondition;
import com.leclowndu93150.thaumaturge.content.recipe.dust.ReplacedBlockFunction;
import com.leclowndu93150.thaumaturge.platform.registries.DeferredHolder;
import com.leclowndu93150.thaumaturge.platform.registries.DeferredRegister;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.Serializer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraft.world.level.storage.loot.providers.number.LootNumberProviderType;
import net.minecraftforge.eventbus.api.IEventBus;

public final class TTLootTypes {
    public static final DeferredRegister<LootItemConditionType> CONDITIONS =
            DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, TTIds.MODID);
    public static final DeferredHolder<LootItemConditionType, LootItemConditionType> LABYRINTH_BOUND =
            CONDITIONS.register(
                    "labyrinth_bound", () -> new LootItemConditionType(serializer(LabyrinthBoundCondition.MAP_CODEC)));
    public static final DeferredHolder<LootItemConditionType, LootItemConditionType> NO_NEARBY_KIN =
            CONDITIONS.register(
                    "no_nearby_kin", () -> new LootItemConditionType(serializer(NoNearbyKinCondition.MAP_CODEC)));
    public static final DeferredRegister<LootNumberProviderType> NUMBER_PROVIDERS =
            DeferredRegister.create(Registries.LOOT_NUMBER_PROVIDER_TYPE, TTIds.MODID);
    public static final DeferredHolder<LootNumberProviderType, LootNumberProviderType> BY_DIFFICULTY =
            NUMBER_PROVIDERS.register(
                    "by_difficulty", () -> new LootNumberProviderType(serializer(DifficultyValue.MAP_CODEC)));
    public static final DeferredRegister<LootItemFunctionType> FUNCTIONS =
            DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, TTIds.MODID);
    public static final DeferredHolder<LootItemFunctionType, LootItemFunctionType> REPLACED_BLOCK = FUNCTIONS.register(
            "replaced_block", () -> new LootItemFunctionType(new ReplacedBlockFunction.Serializer()));

    private TTLootTypes() {}

    private static <T> Serializer<T> serializer(MapCodec<T> codec) {
        Codec<T> plain = codec.codec();
        return new Serializer<T>() {
            @Override
            public void serialize(JsonObject json, T value, JsonSerializationContext context) {
                var encoded = plain.encodeStart(JsonOps.INSTANCE, value).getOrThrow(false, message -> {});
                for (var entry : encoded.getAsJsonObject().entrySet()) {
                    json.add(entry.getKey(), entry.getValue());
                }
            }

            @Override
            public T deserialize(JsonObject json, JsonDeserializationContext context) {
                return plain.parse(JsonOps.INSTANCE, json).getOrThrow(false, message -> {});
            }
        };
    }

    public static void register(IEventBus modBus) {
        CONDITIONS.register(modBus);
        NUMBER_PROVIDERS.register(modBus);
        FUNCTIONS.register(modBus);
    }
}
