package com.leclowndu93150.thaumaturge.platform.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;

/** Where an entity goes when it changes level, as in 1.21. Portals.changeDimension carries it out. */
public record DimensionTransition(
        ServerLevel newLevel,
        Vec3 pos,
        Vec3 speed,
        float yRot,
        float xRot,
        boolean missingRespawnBlock,
        PostDimensionTransition postDimensionTransition) {
    public static final PostDimensionTransition DO_NOTHING = entity -> {};
    public static final PostDimensionTransition PLAY_PORTAL_SOUND = DimensionTransition::playPortalSound;
    public static final PostDimensionTransition PLACE_PORTAL_TICKET = DimensionTransition::placePortalTicket;

    public DimensionTransition(
            ServerLevel newLevel, Vec3 pos, Vec3 speed, float yRot, float xRot, PostDimensionTransition post) {
        this(newLevel, pos, speed, yRot, xRot, false, post);
    }

    private static void playPortalSound(Entity entity) {
        entity.level()
                .playSound(
                        null,
                        entity.getX(),
                        entity.getY(),
                        entity.getZ(),
                        SoundEvents.PORTAL_TRAVEL,
                        SoundSource.PLAYERS,
                        1.0F,
                        1.0F);
    }

    private static void placePortalTicket(Entity entity) {
        if (entity.level() instanceof ServerLevel level) {
            BlockPos pos = entity.blockPosition();
            level.getChunkSource().addRegionTicket(TicketType.PORTAL, new ChunkPos(pos), 3, pos);
        }
    }

    @FunctionalInterface
    public interface PostDimensionTransition {
        void onTransition(Entity entity);

        default PostDimensionTransition then(PostDimensionTransition next) {
            return entity -> {
                onTransition(entity);
                next.onTransition(entity);
            };
        }
    }
}
