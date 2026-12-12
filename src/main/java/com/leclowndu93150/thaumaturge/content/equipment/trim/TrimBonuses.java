package com.leclowndu93150.thaumaturge.content.equipment.trim;

import com.leclowndu93150.thaumaturge.api.items.trim.TrimMaterialBonus;
import com.leclowndu93150.thaumaturge.platform.CurrentRegistries;
import com.leclowndu93150.thaumaturge.platform.registries.datamaps.DataMaps;
import com.leclowndu93150.thaumaturge.registry.TTDataMaps;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;

public final class TrimBonuses {
    private static final TrimMaterialBonus NONE = new TrimMaterialBonus(0, 0);

    private TrimBonuses() {}

    public static TrimMaterialBonus of(ItemStack stack) {
        ArmorTrim trim = ArmorTrim.getTrim(CurrentRegistries.get(), stack).orElse(null);
        if (trim == null) {
            return NONE;
        }
        TrimMaterialBonus bonus = DataMaps.getData(trim.material(), TTDataMaps.TRIM_MATERIAL_BONUS);
        return bonus == null ? NONE : bonus;
    }
}
