package com.leclowndu93150.thaumaturge.content.eldritch.portal;

import com.leclowndu93150.thaumaturge.config.ThaumaturgeServerConfig;
import com.leclowndu93150.thaumaturge.content.world.space.LevelSpaces;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

final class ReturnPointFinder {
    private static final int RING_RADIUS = 4;
    private static final int RING_HEIGHT = 3;

    private ReturnPointFinder() {}

    static LabyrinthTransit.Transition find(
            ServerPlayer player,
            ServerLevel level,
            BlockPos anchor,
            BlockPos worldAnchor,
            Consumer<Entity> post) {
        var frame = LevelSpaces.frameOf(level, anchor);
        Optional<Vec3> landing = Optional.empty();
        if (!frame.isWorld()) {
            landing = SafeSpot.near(
                            level,
                            anchor,
                            RING_RADIUS,
                            RING_HEIGHT,
                            pos -> frame.equals(LevelSpaces.frameOf(level, pos))
                                    && LevelSpaces.loadedChunk(level, pos) != null)
                    .map(pos -> frame.toWorld(Vec3.atBottomCenterOf(pos)));
        }
        if (landing.isEmpty() && !LevelSpaces.isPlot(level, worldAnchor)) {
            level.getChunkAt(worldAnchor);
            landing = SafeSpot.near(level, worldAnchor, RING_RADIUS, RING_HEIGHT)
                    .or(() -> surface(level, worldAnchor, ThaumaturgeServerConfig.LABYRINTH.returnSearchRadius.get()))
                    .map(Vec3::atBottomCenterOf);
        }
        if (landing.isPresent()) {
            return new LabyrinthTransit.Transition(level, landing.get(), Vec3.ZERO, player.getYRot(), player.getXRot(), post);
        }
        return respawn(player, post);
    }

    private static LabyrinthTransit.Transition respawn(ServerPlayer player, Consumer<Entity> post) {
        MinecraftServer server = player.server;
        ServerLevel respawnLevel = server.getLevel(player.getRespawnDimension());
        if (respawnLevel == null) {
            respawnLevel = server.overworld();
        }
        Optional<Vec3> position = Optional.empty();
        BlockPos respawnPos = player.getRespawnPosition();
        if (respawnPos != null) {
            position = Player.findRespawnPositionAndUseSpawnBlock(
                    respawnLevel, respawnPos, player.getRespawnAngle(), player.isRespawnForced(), true);
        }
        if (position.isEmpty()) {
            respawnLevel = server.overworld();
            return new LabyrinthTransit.Transition(
                    respawnLevel,
                    Vec3.atBottomCenterOf(respawnLevel.getSharedSpawnPos()),
                    Vec3.ZERO,
                    respawnLevel.getSharedSpawnAngle(),
                    0.0F,
                    post);
        }
        return new LabyrinthTransit.Transition(
                respawnLevel, position.get(), Vec3.ZERO, player.getRespawnAngle(), 0.0F, post);
    }

    private static Optional<BlockPos> surface(ServerLevel level, BlockPos center, int maxRadius) {
        for (int radius = 0; radius <= maxRadius; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != radius) {
                        continue;
                    }
                    Optional<BlockPos> spot = SafeSpot.surface(level, center.getX() + dx, center.getZ() + dz);
                    if (spot.isPresent()) {
                        return spot;
                    }
                }
            }
        }
        return Optional.empty();
    }
}
