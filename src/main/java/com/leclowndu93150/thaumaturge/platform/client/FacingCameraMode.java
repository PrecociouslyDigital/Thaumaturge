package com.leclowndu93150.thaumaturge.platform.client;

import net.minecraft.client.Camera;
import org.joml.Quaternionf;

/** SingleQuadParticle.FacingCameraMode from 1.21: how a particle quad turns towards the camera. */
@FunctionalInterface
public interface FacingCameraMode {
    FacingCameraMode LOOKAT_XYZ = (target, camera, partialTick) -> target.set(camera.rotation());
    FacingCameraMode LOOKAT_Y =
            (target, camera, partialTick) -> target.set(0.0F, camera.rotation().y, 0.0F, camera.rotation().w);

    void setRotation(Quaternionf target, Camera camera, float partialTick);
}
