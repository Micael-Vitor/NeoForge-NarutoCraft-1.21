package net.lycans.narutocraft.event;

import net.lycans.narutocraft.client.ModKeyBindings;
import net.lycans.narutocraft.entity.ModEntities;
import net.lycans.narutocraft.entity.client.PaperBombRenderer;
import net.lycans.narutocraft.entity.client.ScaledThrownItemRenderer;
import net.lycans.narutocraft.entity.client.gui.NarutoHudOverlay;
import net.lycans.narutocraft.entity.custom.StoryEntity;
import net.lycans.narutocraft.entity.enemies.HostileEnemyEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * Eventos exclusivos do lado do cliente (renderizadores de entidades, camadas de HUD e teclas)[cite: 9].
 */
@EventBusSubscriber(modid = "narutocraft", bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModClientEvents {

    // Skin padrão do Steve do próprio Minecraft usada temporariamente nos testes
    private static final ResourceLocation STEVE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("minecraft", "textures/entity/player/wide/steve.png");

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // 1. Renderizador do NPC genérico da história (modelo humanóide + textura conforme storyId)
        event.registerEntityRenderer(
                ModEntities.STORY_ENTITY.get(),
                context -> new HumanoidMobRenderer<StoryEntity, HumanoidModel<StoryEntity>>(
                        context,
                        new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)),
                        0.5F
                ) {
                    @Override
                    public ResourceLocation getTextureLocation(StoryEntity entity) {
                        return entity.getStoryTexture();
                    }
                }
        );

        // 2. Renderizador da entidade hostil genérica (Mizuki e futuros inimigos):
        // usa a skin do Steve por enquanto; depois você pode trocar por skins individuais por enemyId
        event.registerEntityRenderer(
                ModEntities.HOSTILE_ENEMY.get(),
                context -> new HumanoidMobRenderer<HostileEnemyEntity, HumanoidModel<HostileEnemyEntity>>(
                        context,
                        new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER)),
                        0.5F
                ) {
                    @Override
                    public ResourceLocation getTextureLocation(HostileEnemyEntity entity) {
                        return STEVE_TEXTURE;
                    }
                }
        );

        // 3. Renderizadores dos projéteis existentes[cite: 9]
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
        // Registra sua HUD principal acima da Hotbar[cite: 9]
        event.registerAbove(VanillaGuiLayers.HOTBAR, NarutoHudOverlay.ID, NarutoHudOverlay::renderLayer);
    }

    @SubscribeEvent
    public static void registerKeys(net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) {
        event.register(ModKeyBindings.TRANSFORM_KEY);
        event.register(ModKeyBindings.HUD_TOGGLE_KEY);
    }
}