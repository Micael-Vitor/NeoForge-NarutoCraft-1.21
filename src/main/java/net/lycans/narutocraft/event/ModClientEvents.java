package net.lycans.narutocraft.event;

import net.lycans.narutocraft.entity.ModEntities;
import net.lycans.narutocraft.entity.client.PaperBombRenderer;
import net.lycans.narutocraft.entity.client.ScaledThrownItemRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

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
}