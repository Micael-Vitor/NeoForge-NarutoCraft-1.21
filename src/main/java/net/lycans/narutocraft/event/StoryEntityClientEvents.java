package net.lycans.narutocraft.event;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.entity.ModEntities;
import net.lycans.narutocraft.entity.custom.StoryEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = NarutoCraft.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class StoryEntityClientEvents {

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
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
    }
}