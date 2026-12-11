package com.leclowndu93150.thaumaturge.platform.client;

import net.minecraft.client.renderer.RenderStateShard;

/** RenderStateShard's constants, which 1.20.1 declares protected and NeoForge 1.21 makes public. */
public final class RenderStateShards extends RenderStateShard {
    public static final RenderStateShard.TransparencyStateShard NO_TRANSPARENCY = RenderStateShard.NO_TRANSPARENCY;
    public static final RenderStateShard.TransparencyStateShard ADDITIVE_TRANSPARENCY =
            RenderStateShard.ADDITIVE_TRANSPARENCY;
    public static final RenderStateShard.TransparencyStateShard LIGHTNING_TRANSPARENCY =
            RenderStateShard.LIGHTNING_TRANSPARENCY;
    public static final RenderStateShard.TransparencyStateShard GLINT_TRANSPARENCY =
            RenderStateShard.GLINT_TRANSPARENCY;
    public static final RenderStateShard.TransparencyStateShard CRUMBLING_TRANSPARENCY =
            RenderStateShard.CRUMBLING_TRANSPARENCY;
    public static final RenderStateShard.TransparencyStateShard TRANSLUCENT_TRANSPARENCY =
            RenderStateShard.TRANSLUCENT_TRANSPARENCY;
    public static final RenderStateShard.ShaderStateShard NO_SHADER = RenderStateShard.NO_SHADER;
    public static final RenderStateShard.ShaderStateShard POSITION_COLOR_LIGHTMAP_SHADER =
            RenderStateShard.POSITION_COLOR_LIGHTMAP_SHADER;
    public static final RenderStateShard.ShaderStateShard POSITION_SHADER = RenderStateShard.POSITION_SHADER;
    public static final RenderStateShard.ShaderStateShard POSITION_COLOR_TEX_SHADER =
            RenderStateShard.POSITION_COLOR_TEX_SHADER;
    public static final RenderStateShard.ShaderStateShard POSITION_TEX_SHADER = RenderStateShard.POSITION_TEX_SHADER;
    public static final RenderStateShard.ShaderStateShard POSITION_COLOR_TEX_LIGHTMAP_SHADER =
            RenderStateShard.POSITION_COLOR_TEX_LIGHTMAP_SHADER;
    public static final RenderStateShard.ShaderStateShard POSITION_COLOR_SHADER =
            RenderStateShard.POSITION_COLOR_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_SOLID_SHADER =
            RenderStateShard.RENDERTYPE_SOLID_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_CUTOUT_MIPPED_SHADER =
            RenderStateShard.RENDERTYPE_CUTOUT_MIPPED_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_CUTOUT_SHADER =
            RenderStateShard.RENDERTYPE_CUTOUT_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_TRANSLUCENT_SHADER =
            RenderStateShard.RENDERTYPE_TRANSLUCENT_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_TRANSLUCENT_MOVING_BLOCK_SHADER =
            RenderStateShard.RENDERTYPE_TRANSLUCENT_MOVING_BLOCK_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_TRANSLUCENT_NO_CRUMBLING_SHADER =
            RenderStateShard.RENDERTYPE_TRANSLUCENT_NO_CRUMBLING_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_ARMOR_CUTOUT_NO_CULL_SHADER =
            RenderStateShard.RENDERTYPE_ARMOR_CUTOUT_NO_CULL_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_SOLID_SHADER =
            RenderStateShard.RENDERTYPE_ENTITY_SOLID_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_CUTOUT_SHADER =
            RenderStateShard.RENDERTYPE_ENTITY_CUTOUT_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_CUTOUT_NO_CULL_SHADER =
            RenderStateShard.RENDERTYPE_ENTITY_CUTOUT_NO_CULL_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_CUTOUT_NO_CULL_Z_OFFSET_SHADER =
            RenderStateShard.RENDERTYPE_ENTITY_CUTOUT_NO_CULL_Z_OFFSET_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_ITEM_ENTITY_TRANSLUCENT_CULL_SHADER =
            RenderStateShard.RENDERTYPE_ITEM_ENTITY_TRANSLUCENT_CULL_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_TRANSLUCENT_CULL_SHADER =
            RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_CULL_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_TRANSLUCENT_SHADER =
            RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER =
            RenderStateShard.RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_SMOOTH_CUTOUT_SHADER =
            RenderStateShard.RENDERTYPE_ENTITY_SMOOTH_CUTOUT_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_BEACON_BEAM_SHADER =
            RenderStateShard.RENDERTYPE_BEACON_BEAM_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_DECAL_SHADER =
            RenderStateShard.RENDERTYPE_ENTITY_DECAL_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_NO_OUTLINE_SHADER =
            RenderStateShard.RENDERTYPE_ENTITY_NO_OUTLINE_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_SHADOW_SHADER =
            RenderStateShard.RENDERTYPE_ENTITY_SHADOW_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_ALPHA_SHADER =
            RenderStateShard.RENDERTYPE_ENTITY_ALPHA_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_EYES_SHADER =
            RenderStateShard.RENDERTYPE_EYES_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_ENERGY_SWIRL_SHADER =
            RenderStateShard.RENDERTYPE_ENERGY_SWIRL_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_LEASH_SHADER =
            RenderStateShard.RENDERTYPE_LEASH_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_WATER_MASK_SHADER =
            RenderStateShard.RENDERTYPE_WATER_MASK_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_OUTLINE_SHADER =
            RenderStateShard.RENDERTYPE_OUTLINE_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_ARMOR_GLINT_SHADER =
            RenderStateShard.RENDERTYPE_ARMOR_GLINT_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_ARMOR_ENTITY_GLINT_SHADER =
            RenderStateShard.RENDERTYPE_ARMOR_ENTITY_GLINT_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_GLINT_TRANSLUCENT_SHADER =
            RenderStateShard.RENDERTYPE_GLINT_TRANSLUCENT_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_GLINT_SHADER =
            RenderStateShard.RENDERTYPE_GLINT_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_GLINT_DIRECT_SHADER =
            RenderStateShard.RENDERTYPE_GLINT_DIRECT_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_GLINT_SHADER =
            RenderStateShard.RENDERTYPE_ENTITY_GLINT_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_ENTITY_GLINT_DIRECT_SHADER =
            RenderStateShard.RENDERTYPE_ENTITY_GLINT_DIRECT_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_CRUMBLING_SHADER =
            RenderStateShard.RENDERTYPE_CRUMBLING_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_TEXT_SHADER =
            RenderStateShard.RENDERTYPE_TEXT_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_TEXT_BACKGROUND_SHADER =
            RenderStateShard.RENDERTYPE_TEXT_BACKGROUND_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_TEXT_INTENSITY_SHADER =
            RenderStateShard.RENDERTYPE_TEXT_INTENSITY_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_TEXT_SEE_THROUGH_SHADER =
            RenderStateShard.RENDERTYPE_TEXT_SEE_THROUGH_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_TEXT_BACKGROUND_SEE_THROUGH_SHADER =
            RenderStateShard.RENDERTYPE_TEXT_BACKGROUND_SEE_THROUGH_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_TEXT_INTENSITY_SEE_THROUGH_SHADER =
            RenderStateShard.RENDERTYPE_TEXT_INTENSITY_SEE_THROUGH_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_LIGHTNING_SHADER =
            RenderStateShard.RENDERTYPE_LIGHTNING_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_TRIPWIRE_SHADER =
            RenderStateShard.RENDERTYPE_TRIPWIRE_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_END_PORTAL_SHADER =
            RenderStateShard.RENDERTYPE_END_PORTAL_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_END_GATEWAY_SHADER =
            RenderStateShard.RENDERTYPE_END_GATEWAY_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_LINES_SHADER =
            RenderStateShard.RENDERTYPE_LINES_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_GUI_SHADER =
            RenderStateShard.RENDERTYPE_GUI_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_GUI_OVERLAY_SHADER =
            RenderStateShard.RENDERTYPE_GUI_OVERLAY_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_GUI_TEXT_HIGHLIGHT_SHADER =
            RenderStateShard.RENDERTYPE_GUI_TEXT_HIGHLIGHT_SHADER;
    public static final RenderStateShard.ShaderStateShard RENDERTYPE_GUI_GHOST_RECIPE_OVERLAY_SHADER =
            RenderStateShard.RENDERTYPE_GUI_GHOST_RECIPE_OVERLAY_SHADER;
    public static final RenderStateShard.TextureStateShard BLOCK_SHEET_MIPPED = RenderStateShard.BLOCK_SHEET_MIPPED;
    public static final RenderStateShard.TextureStateShard BLOCK_SHEET = RenderStateShard.BLOCK_SHEET;
    public static final RenderStateShard.EmptyTextureStateShard NO_TEXTURE = RenderStateShard.NO_TEXTURE;
    public static final RenderStateShard.TexturingStateShard DEFAULT_TEXTURING = RenderStateShard.DEFAULT_TEXTURING;
    public static final RenderStateShard.TexturingStateShard GLINT_TEXTURING = RenderStateShard.GLINT_TEXTURING;
    public static final RenderStateShard.TexturingStateShard ENTITY_GLINT_TEXTURING =
            RenderStateShard.ENTITY_GLINT_TEXTURING;
    public static final RenderStateShard.LightmapStateShard LIGHTMAP = RenderStateShard.LIGHTMAP;
    public static final RenderStateShard.LightmapStateShard NO_LIGHTMAP = RenderStateShard.NO_LIGHTMAP;
    public static final RenderStateShard.OverlayStateShard OVERLAY = RenderStateShard.OVERLAY;
    public static final RenderStateShard.OverlayStateShard NO_OVERLAY = RenderStateShard.NO_OVERLAY;
    public static final RenderStateShard.CullStateShard CULL = RenderStateShard.CULL;
    public static final RenderStateShard.CullStateShard NO_CULL = RenderStateShard.NO_CULL;
    public static final RenderStateShard.DepthTestStateShard NO_DEPTH_TEST = RenderStateShard.NO_DEPTH_TEST;
    public static final RenderStateShard.DepthTestStateShard EQUAL_DEPTH_TEST = RenderStateShard.EQUAL_DEPTH_TEST;
    public static final RenderStateShard.DepthTestStateShard LEQUAL_DEPTH_TEST = RenderStateShard.LEQUAL_DEPTH_TEST;
    public static final RenderStateShard.DepthTestStateShard GREATER_DEPTH_TEST = RenderStateShard.GREATER_DEPTH_TEST;
    public static final RenderStateShard.WriteMaskStateShard COLOR_DEPTH_WRITE = RenderStateShard.COLOR_DEPTH_WRITE;
    public static final RenderStateShard.WriteMaskStateShard COLOR_WRITE = RenderStateShard.COLOR_WRITE;
    public static final RenderStateShard.WriteMaskStateShard DEPTH_WRITE = RenderStateShard.DEPTH_WRITE;
    public static final RenderStateShard.LayeringStateShard NO_LAYERING = RenderStateShard.NO_LAYERING;
    public static final RenderStateShard.LayeringStateShard POLYGON_OFFSET_LAYERING =
            RenderStateShard.POLYGON_OFFSET_LAYERING;
    public static final RenderStateShard.LayeringStateShard VIEW_OFFSET_Z_LAYERING =
            RenderStateShard.VIEW_OFFSET_Z_LAYERING;
    public static final RenderStateShard.OutputStateShard MAIN_TARGET = RenderStateShard.MAIN_TARGET;
    public static final RenderStateShard.OutputStateShard OUTLINE_TARGET = RenderStateShard.OUTLINE_TARGET;
    public static final RenderStateShard.OutputStateShard TRANSLUCENT_TARGET = RenderStateShard.TRANSLUCENT_TARGET;
    public static final RenderStateShard.OutputStateShard PARTICLES_TARGET = RenderStateShard.PARTICLES_TARGET;
    public static final RenderStateShard.OutputStateShard WEATHER_TARGET = RenderStateShard.WEATHER_TARGET;
    public static final RenderStateShard.OutputStateShard CLOUDS_TARGET = RenderStateShard.CLOUDS_TARGET;
    public static final RenderStateShard.OutputStateShard ITEM_ENTITY_TARGET = RenderStateShard.ITEM_ENTITY_TARGET;
    public static final RenderStateShard.LineStateShard DEFAULT_LINE = RenderStateShard.DEFAULT_LINE;
    public static final RenderStateShard.ColorLogicStateShard NO_COLOR_LOGIC = RenderStateShard.NO_COLOR_LOGIC;
    public static final RenderStateShard.ColorLogicStateShard OR_REVERSE_COLOR_LOGIC =
            RenderStateShard.OR_REVERSE_COLOR_LOGIC;

    private RenderStateShards() {
        super("thaumaturge_render_state_shards", () -> {}, () -> {});
    }
}
