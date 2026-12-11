package com.leclowndu93150.thaumaturge.platform.attachment;

import com.leclowndu93150.thaumaturge.TTIds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.ChunkWatchEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/** Gives entities, chunks and levels their attachment storage, carries it across respawns and syncs it. */
public final class AttachmentEvents {
    private static final ResourceLocation STORAGE = ResourceLocation.fromNamespaceAndPath(TTIds.MODID, "attachments");

    private AttachmentEvents() {}

    public static void register(IEventBus modBus, IEventBus gameBus) {
        modBus.addListener((RegisterCapabilitiesEvent event) -> event.register(AttachmentStorage.class));
        gameBus.addGenericListener(
                Entity.class,
                (AttachCapabilitiesEvent<Entity> event) ->
                        event.addCapability(STORAGE, new AttachmentStorage(event.getObject())));
        gameBus.addGenericListener(
                LevelChunk.class,
                (AttachCapabilitiesEvent<LevelChunk> event) ->
                        event.addCapability(STORAGE, new AttachmentStorage(event.getObject())));
        gameBus.addGenericListener(
                Level.class,
                (AttachCapabilitiesEvent<Level> event) ->
                        event.addCapability(STORAGE, new AttachmentStorage(event.getObject())));
        gameBus.addListener(AttachmentEvents::onClone);
        gameBus.addListener((PlayerEvent.PlayerLoggedInEvent event) -> syncOwn(event.getEntity()));
        gameBus.addListener((PlayerEvent.PlayerRespawnEvent event) -> syncOwn(event.getEntity()));
        gameBus.addListener((PlayerEvent.PlayerChangedDimensionEvent event) -> syncOwn(event.getEntity()));
        gameBus.addListener((PlayerEvent.StartTracking event) -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                AttachmentSync.sendAll(event.getTarget(), player);
            }
        });
        gameBus.addListener(
                (ChunkWatchEvent.Watch event) -> AttachmentSync.sendAll(event.getChunk(), event.getPlayer()));
    }

    private static void onClone(PlayerEvent.Clone event) {
        event.getOriginal().reviveCaps();
        Attachments.storage(event.getEntity()).copyFrom(Attachments.storage(event.getOriginal()), event.isWasDeath());
        event.getOriginal().invalidateCaps();
    }

    private static void syncOwn(Entity entity) {
        if (entity instanceof ServerPlayer player) {
            AttachmentSync.sendAll(player, player);
            AttachmentSync.sendAll(player.level(), player);
        }
    }
}
