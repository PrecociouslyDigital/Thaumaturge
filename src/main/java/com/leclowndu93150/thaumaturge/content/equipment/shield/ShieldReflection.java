package com.leclowndu93150.thaumaturge.content.equipment.shield;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

final class ShieldReflection {
    private static final float HALF_TURN = 180.0F;
    private static final int REFLECT_SHIELD_DAMAGE = 3;
    private static final float BLOCK_SOUND_VOLUME = 1.0F;
    private static final float BLOCK_SOUND_PITCH = 0.8F;
    private static final float BLOCK_SOUND_PITCH_SPREAD = 0.4F;

    private ShieldReflection() {}

    static ItemStack blockingItem(LivingEntity blocker) {
        return blocker.isBlocking() ? blocker.getUseItem() : ItemStack.EMPTY;
    }

    static boolean facing(LivingEntity blocker, Vec3 target) {
        float yaw = -blocker.getYHeadRot() * ((float) Math.PI / 180.0F);
        Vec3 view = new Vec3(Mth.sin(yaw), 0.0, Mth.cos(yaw));
        Vec3 toward = target.subtract(blocker.position());
        return new Vec3(toward.x, 0.0, toward.z).dot(view) > 0.0;
    }

    static void reflect(Projectile projectile, LivingEntity blocker, ItemStack shield) {
        projectile.setDeltaMovement(projectile.getDeltaMovement().reverse());
        projectile.setYRot(projectile.getYRot() + HALF_TURN);
        projectile.yRotO += HALF_TURN;
        projectile.hasImpulse = true;
        projectile.setOwner(blocker);
        if (blocker.level().isClientSide()) {
            return;
        }
        blocker.level()
                .playSound(
                        null,
                        blocker.getX(),
                        blocker.getY(),
                        blocker.getZ(),
                        SoundEvents.SHIELD_BLOCK,
                        blocker.getSoundSource(),
                        BLOCK_SOUND_VOLUME,
                        BLOCK_SOUND_PITCH + blocker.getRandom().nextFloat() * BLOCK_SOUND_PITCH_SPREAD);
        shield.hurtAndBreak(
                REFLECT_SHIELD_DAMAGE,
                blocker,
                broken -> broken.broadcastBreakEvent(
                        blocker.getUsedItemHand() == InteractionHand.MAIN_HAND
                                ? EquipmentSlot.MAINHAND
                                : EquipmentSlot.OFFHAND));
    }
}
