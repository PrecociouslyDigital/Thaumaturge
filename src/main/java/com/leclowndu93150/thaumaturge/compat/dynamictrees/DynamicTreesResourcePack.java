package com.leclowndu93150.thaumaturge.compat.dynamictrees;

import com.leclowndu93150.thaumaturge.TTIds;
import java.nio.file.Path;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.resource.PathPackResources;

@Mod.EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class DynamicTreesResourcePack {
    private DynamicTreesResourcePack() {}

    @SubscribeEvent
    public static void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES || !ModList.get().isLoaded("dynamictrees")) {
            return;
        }

        event.addRepositorySource(packConsumer -> {
            ResourceLocation packId = TTIds.rl("resourcepacks/dynamictrees");
            Path packPath = ModList.get()
                    .getModFileById(TTIds.MODID)
                    .getFile()
                    .findResource("resourcepacks/dynamictrees");
            Pack pack = Pack.readMetaAndCreate(
                    packId.toString(),
                    Component.literal("Thaumaturge Dynamic Trees"),
                    false,
                    packResourcesId -> new PathPackResources(packResourcesId, false, packPath),
                    PackType.CLIENT_RESOURCES,
                    Pack.Position.TOP,
                    PackSource.BUILT_IN);
            packConsumer.accept(pack);
        });
    }
}
