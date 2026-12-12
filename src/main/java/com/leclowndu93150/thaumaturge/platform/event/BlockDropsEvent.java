package com.leclowndu93150.thaumaturge.platform.event;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.Cancelable;
import net.minecraftforge.eventbus.api.Event;
import org.jetbrains.annotations.Nullable;

/**
 * NeoForge's BlockDropsEvent: fired on the game bus when a broken block is about to drop its items. Listeners may
 * change the item entities. Cancelling it drops nothing. A platform mixin on Block.dropResources fires it.
 */
@Cancelable
public class BlockDropsEvent extends Event {
    private final ServerLevel level;
    private final BlockPos pos;
    private final BlockState state;
    private final @Nullable BlockEntity blockEntity;
    private final List<ItemEntity> drops;
    private final @Nullable Entity breaker;
    private final ItemStack tool;

    public BlockDropsEvent(
            ServerLevel level,
            BlockPos pos,
            BlockState state,
            @Nullable BlockEntity blockEntity,
            List<ItemEntity> drops,
            @Nullable Entity breaker,
            ItemStack tool) {
        this.level = level;
        this.pos = pos;
        this.state = state;
        this.blockEntity = blockEntity;
        this.drops = drops;
        this.breaker = breaker;
        this.tool = tool;
    }

    public ServerLevel getLevel() {
        return level;
    }

    public BlockPos getPos() {
        return pos;
    }

    public BlockState getState() {
        return state;
    }

    public @Nullable BlockEntity getBlockEntity() {
        return blockEntity;
    }

    public List<ItemEntity> getDrops() {
        return drops;
    }

    public @Nullable Entity getBreaker() {
        return breaker;
    }

    public ItemStack getTool() {
        return tool;
    }

    /** Block.dropResources with the event in between, as NeoForge does it. */
    public static void dropResources(
            BlockState state,
            ServerLevel level,
            BlockPos pos,
            @Nullable BlockEntity blockEntity,
            @Nullable Entity breaker,
            ItemStack tool,
            boolean dropExperience) {
        List<ItemEntity> drops = new ArrayList<>();
        if (level.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS) && !level.restoringBlockSnapshots) {
            for (ItemStack stack : Block.getDrops(state, level, pos, blockEntity, breaker, tool)) {
                if (!stack.isEmpty()) {
                    drops.add(itemEntity(level, pos, stack));
                }
            }
        }
        BlockDropsEvent event = new BlockDropsEvent(level, pos, state, blockEntity, drops, breaker, tool);
        if (MinecraftForge.EVENT_BUS.post(event)) {
            return;
        }
        for (ItemEntity drop : event.getDrops()) {
            level.addFreshEntity(drop);
        }
        state.spawnAfterBreak(level, pos, tool, dropExperience);
    }

    private static ItemEntity itemEntity(ServerLevel level, BlockPos pos, ItemStack stack) {
        double halfHeight = EntityType.ITEM.getHeight() / 2.0;
        ItemEntity entity = new ItemEntity(
                level,
                pos.getX() + 0.5 + Mth.nextDouble(level.random, -0.25, 0.25),
                pos.getY() + 0.5 + Mth.nextDouble(level.random, -0.25, 0.25) - halfHeight,
                pos.getZ() + 0.5 + Mth.nextDouble(level.random, -0.25, 0.25),
                stack);
        entity.setDefaultPickUpDelay();
        return entity;
    }
}
