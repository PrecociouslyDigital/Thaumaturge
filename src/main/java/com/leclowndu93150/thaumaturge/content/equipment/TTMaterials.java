package com.leclowndu93150.thaumaturge.content.equipment;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.world.PortArmorMaterial;
import com.leclowndu93150.thaumaturge.registry.TTItemTags;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.common.Tags;

public final class TTMaterials {
    public static final Tier TOOL_THAUMIUM = new ForgeTier(
            3, 500, 7.0F, 2.5F, 22, BlockTags.NEEDS_DIAMOND_TOOL, () -> Ingredient.of(TTItemTags.INGOTS_THAUMIUM));
    public static final Tier TOOL_VOID = new ForgeTier(
            4,
            150,
            12.0F,
            3.0F,
            10,
            Tags.Blocks.NEEDS_NETHERITE_TOOL,
            () -> Ingredient.of(TTItemTags.INGOTS_VOID_METAL));
    public static final Tier TOOL_ELEMENTAL = new ForgeTier(
            3, 1500, 9.0F, 3.0F, 18, BlockTags.NEEDS_DIAMOND_TOOL, () -> Ingredient.of(TTItemTags.INGOTS_THAUMIUM));
    public static final Tier TOOL_PRIMAL_VOID = new ForgeTier(
            4,
            500,
            12.0F,
            4.0F,
            20,
            Tags.Blocks.NEEDS_NETHERITE_TOOL,
            () -> Ingredient.of(TTItemTags.INGOTS_VOID_METAL));
    public static final Tier TOOL_CRIMSON_VOID = new ForgeTier(
            4,
            200,
            8.0F,
            3.5F,
            20,
            Tags.Blocks.NEEDS_NETHERITE_TOOL,
            () -> Ingredient.of(TTItemTags.INGOTS_VOID_METAL));

    private static final String CLOTH_SUFFIX = "_cloth";

    public static final int DURABILITY_THAUMIUM = 25;
    public static final int DURABILITY_ROBES = 25;
    public static final int DURABILITY_TRAVELLER = 25;
    public static final int DURABILITY_VOID = 10;
    public static final int DURABILITY_VOID_ROBE = 18;
    public static final int DURABILITY_FORTRESS = 40;
    public static final int DURABILITY_NETHERITE_FORTRESS = 45;
    public static final int DURABILITY_CULTIST_PLATE = 18;
    public static final int DURABILITY_CULTIST_RANGER = 18;
    public static final int DURABILITY_CULTIST_CAPTAIN = 18;
    public static final int DURABILITY_CULTIST_ROBE = 17;
    public static final int DURABILITY_CULTIST_BOOTS = 15;
    public static final int DURABILITY_CULTIST_LEADER = 30;

    public static final PortArmorMaterial ARMOR_THAUMIUM = register(
            "thaumium",
            defense(2, 5, 6, 2),
            25,
            SoundEvents.ARMOR_EQUIP_IRON,
            1.0F,
            0.0F,
            () -> Ingredient.of(TTItemTags.INGOTS_THAUMIUM),
            false);
    public static final PortArmorMaterial ARMOR_GOGGLES = register(
            "goggles_revealing",
            defense(0, 0, 0, 1),
            25,
            SoundEvents.ARMOR_EQUIP_LEATHER,
            1.0F,
            0.0F,
            () -> Ingredient.EMPTY,
            false);
    public static final PortArmorMaterial ARMOR_ROBES = register(
            "robes",
            defense(1, 2, 3, 1),
            25,
            SoundEvents.ARMOR_EQUIP_LEATHER,
            1.0F,
            0.0F,
            () -> Ingredient.of(ItemTags.WOOL),
            true);
    public static final PortArmorMaterial ARMOR_TRAVELLER = register(
            "traveller",
            defense(1, 2, 3, 1),
            25,
            SoundEvents.ARMOR_EQUIP_LEATHER,
            1.0F,
            0.0F,
            () -> Ingredient.of(Tags.Items.LEATHER),
            false);
    public static final PortArmorMaterial ARMOR_VOID = register(
            "void",
            defense(3, 6, 8, 3),
            10,
            SoundEvents.ARMOR_EQUIP_CHAIN,
            1.0F,
            0.0F,
            () -> Ingredient.of(TTItemTags.INGOTS_VOID_METAL),
            false);
    public static final PortArmorMaterial ARMOR_VOID_ROBE = register(
            "void_robe",
            defense(4, 7, 9, 4),
            10,
            SoundEvents.ARMOR_EQUIP_LEATHER,
            2.0F,
            0.0F,
            () -> Ingredient.of(TTItemTags.INGOTS_VOID_METAL),
            List.of(
                    new PortArmorMaterial.Layer(TTIds.rl("void_robe"), "_over", true),
                    new PortArmorMaterial.Layer(TTIds.rl("void_robe"), "", false)));
    public static final PortArmorMaterial ARMOR_FORTRESS = register(
            "fortress",
            defense(3, 6, 7, 3),
            25,
            SoundEvents.ARMOR_EQUIP_IRON,
            3.0F,
            0.0F,
            () -> Ingredient.of(TTItemTags.INGOTS_THAUMIUM),
            false);
    public static final PortArmorMaterial ARMOR_NETHERITE_FORTRESS = register(
            "netherite_fortress",
            defense(3, 6, 8, 3),
            25,
            SoundEvents.ARMOR_EQUIP_NETHERITE,
            3.0F,
            0.1F,
            () -> Ingredient.of(Tags.Items.INGOTS_NETHERITE),
            false);
    public static final PortArmorMaterial ARMOR_CULTIST_PLATE = register(
            "cultist_plate",
            defense(2, 5, 6, 2),
            13,
            SoundEvents.ARMOR_EQUIP_IRON,
            0.0F,
            0.0F,
            () -> Ingredient.of(Tags.Items.INGOTS_IRON),
            clothLayers("cultist_plate"));
    public static final PortArmorMaterial ARMOR_CULTIST_ROBE = register(
            "cultist_robe",
            defense(2, 4, 5, 2),
            13,
            SoundEvents.ARMOR_EQUIP_CHAIN,
            0.0F,
            0.0F,
            () -> Ingredient.of(ItemTags.WOOL),
            clothLayers("cultist_robe"));
    public static final PortArmorMaterial ARMOR_CULTIST_BOOTS = register(
            "cultist_boots",
            defense(2, 5, 6, 2),
            9,
            SoundEvents.ARMOR_EQUIP_IRON,
            0.0F,
            0.0F,
            () -> Ingredient.of(Tags.Items.INGOTS_IRON),
            false);
    public static final PortArmorMaterial ARMOR_CULTIST_RANGER = register(
            "cultist_ranger",
            defense(2, 5, 6, 2),
            13,
            SoundEvents.ARMOR_EQUIP_CHAIN,
            0.0F,
            0.0F,
            () -> Ingredient.of(Tags.Items.INGOTS_IRON),
            clothLayers("cultist_ranger"));
    public static final PortArmorMaterial ARMOR_CULTIST_CAPTAIN = register(
            "cultist_captain",
            defense(2, 5, 6, 2),
            13,
            SoundEvents.ARMOR_EQUIP_CHAIN,
            0.0F,
            0.0F,
            () -> Ingredient.of(Tags.Items.INGOTS_IRON),
            clothLayers("cultist_captain"));
    public static final PortArmorMaterial ARMOR_CULTIST_LEADER = register(
            "cultist_leader",
            defense(3, 6, 7, 3),
            20,
            SoundEvents.ARMOR_EQUIP_IRON,
            1.0F,
            0.0F,
            () -> Ingredient.of(Tags.Items.INGOTS_IRON),
            clothLayers("cultist_leader"));

    public static final PortArmorMaterial ARMOR_THAUMOSTATIC_HARNESS = register(
            "thaumostatic_harness",
            defense(1, 2, 3, 1),
            25,
            SoundEvents.ARMOR_EQUIP_LEATHER,
            0.0F,
            0.0F,
            () -> Ingredient.of(Tags.Items.INGOTS_GOLD),
            false);

    private static PortArmorMaterial register(
            String name,
            Map<ArmorItem.Type, Integer> defense,
            int enchantmentValue,
            SoundEvent equipSound,
            float toughness,
            float knockbackResistance,
            Supplier<Ingredient> repairIngredient,
            boolean dyeable) {
        List<PortArmorMaterial.Layer> layers = dyeable
                ? List.of(
                        new PortArmorMaterial.Layer(TTIds.rl(name), "", true),
                        new PortArmorMaterial.Layer(TTIds.rl(name), "_over", false))
                : List.of(new PortArmorMaterial.Layer(TTIds.rl(name)));
        return register(
                name, defense, enchantmentValue, equipSound, toughness, knockbackResistance, repairIngredient, layers);
    }

    private static PortArmorMaterial register(
            String name,
            Map<ArmorItem.Type, Integer> defense,
            int enchantmentValue,
            SoundEvent equipSound,
            float toughness,
            float knockbackResistance,
            Supplier<Ingredient> repairIngredient,
            List<PortArmorMaterial.Layer> layers) {
        return new PortArmorMaterial(
                defense, enchantmentValue, equipSound, repairIngredient, layers, toughness, knockbackResistance);
    }

    private static List<PortArmorMaterial.Layer> clothLayers(String name) {
        return List.of(
                new PortArmorMaterial.Layer(TTIds.rl(name)),
                new PortArmorMaterial.Layer(TTIds.rl(name), CLOTH_SUFFIX, true));
    }

    private static Map<ArmorItem.Type, Integer> defense(int boots, int leggings, int chestplate, int helmet) {
        return Map.of(
                ArmorItem.Type.BOOTS, boots,
                ArmorItem.Type.LEGGINGS, leggings,
                ArmorItem.Type.CHESTPLATE, chestplate,
                ArmorItem.Type.HELMET, helmet);
    }

    private TTMaterials() {}
}
