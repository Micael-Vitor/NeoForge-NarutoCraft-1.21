package net.lycans.narutocraft.entity.client.gui;

import net.lycans.narutocraft.NarutoCraft;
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
    // BALANCEAMENTO RÁPIDO: POSIÇÃO, BARRAS E ÍCONE (Ajuste fácil)
    // =========================================================
    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "naruto_stats_hud");

    public static final ResourceLocation TRANSFORM_ICON =
            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "textures/gui/transform_icon.png");

    private static final int HUD_X = 10;
    private static final int HUD_Y = 10;

    private static final int BAR_WIDTH = 130;
    private static final int BAR_HEIGHT = 11;
    private static final int BAR_SPACING = 15;

    // Ícone de transformação ao lado das barras
    private static final int TRANSFORM_ICON_SIZE = 24;
    private static final int TRANSFORM_ICON_GAP = 6;
    private static final int TRANSFORM_ICON_OFFSET_Y = 0;

    private static final int BG_COLOR = 0xAA14141A;
    private static final int BORDER_COLOR = 0xFF3A3A4A;
    private static final int HP_COLOR = 0xFFE53935;
    private static final int CHAKRA_COLOR = 0xFF1E88E5;
    private static final int STAMINA_COLOR = 0xFFFDD835;
    private static final int TEXT_COLOR = 0xFFFFFFFF;

    public static void renderLayer(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.player.isSpectator()) {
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

        int y = HUD_Y;

        // Barra 1: Vida (texto dentro da barra)
        drawBarWithCenteredText(guiGraphics, font, HUD_X, y, "HP", currentHealth, maxHealth, HP_COLOR);
        y += BAR_SPACING;

        // Barra 2: Chakra (texto dentro da barra)
        drawBarWithCenteredText(guiGraphics, font, HUD_X, y, "CHK", currentChakra, maxChakra, CHAKRA_COLOR);
        y += BAR_SPACING;

        // Barra 3: Estamina (texto dentro da barra)
        drawBarWithCenteredText(guiGraphics, font, HUD_X, y, "STM", currentStamina, maxStamina, STAMINA_COLOR);

        // Ícone de transformação (transform_icon)
        int iconX = HUD_X + BAR_WIDTH + TRANSFORM_ICON_GAP;
        int iconY = HUD_Y + TRANSFORM_ICON_OFFSET_Y;
        drawTransformIcon(guiGraphics, iconX, iconY);
    }

    private static void drawBarWithCenteredText(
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

        // Borda e fundo
        guiGraphics.fill(x - 1, y - 1, x + BAR_WIDTH + 1, y + BAR_HEIGHT + 1, BORDER_COLOR);
        guiGraphics.fill(x, y, x + BAR_WIDTH, y + BAR_HEIGHT, BG_COLOR);

        // Preenchimento
        if (fillWidth > 0) {
            guiGraphics.fill(x, y, x + fillWidth, y + BAR_HEIGHT, fillColor);
        }

        // Texto centralizado dentro da barra
        String text = label + " " + current + "/" + max;
        Component component = Component.literal(text);
        int textWidth = font.width(component);
        int textX = x + ((BAR_WIDTH - textWidth) / 2);
        int textY = y + ((BAR_HEIGHT - font.lineHeight) / 2) + 1;

        guiGraphics.drawString(font, component, textX, textY, TEXT_COLOR, true);
    }

    private static void drawTransformIcon(GuiGraphics guiGraphics, int x, int y) {
        guiGraphics.fill(x - 1, y - 1, x + TRANSFORM_ICON_SIZE + 1, y + TRANSFORM_ICON_SIZE + 1, BORDER_COLOR);
        guiGraphics.fill(x, y, x + TRANSFORM_ICON_SIZE, y + TRANSFORM_ICON_SIZE, BG_COLOR);

        try {
            guiGraphics.blit(
                    TRANSFORM_ICON,
                    x,
                    y,
                    0.0F,
                    0.0F,
                    TRANSFORM_ICON_SIZE,
                    TRANSFORM_ICON_SIZE,
                    TRANSFORM_ICON_SIZE,
                    TRANSFORM_ICON_SIZE
            );
        } catch (Throwable ignored) {
            // Mantém o quadro caso a textura ainda não exista no caminho padrão
        }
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