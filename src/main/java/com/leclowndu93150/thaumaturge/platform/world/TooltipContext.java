package com.leclowndu93150.thaumaturge.platform.world;

import com.leclowndu93150.thaumaturge.platform.CurrentRegistries;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** Item.TooltipContext from 1.21. 1.20.1 tooltips get a nullable Level, or a BlockGetter for blocks. */
public final class TooltipContext {
    public static final TooltipContext EMPTY = new TooltipContext(null);

    private final @Nullable Level level;

    private TooltipContext(@Nullable Level level) {
        this.level = level;
    }

    public static TooltipContext of(@Nullable Level level) {
        return level == null ? EMPTY : new TooltipContext(level);
    }

    public static TooltipContext of(@Nullable BlockGetter getter) {
        return of(getter instanceof Level level ? level : null);
    }

    public @Nullable Level level() {
        return level;
    }

    public HolderLookup.@Nullable Provider registries() {
        return level != null ? level.registryAccess() : CurrentRegistries.find().orElse(null);
    }

    public float tickRate() {
        return 20.0F;
    }
}
