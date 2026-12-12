package com.leclowndu93150.thaumaturge.platform.world;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.leclowndu93150.thaumaturge.platform.codec.VanillaStreamCodecs;
import com.leclowndu93150.thaumaturge.platform.network.CustomPacketPayload;
import com.leclowndu93150.thaumaturge.platform.network.PacketDistributor;
import com.leclowndu93150.thaumaturge.platform.network.PayloadRegistrar;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.portal.PortalInfo;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.ITeleporter;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import org.jspecify.annotations.Nullable;

/**
 * Entity.setAsInsidePortal and Entity.changeDimension from 1.21. 1.20.1 has only the nether portal's counter, which
 * would send the entity to the nether, so this keeps a counter of its own and follows 1.21's PortalProcessor: one
 * tick of progress for each server tick inside the portal, minus four for each tick outside, and the transition once
 * the portal's time is reached.
 */
public final class Portals {
    private static final ResourceLocation CHANNEL = new ResourceLocation(TTIds.MODID, "portals");
    private static final Map<Entity, Process> PROCESSES = new WeakHashMap<>();

    private Portals() {}

    public static void init(IEventBus gameBus) {
        gameBus.addListener((TickEvent.LevelTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel level) {
                tick(level);
            }
        });
    }

    public static void registerPayload() {
        PayloadRegistrar.forChannel(CHANNEL, "1")
                .playToClient(
                        InsidePortal.TYPE,
                        InsidePortal.STREAM_CODEC,
                        (payload, context) ->
                                context.enqueueWork(() -> context.player().handleInsidePortal(payload.pos())));
    }

    public static void setAsInsidePortal(Entity entity, Portal portal, BlockPos pos) {
        if (entity.level().isClientSide()) {
            return;
        }
        Process process = PROCESSES.get(entity);
        if (process == null || process.portal != portal) {
            process = new Process(portal, pos.immutable());
            PROCESSES.put(entity, process);
        }
        process.entryPos = pos.immutable();
        process.insideThisTick = true;
        if (portal.getLocalTransition() == Portal.Transition.CONFUSION && entity instanceof ServerPlayer player) {
            PacketDistributor.sendToPlayer(player, new InsidePortal(pos.immutable()));
        }
    }

    public static @Nullable Entity changeDimension(Entity entity, DimensionTransition transition) {
        if (entity.level() == transition.newLevel()) {
            if (entity instanceof ServerPlayer player) {
                player.teleportTo(
                        transition.newLevel(),
                        transition.pos().x,
                        transition.pos().y,
                        transition.pos().z,
                        transition.yRot(),
                        transition.xRot());
            } else {
                entity.moveTo(
                        transition.pos().x,
                        transition.pos().y,
                        transition.pos().z,
                        transition.yRot(),
                        transition.xRot());
            }
            entity.setDeltaMovement(transition.speed());
            transition.postDimensionTransition().onTransition(entity);
            return entity;
        }
        return entity.changeDimension(transition.newLevel(), new Teleporter(transition));
    }

    /**
     * ServerPlayer.findRespawnPositionAndUseSpawnBlock from 1.21: the player's bed or anchor if it still works,
     * otherwise the overworld spawn. Without keepInventory a respawn anchor loses a charge, as when dying.
     */
    public static DimensionTransition respawnTransition(
            ServerPlayer player, boolean keepInventory, DimensionTransition.PostDimensionTransition post) {
        ServerLevel respawnLevel = player.server.getLevel(player.getRespawnDimension());
        BlockPos respawnPos = player.getRespawnPosition();
        if (respawnLevel != null && respawnPos != null) {
            Optional<Vec3> spot = Player.findRespawnPositionAndUseSpawnBlock(
                    respawnLevel, respawnPos, player.getRespawnAngle(), player.isRespawnForced(), keepInventory);
            if (spot.isPresent()) {
                return new DimensionTransition(
                        respawnLevel, spot.get(), Vec3.ZERO, player.getRespawnAngle(), 0.0F, post);
            }
        }
        ServerLevel overworld = player.server.overworld();
        Vec3 spawn = Vec3.atBottomCenterOf(overworld.getSharedSpawnPos());
        return new DimensionTransition(overworld, spawn, Vec3.ZERO, overworld.getSharedSpawnAngle(), 0.0F, post);
    }

    private static void tick(ServerLevel level) {
        for (Iterator<Map.Entry<Entity, Process>> it = PROCESSES.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<Entity, Process> entry = it.next();
            Entity entity = entry.getKey();
            Process process = entry.getValue();
            if (entity.level() != level) {
                continue;
            }
            if (entity.isRemoved()) {
                it.remove();
                continue;
            }
            if (!process.insideThisTick) {
                process.time = Math.max(0, process.time - 4);
                if (process.time == 0) {
                    it.remove();
                }
                continue;
            }
            process.insideThisTick = false;
            if (process.time++ < process.portal.getPortalTransitionTime(level, entity)) {
                continue;
            }
            it.remove();
            DimensionTransition transition = process.portal.getPortalDestination(level, entity, process.entryPos);
            if (transition != null) {
                changeDimension(entity, transition);
            }
        }
    }

    private static final class Process {
        private final Portal portal;
        private BlockPos entryPos;
        private int time;
        private boolean insideThisTick;

        private Process(Portal portal, BlockPos entryPos) {
            this.portal = portal;
            this.entryPos = entryPos;
        }
    }

    private record Teleporter(DimensionTransition transition) implements ITeleporter {
        @Override
        public PortalInfo getPortalInfo(
                Entity entity, ServerLevel destWorld, Function<ServerLevel, PortalInfo> defaultPortalInfo) {
            return new PortalInfo(transition.pos(), transition.speed(), transition.yRot(), transition.xRot());
        }

        @Override
        public boolean isVanilla() {
            return false;
        }

        @Override
        public boolean playTeleportSound(ServerPlayer player, ServerLevel sourceWorld, ServerLevel destWorld) {
            return false;
        }

        @Override
        public Entity placeEntity(
                Entity entity,
                ServerLevel currentWorld,
                ServerLevel destWorld,
                float yaw,
                Function<Boolean, Entity> repositionEntity) {
            Entity placed = repositionEntity.apply(false);
            if (placed != null) {
                transition.postDimensionTransition().onTransition(placed);
            }
            return placed;
        }
    }

    /** Tells the client that its player stands in a confusion portal this tick, for the overlay and sound. */
    record InsidePortal(BlockPos pos) implements CustomPacketPayload {
        static final Type<InsidePortal> TYPE = new Type<>(new ResourceLocation(TTIds.MODID, "inside_portal"));
        static final StreamCodec<RegistryFriendlyByteBuf, InsidePortal> STREAM_CODEC =
                StreamCodec.composite(VanillaStreamCodecs.BLOCK_POS, InsidePortal::pos, InsidePortal::new);

        @Override
        public Type<InsidePortal> type() {
            return TYPE;
        }
    }
}
