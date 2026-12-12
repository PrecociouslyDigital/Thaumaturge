package com.leclowndu93150.thaumaturge.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class PechCurseParticle extends TTParticle {
    private static final int FRAME_COUNT = 4;
    private static final int BASE_LIFETIME = 50;
    private static final int LIFETIME_RANGE = 51;
    private static final float START_RED = 1.0F;
    private static final float START_GREEN = 0.25F;
    private static final float START_BLUE = 0.85F;
    private static final float END_RED_BASE = 0.28F;
    private static final float END_GREEN = 0.04F;
    private static final float END_BLUE_BASE = 0.45F;
    private static final float END_COLOR_JITTER = 0.1F;
    private static final float START_SIZE = 0.3F;
    private static final float END_SIZE_BASE = 5.0F;
    private static final float END_SIZE_RANGE = 1.2F;
    private static final float SIZE_UNIT = 0.1F;
    private static final float START_ALPHA = 0.85F;
    private static final float SPIN_BASE = 1.1F;
    private static final float SPIN_RANGE = 0.8F;
    private static final double TILT_DEVIATION_DEGREES = 60.0;
    private static final float DEG_TO_RAD = (float) (Math.PI / 180.0);

    private final float endR;
    private final float endB;
    private final float startSize;
    private final float endSize;
    private final Quaternionf tilt;

    private PechCurseParticle(ClientLevel level, double x, double y, double z, ParticleSheet sheet) {
        super(level, x, y, z, 0.0, 0.0, 0.0, sheet);
        setColor(START_RED, START_GREEN, START_BLUE);
        this.endR = END_RED_BASE + this.random.nextFloat() * END_COLOR_JITTER;
        this.endB = END_BLUE_BASE + this.random.nextFloat() * END_COLOR_JITTER;
        this.lifetime = BASE_LIFETIME + this.random.nextInt(LIFETIME_RANGE);
        this.startSize = START_SIZE;
        this.endSize = (END_SIZE_BASE + this.random.nextFloat() * END_SIZE_RANGE) * SIZE_UNIT;
        this.quadSize = this.startSize;
        frame(this.random.nextInt(FRAME_COUNT));
        float spinSpeed = SPIN_BASE + this.random.nextFloat() * SPIN_RANGE;
        setSpin(this.random.nextFloat(), this.random.nextBoolean() ? -spinSpeed : spinSpeed);
        float yaw = (float) TILT_DEVIATION_DEGREES * (float) this.random.nextGaussian() * DEG_TO_RAD;
        float pitch = (float) TILT_DEVIATION_DEGREES * (float) this.random.nextGaussian() * DEG_TO_RAD;
        this.tilt = new Quaternionf().rotationYXZ(-yaw, pitch, 0.0F);
    }

    @Override
    protected void update() {
        float t = progress();
        this.alpha = START_ALPHA * (1.0F - t);
        this.quadSize = Keyframes.sample(t, this.startSize, this.endSize);
        lerpColor(t, START_RED, START_GREEN, START_BLUE, this.endR, END_GREEN, this.endB);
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

    public static final class Provider implements ParticleProvider<SimpleParticleType> {
        private static final ParticleSheet SHEET = TTParticleSheets.sheet("pech_curse");

        @Override
        public Particle createParticle(
                SimpleParticleType options,
                ClientLevel level,
                double x,
                double y,
                double z,
                double vx,
                double vy,
                double vz) {
            RandomSource random = level.getRandom();
            return new PechCurseParticle(level, x, y, z, SHEET);
        }
    }
}
