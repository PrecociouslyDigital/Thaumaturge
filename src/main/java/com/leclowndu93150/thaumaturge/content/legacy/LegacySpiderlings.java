package com.leclowndu93150.thaumaturge.content.legacy;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.attachment.Attachments;
import com.leclowndu93150.thaumaturge.registry.TTAttachments;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 1.21 shrinks a migrated tainted spiderling to 0.4 with the SCALE attribute, which 1.20.1 lacks. The port scales the
 * spider's dimensions here and its model in LegacySpiderlingRenderScale.
 */
@Mod.EventBusSubscriber(modid = TTIds.MODID)
public final class LegacySpiderlings {
    public static final float SCALE = 0.4F;

    private LegacySpiderlings() {}

    public static boolean isSpiderling(Entity entity) {
        return entity.getType() == EntityType.SPIDER
                && Attachments.canHold(entity)
                && Attachments.getData(entity, TTAttachments.LEGACY_TAINT_SPIDERLING);
    }

    @SubscribeEvent
    public static void onSize(EntityEvent.Size event) {
        if (isSpiderling(event.getEntity())) {
            event.setNewSize(event.getNewSize().scale(SCALE), true);
        }
    }

    /** The flag loads, or is set during migration, after the spider computed its size. */
    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (isSpiderling(event.getEntity())) {
            event.getEntity().refreshDimensions();
        }
    }
}
