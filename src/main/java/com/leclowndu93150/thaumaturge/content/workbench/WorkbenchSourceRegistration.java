package com.leclowndu93150.thaumaturge.content.workbench;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.recipe.RegisterWorkbenchAuraSourcesEvent;
import com.leclowndu93150.thaumaturge.api.recipe.RegisterWorkbenchVisSourcesEvent;
import com.leclowndu93150.thaumaturge.content.aura.relay.VisRelayWorkbenchSource;
import com.leclowndu93150.thaumaturge.registry.TTWorkbenchSources;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod.EventBusSubscriber(modid = TTIds.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class WorkbenchSourceRegistration {
    private WorkbenchSourceRegistration() {}

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            RegisterWorkbenchVisSourcesEvent visSources = new RegisterWorkbenchVisSourcesEvent();
            visSources.register(new VisRelayWorkbenchSource());
            ModLoader.get().postEvent(visSources);
            TTWorkbenchSources.registerVisSources(visSources.sources());

            RegisterWorkbenchAuraSourcesEvent auraSources = new RegisterWorkbenchAuraSourcesEvent();
            ModLoader.get().postEvent(auraSources);
            TTWorkbenchSources.registerAuraSources(auraSources.sources());
        });
    }
}
