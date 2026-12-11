package com.leclowndu93150.thaumaturge.registry;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.taint.effect.FluxTaintEffect;
import com.leclowndu93150.thaumaturge.content.taint.effect.InfectiousVisExhaustEffect;
import com.leclowndu93150.thaumaturge.content.taint.effect.VisExhaustEffect;
import com.leclowndu93150.thaumaturge.content.warp.effect.BlurredVisionEffect;
import com.leclowndu93150.thaumaturge.content.warp.effect.DeathGazeEffect;
import com.leclowndu93150.thaumaturge.content.warp.effect.SunScornedEffect;
import com.leclowndu93150.thaumaturge.content.warp.effect.ThaumarhiaEffect;
import com.leclowndu93150.thaumaturge.content.warp.effect.UnnaturalHungerEffect;
import com.leclowndu93150.thaumaturge.content.warp.effect.WarpWardEffect;
import com.leclowndu93150.thaumaturge.platform.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.eventbus.api.IEventBus;

public final class TTMobEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, TTIds.MODID);

    public static final MobEffect VIS_EXHAUST =
            MOB_EFFECTS.register("vis_exhaust", VisExhaustEffect::new).value();

    public static final MobEffect INFECTIOUS_VIS_EXHAUST = MOB_EFFECTS
            .register("infectious_vis_exhaust", InfectiousVisExhaustEffect::new)
            .value();

    public static final MobEffect FLUX_TAINT =
            MOB_EFFECTS.register("flux_taint", FluxTaintEffect::new).value();

    public static final MobEffect THAUMARHIA =
            MOB_EFFECTS.register("thaumarhia", ThaumarhiaEffect::new).value();

    public static final MobEffect UNNATURAL_HUNGER =
            MOB_EFFECTS.register("unnatural_hunger", UnnaturalHungerEffect::new).value();

    public static final MobEffect SUN_SCORNED =
            MOB_EFFECTS.register("sun_scorned", SunScornedEffect::new).value();

    public static final MobEffect DEATH_GAZE =
            MOB_EFFECTS.register("death_gaze", DeathGazeEffect::new).value();

    public static final MobEffect BLURRED_VISION =
            MOB_EFFECTS.register("blurred_vision", BlurredVisionEffect::new).value();

    public static final MobEffect WARP_WARD =
            MOB_EFFECTS.register("warp_ward", WarpWardEffect::new).value();

    private TTMobEffects() {}

    public static void register(IEventBus modBus) {
        MOB_EFFECTS.register(modBus);
    }
}
