package com.leclowndu93150.thaumaturge.content.equipment.shield;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.registry.TTDamageTypeTags;
import com.leclowndu93150.thaumaturge.registry.TTItemTags;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TTIds.MODID)
public final class ShieldEvents {
    private static final float WARDED_SHIELD_DAMAGE_MULTIPLIER = 2.0F;
    private static final int SAP_TICKS = 100;
    private static final int SAP_AMPLIFIER = 0;
    /** The entity event that plays the shield block sound. 1.20.1 has no constant for it. */
    private static final byte SHIELD_BLOCK_SOUND = 29;

    private ShieldEvents() {}

    @SubscribeEvent
    public static void onShieldBlock(ShieldBlockEvent event) {
        LivingEntity blocker = event.getEntity();
        ItemStack shield = ShieldReflection.blockingItem(blocker);
        if (!shield.isEmpty()) {
            sap(blocker, shield, event.getDamageSource());
        }
    }

    /** Forge fires ShieldBlockEvent only for blocks vanilla makes, so the warded block happens before the damage. */
    @SubscribeEvent
    public static void onWardedAttack(LivingAttackEvent event) {
        LivingEntity blocker = event.getEntity();
        ItemStack shield = ShieldReflection.blockingItem(blocker);
        DamageSource source = event.getSource();
        if (shield.isEmpty()
                || event.getAmount() <= 0.0F
                || blocker.isDamageSourceBlocked(source)
                || !source.is(TTDamageTypeTags.WARDED_BY_SHIELDS)
                || !shield.is(TTItemTags.SHIELDS_WARDING)) {
            return;
        }
        event.setCanceled(true);
        damageShield(blocker, shield, event.getAmount() * WARDED_SHIELD_DAMAGE_MULTIPLIER);
        blocker.level().broadcastEntityEvent(blocker, SHIELD_BLOCK_SOUND);
        sap(blocker, shield, source);
    }

    private static void sap(LivingEntity blocker, ItemStack shield, DamageSource source) {
        if (shield.is(TTItemTags.SHIELDS_SAPPING)
                && !source.is(DamageTypeTags.IS_PROJECTILE)
                && source.getDirectEntity() instanceof LivingEntity attacker) {
            attacker.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, SAP_TICKS, SAP_AMPLIFIER), blocker);
        }
    }

    /** What 1.20.1's Player.hurtCurrentlyUsedShield does, which is not public. */
    private static void damageShield(LivingEntity blocker, ItemStack shield, float damage) {
        if (damage < 3.0F) {
            return;
        }
        InteractionHand hand = blocker.getUsedItemHand();
        shield.hurtAndBreak(1 + Mth.floor(damage), blocker, broken -> broken.broadcastBreakEvent(hand));
        if (shield.isEmpty()) {
            blocker.stopUsingItem();
            blocker.playSound(
                    SoundEvents.SHIELD_BREAK,
                    0.8F,
                    0.8F + blocker.level().random.nextFloat() * 0.4F);
        }
    }

    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if (!(event.getRayTraceResult() instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof LivingEntity blocker)) {
            return;
        }
        ItemStack shield = ShieldReflection.blockingItem(blocker);
        Projectile projectile = event.getProjectile();
        if (!shield.is(TTItemTags.SHIELDS_REFLECTING) || !ShieldReflection.facing(blocker, projectile.position())) {
            return;
        }
        event.setCanceled(true);
        ShieldReflection.reflect(projectile, blocker, shield);
    }
}
