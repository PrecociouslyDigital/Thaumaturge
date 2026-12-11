package com.leclowndu93150.thaumaturge.content.wands;

import com.leclowndu93150.thaumaturge.api.wands.WandCap;
import com.leclowndu93150.thaumaturge.platform.world.TooltipContext;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public final class ItemWandCap extends Item {
    private final Supplier<WandCap> cap;

    public ItemWandCap(Item.Properties properties, Supplier<WandCap> cap) {
        super(properties);
        this.cap = cap;
    }

    public WandCap cap() {
        return cap.get();
    }

    @Override
    public void appendHoverText(ItemStack stack, Level tooltipLevel, List<Component> builder, TooltipFlag flag) {
        TooltipContext context = TooltipContext.of(tooltipLevel);
        Component discount = WandTooltips.capCostSummary(context.registries(), cap.get());
        if (discount != null) {
            builder.add(discount);
        }
    }
}
