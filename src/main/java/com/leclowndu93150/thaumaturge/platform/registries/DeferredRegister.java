package com.leclowndu93150.thaumaturge.platform.registries;

import com.google.common.base.Suppliers;
import com.leclowndu93150.thaumaturge.platform.component.DataComponentType;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;

/** Registers a mod's entries of one registry. Entries come back as {@link DeferredHolder}s. */
public class DeferredRegister<T> {
    private final ResourceKey<? extends Registry<T>> registryKey;
    private final String namespace;
    private final net.minecraftforge.registries.DeferredRegister<T> forge;
    private final List<DeferredHolder<T, ? extends T>> entries = new ArrayList<>();

    protected DeferredRegister(ResourceKey<? extends Registry<T>> registryKey, String namespace) {
        this.registryKey = registryKey;
        this.namespace = namespace;
        this.forge = net.minecraftforge.registries.DeferredRegister.create(registryKey, namespace);
    }

    public static <T> DeferredRegister<T> create(ResourceKey<? extends Registry<T>> registryKey, String namespace) {
        return new DeferredRegister<>(registryKey, namespace);
    }

    public static <T> DeferredRegister<T> create(Registry<T> registry, String namespace) {
        return new DeferredRegister<>(registry.key(), namespace);
    }

    public static Blocks createBlocks(String namespace) {
        return new Blocks(namespace);
    }

    public static Items createItems(String namespace) {
        return new Items(namespace);
    }

    public static DataComponents createDataComponents(
            ResourceKey<Registry<DataComponentType<?>>> registryKey, String namespace) {
        return new DataComponents(registryKey, namespace);
    }

    public <I extends T> DeferredHolder<T, I> register(String name, Supplier<? extends I> factory) {
        return register(name, id -> factory.get());
    }

    public <I extends T> DeferredHolder<T, I> register(String name, Function<ResourceLocation, ? extends I> factory) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(namespace, name);
        RegistryObject<I> object = forge.register(name, () -> factory.apply(id));
        DeferredHolder<T, I> holder = createHolder(ResourceKey.create(registryKey, id), object);
        entries.add(holder);
        return holder;
    }

    protected <I extends T> DeferredHolder<T, I> createHolder(ResourceKey<T> key, RegistryObject<I> object) {
        return new DeferredHolder<>(key, object);
    }

    /**
     * Creates the registry this register fills. Returns a view that reads the registry once Forge has built it,
     * during {@code NewRegistryEvent}.
     */
    public Registry<T> makeRegistry(Consumer<RegistryBuilder<T>> configure) {
        RegistryBuilder<T> builder = new RegistryBuilder<>();
        configure.accept(builder);
        forge.makeRegistry(builder::toForge);
        return new RegistryView<>(registryKey);
    }

    public void register(IEventBus modBus) {
        forge.register(modBus);
    }

    public Collection<DeferredHolder<T, ? extends T>> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    public ResourceKey<? extends Registry<T>> getRegistryKey() {
        return registryKey;
    }

    public ResourceLocation getRegistryName() {
        return registryKey.location();
    }

    public String getNamespace() {
        return namespace;
    }

    public TagKey<T> createTagKey(String path) {
        return createTagKey(ResourceLocation.fromNamespaceAndPath(namespace, path));
    }

    public TagKey<T> createTagKey(ResourceLocation id) {
        return TagKey.create(registryKey, id);
    }

    public static class Blocks extends DeferredRegister<Block> {
        protected Blocks(String namespace) {
            super(Registries.BLOCK, namespace);
        }

        @Override
        public <B extends Block> DeferredBlock<B> register(String name, Supplier<? extends B> factory) {
            return (DeferredBlock<B>) super.register(name, factory);
        }

        @Override
        public <B extends Block> DeferredBlock<B> register(
                String name, Function<ResourceLocation, ? extends B> factory) {
            return (DeferredBlock<B>) super.register(name, factory);
        }

        public <B extends Block> DeferredBlock<B> registerBlock(
                String name,
                Function<BlockBehaviour.Properties, ? extends B> factory,
                BlockBehaviour.Properties properties) {
            return register(name, () -> factory.apply(properties));
        }

        public <B extends Block> DeferredBlock<B> registerBlock(
                String name, Function<BlockBehaviour.Properties, ? extends B> factory) {
            return registerBlock(name, factory, BlockBehaviour.Properties.of());
        }

        public DeferredBlock<Block> registerSimpleBlock(String name, BlockBehaviour.Properties properties) {
            return registerBlock(name, Block::new, properties);
        }

        public DeferredBlock<Block> registerSimpleBlock(String name) {
            return registerSimpleBlock(name, BlockBehaviour.Properties.of());
        }

        @Override
        protected <I extends Block> DeferredHolder<Block, I> createHolder(
                ResourceKey<Block> key, RegistryObject<I> object) {
            return new DeferredBlock<>(key, object);
        }
    }

    public static class Items extends DeferredRegister<Item> {
        protected Items(String namespace) {
            super(Registries.ITEM, namespace);
        }

        @Override
        public <I extends Item> DeferredItem<I> register(String name, Supplier<? extends I> factory) {
            return (DeferredItem<I>) super.register(name, factory);
        }

        @Override
        public <I extends Item> DeferredItem<I> register(String name, Function<ResourceLocation, ? extends I> factory) {
            return (DeferredItem<I>) super.register(name, factory);
        }

        public <I extends Item> DeferredItem<I> registerItem(
                String name, Function<Item.Properties, ? extends I> factory, Item.Properties properties) {
            return register(name, () -> factory.apply(properties));
        }

        public <I extends Item> DeferredItem<I> registerItem(
                String name, Function<Item.Properties, ? extends I> factory) {
            return registerItem(name, factory, new Item.Properties());
        }

        public DeferredItem<Item> registerSimpleItem(String name, Item.Properties properties) {
            return registerItem(name, Item::new, properties);
        }

        public DeferredItem<Item> registerSimpleItem(String name) {
            return registerSimpleItem(name, new Item.Properties());
        }

        public DeferredItem<BlockItem> registerSimpleBlockItem(
                String name, Supplier<? extends Block> block, Item.Properties properties) {
            return register(name, () -> new BlockItem(block.get(), properties));
        }

        public DeferredItem<BlockItem> registerSimpleBlockItem(String name, Supplier<? extends Block> block) {
            return registerSimpleBlockItem(name, block, new Item.Properties());
        }

        public DeferredItem<BlockItem> registerSimpleBlockItem(Holder<Block> block, Item.Properties properties) {
            String name = block.unwrapKey().orElseThrow().location().getPath();
            return registerSimpleBlockItem(name, block::value, properties);
        }

        public DeferredItem<BlockItem> registerSimpleBlockItem(Holder<Block> block) {
            return registerSimpleBlockItem(block, new Item.Properties());
        }

        @Override
        protected <I extends Item> DeferredHolder<Item, I> createHolder(
                ResourceKey<Item> key, RegistryObject<I> object) {
            return new DeferredItem<>(key, object);
        }
    }

    public static class DataComponents extends DeferredRegister<DataComponentType<?>> {
        private final Map<ResourceLocation, Supplier<? extends DataComponentType<?>>> types = new HashMap<>();

        protected DataComponents(ResourceKey<Registry<DataComponentType<?>>> registryKey, String namespace) {
            super(registryKey, namespace);
            makeRegistry(builder -> builder.sync(false));
        }

        /**
         * Builds each type once, on first use, so its holder answers {@code get()} before the registry fills in.
         * Item properties read component types while items register, and Forge fills mod registries after items.
         */
        @Override
        public <I extends DataComponentType<?>> DeferredHolder<DataComponentType<?>, I> register(
                String name, Function<ResourceLocation, ? extends I> factory) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(getNamespace(), name);
            Supplier<I> type = Suppliers.memoize(() -> factory.apply(id));
            types.put(id, type);
            return super.register(name, ignored -> type.get());
        }

        @Override
        @SuppressWarnings("unchecked")
        protected <I extends DataComponentType<?>> DeferredHolder<DataComponentType<?>, I> createHolder(
                ResourceKey<DataComponentType<?>> key, RegistryObject<I> object) {
            Supplier<I> type = (Supplier<I>) types.get(key.location());
            return new DeferredHolder<>(key, object) {
                @Override
                public I get() {
                    return type.get();
                }

                @Override
                public I value() {
                    return type.get();
                }
            };
        }

        public <D> DeferredHolder<DataComponentType<?>, DataComponentType<D>> registerComponentType(
                String name, UnaryOperator<DataComponentType.Builder<D>> builder) {
            return register(
                    name,
                    id -> builder.apply(DataComponentType.builder()).build().bind(id));
        }
    }
}
