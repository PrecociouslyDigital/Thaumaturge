package com.leclowndu93150.thaumaturge.platform.registries;

import com.google.common.base.Suppliers;
import com.leclowndu93150.thaumaturge.platform.component.DataComponentType;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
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
    private final boolean builtOnFirstUse;

    /**
     * Registries whose entries 1.21 code holds as Holder&lt;E&gt; and the port reads as plain E, some of them in static
     * fields. Their entries are built on first use, so a holder answers {@code get()} before Forge fills the registry.
     */
    private static final Set<ResourceKey<?>> BUILT_ON_FIRST_USE =
            Set.of(Registries.MOB_EFFECT, Registries.ATTRIBUTE, Registries.POTION);

    protected DeferredRegister(ResourceKey<? extends Registry<T>> registryKey, String namespace) {
        this(registryKey, namespace, BUILT_ON_FIRST_USE.contains(registryKey));
    }

    private DeferredRegister(
            ResourceKey<? extends Registry<T>> registryKey, String namespace, boolean builtOnFirstUse) {
        this.registryKey = registryKey;
        this.namespace = namespace;
        this.forge = net.minecraftforge.registries.DeferredRegister.create(registryKey, namespace);
        this.builtOnFirstUse = builtOnFirstUse;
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
        ResourceKey<T> key = ResourceKey.create(registryKey, id);
        DeferredHolder<T, I> holder;
        if (builtOnFirstUse) {
            Supplier<I> entry = Suppliers.memoize(() -> factory.apply(id));
            holder = new PrebuiltHolder<>(key, forge.register(name, entry), entry);
        } else {
            holder = createHolder(key, forge.register(name, () -> factory.apply(id)));
        }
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

    /** Component types are built on first use: item properties read them while items register. */
    public static class DataComponents extends DeferredRegister<DataComponentType<?>> {
        protected DataComponents(ResourceKey<Registry<DataComponentType<?>>> registryKey, String namespace) {
            super(registryKey, namespace, true);
            makeRegistry(builder -> builder.sync(false));
        }

        public <D> DeferredHolder<DataComponentType<?>, DataComponentType<D>> registerComponentType(
                String name, UnaryOperator<DataComponentType.Builder<D>> builder) {
            return register(
                    name,
                    id -> builder.apply(DataComponentType.builder()).build().bind(id));
        }
    }

    private static final class PrebuiltHolder<R, T extends R> extends DeferredHolder<R, T> {
        private final Supplier<T> entry;

        private PrebuiltHolder(ResourceKey<R> key, RegistryObject<T> object, Supplier<T> entry) {
            super(key, object);
            this.entry = entry;
        }

        @Override
        public T get() {
            return entry.get();
        }

        @Override
        public T value() {
            return entry.get();
        }
    }
}
