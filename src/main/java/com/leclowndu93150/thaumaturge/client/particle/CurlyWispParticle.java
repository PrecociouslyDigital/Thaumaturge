package com.leclowndu93150.thaumaturge.client.particle;

import com.leclowndu93150.thaumaturge.content.particle.CurlyWispParticleOptions;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class CurlyWispParticle extends TTParticle {
    private static final int FRAME_COUNT = 4;
    private static final int LIFETIME_BASE = 20;
    private static final int LIFETIME_RANGE_BASE = 20;
    private static final int LIFETIME_RANGE_PER_SEED = 4;
    private static final float START_SIZE_FACTOR = 0.5F;
    private static final float END_SIZE_BASE = 1.05F;
    private static final float END_SIZE_RANGE = 0.25F;
    private static final float SPIN_BASE = 1.1F;
    private static final float SPIN_RANGE = 0.6F;
    private static final double TILT_DEVIATION_DEGREES = 55.0;
    private static final float END_R = 0.09F;
    private static final float END_G = 0.02F;
    private static final float END_B = 0.13F;
    private static final float DEG_TO_RAD = (float) (Math.PI / 180.0);

    private final float startR;
    private final float startG;
    private final float startB;
    private final float startAlpha;
    private final float startSize;
    private final float endSize;
    private final @Nullable Quaternionf tilt;

    private CurlyWispParticle(
            ClientLevel level,
            double x,
            double y,
            double z,
            double vx,
            double vy,
            double vz,
            CurlyWispParticleOptions options,
            ParticleSheet sheet) {
        super(level, x, y, z, vx, vy, vz, sheet);
        this.startR = ARGB32.red(options.color()) / 255.0F;
        this.startG = ARGB32.green(options.color()) / 255.0F;
        this.startB = ARGB32.blue(options.color()) / 255.0F;
        this.startAlpha = options.alpha();
        this.lifetime =
                LIFETIME_BASE + this.random.nextInt(LIFETIME_RANGE_BASE + LIFETIME_RANGE_PER_SEED * options.seed());
        this.startSize = START_SIZE_FACTOR * options.scale();
        this.endSize = (END_SIZE_BASE + this.random.nextFloat() * END_SIZE_RANGE) * options.scale();
        this.quadSize = this.startSize;
        frame(this.random.nextInt(FRAME_COUNT));
        float spinSpeed = SPIN_BASE + this.random.nextFloat() * SPIN_RANGE;
        setSpin(this.random.nextFloat(), this.random.nextBoolean() ? -spinSpeed : spinSpeed);
        setDelay(options.delay());
        if (options.seed() > 0 && this.random.nextBoolean()) {
            float yaw = (float) TILT_DEVIATION_DEGREES * (float) this.random.nextGaussian() * DEG_TO_RAD;
            float pitch = (float) TILT_DEVIATION_DEGREES * (float) this.random.nextGaussian() * DEG_TO_RAD;
            this.tilt = new Quaternionf().rotationYXZ(-yaw, pitch, 0.0F);
        } else {
            this.tilt = null;
        }
    }

    @Override
    protected void update() {
        float t = progress();
        this.alpha = this.startAlpha * (1.0F - t);
        this.quadSize = Keyframes.sample(t, this.startSize, this.endSize);
        lerpColor(t, this.startR, this.startG, this.startB, END_R, END_G, END_B);
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTick) {
        Quaternionf rotation;
        if (this.tilt != null) {
            rotation = new Quaternionf(this.tilt);
        } else {
            rotation = new Quaternionf(camera.rotation());
        }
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

    public static final class Provider implements ParticleProvider<CurlyWispParticleOptions> {
        private static final ParticleSheet SHEET = TTParticleSheets.sheet("curly_wisp");

        @Override
        public Particle createParticle(
                CurlyWispParticleOptions options,
                ClientLevel level,
                double x,
                double y,
                double z,
                double vx,
                double vy,
                double vz) {
            RandomSource random = level.getRandom();
            return new CurlyWispParticle(level, x, y, z, vx, vy, vz, options, SHEET);
        }
    }
}
