package net.lycans.narutocraft.entity.client;

import net.lycans.narutocraft.entity.custom.TrainingDummyEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;

/**
 * Renderer temporário do boneco de treinamento usando o modelo humanoide
 * e a textura padrão do Steve.
 */
public class TrainingDummyRenderer extends HumanoidMobRenderer<TrainingDummyEntity, PlayerModel<TrainingDummyEntity>> {

    public TrainingDummyRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(TrainingDummyEntity entity) {
        return DefaultPlayerSkin.getDefaultTexture();
    }
}