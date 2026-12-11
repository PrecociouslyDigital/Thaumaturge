package com.leclowndu93150.thaumaturge.platform.world;

import net.minecraft.world.InteractionResult;

/**
 * The result of using an item on a block. 1.20.1 has a single {@code Block.use}, so each block's {@code use} calls
 * {@code useItemOn}, then {@code useWithoutItem} if the result is {@link #PASS_TO_DEFAULT_BLOCK_INTERACTION}.
 */
public enum ItemInteractionResult {
    SUCCESS(InteractionResult.SUCCESS),
    CONSUME(InteractionResult.CONSUME),
    CONSUME_PARTIAL(InteractionResult.CONSUME_PARTIAL),
    PASS_TO_DEFAULT_BLOCK_INTERACTION(InteractionResult.PASS),
    SKIP_DEFAULT_BLOCK_INTERACTION(InteractionResult.PASS),
    FAIL(InteractionResult.FAIL);

    private final InteractionResult result;

    ItemInteractionResult(InteractionResult result) {
        this.result = result;
    }

    public static ItemInteractionResult sidedSuccess(boolean clientSide) {
        return clientSide ? SUCCESS : CONSUME;
    }

    public InteractionResult result() {
        return result;
    }

    public boolean consumesAction() {
        return result.consumesAction();
    }
}
