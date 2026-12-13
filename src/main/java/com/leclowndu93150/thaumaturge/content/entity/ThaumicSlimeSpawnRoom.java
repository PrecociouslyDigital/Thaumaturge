package com.leclowndu93150.thaumaturge.content.entity;

import com.leclowndu93150.thaumaturge.TTIds;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Spawners and natural spawning place a thaumic slime only where a size-4 slime fits. 1.21 asks for that room through
 * spawnDimensionsScale, which 1.20.1 entity types lack.
 */
@Mod.EventBusSubscriber(modid = TTIds.MODID)
public final class ThaumicSlimeSpawnRoom {
    static final float SPAWN_DIMENSIONS_SCALE = 4.0F;

    private ThaumicSlimeSpawnRoom() {}

    @SubscribeEvent
    public static void onPositionCheck(MobSpawnEvent.PositionCheck event) {
        if (event.getEntity() instanceof ThaumicSlime slime && !event.getLevel().noCollision(spawnBox(slime))) {
            event.setResult(Event.Result.DENY);
        }
    }

    static AABB spawnBox(Entity entity) {
        return entity.getType()
                .getDimensions()
                .scale(SPAWN_DIMENSIONS_SCALE)
                .makeBoundingBox(entity.getX(), entity.getY(), entity.getZ());
    }
}
