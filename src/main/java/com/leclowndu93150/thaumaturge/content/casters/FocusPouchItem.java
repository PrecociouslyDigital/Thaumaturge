package com.leclowndu93150.thaumaturge.content.casters;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.content.research.DeviceGate;
import com.leclowndu93150.thaumaturge.content.spell.item.FocusItems;
import com.leclowndu93150.thaumaturge.platform.component.Components;
import com.leclowndu93150.thaumaturge.platform.component.ItemContainerContents;
import com.leclowndu93150.thaumaturge.platform.world.Menus;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public final class FocusPouchItem extends Item {
    public static final int SIZE = 18;

    public FocusPouchItem(Properties properties) {
        super(properties);
    }

    public static NonNullList<ItemStack> getInventory(ItemStack pouch) {
        NonNullList<ItemStack> list = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        ItemContainerContents contents = Components.get(pouch, TTDataComponents.POUCH_CONTENTS.get());
        if (contents != null) {
            contents.copyInto(list);
        }
        return list;
    }

    public static void setInventory(ItemStack pouch, NonNullList<ItemStack> list) {
        Components.set(pouch, TTDataComponents.POUCH_CONTENTS.get(), ItemContainerContents.fromItems(list));
    }

    @Override
    public void appendHoverText(ItemStack stack, Level tooltipLevel, List<Component> builder, TooltipFlag flag) {
        int count = 0;
        for (ItemStack focus : getInventory(stack)) {
            if (FocusItems.isFocus(focus)) {
                count++;
            }
        }
        builder.add(Component.translatable("tooltip.thaumaturge.focus_pouch.count", count, SIZE)
                .withStyle(ChatFormatting.DARK_PURPLE));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide() && !DeviceGate.passes(player, TTIds.rl("focus_pouch"))) {
            return new InteractionResultHolder<>(InteractionResult.CONSUME, player.getItemInHand(hand));
        }
        if (player instanceof ServerPlayer serverPlayer) {
            Menus.openMenu(
                    serverPlayer,
                    new MenuProvider() {
                        @Override
                        public Component getDisplayName() {
                            return Component.translatable("item.thaumaturge.focus_pouch");
                        }

                        @Override
                        public AbstractContainerMenu createMenu(
                                int containerId, Inventory inventory, Player menuPlayer) {
                            return new MenuFocusPouch(containerId, inventory, hand);
                        }
                    },
                    buf -> buf.writeBoolean(hand == InteractionHand.MAIN_HAND));
        }
        return new InteractionResultHolder<>(InteractionResult.SUCCESS, player.getItemInHand(hand));
    }
}
