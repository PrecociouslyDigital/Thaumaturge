package com.leclowndu93150.thaumaturge.compat.ftblibrary;

import com.leclowndu93150.thaumaturge.client.screen.casters.focal.FocalManipulatorScreen;
import dev.ftb.mods.ftblibrary.sidebar.SidebarGroupGuiButton;
import java.util.List;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;

final class FtbLibrarySidebar {
    private FtbLibrarySidebar() {}

    static void hideOnFullScreenMenus() {
        MinecraftForge.EVENT_BUS.addListener(
                EventPriority.LOWEST,
                false,
                ScreenEvent.Init.Post.class,
                event -> {
                    if (event.getScreen() instanceof FocalManipulatorScreen) {
                        List.copyOf(event.getListenersList()).stream()
                                .filter(SidebarGroupGuiButton.class::isInstance)
                                .forEach(event::removeListener);
                    }
                });
    }
}
