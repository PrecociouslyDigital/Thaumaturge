package com.leclowndu93150.thaumaturge.platform.client;

import com.leclowndu93150.thaumaturge.platform.mixin.BlockRenderPropertiesAccessor;
import com.leclowndu93150.thaumaturge.platform.mixin.FluidTypeRenderPropertiesAccessor;
import com.leclowndu93150.thaumaturge.platform.mixin.ItemRenderPropertiesAccessor;
import com.leclowndu93150.thaumaturge.platform.mixin.MobEffectRenderPropertiesAccessor;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientBlockExtensions;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.extensions.common.IClientMobEffectExtensions;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fml.event.IModBusEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Posted on the mod bus during client setup. Forge 47 reads client extensions from a field that each item, block,
 * fluid type and effect fills in its own initializeClient. This event fills the same field from outside.
 */
public final class RegisterClientExtensionsEvent extends Event implements IModBusEvent {
    private final Set<Object> registered = new HashSet<>();

    public static void init(IEventBus modBus) {
        modBus.addListener((FMLClientSetupEvent event) -> modBus.post(new RegisterClientExtensionsEvent()));
    }

    public void registerItem(IClientItemExtensions extensions, Item... items) {
        for (Item item : items) {
            set(item, extensions, ((ItemRenderPropertiesAccessor) item)::thaumaturge$setRenderProperties);
        }
    }

    @SafeVarargs
    public final void registerItem(IClientItemExtensions extensions, Holder<Item>... items) {
        for (Holder<Item> item : items) {
            registerItem(extensions, item.value());
        }
    }

    public void registerBlock(IClientBlockExtensions extensions, Block... blocks) {
        for (Block block : blocks) {
            set(block, extensions, ((BlockRenderPropertiesAccessor) block)::thaumaturge$setRenderProperties);
        }
    }

    @SafeVarargs
    public final void registerBlock(IClientBlockExtensions extensions, Holder<Block>... blocks) {
        for (Holder<Block> block : blocks) {
            registerBlock(extensions, block.value());
        }
    }

    public void registerFluidType(IClientFluidTypeExtensions extensions, FluidType... types) {
        for (FluidType type : types) {
            set(type, extensions, ((FluidTypeRenderPropertiesAccessor) type)::thaumaturge$setRenderProperties);
        }
    }

    @SafeVarargs
    public final void registerFluidType(IClientFluidTypeExtensions extensions, Holder<FluidType>... types) {
        for (Holder<FluidType> type : types) {
            registerFluidType(extensions, type.value());
        }
    }

    public void registerMobEffect(IClientMobEffectExtensions extensions, MobEffect... effects) {
        for (MobEffect effect : effects) {
            set(effect, extensions, ((MobEffectRenderPropertiesAccessor) effect)::thaumaturge$setRenderProperties);
        }
    }

    @SafeVarargs
    public final void registerMobEffect(IClientMobEffectExtensions extensions, Holder<MobEffect>... effects) {
        for (Holder<MobEffect> effect : effects) {
            registerMobEffect(extensions, effect.value());
        }
    }

    public boolean isItemRegistered(Item item) {
        return registered.contains(item);
    }

    public boolean isBlockRegistered(Block block) {
        return registered.contains(block);
    }

    public boolean isFluidTypeRegistered(FluidType type) {
        return registered.contains(type);
    }

    public boolean isMobEffectRegistered(MobEffect effect) {
        return registered.contains(effect);
    }

    private void set(Object target, Object extensions, java.util.function.Consumer<Object> setter) {
        if (!registered.add(target)) {
            throw new IllegalStateException(target + " already has client extensions");
        }
        setter.accept(extensions);
    }
}
