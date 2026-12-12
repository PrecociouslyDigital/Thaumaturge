package com.leclowndu93150.thaumaturge.content.research.scan;

import com.google.common.collect.Iterables;
import com.leclowndu93150.thaumaturge.api.research.scan.ScanTarget;
import com.leclowndu93150.thaumaturge.api.research.scan.ScanningManager;
import com.leclowndu93150.thaumaturge.platform.component.Components;
import com.leclowndu93150.thaumaturge.platform.component.DataComponents;
import com.leclowndu93150.thaumaturge.platform.component.PotionContents;
import java.util.function.BiPredicate;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public final class CarriedTraits {
    private CarriedTraits() {}

    public static BiPredicate<Player, ScanTarget> effect(MobEffect effect) {
        return (player, target) -> {
            if (target.creature() instanceof LivingEntity living) {
                return living.hasEffect(effect);
            }
            PotionContents contents = Components.getOrDefault(
                    ScanningManager.stackOf(player, target), DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
            return Iterables.any(contents.getAllEffects(), instance -> instance.getEffect() == effect);
        };
    }

    public static BiPredicate<Player, ScanTarget> enchantment(ResourceKey<Enchantment> enchantment) {
        return (player, target) ->
                EnchantmentHelper.getEnchantments(ScanningManager.stackOf(player, target)).keySet().stream()
                        .anyMatch(enchanted ->
                                EnchantmentHelper.getEnchantmentId(enchanted).equals(enchantment.location()));
    }
}
