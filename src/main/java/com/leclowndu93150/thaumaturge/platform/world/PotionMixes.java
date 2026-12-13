package com.leclowndu93150.thaumaturge.platform.world;

import com.leclowndu93150.thaumaturge.mixin.world.item.alchemy.PotionBrewingAccessor;
import java.util.List;
import net.minecraft.world.level.Level;

/** 1.21 reads brewing mixes through level.potionBrewing(). 1.20.1 keeps them in one static list. */
public final class PotionMixes {
    private PotionMixes() {}

    /** The brewing mixes, as PotionBrewing$Mix objects that PotionBrewingMixAccessor reads. */
    public static List<?> of(Level level) {
        return PotionBrewingAccessor.thaumaturge$getPotionMixes();
    }
}
