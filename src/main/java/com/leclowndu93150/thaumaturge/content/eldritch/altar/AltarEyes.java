package com.leclowndu93150.thaumaturge.content.eldritch.altar;

import com.leclowndu93150.thaumaturge.platform.util.Codecs;
import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

public record AltarEyes(List<Direction> sides) {
    public static final AltarEyes NONE = new AltarEyes(List.of());
    public static final int MAX = 4;
    public static final Codec<AltarEyes> CODEC =
            Codecs.listOf(Direction.CODEC, 0, MAX).xmap(AltarEyes::new, AltarEyes::sides);

    private static final List<Direction> UNSIDED_ORDER =
            List.of(Direction.EAST, Direction.NORTH, Direction.WEST, Direction.SOUTH);

    public AltarEyes {
        sides = sides.stream()
                .filter(side -> side.getAxis().isHorizontal())
                .distinct()
                .toList();
    }

    public static AltarEyes unsided(int count) {
        return new AltarEyes(UNSIDED_ORDER.subList(0, Mth.clamp(count, 0, MAX)));
    }

    public int count() {
        return sides.size();
    }

    public AltarEyes with(Direction side) {
        return new AltarEyes(Stream.concat(sides.stream(), Stream.of(side)).toList());
    }

    public AltarEyes without(Direction side) {
        return new AltarEyes(sides.stream().filter(taken -> taken != side).toList());
    }

    public Optional<Direction> freeSide(Direction clicked, Direction towardsPlayer) {
        return closest(clicked, towardsPlayer, side -> !sides.contains(side));
    }

    public Optional<Direction> takenSide(Direction clicked, Direction towardsPlayer) {
        return closest(clicked, towardsPlayer, sides::contains);
    }

    private static Optional<Direction> closest(
            Direction clicked, Direction towardsPlayer, Predicate<Direction> wanted) {
        Direction first = clicked.getAxis().isHorizontal() ? clicked : towardsPlayer;
        return Stream.of(first, towardsPlayer, first.getClockWise(), first.getCounterClockWise(), first.getOpposite())
                .filter(wanted)
                .findFirst();
    }
}
