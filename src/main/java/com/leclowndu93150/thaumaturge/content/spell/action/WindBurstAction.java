package com.leclowndu93150.thaumaturge.content.spell.action;

import com.leclowndu93150.thaumaturge.api.spell.affinity.ActionContext;
import com.leclowndu93150.thaumaturge.api.spell.affinity.SpellAction;
import com.leclowndu93150.thaumaturge.api.spell.affinity.SpellActionType;
import com.leclowndu93150.thaumaturge.compat.trickytrials.TrickyTrials;
import com.leclowndu93150.thaumaturge.registry.TTSpellActions;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public record WindBurstAction(float base, float perPower, float max) implements SpellAction {
    private static final double WIND_KNOCKBACK = 1.22;

    public static final MapCodec<WindBurstAction> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                    Codec.FLOAT.optionalFieldOf("base", 1.0F).forGetter(WindBurstAction::base),
                    Codec.FLOAT.optionalFieldOf("per_power", 0.4F).forGetter(WindBurstAction::perPower),
                    Codec.FLOAT.optionalFieldOf("max", 3.0F).forGetter(WindBurstAction::max))
            .apply(i, WindBurstAction::new));

    @Override
    public SpellActionType<?> type() {
        return TTSpellActions.WIND_BURST.get();
    }

    @Override
    public void apply(ActionContext ctx) {
        ServerLevel level = ctx.cast().level();
        Vec3 at = ctx.target().position();
        float radius = Math.min(max, ActionTargets.magnitude(base, perPower, ctx) + ctx.radius());
        double reach = radius * 2.0;
        for (Entity entity :
                level.getEntities((Entity) null, new AABB(at, at).inflate(reach), WindBurstAction::pushable)) {
            Vec3 away = new Vec3(entity.getX(), entity.getEyeY(), entity.getZ()).subtract(at);
            double distance = away.length() / reach;
            if (distance > 1.0 || away.lengthSqr() == 0.0) {
                continue;
            }
            double impact = (1.0 - distance) * Explosion.getSeenPercent(at, entity) * WIND_KNOCKBACK;
            entity.setDeltaMovement(
                    entity.getDeltaMovement().add(away.normalize().scale(impact)));
            entity.hurtMarked = true;
        }
        level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y, at.z, 1, 0.0, 0.0, 0.0, 0.0);
        TrickyTrials.windBurst()
                .ifPresentOrElse(
                        sound -> level.playSound(
                                null, at.x, at.y, at.z, sound, SoundSource.PLAYERS, 4.0F, explosionPitch(level)),
                        () -> level.playSound(
                                null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.5F, 1.5F));
    }

    /** The pitch 1.21 plays an explosion's sound at. */
    private static float explosionPitch(ServerLevel level) {
        return (1.0F + (level.random.nextFloat() - level.random.nextFloat()) * 0.2F) * 0.7F;
    }

    private static boolean pushable(Entity entity) {
        return !entity.ignoreExplosion() && !entity.isSpectator();
    }
}
