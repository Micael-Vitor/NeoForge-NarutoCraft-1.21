package net.lycans.narutocraft.entity.client.gui;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.stats.GuardStateHandler;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

// Desenha um ícone de escudo na crosshair enquanto o jogador está defendendo
@EventBusSubscriber(modid = NarutoCraft.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class GuardCrosshairOverlay {

    // Textura 16x16 do ícone de escudo em assets/narutocraft/textures/gui/guard_shield.png
    private static final ResourceLocation SHIELD_ICON =
            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "textures/item/guard_shield.png");

    // Variáveis centralizadas para ajuste rápido de tamanho e posição na tela
    private static final int ICON_SIZE = 12;      // Tamanho do ícone desenhado na tela (px)
    private static final int OFFSET_X = 0;        // Deslocamento horizontal em relação ao centro
    private static final int OFFSET_Y = 12;       // Deslocamento vertical (12 = logo abaixo da crosshair)

    @SubscribeEvent
    public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(
                VanillaGuiLayers.CROSSHAIR,
                ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "guard_crosshair_shield"),
                GuardCrosshairOverlay::renderShieldIndicator
        );
    }

    private static void renderShieldIndicator(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;

        if (player == null || mc.options.hideGui || mc.screen != null) {
            return;
        }

        // Só exibe se o botão direito estiver pressionado e os itens nas mãos permitirem defesa
        boolean holdingRightClick = mc.options.keyUse.isDown();
        if (!holdingRightClick || !GuardStateHandler.canGuardWithCurrentItems(player)) {
            return;
        }

        int centerX = guiGraphics.guiWidth() / 2;
        int centerY = guiGraphics.guiHeight() / 2;

        int drawX = centerX - (ICON_SIZE / 2) + OFFSET_X;
        int drawY = centerY - (ICON_SIZE / 2) + OFFSET_Y;

        guiGraphics.blit(
                SHIELD_ICON,
                drawX,
                drawY,
                0.0F,
                0.0F,
                ICON_SIZE,
                ICON_SIZE,
                ICON_SIZE,
                ICON_SIZE
        );
    }
}