package com.leclowndu93150.thaumaturge.platform.event;

import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.eventbus.api.Cancelable;

/**
 * Fired on the game bus around every entity's tick on both sides, as NeoForge does. Forge 47 has only
 * LivingTickEvent. The platform level mixins call {@link #around}.
 */
public abstract class EntityTickEvent extends EntityEvent {
    protected EntityTickEvent(Entity entity) {
        super(entity);
    }

    public static void around(Entity entity, Runnable tick) {
        if (MinecraftForge.EVENT_BUS.post(new Pre(entity))) {
            return;
        }
        tick.run();
        MinecraftForge.EVENT_BUS.post(new Post(entity));
    }

    @Cancelable
    public static class Pre extends EntityTickEvent {
        public Pre(Entity entity) {
            super(entity);
        }
    }

    public static class Post extends EntityTickEvent {
        public Post(Entity entity) {
            super(entity);
        }
    }
}
