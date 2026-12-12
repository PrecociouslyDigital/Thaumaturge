package com.leclowndu93150.thaumaturge.content.taint;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.registry.TTBlockTags;
import com.leclowndu93150.thaumaturge.registry.TTItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TTIds.MODID)
public final class TaintToolEvents {
    private static final float TAINT_TOOL_SPEED_MULTIPLIER = 4.0F;

    private TaintToolEvents() {}

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        if (!event.getState().is(TTBlockTags.TAINT_BLOCKS)) {
            return;
        }
        Player player = event.getEntity();
        ItemStack held = player.getMainHandItem();
        if (!held.is(TTItemTags.TAINT_TOOLS)) {
            return;
        }
        float toolSpeed = held.getDestroySpeed(event.getState());
        event.setNewSpeed(event.getNewSpeed() * toolSpeed * TAINT_TOOL_SPEED_MULTIPLIER);
    }
}
