package com.leclowndu93150.thaumaturge.registry;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.entity.loot.DifficultyValue;
import com.leclowndu93150.thaumaturge.content.entity.loot.LabyrinthBoundCondition;
import com.leclowndu93150.thaumaturge.content.entity.loot.NoNearbyKinCondition;
import com.leclowndu93150.thaumaturge.content.recipe.dust.ReplacedBlockFunction;
import com.leclowndu93150.thaumaturge.platform.registries.DeferredHolder;
import com.leclowndu93150.thaumaturge.platform.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.minecraft.world.level.storage.loot.providers.number.LootNumberProviderType;
import net.minecraftforge.eventbus.api.IEventBus;

public final class TTLootTypes {
    public static final DeferredRegister<LootItemConditionType> CONDITIONS =
            DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, TTIds.MODID);
    public static final DeferredHolder<LootItemConditionType, LootItemConditionType> LABYRINTH_BOUND =
            CONDITIONS.register("labyrinth_bound", () -> new LootItemConditionType(LabyrinthBoundCondition.MAP_CODEC));
    public static final DeferredHolder<LootItemConditionType, LootItemConditionType> NO_NEARBY_KIN =
            CONDITIONS.register("no_nearby_kin", () -> new LootItemConditionType(NoNearbyKinCondition.MAP_CODEC));
    public static final DeferredRegister<LootNumberProviderType> NUMBER_PROVIDERS =
            DeferredRegister.create(Registries.LOOT_NUMBER_PROVIDER_TYPE, TTIds.MODID);
    public static final DeferredHolder<LootNumberProviderType, LootNumberProviderType> BY_DIFFICULTY =
            NUMBER_PROVIDERS.register("by_difficulty", () -> new LootNumberProviderType(DifficultyValue.MAP_CODEC));
    public static final DeferredRegister<LootItemFunctionType<?>> FUNCTIONS =
            DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, TTIds.MODID);
    public static final DeferredHolder<LootItemFunctionType<?>, LootItemFunctionType<ReplacedBlockFunction>>
            REPLACED_BLOCK = FUNCTIONS.register(
                    "replaced_block", () -> new LootItemFunctionType<>(ReplacedBlockFunction.MAP_CODEC));

    private TTLootTypes() {}

    public static void register(IEventBus modBus) {
        CONDITIONS.register(modBus);
        NUMBER_PROVIDERS.register(modBus);
        FUNCTIONS.register(modBus);
    }
}
