package com.leclowndu93150.thaumaturge.platform.world;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/**
 * EntityType.Builder.eyeHeight from 1.21. 1.20.1 derives the eye height from the hitbox. The builder records the
 * height, EntityTypeBuilderMixin hands it to the built type, and EntityEvent.Size applies it, scaled with the
 * hitbox as 1.21 scales it for babies.
 */
public final class EyeHeights {
    private static final Map<EntityType.Builder<?>, Float> PENDING = new WeakHashMap<>();
    private static final Map<EntityType<?>, Float> HEIGHTS = new WeakHashMap<>();

    private EyeHeights() {}

    public static <T extends net.minecraft.world.entity.Entity> EntityType.Builder<T> set(
            EntityType.Builder<T> builder, float height) {
        PENDING.put(builder, height);
        return builder;
    }

    public static void bind(EntityType.Builder<?> builder, EntityType<?> type) {
        Float height = PENDING.remove(builder);
        if (height != null) {
            HEIGHTS.put(type, height);
        }
    }

    public static void init(IEventBus gameBus) {
        gameBus.addListener((EntityEvent.Size event) -> {
            EntityType<?> type = event.getEntity().getType();
            Float height = HEIGHTS.get(type);
            if (height != null) {
                float scale = event.getNewSize().height / type.getDimensions().height;
                event.setNewEyeHeight(height * scale);
            }
        });
    }
}
