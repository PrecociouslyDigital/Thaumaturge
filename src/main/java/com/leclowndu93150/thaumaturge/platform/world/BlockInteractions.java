package com.leclowndu93150.thaumaturge.platform.world;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 1.21 splits a block's use into useItemOn and useWithoutItem. 1.20.1 has one use method, so blocks that override
 * either one get a use override that calls this. The order follows 1.21's ServerPlayerGameMode.useItemOn.
 */
public final class BlockInteractions {
    private BlockInteractions() {}

    @FunctionalInterface
    public interface ItemUse {
        ItemInteractionResult useItemOn(
                ItemStack stack,
                BlockState state,
                Level level,
                BlockPos pos,
                Player player,
                InteractionHand hand,
                BlockHitResult hit);
    }

    @FunctionalInterface
    public interface NoItemUse {
        InteractionResult useWithoutItem(
                BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit);
    }

    /** What Block.useItemOn does in 1.21 when a block does not override it. */
    public static final ItemUse DEFAULT_ITEM_USE =
            (stack, state, level, pos, player, hand, hit) -> ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;

    /** What Block.useWithoutItem does in 1.21 when a block does not override it. */
    public static final NoItemUse DEFAULT_NO_ITEM_USE = (state, level, pos, player, hit) -> InteractionResult.PASS;

    public static InteractionResult use(
            ItemUse itemUse,
            NoItemUse noItemUse,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        ItemInteractionResult result =
                itemUse.useItemOn(player.getItemInHand(hand), state, level, pos, player, hand, hit);
        if (result.consumesAction()) {
            return result.result();
        }
        if (result == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION && hand == InteractionHand.MAIN_HAND) {
            return noItemUse.useWithoutItem(state, level, pos, player, hit);
        }
        return result.result();
    }
}
