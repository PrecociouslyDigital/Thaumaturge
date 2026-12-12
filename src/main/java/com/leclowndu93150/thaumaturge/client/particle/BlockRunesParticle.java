package com.leclowndu93150.thaumaturge.client.particle;

import com.leclowndu93150.thaumaturge.content.particle.BlockRunesParticleOptions;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class BlockRunesParticle extends TTParticle {
    private static final int RUNE_COUNT = 16;
    private static final float QUAD_RADIUS = 0.17F;
    private static final float SIZE_DEVIATION = 0.08F;
    private static final float FACE_OFFSET = -0.505F;
    private static final float HITBOX = 0.01F;
    private static final int EMISSIVE_LIGHT = 0x00F000F0;
    private static final float FADE_IN_PORTION = 0.2F;

    private final Quaternionf faceRotation;
    private final Vector3f faceOffset;

    private BlockRunesParticle(
            ClientLevel level, double x, double y, double z, BlockRunesParticleOptions options, ParticleSheet sheet) {
        super(level, x, y, z, 0.0, 0.0, 0.0, sheet);
        this.rCol = options.r() == 0.0F ? 1.0F : options.r();
        this.gCol = options.g();
        this.bCol = options.b();
        this.gravity = options.gravity();
        this.lifetime = 3 * Math.max(1, options.duration());
        this.alpha = 0.0F;
        this.quadSize = QUAD_RADIUS
                * (options.variant()
                        ? (float) (0.5 + this.random.nextGaussian() * SIZE_DEVIATION)
                        : (float) (1.0 + this.random.nextGaussian() * SIZE_DEVIATION));
        this.setSize(HITBOX, HITBOX);
        frame(this.random.nextInt(RUNE_COUNT));
        this.faceRotation = new Quaternionf().rotateY((float) Math.toRadians(this.random.nextInt(4) * 90.0F));
        float slideX = options.variant() ? 0.0F : this.random.nextFloat() * 0.2F;
        float slideY = -0.3F + this.random.nextFloat() * 0.6F;
        this.faceOffset = this.faceRotation.transform(new Vector3f(-slideY, slideX, FACE_OFFSET));
    }

    @Override
    protected void update() {
        float t = progress();
        this.alpha = 0.5F * (t < FADE_IN_PORTION ? t / FADE_IN_PORTION : 1.0F - t);
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTickTime) {
        Quaternionf rotation = new Quaternionf(this.faceRotation);
        if (this.roll != 0.0F) {
            rotation.rotateZ(Mth.lerp(partialTickTime, this.oRoll, this.roll));
        }
        renderQuad(buffer, camera, rotation, partialTickTime);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return TTParticleLayers.additive(this.sheet);
    }

    private void renderQuad(VertexConsumer buffer, Camera camera, Quaternionf rotation, float partialTickTime) {
        Vector3f[] corners = {
            new Vector3f(-1.0F, -1.0F, 0.0F),
            new Vector3f(-1.0F, 1.0F, 0.0F),
            new Vector3f(1.0F, 1.0F, 0.0F),
            new Vector3f(1.0F, -1.0F, 0.0F)
        };
        float size = getQuadSize(partialTickTime);
        for (Vector3f corner : corners) {
            corner.rotate(rotation).mul(size);
        }
        float u0 = getU0();
        float u1 = getU1();
        float v0 = getV0();
        float v1 = getV1();
        int light = getLightColor(partialTickTime);
        Vec3 cam = camera.getPosition();
        double x = cam.x() - Mth.lerp(partialTickTime, this.xo, this.x) - this.faceOffset.x();
        double y = cam.y() - Mth.lerp(partialTickTime, this.yo, this.y) - this.faceOffset.y();
        double z = cam.z() - Mth.lerp(partialTickTime, this.zo, this.z) - this.faceOffset.z();
        renderVertex(buffer, corners[0], x, y, z, u0, v0, light);
        renderVertex(buffer, corners[1], x, y, z, u0, v1, light);
        renderVertex(buffer, corners[2], x, y, z, u1, v1, light);
        renderVertex(buffer, corners[3], x, y, z, u1, v0, light);
    }

    private void renderVertex(
            VertexConsumer buffer, Vector3f corner, double x, double y, double z, float u, float v, int light) {
        buffer.vertex(x + corner.x(), y + corner.y(), z + corner.z())
                .uv(u, v)
                .color(this.rCol, this.gCol, this.bCol, this.alpha)
                .uv2(light)
                .endVertex();
    }

    @Override
    protected int getLightColor(float partialTick) {
        return EMISSIVE_LIGHT;
    }

    public static final class Provider implements ParticleProvider<BlockRunesParticleOptions> {
        private static final ParticleSheet SHEET = TTParticleSheets.sheet("block_runes");

        @Override
        public Particle createParticle(
                BlockRunesParticleOptions options,
                ClientLevel level,
                double x,
                double y,
                double z,
                double vx,
                double vy,
                double vz) {
            return new BlockRunesParticle(level, x, y, z, options, SHEET);
        }
    }
}
