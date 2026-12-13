package com.leclowndu93150.thaumaturge.client.entity;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.legacy.LegacySpiderlings;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Draws a legacy tainted spiderling at its 1.21 scale. The pose pushed before rendering is popped after it. */
@Mod.EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT)
public final class LegacySpiderlingRenderScale {
    private LegacySpiderlingRenderScale() {}

    /** Lowest priority, so no later listener can cancel the render and leave the pose pushed. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRenderPre(RenderLivingEvent.Pre<?, ?> event) {
        if (LegacySpiderlings.isSpiderling(event.getEntity())) {
            event.getPoseStack().pushPose();
            event.getPoseStack().scale(LegacySpiderlings.SCALE, LegacySpiderlings.SCALE, LegacySpiderlings.SCALE);
        }
    }

    @SubscribeEvent
    public static void onRenderPost(RenderLivingEvent.Post<?, ?> event) {
        if (LegacySpiderlings.isSpiderling(event.getEntity())) {
            event.getPoseStack().popPose();
        }
    }
}
