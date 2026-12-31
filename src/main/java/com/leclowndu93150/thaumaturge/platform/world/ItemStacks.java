package com.leclowndu93150.thaumaturge.platform.world;

import com.leclowndu93150.thaumaturge.platform.component.DataComponentPatch;
import java.util.List;
import java.util.Objects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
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

    /** ItemStack.listMatches from 1.21: same size, and each pair has the same item, count and tag. */
    public static boolean listMatches(List<ItemStack> list, List<ItemStack> other) {
        if (list.size() != other.size()) {
            return false;
        }
        for (int i = 0; i < list.size(); i++) {
            if (!ItemStack.matches(list.get(i), other.get(i))) {
                return false;
            }
        }
        return true;
    }

    /** ItemStack.hashStackList from 1.21: a hash of each stack's item and tag, ignoring counts. */
    public static int hashStackList(List<ItemStack> list) {
        int hash = 0;
        for (ItemStack stack : list) {
            hash = hash * 31 + 31 * stack.getItem().hashCode() + Objects.hashCode(stack.getTag());
        }
        return hash;
    }

    /** The 1.21 ItemStack(item, count, patch) constructor: a stack with the patch's components applied. */
    public static ItemStack of(ItemLike item, int count, DataComponentPatch patch) {
        ItemStack stack = new ItemStack(item, count);
        patch.applyTo(stack);
        return stack;
    }

    /** ItemStack.transmuteCopy from 1.21: a different item with the same tag. */
    public static ItemStack transmuteCopy(ItemStack stack, ItemLike item, int count) {
        ItemStack copy = new ItemStack(item, count);
        if (stack.hasTag()) {
            copy.setTag(stack.getTag().copy());
        }
        return copy;
    }
}
