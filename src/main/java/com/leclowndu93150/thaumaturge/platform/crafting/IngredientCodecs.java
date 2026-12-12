package com.leclowndu93150.thaumaturge.platform.crafting;

import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import net.minecraft.world.item.crafting.Ingredient;

/** Ingredient.CODEC and CODEC_NONEMPTY from 1.21, over 1.20.1's Ingredient.fromJson and toJson. */
public final class IngredientCodecs {
    public static final Codec<Ingredient> CODEC = codec(true);
    public static final Codec<Ingredient> CODEC_NONEMPTY = codec(false);

    private IngredientCodecs() {}

    private static Codec<Ingredient> codec(boolean allowEmpty) {
        return Codec.PASSTHROUGH.comapFlatMap(
                dynamic -> {
                    JsonElement json = dynamic.convert(JsonOps.INSTANCE).getValue();
                    try {
                        return DataResult.success(Ingredient.fromJson(json, allowEmpty));
                    } catch (RuntimeException e) {
                        return DataResult.error(e::getMessage);
                    }
                },
                ingredient -> new Dynamic<>(JsonOps.INSTANCE, ingredient.toJson()));
    }
}
