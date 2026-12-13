package com.leclowndu93150.thaumaturge.content.wands;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.wands.IWandVisStorage;
import com.leclowndu93150.thaumaturge.api.wands.WandCap;
import com.leclowndu93150.thaumaturge.api.wands.WandRod;
import com.leclowndu93150.thaumaturge.api.wands.WandVis;
import java.util.Map;
import java.util.Objects;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegisterEvent;

/**
 * Wand parts registered only in JUnit runs, because wand stacks store parts as NBT and so need registered ones. The
 * rods keep their vis in the storage the current test passes to {@link #useStorage}.
 */
@Mod.EventBusSubscriber(modid = TTIds.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class TestWandParts {
    private static IWandVisStorage storage;

    private static final IWandVisStorage CURRENT_STORAGE = new IWandVisStorage() {
        @Override
        public WandVis getVis(ItemStack stack) {
            return Objects.requireNonNull(storage, "No test storage").getVis(stack);
        }

        @Override
        public void setVis(ItemStack stack, WandVis charge) {
            Objects.requireNonNull(storage, "No test storage").setVis(stack, charge);
        }
    };

    public static final WandCap HALF_COST_CAP = new WandCap(0.5F, Map.of(), 1, TTIds.rl("test_cap"));
    public static final WandCap DOUBLE_COST_CAP = new WandCap(2.0F, Map.of(), 1, TTIds.rl("test_expensive_cap"));

    private static final Map<Integer, WandRod> RODS_BY_CAPACITY =
            Map.of(50, newRod(50), 9_999_999, newRod(9_999_999), Integer.MAX_VALUE, newRod(Integer.MAX_VALUE));

    private TestWandParts() {}

    public static WandRod rod(int capacity) {
        return Objects.requireNonNull(RODS_BY_CAPACITY.get(capacity), () -> "No test rod with capacity " + capacity);
    }

    public static void useStorage(IWandVisStorage testStorage) {
        storage = testStorage;
    }

    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(WandCap.REGISTRY_KEY, helper -> {
            helper.register(TTIds.rl("test_half_cost"), HALF_COST_CAP);
            helper.register(TTIds.rl("test_double_cost"), DOUBLE_COST_CAP);
        });
        event.register(
                WandRod.REGISTRY_KEY,
                helper -> RODS_BY_CAPACITY.forEach(
                        (capacity, rod) -> helper.register(TTIds.rl("test_capacity_" + capacity), rod)));
    }

    private static WandRod newRod(int capacity) {
        return new WandRod(capacity, 1, TTIds.rl("test_rod"), null, false, false, false, null, CURRENT_STORAGE);
    }
}
