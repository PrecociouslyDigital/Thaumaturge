package com.leclowndu93150.thaumaturge.content.equipment;

import com.leclowndu93150.thaumaturge.api.items.ChargeProfile;
import com.leclowndu93150.thaumaturge.api.items.RechargeAccess;
import com.leclowndu93150.thaumaturge.platform.component.DataComponentType;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;

public final class RechargeBindings implements RechargeAccess.Bindings {
    @Override
    public DataComponentType<Integer> charge() {
        return TTDataComponents.CHARGE.get();
    }

    @Override
    public DataComponentType<ChargeProfile> profile() {
        return TTDataComponents.RECHARGEABLE.get();
    }
}
