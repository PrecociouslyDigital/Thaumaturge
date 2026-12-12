package com.leclowndu93150.thaumaturge.content.essentia.item;

import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.essentia.EssentiaList;
import com.leclowndu93150.thaumaturge.api.essentia.IItemEssentia;
import com.leclowndu93150.thaumaturge.platform.component.Components;
import com.leclowndu93150.thaumaturge.platform.component.DataComponentType;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.world.item.ItemStack;

public record ComponentEssentia<T>(
        ItemStack stack,
        Supplier<DataComponentType<T>> type,
        Function<T, AspectList> reader,
        Function<AspectList, T> writer)
        implements IItemEssentia {
    public static ComponentEssentia<EssentiaList> jar(ItemStack stack) {
        return new ComponentEssentia<>(
                stack, TTDataComponents.ESSENTIA_CONTENTS::get, EssentiaList::contents, EssentiaList::new);
    }

    public static ComponentEssentia<AspectList> phial(ItemStack stack) {
        return new ComponentEssentia<>(
                stack, TTDataComponents.ASPECTS::get, Function.identity(), Function.identity());
    }

    public static ComponentEssentia<AspectInstance> crystal(ItemStack stack) {
        return new ComponentEssentia<>(
                stack,
                TTDataComponents.CRYSTAL_ASPECT::get,
                AspectList::of,
                aspects -> aspects.entries().get(0).withAmount(1));
    }

    @Override
    public AspectList getAspects() {
        T stored = Components.get(stack, type.get());
        return stored == null ? AspectList.EMPTY : reader.apply(stored);
    }

    @Override
    public void setAspects(AspectList aspects) {
        if (aspects.isEmpty()) {
            Components.remove(stack, type.get());
        } else {
            Components.set(stack, type.get(), writer.apply(aspects));
        }
    }
}
