package com.leclowndu93150.thaumaturge.client.hud;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.client.casters.RadialFocusOverlay;
import com.leclowndu93150.thaumaturge.client.render.GuiBlend;
import java.util.List;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(value = Dist.CLIENT, modid = TTIds.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class TTHudEvents {
    private TTHudEvents() {}

    @SubscribeEvent
    public static void registerLayers(RegisterGuiOverlaysEvent event) {
        HoverHudOverlay hoverHud = new HoverHudOverlay();
        LeftHudStack leftHudStack = new LeftHudStack(
                List.of(CasterHudOverlay.dialGauge(), new AuraHudOverlay(), new SanityHudOverlay()));
        KnowledgeGainOverlay knowledgeGain = new KnowledgeGainOverlay();
        CasterHudOverlay casterHud = new CasterHudOverlay();
        RechargeHudOverlay rechargeHud = new RechargeHudOverlay();
        event.registerAbove(
                VanillaGuiOverlay.EXPERIENCE_BAR.id(),
                "hover_hud",
                alphaBlended((gui, graphics, partialTick, width, height) -> hoverHud.render(graphics)));
        event.registerAbove(
                VanillaGuiOverlay.EXPERIENCE_BAR.id(),
                "left_hud_stack",
                alphaBlended((gui, graphics, partialTick, width, height) -> leftHudStack.render(graphics)));
        event.registerAbove(
                VanillaGuiOverlay.EXPERIENCE_BAR.id(),
                "knowledge_gain",
                alphaBlended((gui, graphics, partialTick, width, height) -> knowledgeGain.render(graphics)));
        event.registerAbove(
                VanillaGuiOverlay.EXPERIENCE_BAR.id(),
                "caster_hud",
                alphaBlended((gui, graphics, partialTick, width, height) -> casterHud.render(graphics)));
        event.registerAbove(
                VanillaGuiOverlay.EXPERIENCE_BAR.id(),
                "recharge_hud",
                alphaBlended((gui, graphics, partialTick, width, height) -> rechargeHud.render(graphics)));
        event.registerAbove(
                VanillaGuiOverlay.EXPERIENCE_BAR.id(),
                "radial_focus",
                GuiBlend.alphaBlendedLayer(new RadialFocusOverlay()));
    }

    private static IGuiOverlay alphaBlended(IGuiOverlay overlay) {
        return (gui, graphics, partialTick, width, height) ->
                GuiBlend.withAlphaBlend(graphics, () -> overlay.render(gui, graphics, partialTick, width, height));
    }
}
