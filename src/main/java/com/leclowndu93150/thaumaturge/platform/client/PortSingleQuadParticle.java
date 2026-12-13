package com.leclowndu93150.thaumaturge.platform.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * SingleQuadParticle with 1.21's render steps: a facing mode, then a rotated quad at a camera-relative position.
 * Subclasses override those steps as they do in 1.21. The quad comes out as 1.20.1 draws it.
 */
public abstract class PortSingleQuadParticle extends SingleQuadParticle {
    protected PortSingleQuadParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
    }

    protected PortSingleQuadParticle(
            ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);
    }

    public FacingCameraMode getFacingCameraMode() {
        return FacingCameraMode.LOOKAT_XYZ;
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTick) {
        Quaternionf rotation = new Quaternionf();
        getFacingCameraMode().setRotation(rotation, camera, partialTick);
        if (roll != 0.0F) {
            rotation.rotateZ(Mth.lerp(partialTick, oRoll, roll));
        }
        renderRotatedQuad(buffer, camera, rotation, partialTick);
    }

    protected void renderRotatedQuad(VertexConsumer buffer, Camera camera, Quaternionf rotation, float partialTick) {
        Vec3 cameraPos = camera.getPosition();
        float x = (float) (Mth.lerp(partialTick, xo, this.x) - cameraPos.x());
        float y = (float) (Mth.lerp(partialTick, yo, this.y) - cameraPos.y());
        float z = (float) (Mth.lerp(partialTick, zo, this.z) - cameraPos.z());
        renderRotatedQuad(buffer, rotation, x, y, z, partialTick);
    }

    protected void renderRotatedQuad(
            VertexConsumer buffer, Quaternionf rotation, float x, float y, float z, float partialTick) {
        float size = getQuadSize(partialTick);
        float u0 = getU0();
        float u1 = getU1();
        float v0 = getV0();
        float v1 = getV1();
        int light = getLightColor(partialTick);
        renderVertex(buffer, rotation, x, y, z, 1.0F, -1.0F, size, u1, v1, light);
        renderVertex(buffer, rotation, x, y, z, 1.0F, 1.0F, size, u1, v0, light);
        renderVertex(buffer, rotation, x, y, z, -1.0F, 1.0F, size, u0, v0, light);
        renderVertex(buffer, rotation, x, y, z, -1.0F, -1.0F, size, u0, v1, light);
    }

    private void renderVertex(
            VertexConsumer buffer,
            Quaternionf rotation,
            float x,
            float y,
            float z,
            float cornerX,
            float cornerY,
            float size,
            float u,
            float v,
            int light) {
        Vector3f corner =
                new Vector3f(cornerX, cornerY, 0.0F).rotate(rotation).mul(size).add(x, y, z);
        buffer.vertex(corner.x(), corner.y(), corner.z())
                .uv(u, v)
                .color(rCol, gCol, bCol, alpha)
                .uv2(light)
                .endVertex();
    }
}
