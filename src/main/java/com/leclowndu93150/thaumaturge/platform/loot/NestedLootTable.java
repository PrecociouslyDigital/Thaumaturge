package com.leclowndu93150.thaumaturge.platform.loot;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.leclowndu93150.thaumaturge.TTIds;
import java.util.function.Consumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryType;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.entries.LootTableReference;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * NestedLootTable from 1.21. A reference becomes vanilla's LootTableReference. An inline table has no 1.20.1 entry,
 * so it is registered as thaumaturge:inline_loot_table.
 */
public final class NestedLootTable extends LootPoolSingletonContainer {
    private static final DeferredRegister<LootPoolEntryType> TYPES =
            DeferredRegister.create(Registries.LOOT_POOL_ENTRY_TYPE, TTIds.MODID);
    public static final RegistryObject<LootPoolEntryType> TYPE =
            TYPES.register("inline_loot_table", () -> new LootPoolEntryType(new Serializer()));

    private final LootTable table;

    private NestedLootTable(
            LootTable table, int weight, int quality, LootItemCondition[] conditions, LootItemFunction[] functions) {
        super(weight, quality, conditions, functions);
        this.table = table;
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
    }

    public static LootPoolSingletonContainer.Builder<?> lootTableReference(ResourceLocation table) {
        return LootTableReference.lootTableReference(table);
    }

    public static LootPoolSingletonContainer.Builder<?> inlineLootTable(LootTable table) {
        return simpleBuilder((weight, quality, conditions, functions) ->
                new NestedLootTable(table, weight, quality, conditions, functions));
    }

    @Override
    public LootPoolEntryType getType() {
        return TYPE.get();
    }

    @Override
    protected void createItemStack(Consumer<ItemStack> output, LootContext context) {
        table.getRandomItemsRaw(context, output);
    }

    private static final class Serializer extends LootPoolSingletonContainer.Serializer<NestedLootTable> {
        @Override
        public void serializeCustom(JsonObject json, NestedLootTable entry, JsonSerializationContext context) {
            super.serializeCustom(json, entry, context);
            json.add("value", context.serialize(entry.table));
        }

        @Override
        protected NestedLootTable deserialize(
                JsonObject json,
                JsonDeserializationContext context,
                int weight,
                int quality,
                LootItemCondition[] conditions,
                LootItemFunction[] functions) {
            LootTable table = GsonHelper.getAsObject(json, "value", context, LootTable.class);
            return new NestedLootTable(table, weight, quality, conditions, functions);
        }
    }
}
