package com.leclowndu93150.thaumaturge.platform.crafting;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.leclowndu93150.thaumaturge.platform.CurrentRegistries;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

/**
 * A recipe serializer written against 1.21: a MapCodec for JSON and a StreamCodec for the network. The defaults
 * answer 1.20.1's fromJson, fromNetwork and toNetwork with them, and record each recipe's id.
 */
public interface PortRecipeSerializer<T extends Recipe<?>> extends RecipeSerializer<T> {
    MapCodec<T> codec();

    StreamCodec<RegistryFriendlyByteBuf, T> streamCodec();

    @Override
    default T fromJson(ResourceLocation id, JsonObject json) {
        T recipe = codec().codec().parse(jsonOps(), json).getOrThrow(false, message -> {});
        return RecipeIds.assign(recipe, id);
    }

    @Override
    default T fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
        return RecipeIds.assign(streamCodec().decode(registryBuffer(buffer)), id);
    }

    @Override
    default void toNetwork(FriendlyByteBuf buffer, T recipe) {
        streamCodec().encode(registryBuffer(buffer), recipe);
    }

    /** Recipes load before the server exists on the first world load, so registries are used only when present. */
    private static DynamicOps<JsonElement> jsonOps() {
        return CurrentRegistries.find()
                .<DynamicOps<JsonElement>>map(registries -> RegistryOps.create(JsonOps.INSTANCE, registries))
                .orElse(JsonOps.INSTANCE);
    }

    private static RegistryFriendlyByteBuf registryBuffer(FriendlyByteBuf buffer) {
        return buffer instanceof RegistryFriendlyByteBuf registryBuffer
                ? registryBuffer
                : new RegistryFriendlyByteBuf(buffer, CurrentRegistries.get());
    }
}
