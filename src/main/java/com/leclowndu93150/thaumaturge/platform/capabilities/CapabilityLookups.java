package com.leclowndu93150.thaumaturge.platform.capabilities;

import com.leclowndu93150.thaumaturge.TTIds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import org.jspecify.annotations.Nullable;

/**
 * Holds capability registrations and answers lookups. The recipes turn level.getCapability(cap, pos, side),
 * stack.getCapability(cap) and entity.getCapability(cap) into calls here. Registrations for Forge-backed
 * capabilities are also attached to Forge's capability system, so other mods see them, and lookups fall back to
 * Forge for objects from other mods.
 */
public final class CapabilityLookups {
    private static final ResourceLocation FORGE_BRIDGE = new ResourceLocation(TTIds.MODID, "capabilities");
    private static final Map<BlockCapability<?, ?>, Map<BlockEntityType<?>, List<ICapabilityProvider<?, ?, ?>>>>
            BLOCK_ENTITIES = new HashMap<>();
    private static final Map<BlockCapability<?, ?>, Map<Block, List<IBlockCapabilityProvider<?, ?>>>> BLOCKS =
            new HashMap<>();
    private static final Map<ItemCapability<?, ?>, Map<Item, List<ICapabilityProvider<?, ?, ?>>>> ITEMS =
            new HashMap<>();
    private static final Map<EntityCapability<?, ?>, Map<EntityType<?>, List<ICapabilityProvider<?, ?, ?>>>> ENTITIES =
            new HashMap<>();

    private CapabilityLookups() {}

    public static void init(IEventBus gameBus) {
        gameBus.addGenericListener(BlockEntity.class, CapabilityLookups::attachToBlockEntity);
        gameBus.addGenericListener(ItemStack.class, CapabilityLookups::attachToItem);
        gameBus.addGenericListener(Entity.class, CapabilityLookups::attachToEntity);
    }

    static void registerBlockEntity(
            BlockCapability<?, ?> cap, BlockEntityType<?> type, ICapabilityProvider<?, ?, ?> p) {
        BLOCK_ENTITIES
                .computeIfAbsent(cap, c -> new HashMap<>())
                .computeIfAbsent(type, t -> new ArrayList<>())
                .add(p);
    }

    static void registerBlock(BlockCapability<?, ?> cap, Block block, IBlockCapabilityProvider<?, ?> p) {
        BLOCKS.computeIfAbsent(cap, c -> new HashMap<>())
                .computeIfAbsent(block, b -> new ArrayList<>())
                .add(p);
    }

    static void registerItem(ItemCapability<?, ?> cap, Item item, ICapabilityProvider<?, ?, ?> p) {
        ITEMS.computeIfAbsent(cap, c -> new HashMap<>())
                .computeIfAbsent(item, i -> new ArrayList<>())
                .add(p);
    }

    static void registerEntity(EntityCapability<?, ?> cap, EntityType<?> type, ICapabilityProvider<?, ?, ?> p) {
        ENTITIES.computeIfAbsent(cap, c -> new HashMap<>())
                .computeIfAbsent(type, t -> new ArrayList<>())
                .add(p);
    }

    static boolean isBlockRegistered(BlockCapability<?, ?> cap, Block block) {
        return BLOCKS.getOrDefault(cap, Map.of()).containsKey(block);
    }

    static boolean isItemRegistered(ItemCapability<?, ?> cap, Item item) {
        return ITEMS.getOrDefault(cap, Map.of()).containsKey(item);
    }

    static boolean isEntityRegistered(EntityCapability<?, ?> cap, EntityType<?> type) {
        return ENTITIES.getOrDefault(cap, Map.of()).containsKey(type);
    }

    public static <T, C> @Nullable T getCapability(Level level, BlockCapability<T, C> cap, BlockPos pos, C context) {
        BlockState state = level.getBlockState(pos);
        BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
        return getCapability(level, cap, pos, state, blockEntity, context);
    }

    @SuppressWarnings("unchecked")
    public static <T, C> @Nullable T getCapability(
            Level level,
            BlockCapability<T, C> cap,
            BlockPos pos,
            @Nullable BlockState state,
            @Nullable BlockEntity blockEntity,
            C context) {
        BlockState blockState = state != null ? state : level.getBlockState(pos);
        for (IBlockCapabilityProvider<?, ?> provider :
                BLOCKS.getOrDefault(cap, Map.of()).getOrDefault(blockState.getBlock(), List.of())) {
            T value = ((IBlockCapabilityProvider<T, C>) provider)
                    .getCapability(level, pos, blockState, blockEntity, context);
            if (value != null) {
                return value;
            }
        }
        if (blockEntity == null) {
            return null;
        }
        T value = fromProviders(
                BLOCK_ENTITIES.getOrDefault(cap, Map.of()).get(blockEntity.getType()), blockEntity, context);
        return value != null ? value : fromForge(cap.forge(), blockEntity, context);
    }

    public static <T> @Nullable T getCapability(ItemStack stack, ItemCapability<T, Void> cap) {
        return getCapability(stack, cap, null);
    }

    public static <T, C> @Nullable T getCapability(ItemStack stack, ItemCapability<T, C> cap, C context) {
        T value = fromProviders(ITEMS.getOrDefault(cap, Map.of()).get(stack.getItem()), stack, context);
        return value != null ? value : fromForge(cap.forge(), stack, context);
    }

    public static <T> @Nullable T getCapability(Entity entity, EntityCapability<T, Void> cap) {
        return getCapability(entity, cap, null);
    }

    public static <T, C> @Nullable T getCapability(Entity entity, EntityCapability<T, C> cap, C context) {
        T value = fromProviders(ENTITIES.getOrDefault(cap, Map.of()).get(entity.getType()), entity, context);
        return value != null ? value : fromForge(cap.forge(), entity, context);
    }

    /** NeoForge caches capability lookups and needs telling when they change. These lookups do not cache. */
    public static void invalidate(Object holder) {}

    @SuppressWarnings("unchecked")
    private static <T, C> @Nullable T fromProviders(
            @Nullable List<ICapabilityProvider<?, ?, ?>> providers, Object object, C context) {
        if (providers == null) {
            return null;
        }
        for (ICapabilityProvider<?, ?, ?> provider : providers) {
            T value = ((ICapabilityProvider<Object, C, T>) provider).getCapability(object, context);
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    private static <T> @Nullable T fromForge(
            @Nullable Capability<T> forge,
            net.minecraftforge.common.capabilities.ICapabilityProvider holder,
            Object context) {
        if (forge == null) {
            return null;
        }
        return holder.getCapability(forge, context instanceof Direction side ? side : null)
                .resolve()
                .orElse(null);
    }

    private static void attachToBlockEntity(AttachCapabilitiesEvent<BlockEntity> event) {
        BlockEntity blockEntity = event.getObject();
        attach(event, BLOCK_ENTITIES, blockEntity.getType(), blockEntity, cap -> ((BlockCapability<?, ?>) cap).forge());
    }

    private static void attachToItem(AttachCapabilitiesEvent<ItemStack> event) {
        ItemStack stack = event.getObject();
        attach(event, ITEMS, stack.getItem(), stack, cap -> ((ItemCapability<?, ?>) cap).forge());
    }

    private static void attachToEntity(AttachCapabilitiesEvent<Entity> event) {
        Entity entity = event.getObject();
        attach(event, ENTITIES, entity.getType(), entity, cap -> ((EntityCapability<?, ?>) cap).forge());
    }

    /** Offers this object's registrations for Forge-backed capabilities through Forge's getCapability. */
    @SuppressWarnings("unchecked")
    private static <K> void attach(
            AttachCapabilitiesEvent<?> event,
            Map<?, Map<K, List<ICapabilityProvider<?, ?, ?>>>> registrations,
            K key,
            Object object,
            java.util.function.Function<Object, @Nullable Capability<?>> forgeOf) {
        Map<Capability<?>, List<ICapabilityProvider<?, ?, ?>>> bridged = new HashMap<>();
        registrations.forEach((cap, byKey) -> {
            Capability<?> forge = forgeOf.apply(cap);
            List<ICapabilityProvider<?, ?, ?>> providers = byKey.get(key);
            if (forge != null && providers != null) {
                bridged.computeIfAbsent(forge, f -> new ArrayList<>()).addAll(providers);
            }
        });
        if (bridged.isEmpty()) {
            return;
        }
        event.addCapability(FORGE_BRIDGE, new net.minecraftforge.common.capabilities.ICapabilityProvider() {
            @Override
            public <X> LazyOptional<X> getCapability(Capability<X> capability, @Nullable Direction side) {
                X value = fromProviders(bridged.get(capability), object, side);
                return value == null ? LazyOptional.empty() : LazyOptional.of(() -> value);
            }
        });
    }
}
