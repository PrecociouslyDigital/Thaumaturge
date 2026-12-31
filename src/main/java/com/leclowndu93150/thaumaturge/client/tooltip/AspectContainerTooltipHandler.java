package com.leclowndu93150.thaumaturge.client.tooltip;

import com.google.common.collect.Lists;
import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.AspectKnowledgeAccess;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.essentia.EssentiaCapabilities;
import com.leclowndu93150.thaumaturge.api.essentia.IItemEssentia;
import com.leclowndu93150.thaumaturge.api.items.ILabel;
import com.leclowndu93150.thaumaturge.client.screen.TTTooltips;
import com.leclowndu93150.thaumaturge.content.essentia.EssentiaTransportHelper;
import com.leclowndu93150.thaumaturge.platform.capabilities.CapabilityLookups;
import com.leclowndu93150.thaumaturge.platform.component.Components;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT)
public final class AspectContainerTooltipHandler {
    private static final int HEADER_COLOR = 0xB59ED9;

    private AspectContainerTooltipHandler() {}

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) {
            return;
        }
        IItemEssentia essentia = CapabilityLookups.getCapability(stack, EssentiaCapabilities.CONTAINER);
        if (essentia != null) {
            int aspectLines = renderAspectList(essentia.getAspects(), event.getToolTip());
            renderFilter(stack, event, aspectLines);
        }

        if (stack.getItem() instanceof ILabel label) {
            ResourceKey<IAspect> filter = label.getFilteredAspect(stack);
            HolderLookup.Provider registries = registries();
            if (filter == null || registries == null) return;
            Holder<IAspect> aspect = EssentiaTransportHelper.resolve(registries, filter);
            if (aspect == null) return;
            renderAspectList(AspectList.of(new AspectInstance(aspect, 1)), event.getToolTip());
        }
    }

    private static void renderFilter(ItemStack stack, ItemTooltipEvent event, int aspectLines) {
        ResourceKey<IAspect> filter = Components.get(stack, TTDataComponents.ASPECT_FILTER.get());
        HolderLookup.Provider registries = registries();
        if (filter == null || registries == null || stack.getItem() instanceof ILabel || !shouldShow()) {
            return;
        }
        Holder<IAspect> aspect = EssentiaTransportHelper.resolve(registries, filter);
        if (aspect == null) {
            return;
        }
        List<Component> tooltip = event.getToolTip();
        int line = Math.min(tooltip.size(), 1 + aspectLines);
        tooltip.add(
                line,
                Component.translatable("tooltip.thaumaturge.filter.header")
                        .withStyle(style -> style.withColor(TextColor.fromRgb(HEADER_COLOR))));
        tooltip.add(
                line + 1,
                Component.literal("  ")
                        .append(TTTooltips.aspectName(aspect))
                        .setStyle(Style.EMPTY.withColor(
                                TextColor.fromRgb(aspect.value().color()))));
    }

    private static int renderAspectList(AspectList aspects, List<Component> tooltip) {
        if (!shouldShow() || aspects.isEmpty()) {
            return 0;
        }
        tooltip.add(
                1,
                Component.translatable("tooltip.thaumaturge.aspects.header")
                        .withStyle(style -> style.withColor(TextColor.fromRgb(HEADER_COLOR))));
        for (AspectInstance entry : Lists.reverse(aspects.sortedByAmount())) {
            Holder<IAspect> aspect = entry.aspect();
            Component named = AspectKnowledgeAccess.isKnown(aspect)
                    ? Component.translatable(
                            "tooltip.thaumaturge.amount", TTTooltips.aspectName(aspect), entry.amount())
                    : TTTooltips.aspectName(aspect);
            MutableComponent line = Component.literal("  ").append(named);
            line.setStyle(Style.EMPTY.withColor(TextColor.fromRgb(aspect.value().color())));
            tooltip.add(2, line);
        }
        return 1 + aspects.size();
    }

    private static HolderLookup.Provider registries() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level == null ? null : mc.level.registryAccess();
    }

    private static boolean shouldShow() {
        Minecraft mc = Minecraft.getInstance();
        return mc.screen != null;
    }
}
