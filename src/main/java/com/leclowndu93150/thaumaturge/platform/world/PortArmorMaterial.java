package com.leclowndu93150.thaumaturge.platform.world;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * ArmorMaterial from 1.21, a record with texture layers, answering 1.20.1's ArmorMaterial interface. Item properties
 * set durability in 1.21, so the material reports none. The first layer's asset names the material, which gives
 * 1.20.1's default armor texture the same path as that layer.
 */
public record PortArmorMaterial(
        Map<ArmorItem.Type, Integer> defense,
        int enchantmentValue,
        SoundEvent equipSound,
        Supplier<Ingredient> repairIngredient,
        List<Layer> layers,
        float toughness,
        float knockbackResistance)
        implements ArmorMaterial {
    @Override
    public int getDurabilityForType(ArmorItem.Type type) {
        return 0;
    }

    @Override
    public int getDefenseForType(ArmorItem.Type type) {
        return defense.getOrDefault(type, 0);
    }

    @Override
    public int getEnchantmentValue() {
        return enchantmentValue;
    }

    @Override
    public SoundEvent getEquipSound() {
        return equipSound;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return repairIngredient.get();
    }

    @Override
    public String getName() {
        return layers.get(0).assetName().toString();
    }

    @Override
    public float getToughness() {
        return toughness;
    }

    @Override
    public float getKnockbackResistance() {
        return knockbackResistance;
    }

    public record Layer(ResourceLocation assetName, String suffix, boolean dyeable) {
        public Layer(ResourceLocation assetName) {
            this(assetName, "", false);
        }

        public ResourceLocation texture(boolean innerModel) {
            return assetName.withPath(
                    path -> "textures/models/armor/" + path + "_layer_" + (innerModel ? 2 : 1) + suffix + ".png");
        }
    }
}
