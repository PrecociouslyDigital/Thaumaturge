package com.leclowndu93150.thaumaturge.content.equipment.runic;

import net.minecraft.server.level.ServerPlayer;

public final class ShieldRescan {
    private static final int NONE = 0;
    private static final float NO_ABSORPTION = 0.0F;

    private ShieldRescan() {}

    public static void run(ServerPlayer player, RunicShieldState state) {
        int newMax = RunicShielding.worn(player);
        int previousMax = state.maxCharge;
        state.maxCharge = newMax;
        clampAbsorption(player, previousMax - newMax);
    }

    private static void clampAbsorption(ServerPlayer player, int lost) {
        if (lost <= NONE) {
            return;
        }
        player.setAbsorptionAmount(Math.max(NO_ABSORPTION, player.getAbsorptionAmount() - lost));
    }
}
