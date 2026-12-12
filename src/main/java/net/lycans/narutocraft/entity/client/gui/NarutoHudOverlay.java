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
    // BALANCEAMENTO RÁPIDO: POSIÇÃO, TEXTURAS E ÍCONE (Ajuste fácil)
    // =========================================================
    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "naruto_stats_hud");

    public static final ResourceLocation TRANSFORM_ICON =
            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "textures/gui/transform_icon.png");

    public static final ResourceLocation HP_HIGH_BAR_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "textures/gui/bar_life_green.png");

    public static final ResourceLocation HP_LOW_BAR_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "textures/gui/bar_life_red.png");

    public static final ResourceLocation CHAKRA_BAR_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "textures/gui/bar_chakra_blue.png");

    private static final float LOW_HP_THRESHOLD = 0.25F;

    private static final int HUD_X = 10;
    private static final int HUD_Y = 10;

    private static final int BAR_WIDTH = 148;
    private static final int BAR_HEIGHT = 18;
    private static final int BAR_SPACING = 21;

    private static final int TEXT_OFFSET_X = 0;
    private static final int TEXT_OFFSET_Y = 0;

    private static final int BAR_TEXTURE_WIDTH = 148;
    private static final int BAR_TEXTURE_HEIGHT = 18;

    private static final int TRANSFORM_ICON_SIZE = 28;
    private static final int TRANSFORM_ICON_GAP = 6;
    private static final int TRANSFORM_ICON_OFFSET_Y = 0;

    private static final int BG_COLOR = 0xAA14141A;
    private static final int EMPTY_BAR_TINT_BG = 0x6614141A;
    private static final int BORDER_COLOR = 0xFF3A3A4A;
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

        float hpRatio = Math.max(0.0F, Math.min(1.0F, (float) currentHealth / (float) Math.max(1, maxHealth)));
        ResourceLocation hpTexture = (hpRatio <= LOW_HP_THRESHOLD) ? HP_LOW_BAR_TEXTURE : HP_HIGH_BAR_TEXTURE;

        int y = HUD_Y;

        drawTexturedBarWithCenteredText(guiGraphics, font, HUD_X, y, "HP", currentHealth, maxHealth, hpTexture);
        y += BAR_SPACING;

        drawTexturedBarWithCenteredText(guiGraphics, font, HUD_X, y, "CHK", currentChakra, maxChakra, CHAKRA_BAR_TEXTURE);
        y += BAR_SPACING;

        drawSolidBarWithCenteredText(guiGraphics, font, HUD_X, y, "STM", currentStamina, maxStamina, STAMINA_COLOR);

        int iconX = HUD_X + BAR_WIDTH + TRANSFORM_ICON_GAP;
        int iconY = HUD_Y + TRANSFORM_ICON_OFFSET_Y;
        drawTransformIcon(guiGraphics, iconX, iconY);
    }

    private static void drawTexturedBarWithCenteredText(
            GuiGraphics guiGraphics,
            Font font,
            int x,
            int y,
            String label,
            int current,
            int max,
            ResourceLocation barTexture
    ) {
        float ratio = Math.max(0.0F, Math.min(1.0F, (float) current / (float) Math.max(1, max)));
        int fillWidth = Math.round(BAR_WIDTH * ratio);

        try {
            guiGraphics.setColor(0.35F, 0.35F, 0.35F, 1.0F);
            guiGraphics.blit(
                    barTexture,
                    x,
                    y,
                    0.0F,
                    0.0F,
                    BAR_WIDTH,
                    BAR_HEIGHT,
                    BAR_TEXTURE_WIDTH,
                    BAR_TEXTURE_HEIGHT
            );

            guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            if (fillWidth > 0) {
                guiGraphics.enableScissor(x, y, x + fillWidth, y + BAR_HEIGHT);
                guiGraphics.blit(
                        barTexture,
                        x,
                        y,
                        0.0F,
                        0.0F,
                        BAR_WIDTH,
                        BAR_HEIGHT,
                        BAR_TEXTURE_WIDTH,
                        BAR_TEXTURE_HEIGHT
                );
                guiGraphics.disableScissor();
            }
        } catch (Throwable ignored) {
            guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            guiGraphics.fill(x, y, x + BAR_WIDTH, y + BAR_HEIGHT, EMPTY_BAR_TINT_BG);
        }

        drawCenteredBarText(guiGraphics, font, x, y, label, current, max);
    }

    private static void drawSolidBarWithCenteredText(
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

        guiGraphics.fill(x - 1, y - 1, x + BAR_WIDTH + 1, y + BAR_HEIGHT + 1, BORDER_COLOR);
        guiGraphics.fill(x, y, x + BAR_WIDTH, y + BAR_HEIGHT, BG_COLOR);

        if (fillWidth > 0) {
            guiGraphics.fill(x, y, x + fillWidth, y + BAR_HEIGHT, fillColor);
        }

        drawCenteredBarText(guiGraphics, font, x, y, label, current, max);
    }

    private static void drawCenteredBarText(
            GuiGraphics guiGraphics,
            Font font,
            int x,
            int y,
            String label,
            int current,
            int max
    ) {
        String text = label + " " + current + "/" + max;
        Component component = Component.literal(text);
        int textX = x + ((BAR_WIDTH - font.width(component)) / 2) + TEXT_OFFSET_X;
        int textY = y + ((BAR_HEIGHT - font.lineHeight) / 2) + 1 + TEXT_OFFSET_Y;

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