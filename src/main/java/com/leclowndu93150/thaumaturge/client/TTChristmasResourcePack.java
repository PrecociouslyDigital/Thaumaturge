package com.leclowndu93150.thaumaturge.client;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.Thaumaturge;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.Month;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.resource.PathPackResources;

@Mod.EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class TTChristmasResourcePack {
    private static final String PACK_ID = "mod/" + TTIds.CHRISTMAS_RESOURCE_PACK;
    private static final String MOD_RESOURCES_ID = "mod_resources";
    private static final String DISABLED_YEAR_FILE = "christmas_pack_disabled.txt";
    private static final int FIRST_DAY = 24;
    private static final int LAST_DAY = 26;

    private TTChristmasResourcePack() {}

    @SubscribeEvent
    public static void onAddPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES || !isChristmas()) {
            return;
        }
        Path root = ModList.get()
                .getModFileById(TTIds.MODID)
                .getFile()
                .findResource(TTIds.CHRISTMAS_RESOURCE_PACK.getPath());
        event.addRepositorySource(packs -> packs.accept(Pack.readMetaAndCreate(
                PACK_ID,
                Component.translatable("pack.thaumaturge.christmas"),
                false,
                id -> new PathPackResources(id, true, root),
                PackType.CLIENT_RESOURCES,
                Pack.Position.TOP,
                PackSource.BUILT_IN)));
        if (!isDisabledThisYear()) {
            enable();
        }
    }

    @SubscribeEvent
    public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        if (isChristmas()) {
            event.registerReloadListener((ResourceManagerReloadListener) manager -> rememberChoice());
        }
    }

    private static boolean isChristmas() {
        LocalDate today = LocalDate.now();
        return today.getMonth() == Month.DECEMBER
                && today.getDayOfMonth() >= FIRST_DAY
                && today.getDayOfMonth() <= LAST_DAY;
    }

    private static void enable() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null) {
            return;
        }
        List<String> selected = minecraft.options.resourcePacks;
        if (selected.contains(PACK_ID)) {
            return;
        }
        if (!selected.contains(MOD_RESOURCES_ID)) {
            selected.add(MOD_RESOURCES_ID);
        }
        selected.add(PACK_ID);
    }

    private static void rememberChoice() {
        boolean enabled = Minecraft.getInstance()
                .getResourcePackRepository()
                .getSelectedIds()
                .contains(PACK_ID);
        Path file = disabledYearFile();
        try {
            if (enabled) {
                Files.deleteIfExists(file);
            } else {
                Files.createDirectories(file.getParent());
                Files.writeString(file, currentYear());
            }
        } catch (IOException e) {
            Thaumaturge.LOGGER.error("Failed to save the Christmas resource pack choice to {}", file, e);
        }
    }

    private static boolean isDisabledThisYear() {
        Path file = disabledYearFile();
        try {
            return Files.exists(file) && Files.readString(file).trim().equals(currentYear());
        } catch (IOException e) {
            Thaumaturge.LOGGER.error("Failed to read the Christmas resource pack choice from {}", file, e);
            return false;
        }
    }

    private static String currentYear() {
        return String.valueOf(LocalDate.now().getYear());
    }

    private static Path disabledYearFile() {
        return FMLPaths.CONFIGDIR.get().resolve(TTIds.MODID).resolve(DISABLED_YEAR_FILE);
    }
}
