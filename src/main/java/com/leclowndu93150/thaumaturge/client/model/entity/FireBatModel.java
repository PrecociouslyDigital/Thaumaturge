package com.leclowndu93150.thaumaturge.client.model.entity;

import com.leclowndu93150.thaumaturge.content.entity.IBatAnimated;
import java.util.function.Function;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.BatModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

public final class FireBatModel<T extends Mob & IBatAnimated> extends HierarchicalModel<T> {
    private static final float DEG_TO_RAD = (float) Math.PI / 180.0F;
    private static final AnimationDefinition BAT_FLYING = AnimationDefinition.Builder.withLength(0.5F)
            .addAnimation(
                    "left_wing",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, -20.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.25F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 45.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.5F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, -20.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "right_wing",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 20.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.25F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, -45.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.5F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 20.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "inner_left_wing",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, -30.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.25F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 75.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.5F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, -30.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "inner_right_wing",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 30.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.25F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, -75.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.5F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 30.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
                    .build();
    private static final AnimationDefinition BAT_RESTING = AnimationDefinition.Builder.withLength(0.5F)
            .addAnimation(
                    "left_wing",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 34.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.25F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 51.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.5F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 34.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "right_wing",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, -34.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.25F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, -51.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.5F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, -34.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "inner_left_wing",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 109.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.25F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 126.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.5F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 109.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "inner_right_wing",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, -109.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.25F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, -126.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.5F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, -109.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
                    .build();

    private final ModelPart root;
    private final ModelPart head;

    public FireBatModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
    }

    public FireBatModel(ModelPart root, Function<ResourceLocation, RenderType> renderType) {
        super(renderType);
        this.root = root;
        this.head = root.getChild("head");
    }

    public static LayerDefinition createLayer() {
        return BatModel.createBodyLayer();
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(
            T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        if (entity.isResting()) {
            this.head.yRot = netHeadYaw * DEG_TO_RAD;
        }
        this.animate(entity.flyAnimation(), BAT_FLYING, ageInTicks, 1.0F);
        this.animate(entity.restAnimation(), BAT_RESTING, ageInTicks, 1.0F);
    }
}
