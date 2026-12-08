package net.lycans.narutocraft.entity.client.gui;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.client.ModKeyBindings;
import net.lycans.narutocraft.network.ClientStatsData;
import net.lycans.narutocraft.stats.PlayerStats;
import net.lycans.narutocraft.stats.VitalityHealthHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * Tela interativa de Status e Atributos aberta pela tecla V.
 * - Pressionar V novamente (ou ESC) inicia a animação de enrolar o pergaminho e fecha a tela.
 * - Fundo animado: pergaminho desenrolando a partir do centro usando hud_statscreen.png.
 * - Textos em preto (0xFF000000) para leitura nítida sobre o pergaminho claro.
 */
public class NarutoStatsScreen extends Screen {

    // =========================================================
    // 1. TEXTURA DO PERGAMINHO E VELOCIDADE DE DESENROLAR
    // Troque o arquivo hud_statscreen.png quando tiver a arte final.
    // =========================================================
    public static final ResourceLocation SCROLL_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "textures/gui/hud_statscreen.png");

    private static final float UNROLL_SPEED = 0.065F;     // Velocidade da animação (maior = mais rápido)
    private static final float CONTENT_REVEAL_AT = 0.65F; // Progresso (0.0 a 1.0) em que textos e botões surgem

    private static final int SCROLL_MARGIN_X = 4;          // Margem lateral externa do pergaminho (px)
    private static final int SCROLL_MARGIN_TOP = 6;        // Margem superior do pergaminho (px)
    private static final int SCROLL_MARGIN_BOTTOM = 6;     // Margem inferior do pergaminho (px)
    private static final int ROLL_BAR_WIDTH = 6;          // Largura das hastes/rolos nas pontas do pergaminho

    // =========================================================
    // 2. BALANCEAMENTO RÁPIDO: TAMANHOS E MARGENS (24" 1920x1080)
    // Altere estes valores para mudar onde ficam os painéis laterais
    // e o quanto eles ocupam na tela.
    // =========================================================
    private static final float PANEL_WIDTH_RATIO = 0.245F;  // Largura da coluna lateral (~24.5% da tela)
    private static final int MIN_PANEL_WIDTH = 148;        // Largura mínima (px) para não quebrar em escalas altas
    private static final int MAX_PANEL_WIDTH = 245;        // Largura máxima (px) para não ficar largo demais

    private static final float PANEL_HEIGHT_RATIO = 0.63F;  // Altura da área útil (~63% da tela)
    private static final int MIN_PANEL_HEIGHT = 215;       // Altura mínima (px)
    private static final int MAX_PANEL_HEIGHT = 355;       // Altura máxima (px)

    private static final float MARGIN_X_RATIO = 0.026F;     // Margem lateral externa proporcional à largura da tela
    private static final int PANEL_INNER_PADDING = 10;      // Respiro interno entre borda e textos/botões

    private static final int ROW_STEP = 15;                 // Espaço vertical entre linhas de atributos
    private static final int BTN_SIZE = 12;                 // Tamanho de cada botão "+"

    // =========================================================
    // 3. PALETA DE CORES (Formato ARGB: 0xAARRGGBB)
    // Tudo em PRETO (0xFF000000) por enquanto para máximo contraste.
    // =========================================================
    private static final int BORDER_OUTER = 0xFF14181E;          // Contorno escuro das hastes do pergaminho
    private static final int SCROLL_ROLL_COLOR = 0xFF5A381E;     // Cor base das hastes laterais do pergaminho
    private static final int SCROLL_ROLL_HIGHLIGHT = 0xFF8C5A32; // Brilho lateral das hastes do pergaminho

    private static final int TEXT_BLACK = 0xFF000000;            // Preto puro para todos os textos por enquanto

    // Quantidade de pontos gastos por clique nos botões "+" (ex.: 1 ou 10)
    private int stepAmount = 1;

    // Progresso atual da animação de desenrolar (0.0F fechado -> 1.0F totalmente aberto)
    private float unrollProgress = 0.0F;

    // true = o pergaminho está enrolando de volta para fechar a tela
    private boolean closing = false;

    public NarutoStatsScreen() {
        super(Component.literal("Status Ninja"));
    }

    /**
     * Inicia a animação de enrolar o pergaminho ao apertar V (ou a tecla configurada) novamente.
     */
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (ModKeyBindings.HUD_TOGGLE_KEY.matches(keyCode, scanCode)) {
            if (!this.closing) {
                this.closing = true;
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    /**
     * Se o jogador fechar por ESC ou por outro meio, dispara a animação de enrolar
     * antes de destruir a tela de fato.
     */
    @Override
    public void onClose() {
        if (!this.closing && this.unrollProgress > 0.0F) {
            this.closing = true;
            return;
        }
        super.onClose();
    }

    /**
     * Desenha o fundo da tela (pergaminho desenrolando/enrolando) sem o blur padrão do Minecraft.
     */
    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // Película escura suave sem aplicar blur
        guiGraphics.fill(0, 0, this.width, this.height, 0x44000000);

        // Avança (abrindo) ou regride (enrolando para fechar) a animação a cada frame
        if (!this.closing) {
            if (this.unrollProgress < 1.0F) {
                this.unrollProgress = Math.min(1.0F, this.unrollProgress + (partialTick * UNROLL_SPEED));
            }
        } else {
            if (this.unrollProgress > 0.0F) {
                this.unrollProgress = Math.max(0.0F, this.unrollProgress - (partialTick * UNROLL_SPEED));
            }
            if (this.unrollProgress <= 0.0F) {
                super.onClose();
                return;
            }
        }

        // Curva suave (easeOutCubic) para desacelerar o pergaminho nas extremidades
        float eased = 1.0F - (float) Math.pow(1.0F - this.unrollProgress, 3.0D);

        int fullLeft = SCROLL_MARGIN_X;
        int fullRight = this.width - SCROLL_MARGIN_X;
        int fullTop = SCROLL_MARGIN_TOP;
        int fullBottom = this.height - SCROLL_MARGIN_BOTTOM;

        int fullWidth = Math.max(24, fullRight - fullLeft);
        int fullHeight = Math.max(24, fullBottom - fullTop);
        int centerX = this.width / 2;

        // Calcula a abertura horizontal a partir do centro para as laterais
        int currentHalfWidth = Math.max(8, Math.round((fullWidth / 2.0F) * eased));
        int currentLeft = Math.max(fullLeft, centerX - currentHalfWidth);
        int currentRight = Math.min(fullRight, centerX + currentHalfWidth);

        // Recorta a textura do pergaminho conforme ele desenrola/enrola
        guiGraphics.enableScissor(currentLeft, fullTop, currentRight, fullBottom);
        guiGraphics.blit(
                SCROLL_TEXTURE,
                fullLeft,
                fullTop,
                0.0F,
                0.0F,
                fullWidth,
                fullHeight,
                fullWidth,
                fullHeight
        );
        guiGraphics.disableScissor();

        // Desenha as hastes/rolos nas extremidades acompanhando o recorte
        drawScrollRoller(guiGraphics, currentLeft - ROLL_BAR_WIDTH, fullTop - 2, ROLL_BAR_WIDTH, fullHeight + 4);
        drawScrollRoller(guiGraphics, currentRight, fullTop - 2, ROLL_BAR_WIDTH, fullHeight + 4);
    }

    /**
     * Desenha uma haste/rolo vertical nas pontas do pergaminho.
     */
    private void drawScrollRoller(GuiGraphics guiGraphics, int x, int y, int width, int height) {
        guiGraphics.fill(x - 1, y - 1, x + width + 1, y + height + 1, BORDER_OUTER);
        guiGraphics.fill(x, y, x + width, y + height, SCROLL_ROLL_COLOR);
        guiGraphics.fill(x + 1, y, x + 2, y + height, SCROLL_ROLL_HIGHLIGHT);
    }

    /**
     * false = o jogo continua rodando em tempo real atrás da tela (ideal para multiplayer
     * e para ver regen de chakra/estamina ou vida mudando ao vivo).
     */
    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private int getMarginX() {
        return Math.max(8, Math.round(this.width * MARGIN_X_RATIO));
    }

    private int getPanelWidth() {
        int proportional = Math.round(this.width * PANEL_WIDTH_RATIO);
        return Math.max(MIN_PANEL_WIDTH, Math.min(MAX_PANEL_WIDTH, proportional));
    }

    private int getPanelHeight() {
        int proportional = Math.round(this.height * PANEL_HEIGHT_RATIO);
        return Math.max(MIN_PANEL_HEIGHT, Math.min(MAX_PANEL_HEIGHT, proportional));
    }

    private int getPanelTop() {
        int available = this.height - getPanelHeight();
        return Math.max(36, (available / 2) + 8);
    }

    private int getAttrStartY() {
        return getPanelTop() + 92; // Altura inicial da lista de atributos (deve bater com render())
    }

    /**
     * Chamado toda vez que a tela abre ou a janela do jogo é redimensionada.
     * Aqui criamos os botões interativos ("+" de cada atributo e o botão de multiplicador x1/x10).
     *
     * DICA PARA CRIAR NOVO ATRIBUTO COM BOTÃO "+":
     * 1. Adicione a chave do atributo em "statKeys" (ex.: "strength", "vitality", "resistance", "ninjutsu", "chakra", "speed").
     * 2. Desenhe a linha correspondente no método render(...) na mesma ordem e espaçamento.
     */
    @Override
    protected void init() {
        super.init();

        // Reinicia os estados de animação toda vez que a tela é aberta ou redimensionada
        this.unrollProgress = 0.0F;
        this.closing = false;

        int leftX = getMarginX();
        int attrStartY = getAttrStartY();
        int btnX = leftX + PANEL_INNER_PADDING;

        // Chaves dos atributos que recebem botão "+"
        String[] statKeys = {"strength", "vitality", "resistance", "ninjutsu", "chakra", "speed"};

        for (int i = 0; i < statKeys.length; i++) {
            final String key = statKeys[i];
            int y = attrStartY + (i * ROW_STEP);

            Button plusButton = Button.builder(Component.literal("+"), btn -> requestUpgrade(key, stepAmount))
                    .bounds(btnX, y - 2, BTN_SIZE, BTN_SIZE)
                    .build();
            plusButton.visible = false;
            plusButton.active = false;
            this.addRenderableWidget(plusButton);
        }

        // Botão inferior para alternar entre gastar 1 ou 10 pontos por clique
        int multY = attrStartY + (statKeys.length * ROW_STEP) + 5;
        Button multButton = Button.builder(Component.literal("x" + stepAmount), btn -> {
                    stepAmount = (stepAmount == 1) ? 10 : 1;
                    btn.setMessage(Component.literal("x" + stepAmount));
                })
                .bounds(btnX, multY, 28, 14)
                .build();
        multButton.visible = false;
        multButton.active = false;
        this.addRenderableWidget(multButton);
    }

    /**
     * Disparado quando o jogador clica no botão "+" de algum atributo.
     * Aqui você conecta o envio do pacote C2S para o servidor validar e gastar o TP.
     */
    private void requestUpgrade(String statKey, int amount) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        // TODO: Enviar pacote C2S para o servidor, por exemplo:
        // PacketDistributor.sendToServer(new UpgradeStatPacket(statKey, amount));
        mc.player.displayClientMessage(
                Component.literal("Solicitado +" + amount + " em " + statKey + " (ligar ao pacote C2S)"),
                true
        );
    }

    /**
     * Renderização principal da tela a cada frame.
     */
    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }

        // Conteúdo só aparece quando o pergaminho já abriu o suficiente e não está fechando
        boolean contentReady = !this.closing && (this.unrollProgress >= CONTENT_REVEAL_AT);

        for (var child : this.children()) {
            if (child instanceof AbstractWidget widget) {
                widget.visible = contentReady;
                widget.active = contentReady;
            }
        }

        // IMPORTANTE: super.render vem ANTES dos textos para que o renderBackground
        // (chamado dentro do super.render no 1.21) não cubra as letras!
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        if (!contentReady) {
            return;
        }

        // Busca os stats sincronizados do jogador (com fallback seguro para DEFAULT)
        PlayerStats stats = getStatsSafely();

        int marginX = getMarginX();
        int panelWidth = getPanelWidth();
        int panelHeight = getPanelHeight();
        int panelTop = getPanelTop();

        int leftX = marginX;
        int rightX = this.width - marginX - panelWidth;

        // ---------------------------------------------------------
        // 1. TOPO CENTRAL: NOME DO JOGADOR + SUB-PLACA
        // ---------------------------------------------------------
        int topBoxWidth = Math.min(220, Math.max(150, Math.round(this.width * 0.23F)));
        int topBoxX = (this.width - topBoxWidth) / 2;
        int topBoxY = Math.max(10, panelTop - 62);

        String playerName = mc.player.getName().getString();
        guiGraphics.drawString(
                this.font,
                Component.literal(playerName),
                topBoxX + (topBoxWidth - this.font.width(playerName)) / 2,
                topBoxY + 8,
                TEXT_BLACK,
                false
        );

        int subBoxWidth = topBoxWidth - 26;
        int subBoxX = (this.width - subBoxWidth) / 2;
        int subBoxY = topBoxY + 28;

        // DICA: Você pode trocar "Shinobi" por um dado dinâmico de clã/rank/forma no futuro
        String rankLabel = "Shinobi";
        guiGraphics.drawString(
                this.font,
                Component.literal(rankLabel),
                subBoxX + (subBoxWidth - this.font.width(rankLabel)) / 2,
                subBoxY + 6,
                TEXT_BLACK,
                false
        );

        // ---------------------------------------------------------
        // 2. COLUNA ESQUERDA: INFORMAÇÕES + ATRIBUTOS
        // ---------------------------------------------------------
        int infoTitleX = leftX + (panelWidth - this.font.width("INFORMAÇÕES")) / 2;
        guiGraphics.drawString(this.font, Component.literal("INFORMAÇÕES"), infoTitleX, panelTop + 11, TEXT_BLACK, false);

        int leftTextX = leftX + PANEL_INNER_PADDING;
        int infoY = panelTop + 28;

        // DICA: Para criar novos campos de informação, copie uma linha e aumente o offset Y (ex.: + 36)
        guiGraphics.drawString(this.font, Component.literal("TP: " + formatNumber(stats.tp())), leftTextX, infoY, TEXT_BLACK, false);
        guiGraphics.drawString(this.font, Component.literal("Chakra: " + formatNumber(stats.chakra())), leftTextX, infoY + 12, TEXT_BLACK, false);
        guiGraphics.drawString(this.font, Component.literal("Estamina: " + formatNumber(stats.stamina())), leftTextX, infoY + 24, TEXT_BLACK, false);

        int attrHeaderY = panelTop + 70;
        int attrTitleX = leftX + (panelWidth - this.font.width("ATRIBUTOS")) / 2;
        guiGraphics.drawString(this.font, Component.literal("ATRIBUTOS"), attrTitleX, attrHeaderY + 3, TEXT_BLACK, false);

        // Linhas de atributos alinhadas com os botões "+" criados em init()
        int attrStartY = getAttrStartY();
        int attrTextX = leftX + PANEL_INNER_PADDING + BTN_SIZE + 5;
        int valOffsetX = Math.max(36, Math.round(panelWidth * 0.24F));

        drawStatLine(guiGraphics, attrTextX, attrStartY, valOffsetX, "STR", stats.strength());
        drawStatLine(guiGraphics, attrTextX, attrStartY + ROW_STEP, valOffsetX, "VIT", stats.vitality());
        drawStatLine(guiGraphics, attrTextX, attrStartY + ROW_STEP * 2, valOffsetX, "RES", stats.resistance());
        drawStatLine(guiGraphics, attrTextX, attrStartY + ROW_STEP * 3, valOffsetX, "NIN", stats.ninjutsu());
        drawStatLine(guiGraphics, attrTextX, attrStartY + ROW_STEP * 4, valOffsetX, "CHK", stats.chakra());
        drawStatLine(guiGraphics, attrTextX, attrStartY + ROW_STEP * 5, valOffsetX, "SPD", stats.speed());

        // ---------------------------------------------------------
        // 3. COLUNA DIREITA: ESTATÍSTICAS / VALORES CALCULADOS
        // ---------------------------------------------------------
        int statsTitleX = rightX + (panelWidth - this.font.width("ESTATÍSTICAS")) / 2;
        guiGraphics.drawString(this.font, Component.literal("ESTATÍSTICAS"), statsTitleX, panelTop + 11, TEXT_BLACK, false);

        // Vida máxima real calculada pela Vitalidade (suporta valores acima de 1024)
        double maxHp = VitalityHealthHandler.calculateMaxHealth(stats, mc.player.getMaxHealth());
        // Porcentagem da velocidade limitada a 400% da corrida base
        int speedPercent = (int) Math.round(PlayerStats.calculateSpeedMultiplier(stats.speed()) * 100.0D);

        int rightTextX = rightX + PANEL_INNER_PADDING;
        int metricWidth = panelWidth - (PANEL_INNER_PADDING * 2);
        int statY = panelTop + 30;
        int metricStep = 14;

        // DICA PARA CRIAR NOVA ESTATÍSTICA NA DIREITA:
        // Chame drawMetricLine(guiGraphics, rightTextX, statY + (metricStep * N), metricWidth, "Nome", "Valor");
        drawMetricLine(guiGraphics, rightTextX, statY, metricWidth, "Dano CaC", formatNumber(stats.strength()));
        drawMetricLine(guiGraphics, rightTextX, statY + metricStep, metricWidth, "Velocidade", speedPercent + "%");
        drawMetricLine(guiGraphics, rightTextX, statY + metricStep * 2, metricWidth, "Estamina", formatNumber(stats.stamina()));
        drawMetricLine(guiGraphics, rightTextX, statY + metricStep * 3, metricWidth, "Defesa", formatNumber(stats.resistance()));
        drawMetricLine(guiGraphics, rightTextX, statY + metricStep * 4, metricWidth, "Vida", formatNumber(Math.round(maxHp)));
        drawMetricLine(guiGraphics, rightTextX, statY + metricStep * 5, metricWidth, "Ninjutsu", formatNumber(stats.ninjutsu()));
        drawMetricLine(guiGraphics, rightTextX, statY + metricStep * 6, metricWidth, "Chakra Máx.", formatNumber(stats.chakra()));

        // ---------------------------------------------------------
        // 4. CENTRO: BONECO DO JOGADOR (desenhado por último para não
        // interferir no depth buffer dos textos)
        // ---------------------------------------------------------
        int centerX = this.width / 2;
        int entityTop = subBoxY + 26;
        int entityBottom = panelTop + panelHeight - 6;
        int entityHeight = Math.max(110, entityBottom - entityTop);
        int entityScale = Math.max(46, Math.min(96, Math.round(entityHeight * 0.43F)));

        InventoryScreen.renderEntityInInventoryFollowsMouse(
                guiGraphics,
                centerX - 75,
                entityTop,
                centerX + 75,
                entityBottom,
                entityScale,
                0.0625F,
                mouseX,
                mouseY,
                mc.player
        );
    }

    /**
     * Desenha uma linha de atributo (rótulo à esquerda + valor alinhado).
     */
    private void drawStatLine(GuiGraphics guiGraphics, int x, int y, int valOffsetX, String label, int value) {
        guiGraphics.drawString(this.font, Component.literal(label), x, y, TEXT_BLACK, false);
        guiGraphics.drawString(this.font, Component.literal(formatNumber(value)), x + valOffsetX, y, TEXT_BLACK, false);
    }

    /**
     * Desenha uma linha de métrica (rótulo à esquerda + valor alinhado à direita).
     */
    private void drawMetricLine(GuiGraphics guiGraphics, int x, int y, int maxWidth, String label, String value) {
        guiGraphics.drawString(this.font, Component.literal(label), x, y, TEXT_BLACK, false);
        int valX = x + maxWidth - this.font.width(value);
        guiGraphics.drawString(this.font, Component.literal(value), valX, y, TEXT_BLACK, false);
    }

    /**
     * Formata números grandes de forma compacta (K = mil, M = milhão, B = bilhão).
     * Abaixo de 10.000 retorna o número inteiro exato.
     */
    private static String formatNumber(long value) {
        double abs = Math.abs((double) value);
        if (abs >= 1_000_000_000.0D) {
            return String.format(java.util.Locale.US, "%.2fB", value / 1_000_000_000.0D);
        }
        if (abs >= 1_000_000.0D) {
            return String.format(java.util.Locale.US, "%.2fM", value / 1_000_000.0D);
        }
        if (abs >= 10_000.0D) {
            return String.format(java.util.Locale.US, "%.2fK", value / 1_000.0D);
        }
        return Long.toString(value);
    }

    /**
     * Obtém com segurança os stats sincronizados no cliente.
     */
    private static PlayerStats getStatsSafely() {
        try {
            PlayerStats synced = ClientStatsData.get();
            return synced != null ? synced : PlayerStats.DEFAULT;
        } catch (Throwable ignored) {
            return PlayerStats.DEFAULT;
        }
    }
}
