package com.leclowndu93150.thaumaturge.compat.jade;

import com.google.gson.JsonParseException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

record JadeBlockDetails(
        ResourceLocation option,
        List<Component> summary,
        List<Component> details,
        Optional<Component> title,
        boolean hideFluid) {
    static final Codec<Component> COMPONENT_CODEC = Codec.STRING.flatXmap(
            JadeBlockDetails::decodeComponent, JadeBlockDetails::encodeComponent);

    private static DataResult<Component> decodeComponent(String json) {
        try {
            Component component = Component.Serializer.fromJson(json);
            return component == null
                    ? DataResult.error(() -> "Invalid component")
                    : DataResult.success(component);
        } catch (JsonParseException e) {
            return DataResult.error(() -> "Invalid component: " + e.getMessage());
        }
    }

    private static DataResult<String> encodeComponent(Component component) {
        try {
            return DataResult.success(Component.Serializer.toStableJson(component));
        } catch (JsonParseException e) {
            return DataResult.error(() -> "Failed to encode component: " + e.getMessage());
        }
    }

    static final Codec<JadeBlockDetails> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    ResourceLocation.CODEC.fieldOf("option").forGetter(JadeBlockDetails::option),
                    COMPONENT_CODEC.listOf().fieldOf("summary").forGetter(JadeBlockDetails::summary),
                    COMPONENT_CODEC.listOf().fieldOf("details").forGetter(JadeBlockDetails::details),
                    COMPONENT_CODEC.optionalFieldOf("title").forGetter(JadeBlockDetails::title),
                    Codec.BOOL.optionalFieldOf("hide_fluid", false).forGetter(JadeBlockDetails::hideFluid))
            .apply(instance, JadeBlockDetails::new));
}
