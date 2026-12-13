package com.leclowndu93150.thaumaturge.platform.data;

import java.util.List;
import java.util.Map;

/** ItemModelGenerators.TrimModelData, which 1.20.1 keeps package-private, with vanilla's trim materials. */
public record TrimModelData(String name, float itemModelIndex, Map<Object, String> overrideArmorMaterials) {
    public static final List<TrimModelData> VANILLA = List.of(
            new TrimModelData("quartz", 0.1F, Map.of()),
            new TrimModelData("iron", 0.2F, Map.of()),
            new TrimModelData("netherite", 0.3F, Map.of()),
            new TrimModelData("redstone", 0.4F, Map.of()),
            new TrimModelData("copper", 0.5F, Map.of()),
            new TrimModelData("gold", 0.6F, Map.of()),
            new TrimModelData("emerald", 0.7F, Map.of()),
            new TrimModelData("diamond", 0.8F, Map.of()),
            new TrimModelData("lapis", 0.9F, Map.of()),
            new TrimModelData("amethyst", 1.0F, Map.of()));
}
