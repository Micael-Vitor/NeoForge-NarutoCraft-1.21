package net.lycans.narutocraft.entity.client.gui;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.client.ModKeyBindings;
import net.lycans.narutocraft.network.ClientStatsData;
import net.lycans.narutocraft.network.UpgradeStatPayload;
import net.lycans.narutocraft.sound.ModSounds;
import net.lycans.narutocraft.stats.PlayerStats;
import net.lycans.narutocraft.stats.VitalityHealthHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Tela interativa de Status e Sub-Abas aberta pela tecla V.
 *
 * Comportamento geral:
 * - Na aba STATS: dois pergaminhos caem de cima para baixo nas laterais (esquerdo: Informações/Atributos;
 *   direito: Estatísticas), deixando o centro livre para Nome, Classe/Patente e Skin 3D do jogador.
 * - Ao passar o mouse sobre cada linha de ESTATÍSTICAS, exibe um tooltip com a explicação da fórmula,
 *   ganho por ponto e exemplos práticos.
 * - Clicar em "+" envia o pacote C2S (UpgradeStatPayload) para o servidor validar e gastar TP.
 * - Adapta-se automaticamente tanto em modo janela quanto em tela cheia para respeitar a HUD superior
 *   e não cobrir a hotbar inferior.
 * - Na barra inferior (acima das opções/hotbar): 6 botões na ordem Party, Status, Attacks, Skills,
 *   Story, Missions (sem aba de configuração).
 * - Ao clicar em uma opção: o pergaminho atual enrola para cima e, em seguida, desenrola de novo de
 *   cima para baixo já na opção escolhida.
 * - Ao apertar V novamente (ou ESC): enrola o pergaminho para cima e fecha a tela por completo.
 * - Fontes em preto (0xFF000000) sem sombra para leitura nítida sobre o fundo claro do pergaminho.
 */
public class NarutoStatsScreen extends Screen {

    /**
     * Identifica qual aba está ativa ou pendente durante a transição de enrolar/desenrolar.
     */
    public enum SubTab {
        PARTY("Party"),        // 1: grupo/time
        STATS("Status"),       // 2: tela principal de atributos e estatísticas
        ATTACKS("Attacks"),    // 3: ataques/jutsus ofensivos
        SKILLS("Skills"),      // 4: habilidades/passivas
        STORY("Story"),        // 5: história/modo história
        MISSIONS("Missions");  // 6: missões

        public final String label; // Texto exibido no botão da barra inferior

        SubTab(String label) {
            this.label = label;
        }
    }

    // Ordem exata na barra inferior: Party, Status, Attacks, Skills, Story, Missions (sem configuração)
    private static final SubTab[] BOTTOM_TABS = {
            SubTab.PARTY,
            SubTab.STATS,
            SubTab.ATTACKS,
            SubTab.SKILLS,
            SubTab.STORY,
            SubTab.MISSIONS
    };

    // =========================================================
    // 1. TEXTURA DO PERGAMINHO, ANIMAÇÃO E BARRA INFERIOR
    // Troque hud_statscreen.png quando tiver a arte final.
    // =========================================================
    public static final ResourceLocation SCROLL_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "textures/gui/hud_statscreen.png");

    private static final float UNROLL_SPEED = 0.065F;      // Velocidade de desenrolar/enrolar (maior = mais rápido)
    private static final float CONTENT_REVEAL_AT = 0.65F;  // Progresso (0.0 a 1.0) em que textos e botões surgem
    private static final float RIGHT_SCROLL_DELAY = 0.12F; // Pequeno atraso do pergaminho direito (0.0 = junto com o esquerdo)

    private static final int ROLL_BAR_HEIGHT = 6;           // Altura da haste/rolo horizontal na borda inferior

    // Configuração da barra de 6 botões na parte inferior (um pouco acima das opções/hotbar)
    private static final int TAB_BTN_WIDTH = 58;            // Largura de cada botão de aba (px)
    private static final int TAB_BTN_HEIGHT = 18;           // Altura de cada botão de aba (px)
    private static final int TAB_BTN_GAP = 5;               // Espaçamento horizontal entre os botões (px)
    private static final int TAB_BAR_OFFSET_FROM_BOTTOM = 38; // Distância da base da tela para subir acima das opções/hotbar

    // =========================================================
    // 2. BALANCEAMENTO RÁPIDO: TAMANHOS E MARGENS (JANELA E TELA CHEIA)
    // Altere estes valores para ajustar largura, altura e respiro
    // tanto em modo janela quanto em tela cheia.
    // =========================================================
    private static final float PANEL_WIDTH_RATIO = 0.215F;  // Largura proporcional de cada pergaminho lateral
    private static final int MIN_PANEL_WIDTH = 136;         // Largura mínima (px) para janelas pequenas
    private static final int MAX_PANEL_WIDTH = 215;         // Largura máxima (px) em tela cheia

    private static final float PANEL_HEIGHT_RATIO = 0.56F;  // Altura proporcional de cada pergaminho lateral
    private static final int MIN_PANEL_HEIGHT = 165;        // Altura mínima segura (px) em janela pequena
    private static final int MAX_PANEL_HEIGHT = 310;        // Altura máxima (px) para não invadir a hotbar

    private static final int TOP_SAFE_MARGIN = 54;          // Respiro superior para não encostar na HUD de HP/CHK
    private static final int BOTTOM_SAFE_MARGIN = 34;       // Respiro inferior para não cortar/cobrir a hotbar

    private static final float MARGIN_X_RATIO = 0.022F;      // Margem lateral externa proporcional à largura da tela
    private static final int PANEL_INNER_PADDING = 9;       // Respiro interno entre borda do pergaminho e conteúdo

    private static final int ROW_STEP = 14;                  // Espaçamento vertical entre cada linha de atributo
    private static final int BTN_SIZE = 12;                  // Tamanho (largura e altura) de cada botão "+"

    // =========================================================
    // 3. FÓRMULAS E EXEMPLOS DAS ESTATÍSTICAS (TOOLTIPS)
    // Ajuste estes valores conforme o balanceamento do seu mod.
    // =========================================================
    private static final double MELEE_DMG_PER_STR = 1.1D;          // +1.1 por ponto de Taijutsu/STR
    private static final double SPEED_STAT_PER_SPD = 1.5D;         // +1.5 por ponto de Velocidade/SPD

    private static final double STAMINA_PER_RES = 2.0D;            // +2.0 por ponto de Resistência/RES
    private static final double STAMINA_REGEN_BASE = 2.6D;         // Regeneração base de vigor: 2.6/s
    private static final double STAMINA_REGEN_PER_VIT = 0.0024D;   // +0.0024/s por ponto de Vitalidade/VIT

    private static final double DEFENSE_BASE_PER_RES = 1.0D;       // Base: +1.0 por ponto de Resistência/RES
    private static final double DEFENSE_MAX_PER_RES = 2.0D;        // Teto: +2.00 por ponto com 100K de RES
    private static final double DEFENSE_CAP_RES = 100_000.0D;      // 100K de Resistência para atingir o teto

    private static final double VITALITY_BASE_PER_VIT = 2.3D;      // Base: +2.3 por ponto de Vitalidade/VIT
    private static final double VITALITY_MAX_PER_VIT = 9.2D;       // Teto: +9.2 por ponto com 100K de VIT
    private static final double VITALITY_CAP_VIT = 100_000.0D;     // 100K de Vitalidade para atingir o teto

    private static final double JUTSU_DMG_PER_NIN = 1.4D;          // +1.4 por ponto de Ninjutsu/NIN

    private static final double CHAKRA_MAX_PER_CHK = 3.4D;         // +3.4 por ponto de Chakra/CHK
    private static final double CHAKRA_REGEN_BASE = 1.0D;          // Regeneração base de chakra: 1.0/s
    // Exemplo: 60 pontos de chakra aumentam a regen de 1.0/s para 1.9/s (+0.9/s em 60 pts = +0.015/s por pt)
    private static final double CHAKRA_REGEN_PER_CHK = 0.9D / 60.0D;

    // =========================================================
    // 4. PALETA DE CORES (Formato ARGB: 0xAARRGGBB)
    // Fonte em PRETO (0xFF000000) por enquanto para fácil leitura;
    // altere TEXT_BLACK ou crie novas constantes quando quiser.
    // =========================================================
    private static final int BORDER_OUTER = 0xFF14181E;           // Contorno escuro das hastes do pergaminho
    private static final int SCROLL_ROLL_COLOR = 0xFF5A381E;      // Cor principal das hastes horizontais
    private static final int SCROLL_ROLL_HIGHLIGHT = 0xFF8C5A32;  // Faixa de brilho superior das hastes

    private static final int TEXT_BLACK = 0xFF000000;             // Preto puro para todos os textos por enquanto

    // =========================================================
    // 5. ESTADO DA TELA, ANIMAÇÃO, TRANSIÇÃO DE ABAS E ÁUDIO
    // =========================================================
    private int stepAmount = 1;                  // Quantidade de TP gastos por clique no "+" (alterna entre 1 e 10)

    private SubTab currentTab = SubTab.STATS;    // Aba ativa no momento (começa em Status ao abrir com V)
    private SubTab pendingTab = null;          // Aba para a qual iremos assim que o pergaminho terminar de enrolar

    private float unrollProgress = 0.0F;       // 0.0F = totalmente enrolado/fechado | 1.0F = totalmente desenrolado
    private boolean closing = false;           // true = o pergaminho está enrolando para cima no momento
    private boolean switchingTab = false;      // true = está enrolando apenas para trocar de aba (não fecha a Screen)

    private boolean playedOpenSound = false;     // Evita disparar o som de abrir mais de uma vez no mesmo ciclo
    private boolean playedCloseSound = false;    // Evita disparar o som de fechar mais de uma vez no mesmo ciclo

    // Guarda apenas os widgets da aba STATS ("+" e "x1/x10") para escondê-los em outras abas
    private final List<AbstractWidget> statWidgets = new ArrayList<>();

    // Tooltip ativo quando o mouse passa sobre alguma linha de ESTATÍSTICAS
    private List<Component> hoveredTooltip = null;

    public NarutoStatsScreen() {
        super(Component.literal("Ninja Status"));
    }

    /**
     * Reproduz um som de interface (UI) diretamente no SoundManager do cliente.
     */
    private void playScrollSound(SoundEvent soundEvent, float volume, float pitch) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getSoundManager() != null && soundEvent != null) {
            mc.getSoundManager().play(SimpleSoundInstance.forUI(soundEvent, pitch, volume));
        }
    }

    /**
     * Toca o som de desenrolar/abrir o pergaminho (ModSounds.SCROLL_OPEN).
     */
    private void triggerOpenSound() {
        if (!this.playedOpenSound) {
            playScrollSound(
                    ModSounds.SCROLL_OPEN.get(),
                    ModSounds.SCROLL_OPEN_VOLUME,
                    ModSounds.SCROLL_OPEN_PITCH
            );
            this.playedOpenSound = true;
        }
    }

    /**
     * Toca o som de enrolar/fechar o pergaminho (ModSounds.SCROLL_CLOSE).
     */
    private void triggerCloseSound() {
        if (!this.playedCloseSound) {
            playScrollSound(
                    ModSounds.SCROLL_CLOSE.get(),
                    ModSounds.SCROLL_CLOSE_VOLUME,
                    ModSounds.SCROLL_CLOSE_PITCH
            );
            this.playedCloseSound = true;
        }
    }

    /**
     * Inicia o fechamento completo da tela: enrola o pergaminho para cima, toca o som
     * de fechamento e, quando unrollProgress chega a 0.0F, chama super.onClose().
     */
    private void startClosingScreen() {
        this.switchingTab = false;
        this.pendingTab = null;
        if (!this.closing) {
            this.closing = true;
            this.playedCloseSound = false;
            triggerCloseSound();
        }
    }

    /**
     * Chamado ao clicar em um dos 6 botões inferiores (Party, Status, Attacks, Skills, Story, Missions).
     * - Se já estiver em STATS e clicar em Status, mantém como está.
     * - Se já estiver em outra aba e clicar nela novamente, volta para STATS.
     * - Caso contrário, enrola o pergaminho atual para cima e desenrola de novo na aba escolhida.
     */
    private void selectSubTab(SubTab clicked) {
        if (clicked == SubTab.STATS && this.currentTab == SubTab.STATS && !this.closing) {
            return;
        }

        SubTab target = (this.currentTab == clicked) ? SubTab.STATS : clicked;
        if (target == this.currentTab && !this.closing) {
            return;
        }

        this.pendingTab = target;
        this.switchingTab = true;
        this.closing = true;
        this.playedCloseSound = false;
        triggerCloseSound();
    }

    /**
     * Permite fechar a tela apertando novamente a tecla configurada (padrão: V).
     */
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (ModKeyBindings.HUD_TOGGLE_KEY.matches(keyCode, scanCode)) {
            startClosingScreen();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    /**
     * Intercepta ESC ou qualquer chamada de onClose() para rodar a animação de enrolar
     * antes de fechar a Screen de fato.
     */
    @Override
    public void onClose() {
        if (!this.closing && this.unrollProgress > 0.0F) {
            startClosingScreen();
            return;
        }
        super.onClose();
    }

    /**
     * Atualiza a animação de desenrolar/enrolar e desenha o(s) pergaminho(s) caindo de cima para baixo.
     * Mantém sem o blur padrão do Minecraft 1.21+ para não borrar a interface.
     */
    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // Película escura leve atrás da tela (ajuste 0x44000000 se quiser mais clara ou mais escura)
        guiGraphics.fill(0, 0, this.width, this.height, 0x44000000);

        // Avança (desenrolando de cima para baixo) ou regride (enrolando de baixo para cima)
        if (!this.closing) {
            if (this.unrollProgress < 1.0F) {
                this.unrollProgress = Math.min(1.0F, this.unrollProgress + (partialTick * UNROLL_SPEED));
            }
        } else {
            if (this.unrollProgress > 0.0F) {
                this.unrollProgress = Math.max(0.0F, this.unrollProgress - (partialTick * UNROLL_SPEED));
            }
            if (this.unrollProgress <= 0.0F) {
                if (this.switchingTab && this.pendingTab != null) {
                    // Concluiu o enrolamento da aba anterior: troca para a nova aba e reabre desenrolando
                    this.currentTab = this.pendingTab;
                    this.pendingTab = null;
                    this.switchingTab = false;
                    this.closing = false;
                    this.playedOpenSound = false;
                    triggerOpenSound();
                } else {
                    // Concluiu o enrolamento de saída: fecha a tela definitivamente
                    super.onClose();
                    return;
                }
            }
        }

        int marginX = getMarginX();
        int panelWidth = getPanelWidth();
        int panelHeight = getPanelHeight();
        int panelTop = getPanelTop();

        int leftX = marginX;
        int rightX = this.width - marginX - panelWidth;

        // Calcula o progresso suavizado (easeOutCubic) para o pergaminho esquerdo e direito
        float leftRaw = this.unrollProgress;
        float rightRaw = Math.max(0.0F, Math.min(1.0F, (this.unrollProgress - RIGHT_SCROLL_DELAY) / (1.0F - RIGHT_SCROLL_DELAY)));

        float leftEased = easeOutCubic(leftRaw);
        float rightEased = easeOutCubic(rightRaw);

        if (this.currentTab == SubTab.STATS) {
            // Na aba principal de Status: dois pergaminhos laterais caem de cima para baixo,
            // mantendo o centro livre para Nome, Classe e Skin 3D do jogador
            drawVerticalUnrollingScroll(guiGraphics, leftX, panelTop, panelWidth, panelHeight, leftEased);
            drawVerticalUnrollingScroll(guiGraphics, rightX, panelTop, panelWidth, panelHeight, rightEased);
        } else {
            // Nas demais abas (Party, Attacks, Skills, Story, Missions): desenrola um pergaminho central
            // de cima para baixo para exibir o conteúdo da opção escolhida
            int singleWidth = Math.min(this.width - (marginX * 2), Math.max(panelWidth * 2, Math.round(this.width * 0.56F)));
            int singleX = (this.width - singleWidth) / 2;
            drawVerticalUnrollingScroll(guiGraphics, singleX, panelTop, singleWidth, panelHeight, leftEased);
        }
    }

    /**
     * Desenha um pergaminho desenrolando de cima para baixo dentro da área informada,
     * com uma haste horizontal acompanhando a borda inferior conforme ela desce/sobe.
     */
    private void drawVerticalUnrollingScroll(
            GuiGraphics guiGraphics,
            int x,
            int topY,
            int width,
            int fullHeight,
            float progressEased
    ) {
        if (progressEased <= 0.001F) {
            return;
        }

        int currentHeight = Math.max(8, Math.round(fullHeight * progressEased));
        int currentBottom = Math.min(topY + fullHeight, topY + currentHeight);

        // Recorta verticalmente do topo até currentBottom
        guiGraphics.enableScissor(x, topY, x + width, currentBottom);
        guiGraphics.blit(
                SCROLL_TEXTURE,
                x,
                topY,
                0.0F,
                0.0F,
                width,
                fullHeight,
                width,
                fullHeight
        );
        guiGraphics.disableScissor();

        // Haste/rolo horizontal acompanhando a base do pergaminho em movimento
        drawHorizontalRoller(guiGraphics, x - 2, currentBottom, width + 4, ROLL_BAR_HEIGHT);
    }

    /**
     * Desenha a haste/rolo horizontal na borda inferior do pergaminho.
     */
    private void drawHorizontalRoller(GuiGraphics guiGraphics, int x, int y, int width, int height) {
        guiGraphics.fill(x - 1, y - 1, x + width + 1, y + height + 1, BORDER_OUTER);
        guiGraphics.fill(x, y, x + width, y + height, SCROLL_ROLL_COLOR);
        guiGraphics.fill(x, y + 1, x + width, y + 2, SCROLL_ROLL_HIGHLIGHT);
    }

    /**
     * Curva de desaceleração suave (easeOutCubic) para deixar o movimento natural.
     */
    private static float easeOutCubic(float t) {
        float clamped = Math.max(0.0F, Math.min(1.0F, t));
        return 1.0F - (float) Math.pow(1.0F - clamped, 3.0D);
    }

    /**
     * false = o tempo do mundo continua rodando normalmente enquanto a tela está aberta.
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

    /**
     * Calcula a altura do painel respeitando o teto dinâmico da tela (TOP_SAFE_MARGIN e BOTTOM_SAFE_MARGIN)
     * para não invadir a HUD superior nem cortar/cobrir a hotbar em modo janela.
     */
    private int getPanelHeight() {
        int maxByScreen = Math.max(120, this.height - TOP_SAFE_MARGIN - BOTTOM_SAFE_MARGIN);
        int proportional = Math.round(this.height * PANEL_HEIGHT_RATIO);
        int clamped = Math.max(MIN_PANEL_HEIGHT, Math.min(MAX_PANEL_HEIGHT, proportional));
        return Math.min(clamped, maxByScreen);
    }

    /**
     * Calcula o topo dos pergaminhos mantendo respiro em relação à HUD superior e à hotbar inferior.
     */
    private int getPanelTop() {
        int panelHeight = getPanelHeight();
        int centeredTop = (this.height - panelHeight) / 2;
        int maxTop = this.height - panelHeight - BOTTOM_SAFE_MARGIN;
        return Math.max(TOP_SAFE_MARGIN, Math.min(centeredTop, maxTop));
    }

    private int getAttrStartY() {
        return getPanelTop() + 86; // Deve acompanhar a posição Y das linhas de atributos em renderStatsContent()
    }

    private int getTabBarY() {
        // Posiciona a barra de abas um pouco acima das opções/hotbar sem invadir os pergaminhos
        int belowPanels = getPanelTop() + getPanelHeight() + 8;
        int aboveHotbar = this.height - TAB_BAR_OFFSET_FROM_BOTTOM;
        return Math.min(aboveHotbar, Math.max(belowPanels, this.height - TAB_BAR_OFFSET_FROM_BOTTOM));
    }

    /**
     * Inicializa os widgets da tela:
     * - Botões "+" para cada atributo e botão multiplicador "x1/x10" (apenas na aba STATS)
     * - Barra inferior com os 6 botões na ordem: Party, Status, Attacks, Skills, Story, Missions
     */
    @Override
    protected void init() {
        super.init();
        this.statWidgets.clear();
        this.hoveredTooltip = null;

        // Reinicia os estados de animação e som a cada abertura/redimensionamento
        this.unrollProgress = 0.0F;
        this.closing = false;
        this.switchingTab = false;
        this.pendingTab = null;
        this.playedCloseSound = false;
        this.playedOpenSound = false;

        triggerOpenSound();

        int leftX = getMarginX();
        int attrStartY = getAttrStartY();
        int btnX = leftX + PANEL_INNER_PADDING;

        // Chaves dos 6 atributos com botão "+"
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
            this.statWidgets.add(plusButton);
        }

        // Botão para alternar entre gastar 1 ou 10 pontos de TP por clique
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
        this.statWidgets.add(multButton);

        // Cria os 6 botões da barra inferior centralizados na horizontal
        int totalTabsWidth = (BOTTOM_TABS.length * TAB_BTN_WIDTH) + ((BOTTOM_TABS.length - 1) * TAB_BTN_GAP);
        int startTabX = (this.width - totalTabsWidth) / 2;
        int tabY = getTabBarY();

        for (int i = 0; i < BOTTOM_TABS.length; i++) {
            final SubTab tab = BOTTOM_TABS[i];
            int bx = startTabX + (i * (TAB_BTN_WIDTH + TAB_BTN_GAP));

            Button tabButton = Button.builder(Component.literal(tab.label), btn -> selectSubTab(tab))
                    .bounds(bx, tabY, TAB_BTN_WIDTH, TAB_BTN_HEIGHT)
                    .build();
            this.addRenderableWidget(tabButton);
        }
    }

    /**
     * Envia o pedido de evolução do atributo (com stepAmount de 1 ou 10) para o servidor
     * via pacote C2S (UpgradeStatPayload).
     */
    private void requestUpgrade(String statKey, int amount) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || amount <= 0 || !UpgradeStatPayload.isValidStatKey(statKey)) {
            return;
        }
        PacketDistributor.sendToServer(new UpgradeStatPayload(statKey, amount));
    }

    /**
     * Renderização principal da tela.
     * super.render(...) é chamado antes dos textos e tooltips para que o renderBackground
     * (chamado dentro dele no 1.21) não cubra as letras nem a caixa de tooltip.
     */
    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }

        // Limpa o tooltip a cada frame antes de checar por cima de qual linha o mouse está
        this.hoveredTooltip = null;

        boolean contentReady = !this.closing && (this.unrollProgress >= CONTENT_REVEAL_AT);
        boolean showStatWidgets = contentReady && (this.currentTab == SubTab.STATS);

        // Exibe/oculta os botões "+" e "x1/x10" apenas quando a aba STATS está revelada
        for (AbstractWidget widget : this.statWidgets) {
            widget.visible = showStatWidgets;
            widget.active = showStatWidgets;
        }

        super.render(guiGraphics, mouseX, mouseY, partialTick);

        if (!contentReady) {
            return;
        }

        if (this.currentTab == SubTab.STATS) {
            renderStatsContent(guiGraphics, mc, mouseX, mouseY);
        } else {
            renderSubTabContent(guiGraphics, this.currentTab);
        }

        // Desenha o tooltip por último para ficar sempre por cima de tudo
        if (this.hoveredTooltip != null && !this.hoveredTooltip.isEmpty()) {
            guiGraphics.renderComponentTooltip(this.font, this.hoveredTooltip, mouseX, mouseY);
        }
    }

    /**
     * Desenha o conteúdo da aba principal STATS:
     * - Centro livre: Nome do jogador, patente/classe e boneco 3D acompanhando o mouse
     * - Esquerda: Informações rápidas + Atributos (STR, VIT, RES, NIN, CHK, SPD)
     * - Direita: Estatísticas calculadas com tooltips explicativos ao passar o mouse
     */
    private void renderStatsContent(GuiGraphics guiGraphics, Minecraft mc, int mouseX, int mouseY) {
        PlayerStats stats = getStatsSafely();

        int marginX = getMarginX();
        int panelWidth = getPanelWidth();
        int panelHeight = getPanelHeight();
        int panelTop = getPanelTop();

        int leftX = marginX;
        int rightX = this.width - marginX - panelWidth;

        // ---------------------------------------------------------
        // 1. CENTRO LIVRE: NOME DO JOGADOR + CLASSE/PATENTE
        // ---------------------------------------------------------
        int topBoxWidth = Math.min(200, Math.max(130, Math.round(this.width * 0.20F)));
        int topBoxX = (this.width - topBoxWidth) / 2;
        int topBoxY = Math.max(TOP_SAFE_MARGIN - 8, panelTop - 36);

        String playerName = mc.player.getName().getString();
        guiGraphics.drawString(
                this.font,
                Component.literal(playerName),
                topBoxX + (topBoxWidth - this.font.width(playerName)) / 2,
                topBoxY + 6,
                TEXT_BLACK,
                false
        );

        int subBoxWidth = topBoxWidth - 20;
        int subBoxX = (this.width - subBoxWidth) / 2;
        int subBoxY = topBoxY + 20;

        // DICA: Substitua "Shinobi" por dado dinâmico de clã/rank/classe quando quiser
        String rankLabel = "Shinobi";
        guiGraphics.drawString(
                this.font,
                Component.literal(rankLabel),
                subBoxX + (subBoxWidth - this.font.width(rankLabel)) / 2,
                subBoxY + 4,
                TEXT_BLACK,
                false
        );

        // ---------------------------------------------------------
        // 2. PERGAMINHO ESQUERDO: INFORMAÇÕES + ATRIBUTOS
        // ---------------------------------------------------------
        int infoTitleX = leftX + (panelWidth - this.font.width("INFORMAÇÕES")) / 2;
        guiGraphics.drawString(this.font, Component.literal("INFORMATIONS"), infoTitleX, panelTop + 10, TEXT_BLACK, false);

        int leftTextX = leftX + PANEL_INNER_PADDING;
        int infoY = panelTop + 26;

        // DICA: Adicione novas linhas de informação aumentando o offset Y (ex.: + 36)
        guiGraphics.drawString(this.font, Component.literal("TP: " + formatNumber(stats.tp())), leftTextX, infoY, TEXT_BLACK, false);
        guiGraphics.drawString(this.font, Component.literal("Chakra: " + formatNumber(stats.chakra())), leftTextX, infoY + 12, TEXT_BLACK, false);
        guiGraphics.drawString(this.font, Component.literal("Estamina: " + formatNumber(stats.stamina())), leftTextX, infoY + 24, TEXT_BLACK, false);

        int attrHeaderY = panelTop + 66;
        int attrTitleX = leftX + (panelWidth - this.font.width("ATRIBUTOS")) / 2;
        guiGraphics.drawString(this.font, Component.literal("ATRIBUTOS"), attrTitleX, attrHeaderY + 2, TEXT_BLACK, false);

        // Linhas dos 6 atributos alinhadas com os botões "+" criados em init()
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
        // 3. PERGAMINHO DIREITO: ESTATÍSTICAS + TOOLTIPS AO PASSAR O MOUSE
        // ---------------------------------------------------------
        int statsTitleX = rightX + (panelWidth - this.font.width("ESTATÍSTICAS")) / 2;
        guiGraphics.drawString(this.font, Component.literal("STATICS"), statsTitleX, panelTop + 10, TEXT_BLACK, false);

        // Cálculos atuais das estatísticas
        double meleeDmg = stats.strength() * MELEE_DMG_PER_STR;
        double speedStat = stats.speed() * SPEED_STAT_PER_SPD;
        int walkSpeedPercent = (int) Math.round(PlayerStats.calculateWalkSpeedMultiplier(stats.speed()) * 100.0D);
        int sprintSpeedPercent = (int) Math.round(PlayerStats.calculateSpeedMultiplier(stats.speed()) * 100.0D);

        double staminaMax = stats.resistance() * STAMINA_PER_RES;
        double staminaRegenPerSec = STAMINA_REGEN_BASE + (stats.vitality() * STAMINA_REGEN_PER_VIT);

        // Defesa: começa em 1.0/pt em 0 RES e vai até 2.00/pt em 100K RES
        double resRatio = Math.min(1.0D, Math.max(0.0D, stats.resistance() / DEFENSE_CAP_RES));
        double defensePerPoint = DEFENSE_BASE_PER_RES + ((DEFENSE_MAX_PER_RES - DEFENSE_BASE_PER_RES) * resRatio);
        double totalDefense = stats.resistance() * defensePerPoint;

        // Vitalidade: começa em 2.3/pt em 0 VIT e vai até 9.2/pt em 100K VIT
        double vitRatio = Math.min(1.0D, Math.max(0.0D, stats.vitality() / VITALITY_CAP_VIT));
        double vitPerPoint = VITALITY_BASE_PER_VIT + ((VITALITY_MAX_PER_VIT - VITALITY_BASE_PER_VIT) * vitRatio);
        double calculatedVitalityPool = stats.vitality() * vitPerPoint;
        double maxHp = VitalityHealthHandler.calculateMaxHealth(stats, mc.player.getMaxHealth());

        // Jutsu Damage: +1.4 por ponto de Ninjutsu
        double jutsuDmg = stats.ninjutsu() * JUTSU_DMG_PER_NIN;

        // Chakra MAX: +3.4 por ponto de Chakra; Regen: 1.0/s base + escala por ponto (60 pts -> 1.9/s)
        double chakraMax = stats.chakra() * CHAKRA_MAX_PER_CHK;
        double chakraRegenPerSec = CHAKRA_REGEN_BASE + (stats.chakra() * CHAKRA_REGEN_PER_CHK);

        int rightTextX = rightX + PANEL_INNER_PADDING;
        int metricWidth = panelWidth - (PANEL_INNER_PADDING * 2);
        int statY = panelTop + 28;
        int metricStep = 14;

        // 1) Melee DMG
        drawHoverableMetricLine(
                guiGraphics, mouseX, mouseY, rightTextX, statY, metricWidth,
                "Melee DMG", formatDecimal(meleeDmg),
                List.of(
                        Component.literal("Melee DMG (Taijutsu / STR)"),
                        Component.literal("Ganho: +" + formatDecimal(MELEE_DMG_PER_STR) + " por ponto de STR")
                )
        );

        // 2) Speed (Andando: até 100% | Correndo: até 400%)
        drawHoverableMetricLine(
                guiGraphics, mouseX, mouseY, rightTextX, statY + metricStep, metricWidth,
                "Speed", formatDecimal(speedStat) + " (" + walkSpeedPercent + "%/" + sprintSpeedPercent + "%)",
                List.of(
                        Component.literal("Speed (Velocidade / SPD)"),
                        Component.literal("Ganho: +" + formatDecimal(SPEED_STAT_PER_SPD) + " por ponto de SPD"),
                        Component.literal("Andando limitada a 100% (atual: " + walkSpeedPercent + "%)"),
                        Component.literal("Correndo limitada a 400% (atual: " + sprintSpeedPercent + "%)")
                )
        );

        // 3) Stamina
        drawHoverableMetricLine(
                guiGraphics, mouseX, mouseY, rightTextX, statY + metricStep * 2, metricWidth,
                "Stamina", formatDecimal(staminaMax),
                List.of(
                        Component.literal("Stamina (Vigor / RES)"),
                        Component.literal("Ganho: +" + formatDecimal(STAMINA_PER_RES) + " por ponto de RES"),
                        Component.literal("Regen vigor: " + formatDecimal(STAMINA_REGEN_BASE) + "/s + " + formatRegen(STAMINA_REGEN_PER_VIT) + "/VIT"),
                        Component.literal("Regen atual: " + formatRegen(staminaRegenPerSec) + "/s")
                )
        );

        // 4) Defense
        drawHoverableMetricLine(
                guiGraphics, mouseX, mouseY, rightTextX, statY + metricStep * 3, metricWidth,
                "Defense", formatDecimal(totalDefense),
                List.of(
                        Component.literal("Defense (Resistência / RES)"),
                        Component.literal("Base: +" + formatDecimal(DEFENSE_BASE_PER_RES) + "/pt -> até +" + formatDecimal(DEFENSE_MAX_PER_RES) + "/pt em 100K RES"),
                        Component.literal("Multiplicador atual: " + formatRegen(defensePerPoint) + "/pt")
                )
        );

        // 5) Vitality
        drawHoverableMetricLine(
                guiGraphics, mouseX, mouseY, rightTextX, statY + metricStep * 4, metricWidth,
                "Vitality", formatDecimal(calculatedVitalityPool) + " (" + formatNumber(Math.round(maxHp)) + " HP)",
                List.of(
                        Component.literal("Vitality (Vitalidade / VIT)"),
                        Component.literal("Base: +" + formatDecimal(VITALITY_BASE_PER_VIT) + "/pt -> até +" + formatDecimal(VITALITY_MAX_PER_VIT) + "/pt em 100K VIT"),
                        Component.literal("Ganho atual por ponto: +" + formatRegen(vitPerPoint))
                )
        );

        // 6) Jutsu Damage
        drawHoverableMetricLine(
                guiGraphics, mouseX, mouseY, rightTextX, statY + metricStep * 5, metricWidth,
                "Jutsu Damage", formatDecimal(jutsuDmg),
                List.of(
                        Component.literal("Jutsu Damage (Ninjutsu / NIN)"),
                        Component.literal("Ganho: +" + formatDecimal(JUTSU_DMG_PER_NIN) + " por ponto de NIN")
                )
        );

        // 7) Chakra MAX
        drawHoverableMetricLine(
                guiGraphics, mouseX, mouseY, rightTextX, statY + metricStep * 6, metricWidth,
                "Chakra MAX", formatDecimal(chakraMax),
                List.of(
                        Component.literal("Chakra MAX (Chakra / CHK)"),
                        Component.literal("Ganho: +" + formatDecimal(CHAKRA_MAX_PER_CHK) + " por ponto de CHK"),
                        Component.literal("Regen base: " + formatDecimal(CHAKRA_REGEN_BASE) + "/s | 60 CHK = 1.9/s"),
                        Component.literal("Regen atual: " + formatRegen(chakraRegenPerSec) + "/s")
                )
        );

        // ---------------------------------------------------------
        // 4. CENTRO LIVRE: SKIN / BONECO 3D DO JOGADOR
        // Desenhado por último para não alterar o depth buffer dos textos.
        // ---------------------------------------------------------
        int centerX = this.width / 2;
        int entityTop = subBoxY + 22;
        int entityBottom = Math.min(panelTop + panelHeight - 4, this.height - BOTTOM_SAFE_MARGIN - 2);
        int entityHeight = Math.max(80, entityBottom - entityTop);
        int entityScale = Math.max(36, Math.min(86, Math.round(entityHeight * 0.40F)));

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
     * Desenha o conteúdo interno da sub-aba ativa (Party, Attacks, Skills, Story, Missions).
     * Customize este método conforme for adicionando as mecânicas reais de cada aba.
     */
    private void renderSubTabContent(GuiGraphics guiGraphics, SubTab tab) {
        int marginX = getMarginX();
        int panelWidth = getPanelWidth();
        int panelHeight = getPanelHeight();
        int panelTop = getPanelTop();

        int singleWidth = Math.min(this.width - (marginX * 2), Math.max(panelWidth * 2, Math.round(this.width * 0.56F)));
        int singleX = (this.width - singleWidth) / 2;

        // Título centralizado da aba ativa
        String title = tab.label.toUpperCase(Locale.ROOT);
        int titleX = singleX + (singleWidth - this.font.width(title)) / 2;
        guiGraphics.drawString(this.font, Component.literal(title), titleX, panelTop + 14, TEXT_BLACK, false);

        // Texto placeholder/orientação dentro do pergaminho (clique na mesma aba ou em Status para voltar)
        String info = "Aba " + tab.label + " — clique novamente ou em Status para voltar";
        int infoX = singleX + (singleWidth - this.font.width(info)) / 2;
        guiGraphics.drawString(this.font, Component.literal(info), infoX, panelTop + (panelHeight / 2) - 4, TEXT_BLACK, false);
    }

    /**
     * Desenha uma linha de atributo (rótulo à esquerda + valor alinhado).
     */
    private void drawStatLine(GuiGraphics guiGraphics, int x, int y, int valOffsetX, String label, int value) {
        guiGraphics.drawString(this.font, Component.literal(label), x, y, TEXT_BLACK, false);
        guiGraphics.drawString(this.font, Component.literal(formatNumber(value)), x + valOffsetX, y, TEXT_BLACK, false);
    }

    /**
     * Desenha uma linha de estatística na coluna direita e registra seu tooltip caso o mouse esteja sobre ela.
     */
    private void drawHoverableMetricLine(
            GuiGraphics guiGraphics,
            int mouseX,
            int mouseY,
            int x,
            int y,
            int maxWidth,
            String label,
            String value,
            List<Component> tooltipLines
    ) {
        guiGraphics.drawString(this.font, Component.literal(label), x, y, TEXT_BLACK, false);
        int valX = x + maxWidth - this.font.width(value);
        guiGraphics.drawString(this.font, Component.literal(value), valX, y, TEXT_BLACK, false);

        int lineHeight = this.font.lineHeight + 2;
        if (mouseX >= x && mouseX <= x + maxWidth && mouseY >= y - 1 && mouseY <= y + lineHeight) {
            this.hoveredTooltip = tooltipLines;
        }
    }

    /**
     * Formata valores decimais de forma limpa (sem zeros desnecessários quando exato, com K/M/B para valores altos).
     */
    private static String formatDecimal(double value) {
        double abs = Math.abs(value);
        if (abs >= 1_000_000_000.0D) {
            return String.format(Locale.US, "%.2fB", value / 1_000_000_000.0D);
        }
        if (abs >= 1_000_000.0D) {
            return String.format(Locale.US, "%.2fM", value / 1_000_000.0D);
        }
        if (abs >= 10_000.0D) {
            return String.format(Locale.US, "%.2fK", value / 1_000.0D);
        }
        if (Math.abs(value - Math.rint(value)) < 0.0001D) {
            return Long.toString(Math.round(value));
        }
        return String.format(Locale.US, "%.1f", value);
    }

    /**
     * Formata taxas de regeneração ou multiplicadores com até 4 casas quando necessário (ex.: +0.0024/VIT).
     */
    private static String formatRegen(double value) {
        if (Math.abs(value - Math.rint(value)) < 0.0001D) {
            return String.format(Locale.US, "%.1f", value);
        }
        String twoDec = String.format(Locale.US, "%.2f", value);
        double parsedTwo = Double.parseDouble(twoDec);
        if (Math.abs(value - parsedTwo) < 0.0001D) {
            return twoDec;
        }
        return String.format(Locale.US, "%.4f", value);
    }

    /**
     * Formata números inteiros grandes em K, M ou B para manter a interface limpa.
     */
    private static String formatNumber(long value) {
        double abs = Math.abs((double) value);
        if (abs >= 1_000_000_000.0D) {
            return String.format(Locale.US, "%.2fB", value / 1_000_000_000.0D);
        }
        if (abs >= 1_000_000.0D) {
            return String.format(Locale.US, "%.2fM", value / 1_000_000.0D);
        }
        if (abs >= 10_000.0D) {
            return String.format(Locale.US, "%.2fK", value / 1_000.0D);
        }
        return Long.toString(value);
    }

    /**
     * Lê com segurança os stats sincronizados no cliente, caindo para PlayerStats.DEFAULT se ainda não houver dados.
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