package com.leclowndu93150.thaumaturge.content.spell.action;

import com.leclowndu93150.thaumaturge.api.spell.affinity.ActionContext;
import com.leclowndu93150.thaumaturge.api.spell.affinity.SpellAction;
import com.leclowndu93150.thaumaturge.api.spell.affinity.SpellActionType;
import com.leclowndu93150.thaumaturge.registry.TTSpellActions;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public record WindBurstAction(float base, float perPower, float max) implements SpellAction {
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
        level.explode(
                ctx.cast().caster(),
                null,
                null,
                at.x,
                at.y,
                at.z,
                radius,
                false,
                Level.ExplosionInteraction.BLOCK);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, at.x, at.y, at.z, 1, 0.0, 0.0, 0.0, 0.0);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 4.0F, 1.0F);
    }
}
