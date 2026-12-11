package com.leclowndu93150.thaumaturge.platform.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;

/** A block that moves entities that stand in it for a while, as in 1.21. Portals counts the time. */
public interface Portal {
    default int getPortalTransitionTime(ServerLevel level, Entity entity) {
        return 0;
    }

    @Nullable
    DimensionTransition getPortalDestination(ServerLevel level, Entity entity, BlockPos portalEntryPos);

    default Transition getLocalTransition() {
        return Transition.NONE;
    }

    enum Transition {
        CONFUSION,
        NONE
    }
}
