package com.leclowndu93150.thaumaturge.platform.world;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** ItemStack and entity helpers that 1.21 added. */
public final class ItemStacks {
    private ItemStacks() {}

    public static void consume(ItemStack stack, int amount, @Nullable LivingEntity entity) {
        if (!hasInfiniteMaterials(entity)) {
            stack.shrink(amount);
        }
    }

    public static boolean hasInfiniteMaterials(@Nullable LivingEntity entity) {
        return entity instanceof Player player && player.getAbilities().instabuild;
    }
}
