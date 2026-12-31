package com.leclowndu93150.thaumaturge.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ThaumaturgeClientConfig {
    public static final String DONATOR_CAPE_KEY = "donator_cape";

    public static final ForgeConfigSpec SPEC;

    private static final ForgeConfigSpec.BooleanValue SHOW_ASPECTS_BY_DEFAULT;
    private static final ForgeConfigSpec.BooleanValue SHOW_ASPECT_MEANINGS;
    private static final ForgeConfigSpec.BooleanValue LARGE_TAG_TEXT;
    private static final ForgeConfigSpec.BooleanValue DIAL_BOTTOM;
    private static final ForgeConfigSpec.BooleanValue ELDRITCH_GUARDIAN_FOG;
    private static final ForgeConfigSpec.BooleanValue WARP_MIST_FOG;
    private static final ForgeConfigSpec.BooleanValue TAINT_ENVIRONMENT_FOG;
    private static final ForgeConfigSpec.BooleanValue TAINTED_LANDS_WATER_FOG;
    private static final ForgeConfigSpec.BooleanValue FLUX_GOO_FOG;
    private static final ForgeConfigSpec.BooleanValue OUTER_LANDS_FOG;

    private static final ForgeConfigSpec.BooleanValue DONATOR_CAPE;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        SHOW_ASPECTS_BY_DEFAULT = builder.comment(
                        "When true, item aspects render on tooltips by default and Shift hides them. When false, Shift reveals them.")
                .define("tooltip.show_aspects_by_default", false);

        SHOW_ASPECT_MEANINGS = builder.comment(
                        "Show what an aspect means after its name in tooltips, for example Aer (Air).")
                .define("tooltip.show_aspect_meanings", true);

        LARGE_TAG_TEXT = builder.comment(
                        "When true, aspect tag amount and bonus counters render at full font size. When false, they render half-scale to fit narrow GUIs.")
                .define("graphics.large_tag_text", false);

        DIAL_BOTTOM = builder.comment(
                        "When true, the caster vis dial renders at the bottom left of the screen instead of the top left.")
                .define("hud.dial_bottom", false);

        ELDRITCH_GUARDIAN_FOG = builder.comment("Show the short mist caused by nearby Eldritch Guardians.")
                .define("graphics.eldritch_guardian_fog", true);
        WARP_MIST_FOG = builder.comment("Show the mist caused by Warp events.").define("graphics.warp_mist_fog", true);
        TAINT_ENVIRONMENT_FOG = builder.comment("Show dense fog in heavily tainted areas.")
                .define("graphics.taint_environment_fog", true);
        TAINTED_LANDS_WATER_FOG = builder.comment("Show the purple underwater fog in Tainted Lands.")
                .define("graphics.tainted_lands_water_fog", true);
        FLUX_GOO_FOG = builder.comment("Show the pink fog while submerged in Flux Goo.")
                .define("graphics.flux_goo_fog", true);
        OUTER_LANDS_FOG =
                builder.comment("Show the dark fog in the Outer Lands.").define("graphics.outer_lands_fog", true);

        DONATOR_CAPE = builder.comment(
                        "Donators only: shows your Thaumaturge cape. While it is on, every player on the server sees it.")
                .define(DONATOR_CAPE_KEY, true);

        SPEC = builder.build();
    }

    private ThaumaturgeClientConfig() {}

    public static boolean showAspectsByDefault() {
        return SHOW_ASPECTS_BY_DEFAULT.get();
    }

    public static boolean showAspectMeanings() {
        return SHOW_ASPECT_MEANINGS.get();
    }

    public static boolean largeTagText() {
        return LARGE_TAG_TEXT.get();
    }

    public static boolean dialBottom() {
        return DIAL_BOTTOM.get();
    }

    public static boolean eldritchGuardianFog() {
        return ELDRITCH_GUARDIAN_FOG.get();
    }

    public static boolean warpMistFog() {
        return WARP_MIST_FOG.get();
    }

    public static boolean taintEnvironmentFog() {
        return TAINT_ENVIRONMENT_FOG.get();
    }

    public static boolean taintedLandsWaterFog() {
        return TAINTED_LANDS_WATER_FOG.get();
    }

    public static boolean fluxGooFog() {
        return FLUX_GOO_FOG.get();
    }

    public static boolean outerLandsFog() {
        return OUTER_LANDS_FOG.get();
    }

    public static boolean donatorCape() {
        return DONATOR_CAPE.get();
    }
}
