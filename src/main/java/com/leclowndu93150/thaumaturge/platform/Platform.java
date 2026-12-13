package com.leclowndu93150.thaumaturge.platform;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.platform.attachment.AttachmentEvents;
import com.leclowndu93150.thaumaturge.platform.attachment.AttachmentSync;
import com.leclowndu93150.thaumaturge.platform.attachment.AttachmentType;
import com.leclowndu93150.thaumaturge.platform.capabilities.CapabilityLookups;
import com.leclowndu93150.thaumaturge.platform.capabilities.RegisterCapabilitiesEvent;
import com.leclowndu93150.thaumaturge.platform.client.RegisterClientExtensionsEvent;
import com.leclowndu93150.thaumaturge.platform.client.RenderFrameEvent;
import com.leclowndu93150.thaumaturge.platform.loot.AddTableLootModifier;
import com.leclowndu93150.thaumaturge.platform.loot.CopyComponentsFunction;
import com.leclowndu93150.thaumaturge.platform.loot.LootItemRandomChanceWithEnchantedBonusCondition;
import com.leclowndu93150.thaumaturge.platform.loot.NestedLootTable;
import com.leclowndu93150.thaumaturge.platform.loot.RandomChance;
import com.leclowndu93150.thaumaturge.platform.network.RegisterPayloadHandlersEvent;
import com.leclowndu93150.thaumaturge.platform.registries.DeferredRegister;
import com.leclowndu93150.thaumaturge.platform.registries.datamaps.DataMapSync;
import com.leclowndu93150.thaumaturge.platform.registries.datamaps.DataMaps;
import com.leclowndu93150.thaumaturge.platform.registries.datamaps.RegisterDataMapTypesEvent;
import com.leclowndu93150.thaumaturge.platform.registries.datamaps.builtin.NeoForgeDataMaps;
import com.leclowndu93150.thaumaturge.platform.world.EyeHeights;
import com.leclowndu93150.thaumaturge.platform.world.Portals;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/** Wires the NeoForge-shaped shims in this package to Forge. The mod constructor calls {@link #init} first. */
public final class Platform {
    private Platform() {}

    public static void init(IEventBus modBus) {
        modBus.addListener((FMLCommonSetupEvent event) -> {
            AttachmentSync.registerPayload();
            DataMapSync.registerPayload();
            Portals.registerPayload();
            modBus.post(new RegisterPayloadHandlersEvent());
            modBus.post(new RegisterDataMapTypesEvent());
            modBus.post(new RegisterCapabilitiesEvent());
        });
        DeferredRegister<AttachmentType<?>> attachmentTypes =
                DeferredRegister.create(AttachmentType.REGISTRY_KEY, TTIds.MODID);
        attachmentTypes.makeRegistry(builder -> builder.sync(false));
        attachmentTypes.register(modBus);
        AttachmentEvents.register(modBus, MinecraftForge.EVENT_BUS);
        CurrentRegistries.init(MinecraftForge.EVENT_BUS);
        DataMaps.init(MinecraftForge.EVENT_BUS);
        NeoForgeDataMaps.init(modBus, MinecraftForge.EVENT_BUS);
        CopyComponentsFunction.register(modBus);
        AddTableLootModifier.register(modBus);
        NestedLootTable.register(modBus);
        RandomChance.register(modBus);
        LootItemRandomChanceWithEnchantedBonusCondition.register(modBus);
        CapabilityLookups.init(MinecraftForge.EVENT_BUS);
        Portals.init(MinecraftForge.EVENT_BUS);
        EyeHeights.init(MinecraftForge.EVENT_BUS);
        RenderFrameEvent.init(MinecraftForge.EVENT_BUS);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> RegisterClientExtensionsEvent.init(modBus));
    }
}
