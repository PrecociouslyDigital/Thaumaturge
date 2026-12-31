package com.leclowndu93150.thaumaturge.client.warding;

import com.leclowndu93150.thaumaturge.client.render.TTShaders;
import com.leclowndu93150.thaumaturge.platform.client.RenderStateShards;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.inventory.InventoryMenu;

public final class WardRenderType {
    private static final int BUFFER_SIZE = 1536;
    private static final RenderStateShard.ShaderStateShard SHADER =
            new RenderStateShard.ShaderStateShard(TTShaders::wardAdd);
    private static final RenderStateShard.TextureStateShard BLOCK_ATLAS =
            new RenderStateShard.TextureStateShard(InventoryMenu.BLOCK_ATLAS, false, false);

    public static final RenderType ADDITIVE = RenderType.create(
            "thaumaturge_ward_runes",
            DefaultVertexFormat.POSITION_TEX_COLOR,
            VertexFormat.Mode.QUADS,
            BUFFER_SIZE,
            false,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(SHADER)
                    .setTextureState(BLOCK_ATLAS)
                    .setTransparencyState(RenderStateShards.LIGHTNING_TRANSPARENCY)
                    .setDepthTestState(RenderStateShards.LEQUAL_DEPTH_TEST)
                    .setWriteMaskState(RenderStateShards.COLOR_WRITE)
                    .setCullState(RenderStateShards.NO_CULL)
                    .createCompositeState(false));

    private WardRenderType() {}
}
