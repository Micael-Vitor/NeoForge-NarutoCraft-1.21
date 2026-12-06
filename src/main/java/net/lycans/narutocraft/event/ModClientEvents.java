package net.lycans.narutocraft.event;

import net.lycans.narutocraft.client.ModKeyBindings;
import net.lycans.narutocraft.entity.ModEntities;
import net.lycans.narutocraft.entity.client.PaperBombRenderer;
import net.lycans.narutocraft.entity.client.ScaledThrownItemRenderer;
import net.lycans.narutocraft.entity.client.gui.NarutoHudOverlay;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(modid = "narutocraft", bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModClientEvents {

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.KUNAI.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.SHURIKEN.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.GIANT_SHURIKEN.get(),
                context -> new ScaledThrownItemRenderer<>(context, 5.0F));
        event.registerEntityRenderer(ModEntities.BOMB_KUNAI.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.SENBON.get(),
                context -> new ScaledThrownItemRenderer<>(context, 0.7f));
        event.registerEntityRenderer(ModEntities.SMOKE_BOMB.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.PAPER_BOMB.get(), PaperBombRenderer::new);
        event.registerEntityRenderer(ModEntities.LIGHT_BOMB.get(), ThrownItemRenderer::new);
    }

    @SubscribeEvent
    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        // Registra sua HUD principal acima da Hotbar
        event.registerAbove(VanillaGuiLayers.HOTBAR, NarutoHudOverlay.ID, NarutoHudOverlay::renderLayer);

        // Se você mantiver o GuardCrosshairOverlay, ele pode continuar onde está,
        // pois é uma camada diferente (crosshair vs layer).
        // Caso prefira, você pode integrar a lógica do escudo dentro desta nova HUD.
    }

    @SubscribeEvent
    public static void registerKeys(net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) {
        event.register(ModKeyBindings.TRANSFORM_KEY);
        event.register(ModKeyBindings.HUD_TOGGLE_KEY);
    }

}