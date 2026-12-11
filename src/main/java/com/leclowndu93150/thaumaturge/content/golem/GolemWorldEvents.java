package com.leclowndu93150.thaumaturge.content.golem;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.golem.seals.SealEntity;
import com.leclowndu93150.thaumaturge.content.golem.seals.SealHandler;
import com.leclowndu93150.thaumaturge.content.golem.tasks.TaskBoard;
import com.leclowndu93150.thaumaturge.content.world.space.BlocksMovedEvent;
import com.leclowndu93150.thaumaturge.network.ClientboundSealPayload;
import com.leclowndu93150.thaumaturge.platform.network.PacketDistributor;
import com.leclowndu93150.thaumaturge.registry.TTEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.event.level.ChunkWatchEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TTIds.MODID)
public final class GolemWorldEvents {
    private static final int TASK_CLEAR_INTERVAL_TICKS = 20;

    private GolemWorldEvents() {}

    @SubscribeEvent
    public static void onBlocksMoved(BlocksMovedEvent event) {
        SealHandler.carry(event.from(), event.to(), event.moves(), event.rotation());
        if (!event.withinLevel()) {
            return;
        }
        for (EntityThaumaturgeGolem golem : event.from()
                .getEntities(
                        TTEntities.THAUMATURGE_GOLEM.get(),
                        golem -> golem.hasRestriction() && event.moves().containsKey(golem.getRestrictCenter()))) {
            golem.restrictTo(event.moves().get(golem.getRestrictCenter()), (int) golem.getRestrictRadius());
        }
    }

    @SubscribeEvent
    public static void onChunkLoad(ChunkEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel serverLevel && event.getChunk() instanceof LevelChunk chunk) {
            SealHandler.loadChunkSeals(serverLevel, chunk);
        }
    }

    @SubscribeEvent
    public static void onChunkUnload(ChunkEvent.Unload event) {
        if (event.getLevel() instanceof ServerLevel serverLevel && event.getChunk() instanceof LevelChunk chunk) {
            SealHandler.unloadChunkSeals(serverLevel, chunk);
        }
    }

    @SubscribeEvent
    public static void onChunkWatch(ChunkWatchEvent.Watch event) {
        LevelChunk chunk = event.getLevel().getChunk(event.getPos().x, event.getPos().z);
        for (SealEntity seal : SealHandler.getSealsInChunk(chunk)) {
            PacketDistributor.sendToPlayer(event.getPlayer(), ClientboundSealPayload.update(seal));
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!(event.level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (serverLevel.getGameTime() % TASK_CLEAR_INTERVAL_TICKS == 0) {
            TaskBoard.of(serverLevel).sweep(serverLevel);
        }
        SealHandler.tickSealEntities(serverLevel);
    }
}
