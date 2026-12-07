package net.lycans.narutocraft.entity.client.gui;

import net.lycans.narutocraft.network.ClientStatsData;
import net.lycans.narutocraft.stats.PlayerStats;
import net.lycans.narutocraft.stats.VitalityHealthHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;

/**
 * Tela interativa de Status e Atributos aberta pela tecla V.
 * Divide a tela em:
 * - Painel esquerdo: Informações básicas + Atributos com botões "+" para gastar TP
 * - Centro: Prévia do personagem acompanhando o mouse
 * - Painel direito: Estatísticas / métricas calculadas para visualização
 */
public class NarutoStatsScreen extends Screen {

    // =========================================================
    // 1. BALANCEAMENTO RÁPIDO: TAMANHO E POSIÇÃO DOS PAINÉIS
    // Altere estes valores para mudar onde ficam os painéis laterais
    // e o quanto eles ocupam na tela.
    // =========================================================
    private static final int PANEL_WIDTH = 150;        // Largura de cada painel lateral (px)
    private static final int PANEL_MARGIN = 14;       // Distância das bordas esquerda/direita da tela
    private static final int PANEL_TOP = 24;          // Distância do topo da tela até o início dos painéis
    private static final int PANEL_BOTTOM_MARGIN = 24; // Margem inferior reservada na tela

    // =========================================================
    // 2. PALETA DE CORES (Formato ARGB: 0xAARRGGBB)
    // Os dois primeiros dígitos (AA) controlam a transparência.
    // =========================================================
    private static final int BG_DARK = 0xD8101412;      // Fundo escuro semi-transparente do painel
    private static final int BORDER_LIGHT = 0xFFE6E9EC; // Cor da borda externa do painel
    private static final int ACCENT_GREEN = 0xFF1F6E3A; // Cor da barra de título no topo do painel
    private static final int TEXT_WHITE = 0xFFFFFFFF;   // Texto principal claro
    private static final int TEXT_GOLD = 0xFFFFD54F;    // Destaque para valores, TP e títulos de seção
    private static final int TEXT_MUTED = 0xFFB8C4BC;   // Rótulos secundários (nomes dos atributos/métricas)

    // Quantidade de pontos gastos por clique nos botões "+" (ex.: 1 ou 10)
    private int stepAmount = 1;

    public NarutoStatsScreen() {
        super(Component.literal("Status Ninja"));
    }

    /**
     * Desenha o fundo atrás da tela.
     * Deixamos sem o blur padrão do Minecraft 1.21+ para não borrar a interface;
     * altere 0x55000000 para mais escuro (ex.: 0x88000000) ou 0x00000000 para transparente.
     */
    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.fill(0, 0, this.width, this.height, 0x55000000);
    }

    /**
     * false = o jogo continua rodando em tempo real atrás da tela (ideal para multiplayer
     * e para ver regen de chakra/estamina ou vida mudando ao vivo).
     */
    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /**
     * Chamado toda vez que a tela abre ou a janela do jogo é redimensionada.
     * Aqui criamos os botões interativos ("+" de cada atributo e o botão de multiplicador x1/x10).
     *
     * DICA PARA CRIAR NOVO ATRIBUTO COM BOTÃO "+":
     * 1. Adicione a chave do atributo em "statKeys" (ex.: "stamina" ou outro que você criar).
     * 2. Desenhe a linha correspondente no método render(...) na mesma ordem e espaçamento.
     */
    @Override
    protected void init() {
        super.init();

        int leftX = PANEL_MARGIN;
        int attrStartY = PANEL_TOP + 96; // Altura inicial da lista de atributos (deve bater com render())
        int rowStep = 18;                // Distância vertical entre cada linha de atributo
        int btnX = leftX + 10;           // Posição X do botão "+" dentro do painel esquerdo
        int btnSize = 14;                // Largura e altura do botão "+"

        // Chaves dos atributos que recebem botão "+"
        String[] statKeys = {"strength", "vitality", "resistance", "ninjutsu", "chakra"};

        for (int i = 0; i < statKeys.length; i++) {
            final String key = statKeys[i];
            int y = attrStartY + (i * rowStep);

            this.addRenderableWidget(
                    Button.builder(Component.literal("+"), btn -> requestUpgrade(key, stepAmount))
                            .bounds(btnX, y - 2, btnSize, btnSize)
                            .build()
            );
        }

        // Botão inferior para alternar entre gastar 1 ou 10 pontos por clique
        // Para adicionar mais opções (ex.: x1 -> x5 -> x10), altere a lógica dentro do lambda
        this.addRenderableWidget(
                Button.builder(Component.literal("x" + stepAmount), btn -> {
                            stepAmount = (stepAmount == 1) ? 10 : 1;
                            btn.setMessage(Component.literal("x" + stepAmount));
                        })
                        .bounds(btnX, attrStartY + (statKeys.length * rowStep) + 4, 34, 16)
                        .build()
        );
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
     * Ordem de desenho:
     * 1. Painel esquerdo (Informações + Atributos)
     * 2. Modelo 3D do jogador no centro
     * 3. Painel direito (Estatísticas / valores derivados)
     * 4. Widgets/botões do Screen (super.render)
     */
    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }

        // Busca os stats sincronizados do jogador (com fallback seguro para DEFAULT)
        PlayerStats stats = getStatsSafely();

        // Calcula altura dinâmica dos painéis conforme o tamanho atual da janela
        int panelHeight = Math.max(160, this.height - PANEL_TOP - PANEL_BOTTOM_MARGIN);
        int leftX = PANEL_MARGIN;
        int rightX = this.width - PANEL_MARGIN - PANEL_WIDTH;

        // ---------------------------------------------------------
        // PAINEL ESQUERDO: INFORMAÇÕES GERAIS + ATRIBUTOS
        // ---------------------------------------------------------
        drawFramedPanel(guiGraphics, leftX, PANEL_TOP, PANEL_WIDTH, panelHeight, "INFORMAÇÕES");

        int leftTextX = leftX + 10;
        int infoY = PANEL_TOP + 24;

        // Bloco superior de informações rápidas
        // DICA: Para criar novos campos de informação, copie uma linha e aumente o offset Y (ex.: + 36)
        guiGraphics.drawString(this.font, Component.literal("TP: " + formatNumber(stats.tp())), leftTextX, infoY, TEXT_GOLD, true);
        guiGraphics.drawString(this.font, Component.literal("Chakra: " + formatNumber(stats.chakra())), leftTextX, infoY + 12, TEXT_WHITE, true);
        guiGraphics.drawString(this.font, Component.literal("Estamina: " + formatNumber(stats.stamina())), leftTextX, infoY + 24, TEXT_WHITE, true);

        // Cabeçalho da seção de atributos
        guiGraphics.drawString(this.font, Component.literal("ATRIBUTOS"), leftTextX, PANEL_TOP + 76, TEXT_GOLD, true);

        // Linhas de atributos alinhadas com os botões "+" criados em init()
        int attrStartY = PANEL_TOP + 96;
        int rowStep = 18;
        int attrTextX = leftX + 28; // Fica à direita do botão "+"

        drawStatLine(guiGraphics, attrTextX, attrStartY, "STR", stats.strength());
        drawStatLine(guiGraphics, attrTextX, attrStartY + rowStep, "VIT", stats.vitality());
        drawStatLine(guiGraphics, attrTextX, attrStartY + rowStep * 2, "RES", stats.resistance());
        drawStatLine(guiGraphics, attrTextX, attrStartY + rowStep * 3, "NIN", stats.ninjutsu());
        drawStatLine(guiGraphics, attrTextX, attrStartY + rowStep * 4, "CHK", stats.chakra());

        // ---------------------------------------------------------
        // CENTRO: BONECO DO JOGADOR
        // Ajuste entityScale ou centerY se quiser aumentar/mover o boneco
        // ---------------------------------------------------------
        int centerX = this.width / 2;
        int centerY = this.height / 2 + 36;
        int entityScale = Math.max(24, Math.min(56, this.height / 5));

        InventoryScreen.renderEntityInInventoryFollowsMouse(
                guiGraphics,
                centerX - 45,
                centerY - 90,
                centerX + 45,
                centerY + 10,
                entityScale,
                0.0625F,
                mouseX,
                mouseY,
                mc.player
        );

        // ---------------------------------------------------------
        // PAINEL DIREITO: ESTATÍSTICAS / VALORES CALCULADOS
        // ---------------------------------------------------------
        drawFramedPanel(guiGraphics, rightX, PANEL_TOP, PANEL_WIDTH, panelHeight, "ESTATÍSTICAS");

        // Vida máxima real calculada pela Vitalidade (suporta valores acima de 1024)
        double maxHp = VitalityHealthHandler.calculateMaxHealth(stats, mc.player.getMaxHealth());
        // Se quiser mostrar "Atual/Máximo" de vida, descomente a linha abaixo e use currentHp
        // double currentHp = VitalityHealthHandler.getCurrentHealth(mc.player, stats);

        int rightTextX = rightX + 10;
        int metricWidth = PANEL_WIDTH - 20;
        int statY = PANEL_TOP + 26;
        int metricStep = 14; // Espaçamento vertical entre cada estatística da direita

        // DICA PARA CRIAR NOVA ESTATÍSTICA NA DIREITA:
        // Chame drawMetricLine(guiGraphics, rightTextX, statY + (metricStep * N), metricWidth, "Nome", "Valor");
        drawMetricLine(guiGraphics, rightTextX, statY, metricWidth, "Vida", formatNumber(Math.round(maxHp)));
        drawMetricLine(guiGraphics, rightTextX, statY + metricStep, metricWidth, "Força (STR)", formatNumber(stats.strength()));
        drawMetricLine(guiGraphics, rightTextX, statY + metricStep * 2, metricWidth, "Resistência", formatNumber(stats.resistance()));
        drawMetricLine(guiGraphics, rightTextX, statY + metricStep * 3, metricWidth, "Ninjutsu", formatNumber(stats.ninjutsu()));
        drawMetricLine(guiGraphics, rightTextX, statY + metricStep * 4, metricWidth, "Chakra Máx.", formatNumber(stats.chakra()));
        drawMetricLine(guiGraphics, rightTextX, statY + metricStep * 5, metricWidth, "Estamina Máx.", formatNumber(stats.stamina()));

        // Renderiza os botões adicionados em init() por cima dos painéis
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    /**
     * Desenha um painel retangular com borda, fundo escuro e faixa de título no topo.
     */
    private void drawFramedPanel(GuiGraphics guiGraphics, int x, int y, int width, int height, String title) {
        guiGraphics.fill(x - 2, y - 2, x + width + 2, y + height + 2, BORDER_LIGHT);
        guiGraphics.fill(x, y, x + width, y + height, BG_DARK);
        guiGraphics.fill(x + 4, y + 4, x + width - 4, y + 18, ACCENT_GREEN);

        int titleX = x + (width - this.font.width(title)) / 2;
        guiGraphics.drawString(this.font, Component.literal(title), titleX, y + 7, TEXT_WHITE, true);
    }

    /**
     * Desenha uma linha de atributo (rótulo à esquerda + valor dourado alinhado).
     */
    private void drawStatLine(GuiGraphics guiGraphics, int x, int y, String label, int value) {
        guiGraphics.drawString(this.font, Component.literal(label), x, y, TEXT_MUTED, true);
        guiGraphics.drawString(this.font, Component.literal(formatNumber(value)), x + 52, y, TEXT_GOLD, true);
    }

    /**
     * Desenha uma linha de métrica (rótulo à esquerda + valor alinhado à direita do painel).
     */
    private void drawMetricLine(GuiGraphics guiGraphics, int x, int y, int maxWidth, String label, String value) {
        guiGraphics.drawString(this.font, Component.literal(label), x, y, TEXT_MUTED, true);
        int valX = x + maxWidth - this.font.width(value);
        guiGraphics.drawString(this.font, Component.literal(value), valX, y, TEXT_GOLD, true);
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