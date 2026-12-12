package com.leclowndu93150.thaumaturge.registry;

import com.leclowndu93150.thaumaturge.TTIds;
import net.minecraft.resources.ResourceLocation;

public final class TTLootTables {
    public static final ResourceLocation LOOT_BAG_COMMON = key("gameplay/loot_bag_common");
    public static final ResourceLocation LOOT_BAG_UNCOMMON = key("gameplay/loot_bag_uncommon");
    public static final ResourceLocation LOOT_BAG_RARE = key("gameplay/loot_bag_rare");
    public static final ResourceLocation LORE_BOOK = key("gameplay/lore_book");
    public static final ResourceLocation CHAMPION_BAG = key("gameplay/champion_bag");

    public static final ResourceLocation EQUIPMENT_CULTIST_CLERIC = key("equipment/cultist_cleric");
    public static final ResourceLocation EQUIPMENT_CULTIST_KNIGHT = key("equipment/cultist_knight");
    public static final ResourceLocation EQUIPMENT_CULTIST_LEADER = key("equipment/cultist_leader");
    public static final ResourceLocation EQUIPMENT_CULTIST_RANGER = key("equipment/cultist_ranger");
    public static final ResourceLocation EQUIPMENT_CULTIST_RANGER_CAPTAIN = key("equipment/cultist_ranger_captain");
    public static final ResourceLocation EQUIPMENT_INHABITED_ZOMBIE = key("equipment/inhabited_zombie");

    public static final ResourceLocation TAINTED_COW = key("entities/tainted/cow");
    public static final ResourceLocation TAINTED_PIG = key("entities/tainted/pig");
    public static final ResourceLocation TAINTED_CHICKEN = key("entities/tainted/chicken");
    public static final ResourceLocation TAINTED_SHEEP = key("entities/tainted/sheep");
    public static final ResourceLocation TAINTED_VILLAGER = key("entities/tainted/villager");
    public static final ResourceLocation TAINTED_CREEPER = key("entities/tainted/creeper");

    public static final ResourceLocation TREASURE_COMMON = key("chests/treasure_common");
    public static final ResourceLocation TREASURE_UNCOMMON = key("chests/treasure_uncommon");
    public static final ResourceLocation TREASURE_RARE = key("chests/treasure_rare");
    public static final ResourceLocation TREASURE_LIBRARY = key("chests/treasure_library");
    public static final ResourceLocation TREASURE_SMITH = key("chests/treasure_smith");

    public static final ResourceLocation LABYRINTH_KEY_ROOM = key("labyrinth/reward/key_room");
    public static final ResourceLocation LABYRINTH_WARDEN = key("labyrinth/reward/warden");
    public static final ResourceLocation LABYRINTH_GOLEM = key("labyrinth/reward/golem");
    public static final ResourceLocation LABYRINTH_CRIMSON_PORTAL = key("labyrinth/reward/crimson_portal");
    public static final ResourceLocation LABYRINTH_TAINT_SWARM = key("labyrinth/reward/taint_swarm");
    public static final ResourceLocation LABYRINTH_HIEROPHANT = key("labyrinth/reward/hierophant");
    public static final ResourceLocation LABYRINTH_PRIMORDIAL_PEARL = key("labyrinth/primordial_pearl");

    private static ResourceLocation key(String path) {
        return TTIds.rl(path);
    }

    private TTLootTables() {}
}
