package net.lycans.narutocraft.entity.client.gui;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.client.ModKeyBindings;
import net.lycans.narutocraft.network.ClientStatsData;
import net.lycans.narutocraft.stats.PlayerStats;
import net.lycans.narutocraft.stats.VitalityHealthHandler;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class NarutoHudOverlay {

    // =========================================================
    // BALANCEAMENTO RÁPIDO: POSIÇÃO, PAINEL E CORES (Ajuste fácil)
    // =========================================================
    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "naruto_stats_hud");

    public static final ResourceLocation HUD_STATS_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "textures/gui/hud_stats.png");

    // Tamanho da textura HUD_STATS.png e borda para 9-slice
    private static final int TEX_WIDTH = 64;
    private static final int TEX_HEIGHT = 64;
    private static final int BORDER_SIZE = 4;

    private static final int PANEL_X = 10;
    private static final int PANEL_Y = 10;
    private static final int PANEL_WIDTH = 162;
    private static final int PANEL_HEIGHT = 86;

    private static final int BAR_X = PANEL_X + 9;
    private static final int BAR_WIDTH = 144;
    private static final int BAR_HEIGHT = 11;
    private static final int BAR_SPACING = 14;

    private static final int BAR_BG = 0xCC202026;
    private static final int HP_COLOR = 0xFFD32F2F;
    private static final int CHAKRA_COLOR = 0xFF1976D2;
    private static final int STAMINA_COLOR = 0xFFFBC02D;
    private static final int BAR_TEXT_COLOR = 0xFFFFFFFF;
    private static final int STAT_TEXT_COLOR = 0xFF1B1B1F;

    public static void renderLayer(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.player.isSpectator()) {
            return;
        }
        if (!ModKeyBindings.isHudVisible()) {
            return;
        }

        PlayerStats stats = getStatsSafely();
        Font font = mc.font;

        int maxHealth = Math.max(1, (int) Math.round(
                VitalityHealthHandler.calculateMaxHealth(stats, mc.player.getMaxHealth())
        ));
        double rawCurrent = VitalityHealthHandler.getCurrentHealth(mc.player, stats);
        float vanillaMax = mc.player.getMaxHealth();
        if (maxHealth > vanillaMax && mc.player.getHealth() >= vanillaMax - 0.01F && rawCurrent <= vanillaMax) {
            rawCurrent = maxHealth;
        }
        int currentHealth = Math.max(0, Math.min(maxHealth, (int) Math.round(rawCurrent)));

        int currentChakra = Math.max(0, stats.currentChakra());
        int maxChakra = Math.max(1, stats.chakra());

        int currentStamina = Math.max(0, stats.currentStamina());
        int maxStamina = Math.max(1, stats.stamina());

        // Painel base usando HUD_STATS.png (compatível com GuiGraphics do NeoForge 1.21.1)
        guiGraphics.blit(
                HUD_STATS_TEXTURE,
                PANEL_X,
                PANEL_Y,
                0.0F,
                0.0F,
                PANEL_WIDTH,
                PANEL_HEIGHT,
                PANEL_WIDTH,
                PANEL_HEIGHT
        );

        int y = PANEL_Y + 8;
        drawBar(guiGraphics, font, BAR_X, y, "HP", currentHealth, maxHealth, HP_COLOR);
        y += BAR_SPACING;

        drawBar(guiGraphics, font, BAR_X, y, "CHK", currentChakra, maxChakra, CHAKRA_COLOR);
        y += BAR_SPACING;

        drawBar(guiGraphics, font, BAR_X, y, "STM", currentStamina, maxStamina, STAMINA_COLOR);

        // Valores dos atributos dentro do painel
        int statsY = PANEL_Y + 52;
        String row1 = "STR: " + stats.strength() + "   VIT: " + stats.vitality() + "   RES: " + stats.resistance();
        String row2 = "NIN: " + stats.ninjutsu() + "   TP: " + stats.tp();

        guiGraphics.drawString(font, Component.literal(row1), BAR_X, statsY, STAT_TEXT_COLOR, false);
        guiGraphics.drawString(font, Component.literal(row2), BAR_X, statsY + 11, STAT_TEXT_COLOR, false);
    }

    private static void drawBar(
            GuiGraphics guiGraphics,
            Font font,
            int x,
            int y,
            String label,
            int current,
            int max,
            int fillColor
    ) {
        float ratio = Math.max(0.0F, Math.min(1.0F, (float) current / (float) Math.max(1, max)));
        int fillWidth = Math.round(BAR_WIDTH * ratio);

        guiGraphics.fill(x, y, x + BAR_WIDTH, y + BAR_HEIGHT, BAR_BG);
        if (fillWidth > 0) {
            guiGraphics.fill(x, y, x + fillWidth, y + BAR_HEIGHT, fillColor);
        }

        String text = label + " " + current + "/" + max;
        Component component = Component.literal(text);
        int textX = x + ((BAR_WIDTH - font.width(component)) / 2);
        int textY = y + ((BAR_HEIGHT - font.lineHeight) / 2) + 1;
        guiGraphics.drawString(font, component, textX, textY, BAR_TEXT_COLOR, true);
    }

    private static PlayerStats getStatsSafely() {
        try {
            PlayerStats synced = ClientStatsData.get();
            return synced != null ? synced : PlayerStats.DEFAULT;
        } catch (Throwable ignored) {
            return PlayerStats.DEFAULT;
        }
    }
}