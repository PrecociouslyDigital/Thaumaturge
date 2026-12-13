package com.leclowndu93150.thaumaturge.platform.data;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.CurrentRegistries;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.data.DatapackBuiltinEntriesProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.registries.DataPackRegistriesHooks;

/**
 * The provider helpers of NeoForge's GatherDataEvent, over Forge's event. After
 * {@link #createDatapackRegistryObjects}, providers see a lookup that includes the generated registry entries.
 */
public final class GatherData {
    private final GatherDataEvent event;
    private final DataGenerator generator;
    private CompletableFuture<HolderLookup.Provider> lookupProvider;

    private GatherData(GatherDataEvent event) {
        this.event = event;
        this.generator = event.getGenerator();
        this.lookupProvider = event.getLookupProvider();
    }

    public static GatherData of(GatherDataEvent event) {
        return new GatherData(event);
    }

    @FunctionalInterface
    public interface FromOutput<T extends DataProvider> {
        T create(PackOutput output);
    }

    @FunctionalInterface
    public interface FromOutputLookup<T extends DataProvider> {
        T create(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider);
    }

    @FunctionalInterface
    public interface ItemTagsFactory {
        TagsProvider<Item> create(
                PackOutput output,
                CompletableFuture<HolderLookup.Provider> lookupProvider,
                CompletableFuture<TagsProvider.TagLookup<Block>> blockTags);
    }

    public ExistingFileHelper getExistingFileHelper() {
        return event.getExistingFileHelper();
    }

    public CompletableFuture<HolderLookup.Provider> getLookupProvider() {
        return lookupProvider;
    }

    /** Builds the patched lookup once, so the written entries and later providers share the same holders. */
    public void createDatapackRegistryObjects(RegistrySetBuilder registries) {
        lookupProvider =
                lookupProvider.thenApply(lookup -> CurrentRegistries.useForDatagen(patch(lookup, registries)));
        generator.addProvider(true, new DatapackBuiltinEntriesProvider(output(), lookupProvider, Set.of(TTIds.MODID)));
    }

    public <T extends DataProvider> T createProvider(FromOutput<T> factory) {
        return generator.addProvider(true, factory.create(output()));
    }

    public <T extends DataProvider> T createProvider(FromOutputLookup<T> factory) {
        return generator.addProvider(true, factory.create(output(), lookupProvider));
    }

    public void createBlockAndItemTags(FromOutputLookup<? extends TagsProvider<Block>> blockTags, ItemTagsFactory itemTags) {
        TagsProvider<Block> blocks = createProvider(blockTags);
        generator.addProvider(true, itemTags.create(output(), lookupProvider, blocks.contentsGetter()));
    }

    private PackOutput output() {
        return generator.getPackOutput();
    }

    /** The vanilla lookup with the generated entries added, as Forge's DatapackBuiltinEntriesProvider builds it. */
    private static HolderLookup.Provider patch(HolderLookup.Provider original, RegistrySetBuilder registries) {
        Set<?> present = new HashSet<>(registries.getEntryKeys());
        DataPackRegistriesHooks.getDataPackRegistriesWithDimensions()
                .filter(data -> !present.contains(data.key()))
                .forEach(data -> registries.add(data.key(), context -> {}));
        return registries.buildPatch(RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY), original);
    }
}
