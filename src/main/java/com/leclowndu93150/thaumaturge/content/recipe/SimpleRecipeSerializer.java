package com.leclowndu93150.thaumaturge.content.recipe;

import com.google.gson.JsonObject;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

public final class SimpleRecipeSerializer<T extends Recipe<?>> implements RecipeSerializer<T> {
    private final MapCodec<T> codec;
    private final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec;

    public SimpleRecipeSerializer(MapCodec<T> codec, StreamCodec<RegistryFriendlyByteBuf, T> streamCodec) {
        this.codec = codec;
        this.streamCodec = streamCodec;
    }

    @Override
    public T fromJson(ResourceLocation id, JsonObject json) {
        return this.codec.codec().parse(JsonOps.INSTANCE, json).result().orElseThrow();
    }

    @Override
    public T fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
        return this.streamCodec.decode(new RegistryFriendlyByteBuf(buf, RegistryAccess.EMPTY));
    }

    @Override
    public void toNetwork(FriendlyByteBuf buf, T recipe) {
        this.streamCodec.encode(new RegistryFriendlyByteBuf(buf, RegistryAccess.EMPTY), recipe);
    }
}
