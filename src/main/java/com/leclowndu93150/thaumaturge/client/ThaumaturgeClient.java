package com.leclowndu93150.thaumaturge.client;

import com.leclowndu93150.thaumaturge.client.donator.DonatorCapeClient;
import net.minecraftforge.eventbus.api.IEventBus;

public final class ThaumaturgeClient {
    private ThaumaturgeClient() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(DonatorCapeClient::onConfigReloading);
    }
}
