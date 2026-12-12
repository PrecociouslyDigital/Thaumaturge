package com.leclowndu93150.thaumaturge.platform.data;

import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;

/** AdvancementHolder from 1.21 for datagen: an advancement id with the builder that writes its JSON. */
public record AdvancementHolder(ResourceLocation id, Advancement.Builder builder) {
    public static AdvancementHolder of(Advancement.Builder builder, ResourceLocation id) {
        return new AdvancementHolder(id, builder);
    }
}
