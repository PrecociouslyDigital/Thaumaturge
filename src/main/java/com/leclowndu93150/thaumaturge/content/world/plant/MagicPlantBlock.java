package com.leclowndu93150.thaumaturge.content.world.plant;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class MagicPlantBlock extends AbstractTTPlant {
    private final TagKey<Block> soil;
    private final PlantAura aura;
    private final Optional<PlantContactEffect> contactEffect;

    public MagicPlantBlock(
            TagKey<Block> soil,
            PlantAura aura,
            Optional<PlantContactEffect> contactEffect,
            BlockBehaviour.Properties properties) {
        super(properties);
        this.soil = soil;
        this.aura = aura;
        this.contactEffect = contactEffect;
    }

    @Override
    protected boolean mayPlaceOn(BlockState ground, BlockGetter level, BlockPos pos) {
        return ground.is(soil);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        aura.emit(level, Vec3.atBottomCenterOf(pos).add(state.getOffset(level, pos)), random);
    }

    public void animatePottedTick(Level level, BlockPos pos, RandomSource random) {
        aura.emit(level, Vec3.atBottomCenterOf(pos), random);
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        contactEffect.ifPresent(effect -> effect.touch(level, entity));
    }
}
