package com.leclowndu93150.thaumaturge.platform.component;

import com.leclowndu93150.thaumaturge.platform.codec.ByteBufCodecs;
import com.leclowndu93150.thaumaturge.platform.codec.RegistryFriendlyByteBuf;
import com.leclowndu93150.thaumaturge.platform.codec.StreamCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

/** ItemContainerContents from 1.21: the stacks of a container item, saved as a list of slots and stacks. */
public final class ItemContainerContents {
    public static final ItemContainerContents EMPTY = new ItemContainerContents(List.of());
    private static final Codec<Slot> SLOT_CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    Codec.intRange(0, 255).fieldOf("slot").forGetter(Slot::index),
                    ItemStack.CODEC.fieldOf("item").forGetter(Slot::item))
            .apply(instance, Slot::new));
    public static final Codec<ItemContainerContents> CODEC =
            SLOT_CODEC.listOf().xmap(ItemContainerContents::fromSlots, ItemContainerContents::asSlots);
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemContainerContents> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC);

    private final List<ItemStack> items;

    private ItemContainerContents(List<ItemStack> items) {
        this.items = items;
    }

    public static ItemContainerContents fromItems(List<ItemStack> items) {
        int last = items.size() - 1;
        while (last >= 0 && items.get(last).isEmpty()) {
            last--;
        }
        List<ItemStack> copies = new ArrayList<>();
        for (int i = 0; i <= last; i++) {
            copies.add(items.get(i).copy());
        }
        return copies.isEmpty() ? EMPTY : new ItemContainerContents(List.copyOf(copies));
    }

    public void copyInto(NonNullList<ItemStack> target) {
        for (int i = 0; i < target.size(); i++) {
            target.set(i, i < items.size() ? items.get(i).copy() : ItemStack.EMPTY);
        }
    }

    public Stream<ItemStack> stream() {
        return items.stream().map(ItemStack::copy);
    }

    public Stream<ItemStack> nonEmptyStream() {
        return items.stream().filter(stack -> !stack.isEmpty()).map(ItemStack::copy);
    }

    public Iterable<ItemStack> nonEmptyItems() {
        return items.stream().filter(stack -> !stack.isEmpty()).toList();
    }

    public int getSlots() {
        return items.size();
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof ItemContainerContents contents) || contents.items.size() != items.size()) {
            return false;
        }
        for (int i = 0; i < items.size(); i++) {
            if (!ItemStack.matches(items.get(i), contents.items.get(i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int hashCode() {
        int hash = 1;
        for (ItemStack stack : items) {
            hash = hash * 31 + (stack.isEmpty() ? 0 : stack.getItem().hashCode() * 31 + stack.getCount());
        }
        return hash;
    }

    private static ItemContainerContents fromSlots(List<Slot> slots) {
        int size = slots.stream().mapToInt(Slot::index).max().orElse(-1) + 1;
        NonNullList<ItemStack> items = NonNullList.withSize(size, ItemStack.EMPTY);
        slots.forEach(slot -> items.set(slot.index(), slot.item()));
        return fromItems(items);
    }

    private static List<Slot> asSlots(ItemContainerContents contents) {
        List<Slot> slots = new ArrayList<>();
        for (int i = 0; i < contents.items.size(); i++) {
            if (!contents.items.get(i).isEmpty()) {
                slots.add(new Slot(i, contents.items.get(i)));
            }
        }
        return slots;
    }

    private record Slot(int index, ItemStack item) {}
}
