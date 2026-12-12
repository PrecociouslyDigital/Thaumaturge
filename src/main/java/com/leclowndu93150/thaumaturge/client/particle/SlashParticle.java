package com.leclowndu93150.thaumaturge.client.particle;

import com.leclowndu93150.thaumaturge.content.particle.SlashParticleOptions;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class SlashParticle extends TTParticle {
    private static final float START_SIZE = 0.05F;
    private static final float END_SIZE = 0.15F;
    private static final float DEG_TO_RAD = (float) (Math.PI / 180.0);

    private final Quaternionf tilt;

    private SlashParticle(
            ClientLevel level,
            double x,
            double y,
            double z,
            double vx,
            double vy,
            double vz,
            SlashParticleOptions options,
            ParticleSheet sheet) {
        super(level, x, y, z, vx, vy, vz, sheet);
        this.lifetime = Math.max(1, options.duration());
        this.quadSize = START_SIZE;
        this.roll = options.roll();
        this.oRoll = options.roll();
        float yaw = options.yaw() * DEG_TO_RAD;
        float pitch = options.pitch() * DEG_TO_RAD;
        this.tilt = new Quaternionf().rotationYXZ(-yaw, pitch, 0.0F);
        frameByProgress();
    }

    @Override
    protected void update() {
        float t = progress();
        this.alpha = Keyframes.sample(t, 0.0F, 0.5F, 0.3F, 0.2F, 0.1F, 0.0F);
        this.quadSize = Keyframes.sample(t, START_SIZE, END_SIZE);
        frameByProgress();
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTick) {
        Quaternionf rotation = new Quaternionf(this.tilt);
        if (this.roll != 0.0F) {
            rotation.rotateZ(Mth.lerp(partialTick, this.oRoll, this.roll));
        }
        renderQuad(buffer, camera, rotation, partialTick);
    }

    private void renderQuad(VertexConsumer buffer, Camera camera, Quaternionf rotation, float partialTick) {
        Vector3f[] corners = {
            new Vector3f(-1.0F, -1.0F, 0.0F),
            new Vector3f(-1.0F, 1.0F, 0.0F),
            new Vector3f(1.0F, 1.0F, 0.0F),
            new Vector3f(1.0F, -1.0F, 0.0F)
        };
        float size = getQuadSize(partialTick);
        for (Vector3f corner : corners) {
            corner.rotate(rotation).mul(size);
        }
        float u0 = getU0();
        float u1 = getU1();
        float v0 = getV0();
        float v1 = getV1();
        int light = getLightColor(partialTick);
        Vec3 cam = camera.getPosition();
        double x = cam.x() - Mth.lerp(partialTick, this.xo, this.x);
        double y = cam.y() - Mth.lerp(partialTick, this.yo, this.y);
        double z = cam.z() - Mth.lerp(partialTick, this.zo, this.z);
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

    public static final class Provider implements ParticleProvider<SlashParticleOptions> {
        private static final ParticleSheet SHEET = TTParticleSheets.sheet("slash");

        @Override
        public Particle createParticle(
                SlashParticleOptions options,
                ClientLevel level,
                double x,
                double y,
                double z,
                double vx,
                double vy,
                double vz) {
            RandomSource random = level.getRandom();
            return new SlashParticle(level, x, y, z, vx, vy, vz, options, SHEET);
        }
    }
}
