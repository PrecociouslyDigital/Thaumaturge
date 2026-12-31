package com.leclowndu93150.thaumaturge.content.spell.action;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.attachment.Attachments;
import com.leclowndu93150.thaumaturge.registry.TTAttachments;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Limits a launched player's fall damage to the drop below the launch point, like a 1.21 wind charge. */
@Mod.EventBusSubscriber(modid = TTIds.MODID)
public record LaunchFall(double launchY, long launchTime) {
    public static final LaunchFall NONE = new LaunchFall(0.0, Long.MIN_VALUE);
    public static final Codec<LaunchFall> CODEC = RecordCodecBuilder.create(i -> i.group(
                    Codec.DOUBLE.fieldOf("launch_y").forGetter(LaunchFall::launchY),
                    Codec.LONG.fieldOf("launch_time").forGetter(LaunchFall::launchTime))
            .apply(i, LaunchFall::new));

    private static final int GRACE_TICKS = 40;

    static void begin(Player player) {
        Attachments.setData(
                player,
                TTAttachments.LAUNCH_FALL,
                new LaunchFall(player.getY(), player.level().getGameTime()));
    }

    static boolean isActive(Player player) {
        return Attachments.hasData(player, TTAttachments.LAUNCH_FALL);
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && isActive(player)) {
            double launchY =
                    Attachments.getData(player, TTAttachments.LAUNCH_FALL).launchY();
            event.setDistance(limitedDistance(event.getDistance(), launchY, player.getY()));
        }
    }

    static float limitedDistance(float distance, double launchY, double landingY) {
        return Math.min(distance, (float) Math.max(0.0, launchY - landingY));
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END
                && event.player instanceof ServerPlayer player
                && isActive(player)
                && isSupported(player)
                && player.level().getGameTime()
                        >= Attachments.getData(player, TTAttachments.LAUNCH_FALL)
                                        .launchTime()
                                + GRACE_TICKS) {
            Attachments.removeData(player, TTAttachments.LAUNCH_FALL);
        }
    }

    private static boolean isSupported(Player player) {
        return player.onGround()
                || player.isInWater()
                || player.onClimbable()
                || player.isFallFlying()
                || player.isSpectator();
    }
}
