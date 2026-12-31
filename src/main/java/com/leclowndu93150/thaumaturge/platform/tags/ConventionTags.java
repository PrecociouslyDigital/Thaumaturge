package com.leclowndu93150.thaumaturge.platform.tags;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.tags.IntrinsicHolderTagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

/**
 * NeoForge's common tags that Forge 47 has no constant for, under forge: with the same path. NeoForge's own data fills
 * them with vanilla entries. Forge's does not, so the tag providers add those entries through
 * {@link Items#addVanillaMembers} and {@link Blocks#addVanillaMembers}.
 */
public final class ConventionTags {
    private ConventionTags() {}

    public static final class Biomes {
        public static final TagKey<Biome> NO_DEFAULT_MONSTERS =
                TagKey.create(Registries.BIOME, new ResourceLocation("forge", "no_default_monsters"));

        private Biomes() {}
    }

    public static final class Items {
        public static final TagKey<Item> BUCKETS_EMPTY = tag("buckets/empty");
        public static final TagKey<Item> BUCKETS_WATER = tag("buckets/water");
        public static final TagKey<Item> BUCKETS_MILK = tag("buckets/milk");
        public static final TagKey<Item> CROPS_CACTUS = tag("crops/cactus");
        public static final TagKey<Item> CROPS_SUGAR_CANE = tag("crops/sugar_cane");
        public static final TagKey<Item> PLAYER_WORKSTATIONS_CRAFTING_TABLES =
                tag("player_workstations/crafting_tables");
        public static final TagKey<Item> PLAYER_WORKSTATIONS_FURNACES = tag("player_workstations/furnaces");
        public static final TagKey<Item> STRIPPED_LOGS = tag("stripped_logs");
        public static final TagKey<Item> STRIPPED_WOODS = tag("stripped_woods");
        public static final TagKey<Item> MELEE_WEAPON_TOOLS = tag("tools/melee_weapon");
        public static final TagKey<Item> MINING_TOOL_TOOLS = tag("tools/mining_tool");

        private static final Map<TagKey<Item>, List<Item>> VANILLA_MEMBERS = Map.of(
                BUCKETS_EMPTY, List.of(net.minecraft.world.item.Items.BUCKET),
                BUCKETS_WATER, List.of(net.minecraft.world.item.Items.WATER_BUCKET),
                BUCKETS_MILK, List.of(net.minecraft.world.item.Items.MILK_BUCKET),
                CROPS_CACTUS, List.of(net.minecraft.world.item.Items.CACTUS),
                CROPS_SUGAR_CANE, List.of(net.minecraft.world.item.Items.SUGAR_CANE),
                PLAYER_WORKSTATIONS_CRAFTING_TABLES, List.of(net.minecraft.world.item.Items.CRAFTING_TABLE),
                PLAYER_WORKSTATIONS_FURNACES, List.of(net.minecraft.world.item.Items.FURNACE));

        private Items() {}

        /** Adds the vanilla entries. The stripped log and wood tags copy the block tags of the same name. */
        public static void addVanillaMembers(
                Function<TagKey<Item>, IntrinsicHolderTagsProvider.IntrinsicTagAppender<Item>> tag) {
            VANILLA_MEMBERS.forEach((key, items) -> tag.apply(key).add(items.toArray(Item[]::new)));
        }

        private static TagKey<Item> tag(String path) {
            return ItemTags.create(new ResourceLocation("forge", path));
        }
    }

    public static final class Blocks {
        public static final TagKey<Block> PLAYER_WORKSTATIONS_CRAFTING_TABLES =
                tag("player_workstations/crafting_tables");
        public static final TagKey<Block> PLAYER_WORKSTATIONS_FURNACES = tag("player_workstations/furnaces");
        public static final TagKey<Block> STRIPPED_LOGS = tag("stripped_logs");
        public static final TagKey<Block> STRIPPED_WOODS = tag("stripped_woods");

        private static final Map<TagKey<Block>, List<Block>> VANILLA_MEMBERS = Map.of(
                PLAYER_WORKSTATIONS_CRAFTING_TABLES, List.of(net.minecraft.world.level.block.Blocks.CRAFTING_TABLE),
                PLAYER_WORKSTATIONS_FURNACES, List.of(net.minecraft.world.level.block.Blocks.FURNACE),
                STRIPPED_LOGS,
                        List.of(
                                net.minecraft.world.level.block.Blocks.STRIPPED_OAK_LOG,
                                net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_LOG,
                                net.minecraft.world.level.block.Blocks.STRIPPED_BIRCH_LOG,
                                net.minecraft.world.level.block.Blocks.STRIPPED_JUNGLE_LOG,
                                net.minecraft.world.level.block.Blocks.STRIPPED_ACACIA_LOG,
                                net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_LOG,
                                net.minecraft.world.level.block.Blocks.STRIPPED_MANGROVE_LOG,
                                net.minecraft.world.level.block.Blocks.STRIPPED_CHERRY_LOG,
                                net.minecraft.world.level.block.Blocks.STRIPPED_CRIMSON_STEM,
                                net.minecraft.world.level.block.Blocks.STRIPPED_WARPED_STEM),
                STRIPPED_WOODS,
                        List.of(
                                net.minecraft.world.level.block.Blocks.STRIPPED_OAK_WOOD,
                                net.minecraft.world.level.block.Blocks.STRIPPED_SPRUCE_WOOD,
                                net.minecraft.world.level.block.Blocks.STRIPPED_BIRCH_WOOD,
                                net.minecraft.world.level.block.Blocks.STRIPPED_JUNGLE_WOOD,
                                net.minecraft.world.level.block.Blocks.STRIPPED_ACACIA_WOOD,
                                net.minecraft.world.level.block.Blocks.STRIPPED_DARK_OAK_WOOD,
                                net.minecraft.world.level.block.Blocks.STRIPPED_MANGROVE_WOOD,
                                net.minecraft.world.level.block.Blocks.STRIPPED_CHERRY_WOOD,
                                net.minecraft.world.level.block.Blocks.STRIPPED_CRIMSON_HYPHAE,
                                net.minecraft.world.level.block.Blocks.STRIPPED_WARPED_HYPHAE));

        private Blocks() {}

        public static void addVanillaMembers(
                Function<TagKey<Block>, IntrinsicHolderTagsProvider.IntrinsicTagAppender<Block>> tag) {
            VANILLA_MEMBERS.forEach((key, blocks) -> tag.apply(key).add(blocks.toArray(Block[]::new)));
        }

        private static TagKey<Block> tag(String path) {
            return BlockTags.create(new ResourceLocation("forge", path));
        }
    }
}
