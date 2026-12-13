package com.leclowndu93150.thaumaturge.platform.loot;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.component.DataComponentMap;
import com.leclowndu93150.thaumaturge.platform.component.DataComponentType;
import com.leclowndu93150.thaumaturge.platform.component.ImplicitComponents;
import com.leclowndu93150.thaumaturge.platform.component.TypedDataComponent;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * CopyComponentsFunction from 1.21, for block entity sources only: copies the components a block entity collects
 * through ImplicitComponents onto the dropped stack. With an include list, only those component types are copied.
 */
public final class CopyComponentsFunction extends LootItemConditionalFunction {
    private static final DeferredRegister<LootItemFunctionType> TYPES =
            DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, TTIds.MODID);
    public static final RegistryObject<LootItemFunctionType> TYPE =
            TYPES.register("copy_components", () -> new LootItemFunctionType(new Serializer()));

    private final List<DataComponentType<?>> include;

    private CopyComponentsFunction(LootItemCondition[] conditions, List<DataComponentType<?>> include) {
        super(conditions);
        this.include = List.copyOf(include);
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
    }

    public static Builder copyComponents(Source source) {
        return new Builder();
    }

    @Override
    public LootItemFunctionType getType() {
        return TYPE.get();
    }

    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return Set.of(LootContextParams.BLOCK_ENTITY);
    }

    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        BlockEntity blockEntity = context.getParamOrNull(LootContextParams.BLOCK_ENTITY);
        if (blockEntity == null) {
            return stack;
        }
        DataComponentMap components = ImplicitComponents.collect(blockEntity);
        for (TypedDataComponent<?> component : components) {
            if (include.isEmpty() || include.contains(component.type())) {
                component.applyTo(stack);
            }
        }
        return stack;
    }

    public enum Source {
        BLOCK_ENTITY
    }

    public static final class Builder extends LootItemConditionalFunction.Builder<Builder> {
        private final List<DataComponentType<?>> include = new ArrayList<>();

        public Builder include(DataComponentType<?> type) {
            include.add(type);
            return this;
        }

        @Override
        protected Builder getThis() {
            return this;
        }

        @Override
        public CopyComponentsFunction build() {
            return new CopyComponentsFunction(getConditions(), include);
        }
    }

    private static final class Serializer extends LootItemConditionalFunction.Serializer<CopyComponentsFunction> {
        @Override
        public void serialize(JsonObject json, CopyComponentsFunction function, JsonSerializationContext context) {
            super.serialize(json, function, context);
            json.addProperty("source", "block_entity");
            if (!function.include.isEmpty()) {
                JsonArray include = new JsonArray();
                function.include.forEach(type -> include.add(type.id().toString()));
                json.add("include", include);
            }
        }

        @Override
        public CopyComponentsFunction deserialize(
                JsonObject json, JsonDeserializationContext context, LootItemCondition[] conditions) {
            List<DataComponentType<?>> include = new ArrayList<>();
            if (json.has("include")) {
                for (JsonElement id : json.getAsJsonArray("include")) {
                    ResourceLocation location = new ResourceLocation(id.getAsString());
                    include.add(DataComponentType.byId(location)
                            .orElseThrow(
                                    () -> new IllegalArgumentException("Unknown data component type " + location)));
                }
            }
            return new CopyComponentsFunction(conditions, include);
        }
    }
}
