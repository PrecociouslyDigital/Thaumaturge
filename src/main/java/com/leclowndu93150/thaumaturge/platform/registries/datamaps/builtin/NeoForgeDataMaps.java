package com.leclowndu93150.thaumaturge.platform.registries.datamaps.builtin;

import com.leclowndu93150.thaumaturge.platform.registries.datamaps.DataMapType;
import com.leclowndu93150.thaumaturge.platform.registries.datamaps.DataMaps;
import com.leclowndu93150.thaumaturge.platform.registries.datamaps.RegisterDataMapTypesEvent;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/**
 * The NeoForge data maps the mod fills. NeoForge applies them itself. On Forge the listeners here apply them: furnace
 * fuels through FurnaceFuelBurnTimeEvent, strippables through the axe's tool modification event.
 */
public final class NeoForgeDataMaps {
    public static final DataMapType<Item, FurnaceFuel> FURNACE_FUELS = DataMapType.builder(
                    ResourceLocation.fromNamespaceAndPath("neoforge", "furnace_fuels"),
                    Registries.ITEM,
                    FurnaceFuel.CODEC)
            .build();
    public static final DataMapType<Block, Strippable> STRIPPABLES = DataMapType.builder(
                    ResourceLocation.fromNamespaceAndPath("neoforge", "strippables"),
                    Registries.BLOCK,
                    Strippable.CODEC)
            .build();

    private NeoForgeDataMaps() {}

    public static void init(IEventBus modBus, IEventBus gameBus) {
        modBus.addListener((RegisterDataMapTypesEvent event) -> {
            event.register(FURNACE_FUELS);
            event.register(STRIPPABLES);
        });
        gameBus.addListener(NeoForgeDataMaps::onFuelBurnTime);
        gameBus.addListener(NeoForgeDataMaps::onToolModification);
    }

    private static void onFuelBurnTime(FurnaceFuelBurnTimeEvent event) {
        FurnaceFuel fuel = DataMaps.getData(event.getItemStack().getItemHolder(), FURNACE_FUELS);
        if (fuel != null) {
            event.setBurnTime(fuel.burnTime());
        }
    }

    private static void onToolModification(BlockEvent.BlockToolModificationEvent event) {
        if (event.getToolAction() != ToolActions.AXE_STRIP) {
            return;
        }
        Strippable strippable = DataMaps.getData(event.getState().getBlockHolder(), STRIPPABLES);
        if (strippable != null) {
            event.setFinalState(strippable.strippedBlock().withPropertiesOf(event.getState()));
        }
    }
}
