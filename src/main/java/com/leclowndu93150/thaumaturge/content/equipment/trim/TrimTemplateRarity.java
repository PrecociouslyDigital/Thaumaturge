package com.leclowndu93150.thaumaturge.content.equipment.trim;

import com.leclowndu93150.thaumaturge.api.items.trim.TTTrimPatterns;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.armortrim.TrimPattern;
import net.minecraft.world.level.Level;

public final class TrimTemplateRarity {
    private TrimTemplateRarity() {}

    public static SmithingTemplateItem arcaneTemplate(ResourceKey<TrimPattern> pattern) {
        return template(pattern, Rarity.UNCOMMON);
    }

    public static SmithingTemplateItem occultTemplate(ResourceKey<TrimPattern> pattern) {
        return template(pattern, Rarity.RARE);
    }

    private static SmithingTemplateItem template(ResourceKey<TrimPattern> pattern, Rarity rarity) {
        SmithingTemplateItem donor = SmithingTemplateItem.createArmorTrimTemplate(pattern);
        return new SmithingTemplateItem(
                Component.empty(),
                Component.empty(),
                Component.empty(),
                Component.empty(),
                Component.empty(),
                List.of(),
                List.of()) {
            @Override
            public Rarity getRarity(ItemStack stack) {
                return rarity;
            }

            @Override
            public String getDescriptionId() {
                return donor.getDescriptionId();
            }

            @Override
            public void appendHoverText(
                    ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
                donor.appendHoverText(stack, level, tooltip, flag);
            }

            @Override
            public Component getBaseSlotDescription() {
                return donor.getBaseSlotDescription();
            }

            @Override
            public Component getAdditionSlotDescription() {
                return donor.getAdditionSlotDescription();
            }

            @Override
            public List<ResourceLocation> getBaseSlotEmptyIcons() {
                return donor.getBaseSlotEmptyIcons();
            }

            @Override
            public List<ResourceLocation> getAdditionalSlotEmptyIcons() {
                return donor.getAdditionalSlotEmptyIcons();
            }
        };
    }
}
