package com.leclowndu93150.thaumaturge.client.color;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.content.essentia.BlockEntityEssentiaPort;
import com.leclowndu93150.thaumaturge.platform.util.ColorMath;
import com.leclowndu93150.thaumaturge.registry.TTBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jspecify.annotations.Nullable;

@Mod.EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class EssentiaPortBlockColors {
    static final int IDLE_GLASS = 0xFF64829F;

    private EssentiaPortBlockColors() {}

    @SubscribeEvent
    public static void onRegisterBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register(
                (state, level, pos, tintIndex) -> windowTint(level, pos),
                TTBlocks.ESSENTIA_INPUT.get(),
                TTBlocks.ESSENTIA_OUTPUT.get());
    }

    private static int windowTint(@Nullable BlockAndTintGetter level, @Nullable BlockPos pos) {
        if (level == null || pos == null || !(level.getBlockEntity(pos) instanceof BlockEntityEssentiaPort port)) {
            return IDLE_GLASS;
        }
        Holder<IAspect> passing = port.passingEssentia();
        return passing == null ? IDLE_GLASS : ColorMath.opaque(passing.value().color());
    }
}
