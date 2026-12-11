package com.leclowndu93150.thaumaturge.platform.world;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/**
 * 1.21 identifies attribute modifiers by ResourceLocation. 1.20.1 uses a UUID and a name. The port derives the UUID
 * from the id, so the same id always gives the same UUID, and stores the id as the name.
 */
public final class AttributeIds {
    private AttributeIds() {}

    public static UUID uuid(ResourceLocation id) {
        return UUID.nameUUIDFromBytes(id.toString().getBytes(StandardCharsets.UTF_8));
    }

    public static AttributeModifier modifier(
            ResourceLocation id, double amount, AttributeModifier.Operation operation) {
        return new AttributeModifier(uuid(id), id.toString(), amount, operation);
    }

    /** The id the port stored as the name. Modifiers from vanilla or other mods get one built from their UUID. */
    public static ResourceLocation id(AttributeModifier modifier) {
        ResourceLocation id = ResourceLocation.tryParse(modifier.getName());
        return id != null && uuid(id).equals(modifier.getId())
                ? id
                : new ResourceLocation("minecraft", "uuid/" + modifier.getId());
    }

    public static boolean is(AttributeModifier modifier, ResourceLocation id) {
        return modifier.getId().equals(uuid(id));
    }
}
