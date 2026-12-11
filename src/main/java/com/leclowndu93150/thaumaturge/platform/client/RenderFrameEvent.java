package com.leclowndu93150.thaumaturge.platform.client;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.IEventBus;

/** Fired on the game bus before and after each rendered frame, from Forge's RenderTickEvent. */
public abstract class RenderFrameEvent extends Event {
    private final float partialTick;

    protected RenderFrameEvent(float partialTick) {
        this.partialTick = partialTick;
    }

    public float getPartialTick() {
        return partialTick;
    }

    public static void init(IEventBus gameBus) {
        gameBus.addListener((TickEvent.RenderTickEvent event) -> MinecraftForge.EVENT_BUS.post(
                event.phase == TickEvent.Phase.START ? new Pre(event.renderTickTime) : new Post(event.renderTickTime)));
    }

    public static class Pre extends RenderFrameEvent {
        public Pre(float partialTick) {
            super(partialTick);
        }
    }

    public static class Post extends RenderFrameEvent {
        public Post(float partialTick) {
            super(partialTick);
        }
    }
}
