package com.leclowndu93150.thaumaturge.content.eldritch.encounter;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.eldritch.OuterLands;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TTIds.MODID)
public final class OuterLandsStragglers {
    private OuterLandsStragglers() {}

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk()
                && event.getLevel().dimension() == OuterLands.DIMENSION
                && event.getEntity() instanceof Mob mob
                && isForgettable(mob)) {
            event.setCanceled(true);
        }
    }

    private static boolean isForgettable(Mob mob) {
        return mob.getType().getCategory() == MobCategory.MONSTER
                && !mob.isPersistenceRequired()
                && !mob.requiresCustomPersistence()
                && !mob.hasCustomName()
                && !mob.isPassenger()
                && !mob.isVehicle()
                && mob.removeWhenFarAway(Double.MAX_VALUE)
                && LabyrinthBinding.on(mob).isEmpty();
    }
}
