package net.lycans.narutocraft.entity.client.gui;

import java.util.Locale;
import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.client.ClientTransformState;
import net.lycans.narutocraft.network.ClientStatsData;
import net.lycans.narutocraft.stats.PlayerStats;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.resources.ResourceLocation;

public class NarutoHudOverlay implements LayeredDraw.Layer {

    // =========================================================
    // POSIÇÃO, TAMANHO E BALANCEAMENTO VISUAL (Ajuste rápido)
    // =========================================================
    private static final int HUD_X = 12;
    private static final int HUD_Y = 12;

    // Dimensões exibidas na tela (faixa horizontal longa e vertical compacta)
    private static final int BAR_DISPLAY_WIDTH = 204;
    private static final int BAR_DISPLAY_HEIGHT = 14;

    // Dimensões reais (em píxeis) dos ficheiros PNG de Vida e Chakra
    private static final int LIFE_TEX_WIDTH = 256;
    private static final int LIFE_TEX_HEIGHT = 32;
    private static final int CHAKRA_TEX_WIDTH = 256;
    private static final int CHAKRA_TEX_HEIGHT = 32;

    // Limite percentual para alternar a barra de vida verde para vermelha (ex.: 0.25F = 25%)
    private static final float LOW_HEALTH_THRESHOLD = 0.25F;

    // Espaçamento vertical curto entre as barras
    private static final int BAR_GAP_Y = 0;

    // Barra secundária / estamina logo abaixo do chakra
    private static final int STAMINA_OFFSET_X = 18;
    private static final int STAMINA_WIDTH = 184;
    private static final int STAMINA_HEIGHT = 8;
    private static final int STAMINA_TEX_WIDTH = 256;
    private static final int STAMINA_TEX_HEIGHT = 16;

    // Ícone único de transformação cíclica (à direita das barras)
    private static final int TRANSFORM_ICON_SIZE = 28;
    private static final int TRANSFORM_ICON_TEX_SIZE = 32;
    private static final int TRANSFORM_OFFSET_X = -4;
    private static final int TRANSFORM_OFFSET_Y = 0;

    // Configuração dos números dentro de cada barra (estilo DMZ)
    private static final float TEXT_SCALE = 0.72F;
    private static final int TEXT_COLOR = 0xFFFFFFFF;
    private static final boolean TEXT_SHADOW = true;

    // =========================================================
    // CAMINHOS DAS TEXTURAS (Ajuste conforme os nomes dos teus PNGs)
    // =========================================================
    private static final ResourceLocation LIFE_BAR_GREEN =
            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "textures/gui/bar_life_green.png");
    private static final ResourceLocation LIFE_BAR_RED =
            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "textures/gui/bar_life_red.png");

    private static final ResourceLocation CHAKRA_BAR_FILL =
            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "textures/gui/bar_chakra_blue.png");

    private static final ResourceLocation STAMINA_BAR_FILL =
            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "textures/gui/bar_stamina.png");

    private static final ResourceLocation TRANSFORM_ICON =
            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "textures/gui/transform_icon.png");

    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "naruto_hud_main");

    @Override
    public void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) {
            return;
        }

        PlayerStats stats = resolvePlayerStats();

        // 1. Leitura dos status do personagem
        int currentHealth = Math.max(0, Math.round(mc.player.getHealth()));
        int maxHealth = Math.max(1, Math.round(mc.player.getMaxHealth()));

        int currentChakra = Math.max(0, stats.currentChakra());
        int maxChakra = Math.max(1, stats.chakra());

        int currentStamina = readCurrentStamina(mc);
        int maxStamina = Math.max(1, readMaxStamina(mc));

        // Estado da transformação cíclica
        int currentStage = ClientTransformState.getCurrentStage();
        int maxStages = ClientTransformState.getMaxStages();
        float chargeProgress = ClientTransformState.getChargeProgress();

        float healthRatio = clampRatio(currentHealth, maxHealth);
        float chakraRatio = clampRatio(currentChakra, maxChakra);
        float staminaRatio = clampRatio(currentStamina, maxStamina);

        // 2. Barra de Vida (verde normal / vermelha em vida baixa)
        ResourceLocation lifeTex = (healthRatio <= LOW_HEALTH_THRESHOLD) ? LIFE_BAR_RED : LIFE_BAR_GREEN;
        renderBar(
                guiGraphics,
                lifeTex,
                HUD_X,
                HUD_Y,
                BAR_DISPLAY_WIDTH,
                BAR_DISPLAY_HEIGHT,
                LIFE_TEX_WIDTH,
                LIFE_TEX_HEIGHT,
                healthRatio
        );
        drawCenteredBarText(
                mc,
                guiGraphics,
                formatStatPair(currentHealth, maxHealth),
                HUD_X,
                HUD_Y,
                BAR_DISPLAY_WIDTH,
                BAR_DISPLAY_HEIGHT
        );

        // 3. Barra de Chakra (logo abaixo da vida)
        int chakraX = HUD_X + 8;
        int chakraY = HUD_Y + BAR_DISPLAY_HEIGHT + BAR_GAP_Y;
        renderBar(
                guiGraphics,
                CHAKRA_BAR_FILL,
                chakraX,
                chakraY,
                BAR_DISPLAY_WIDTH,
                BAR_DISPLAY_HEIGHT,
                CHAKRA_TEX_WIDTH,
                CHAKRA_TEX_HEIGHT,
                chakraRatio
        );
        drawCenteredBarText(
                mc,
                guiGraphics,
                formatStatPair(currentChakra, maxChakra),
                chakraX,
                chakraY,
                BAR_DISPLAY_WIDTH,
                BAR_DISPLAY_HEIGHT
        );

        // 4. Barra de Estamina (abaixo do chakra)
        int staminaX = HUD_X + STAMINA_OFFSET_X;
        int staminaY = chakraY + BAR_DISPLAY_HEIGHT + BAR_GAP_Y;
        renderBar(
                guiGraphics,
                STAMINA_BAR_FILL,
                staminaX,
                staminaY,
                STAMINA_WIDTH,
                STAMINA_HEIGHT,
                STAMINA_TEX_WIDTH,
                STAMINA_TEX_HEIGHT,
                staminaRatio
        );
        drawCenteredBarText(
                mc,
                guiGraphics,
                formatStatPair(currentStamina, maxStamina),
                staminaX,
                staminaY,
                STAMINA_WIDTH,
                STAMINA_HEIGHT
        );

        // 5. Ícone único de transformação com preenchimento cíclico
        int iconX = HUD_X + BAR_DISPLAY_WIDTH + TRANSFORM_OFFSET_X;
        int iconY = HUD_Y + TRANSFORM_OFFSET_Y;

        renderCyclicTransformIcon(
                guiGraphics,
                TRANSFORM_ICON,
                iconX,
                iconY,
                TRANSFORM_ICON_SIZE,
                TRANSFORM_ICON_TEX_SIZE,
                currentStage,
                maxStages,
                chargeProgress
        );
    }

    private static PlayerStats resolvePlayerStats() {
        // Troque get() pelo nome exato do getter estático da tua classe ClientStatsData
        PlayerStats synced = ClientStatsData.get();
        return synced != null ? synced : PlayerStats.DEFAULT;
    }

    private static int readCurrentStamina(Minecraft mc) {
        return 80;
    }

    private static int readMaxStamina(Minecraft mc) {
        return 100;
    }

    private static float clampRatio(int current, int max) {
        if (max <= 0) {
            return 0.0F;
        }
        return Math.max(0.0F, Math.min(1.0F, (float) current / (float) max));
    }

    private static String formatStatPair(int current, int max) {
        return String.format(Locale.US, "%,d/%,d", current, max);
    }

    private static void renderBar(
            GuiGraphics guiGraphics,
            ResourceLocation fillTex,
            int x,
            int y,
            int displayWidth,
            int displayHeight,
            int texWidth,
            int texHeight,
            float ratio
    ) {
        float clamped = Math.max(0.0F, Math.min(1.0F, ratio));
        int fillWidth = Math.round(displayWidth * clamped);

        if (fillWidth > 0 && fillTex != null) {
            int srcFillWidth = Math.round(texWidth * clamped);
            guiGraphics.blit(fillTex, x, y, 0, 0, fillWidth, displayHeight, srcFillWidth, texHeight);
        }
    }

    private static void renderCyclicTransformIcon(
            GuiGraphics guiGraphics,
            ResourceLocation iconTex,
            int x,
            int y,
            int displaySize,
            int texSize,
            int currentStage,
            int maxStages,
            float chargeProgress
    ) {
        if (iconTex == null) {
            return;
        }

        // Desenha o ícone na primeira forma (base)
        guiGraphics.blit(iconTex, x, y, 0, 0, displaySize, displaySize, texSize, texSize);

        // Enquanto houver transformações disponíveis e estiver carregando, preenche de baixo para cima
        boolean canTransformMore = currentStage < maxStages;
        float clamped = Math.max(0.0F, Math.min(1.0F, chargeProgress));

        if (canTransformMore && clamped > 0.0F) {
            int fillHeight = Math.round(displaySize * clamped);
            int srcFillHeight = Math.round(texSize * clamped);

            int drawY = y + (displaySize - fillHeight);
            int srcY = texSize - srcFillHeight;

            guiGraphics.setColor(1.0F, 0.92F, 0.55F, 0.9F);
            guiGraphics.blit(iconTex, x, drawY, 0, srcY, displaySize, fillHeight, texSize, srcFillHeight);
            guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    private static void drawCenteredBarText(
            Minecraft mc,
            GuiGraphics guiGraphics,
            String text,
            int barX,
            int barY,
            int barWidth,
            int barHeight
    ) {
        float centerX = barX + (barWidth / 2.0F);
        float centerY = barY + (barHeight / 2.0F);

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(centerX, centerY, 0.0F);
        guiGraphics.pose().scale(TEXT_SCALE, TEXT_SCALE, 1.0F);

        int textWidth = mc.font.width(text);
        int drawX = -Math.round(textWidth / 2.0F);
        int drawY = -Math.round(mc.font.lineHeight / 2.0F);

        guiGraphics.drawString(mc.font, text, drawX, drawY, TEXT_COLOR, TEXT_SHADOW);
        guiGraphics.pose().popPose();
    }
}