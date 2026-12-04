package net.lycans.narutocraft.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.lycans.narutocraft.entity.custom.PaperBombEntity;
import net.lycans.narutocraft.item.ModItens;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

// Renderiza o Papel Bomba deitado plano no chão e exibe o texto da contagem regressiva
public class PaperBombRenderer extends EntityRenderer<PaperBombEntity> {

    private final ItemRenderer itemRenderer;
    private final ItemStack renderStack;

    public PaperBombRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
        this.renderStack = new ItemStack(ModItens.PAPER_BOMB.get());
    }

    @Override
    public void render(PaperBombEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();

        // Rotaciona de acordo com a direção em que o jogador olhava e deita o papel no chão (90° em X)
        poseStack.mulPose(Axis.YP.rotationDegrees(-entity.getYRot()));
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        poseStack.translate(0.0D, 0.0D, -0.02D);
        poseStack.scale(0.85F, 0.85F, 0.85F);

        this.itemRenderer.renderStatic(
                this.renderStack,
                ItemDisplayContext.FIXED,
                packedLight,
                OverlayTexture.NO_OVERLAY,
                poseStack,
                buffer,
                entity.level(),
                entity.getId()
        );

        poseStack.popPose();

        // Garante que o CustomName (contagem regressiva) seja desenhado acima da entidade
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(PaperBombEntity entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}