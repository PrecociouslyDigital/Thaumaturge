package com.leclowndu93150.thaumaturge.platform.util;

import java.util.List;
import net.minecraft.util.RandomSource;

/** The Util.shuffle(List, RandomSource) that 1.21 added. 1.20.1 only shuffles an ObjectArrayList. */
public final class Shuffle {
    private Shuffle() {}

    /** Draws random numbers in the same order as 1.21, so results match upstream for the same random source. */
    public static <T> void shuffle(List<T> list, RandomSource random) {
        for (int size = list.size(); size > 1; size--) {
            int picked = random.nextInt(size);
            list.set(size - 1, list.set(picked, list.get(size - 1)));
        }
    }
}
