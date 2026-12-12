package net.lycans.narutocraft.entity.client.gui;

import net.lycans.narutocraft.NarutoCraft;
import net.lycans.narutocraft.client.ModKeyBindings;
import net.lycans.narutocraft.network.ClaimStoryChapterPayload;
import net.lycans.narutocraft.network.ClientGrowthData;
import net.lycans.narutocraft.network.ClientStatsData;
import net.lycans.narutocraft.network.ClientStoryData;
import net.lycans.narutocraft.network.StartStoryChapterPayload;
import net.lycans.narutocraft.network.UpgradeStatPayload;
import net.lycans.narutocraft.sound.ModSounds;
import net.lycans.narutocraft.stats.DynamicGrowthConfig;
import net.lycans.narutocraft.stats.DynamicGrowthData;
import net.lycans.narutocraft.stats.PlayerStats;
import net.lycans.narutocraft.stats.VitalityHealthHandler;
import net.lycans.narutocraft.story.StoryChapter;
import net.lycans.narutocraft.story.StoryChapterLayoutHelper;
import net.lycans.narutocraft.story.StoryProgressData;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Tela interativa de Status e Sub-Abas aberta pela tecla V.
 */
public class NarutoStatsScreen extends Screen {

    public enum SubTab {
        PARTY("Party"),
        STATS("Status"),
        ATTACKS("Attacks"),
        SKILLS("Skills"),
        STORY("Story"),
        MISSIONS("Missions");

        public final String label;

        SubTab(String label) {
            this.label = label;
        }
    }

    private static final SubTab[] BOTTOM_TABS = {
            SubTab.PARTY,
            SubTab.STATS,
            SubTab.ATTACKS,
            SubTab.SKILLS,
            SubTab.STORY,
            SubTab.MISSIONS
    };

    // =========================================================================
    // 1. BALANCEAMENTO RÁPIDO: TEXTURA, ANIMAÇÃO E BARRA INFERIOR
    // =========================================================================
    public static final ResourceLocation SCROLL_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(NarutoCraft.MODID, "textures/gui/hud_statscreen.png");

    private static final float UNROLL_SPEED = 0.065F;
    private static final float CONTENT_REVEAL_AT = 0.65F;
    private static final float RIGHT_SCROLL_DELAY = 0.12F;
    private static final int ROLL_BAR_HEIGHT = 6;

    private static final int TAB_BTN_WIDTH = 58;
    private static final int TAB_BTN_HEIGHT = 18;
    private static final int TAB_BTN_GAP = 5;
    private static final int TAB_BAR_OFFSET_FROM_BOTTOM = 38;

    // =========================================================================
    // 2. BALANCEAMENTO RÁPIDO: TAMANHOS E MARGENS (JANELA E TELA CHEIA)
    // =========================================================================
    private static final float PANEL_WIDTH_RATIO = 0.215F;
    private static final int MIN_PANEL_WIDTH = 136;
    private static final int MAX_PANEL_WIDTH = 215;

    private static final float PANEL_HEIGHT_RATIO = 0.56F;
    private static final int MIN_PANEL_HEIGHT = 175;
    private static final int MAX_PANEL_HEIGHT = 315;

    private static final int TOP_SAFE_MARGIN = 54;
    private static final int BOTTOM_SAFE_MARGIN = 34;

    private static final float MARGIN_X_RATIO = 0.022F;
    private static final int PANEL_INNER_PADDING = 9;

    private static final int ROW_STEP = 14;
    private static final int BTN_SIZE = 12;

    // =========================================================================
    // 3. BALANCEAMENTO RÁPIDO: FÓRMULAS DAS ESTATÍSTICAS (COLUNA DIREITA)
    // =========================================================================
    private static final double MELEE_DMG_PER_STR = 1.1D;
    private static final double SPEED_STAT_PER_SPD = 1.5D;

    private static final double STAMINA_PER_RES = 2.0D;
    private static final double STAMINA_REGEN_BASE = 2.6D;
    private static final double STAMINA_REGEN_PER_VIT = 0.0024D;

    private static final double DEFENSE_BASE_PER_RES = 1.0D;
    private static final double DEFENSE_MAX_PER_RES = 2.0D;
    private static final double DEFENSE_CAP_RES = 100_000.0D;

    private static final double VITALITY_BASE_PER_VIT = 2.3D;
    private static final double VITALITY_MAX_PER_VIT = 9.2D;
    private static final double VITALITY_CAP_VIT = 100_000.0D;

    private static final double JUTSU_DMG_PER_NIN = 1.4D;

    private static final double CHAKRA_MAX_PER_CHK = 3.4D;
    private static final double CHAKRA_REGEN_BASE = 1.0D;
    private static final double CHAKRA_REGEN_PER_CHK = 0.9D / 60.0D;

    // =========================================================================
    // 4. PALETA DE CORES (ARGB)
    // =========================================================================
    private static final int BORDER_OUTER = 0xFF14181E;
    private static final int SCROLL_ROLL_COLOR = 0xFF5A381E;
    private static final int SCROLL_ROLL_HIGHLIGHT = 0xFF8C5A32;
    private static final int TEXT_BLACK = 0xFF000000;

    // =========================================================================
    // 5. ESTADO INTERNO DA TELA
    // =========================================================================
    private static final Set<Integer> CLIENT_STARTED_CHAPTERS = new HashSet<>();

    private int stepAmount = 1;

    private SubTab currentTab = SubTab.STATS;
    private SubTab pendingTab = null;

    private float unrollProgress = 0.0F;
    private boolean closing = false;
    private boolean switchingTab = false;

    private boolean playedOpenSound = false;
    private boolean playedCloseSound = false;

    private final List<AbstractWidget> statWidgets = new ArrayList<>();
    private Button startStoryButton;
    private Button claimStoryButton;
    private List<Component> hoveredTooltip = null;
    private StoryChapter selectedStoryChapter = null;

    public NarutoStatsScreen() {
        super(Component.literal("Status Ninja"));
    }

    private static boolean isNodeAccessible(StoryChapterLayoutHelper.ChapterNode node) {
        return node.completed() || node.current() || node.ready();
    }

    private int getStoryNodeCenterX(int index, int nodeCount, int singleX, int singleWidth) {
        int innerLeft = singleX + PANEL_INNER_PADDING + 8;
        int innerRight = singleX + singleWidth - PANEL_INNER_PADDING - 8;
        int innerWidth = Math.max(40, innerRight - innerLeft);

        int idealStepX = Math.max(
                StoryChapterLayoutHelper.NODE_SPACING_X,
                (StoryChapterLayoutHelper.NODE_RADIUS * 2) + 22
        );
        int stepX = nodeCount > 1
                ? Math.min(idealStepX, innerWidth / nodeCount)
                : idealStepX;
        stepX = Math.max((StoryChapterLayoutHelper.NODE_RADIUS * 2) + 8, stepX);

        int totalSpan = (nodeCount - 1) * stepX;
        int firstCenterX = singleX + (singleWidth - totalSpan) / 2;
        return firstCenterX + (index * stepX);
    }

    private void playScrollSound(SoundEvent soundEvent, float volume, float pitch) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getSoundManager() != null && soundEvent != null) {
            mc.getSoundManager().play(SimpleSoundInstance.forUI(soundEvent, pitch, volume));
        }
    }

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

    private void startClosingScreen() {
        this.switchingTab = false;
        this.pendingTab = null;
        this.selectedStoryChapter = null;
        if (!this.closing) {
            this.closing = true;
            this.playedCloseSound = false;
            triggerCloseSound();
        }
    }

    private void selectSubTab(SubTab clicked) {
        if (clicked == SubTab.STATS && this.currentTab == SubTab.STATS && !this.closing) {
            return;
        }

        SubTab target = (this.currentTab == clicked) ? SubTab.STATS : clicked;
        if (target == this.currentTab && !this.closing) {
            return;
        }

        this.selectedStoryChapter = null;
        this.pendingTab = target;
        this.switchingTab = true;
        this.closing = true;
        this.playedCloseSound = false;
        triggerCloseSound();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (ModKeyBindings.HUD_TOGGLE_KEY.matches(keyCode, scanCode)) {
            startClosingScreen();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void onClose() {
        if (!this.closing && this.unrollProgress > 0.0F) {
            startClosingScreen();
            return;
        }
        super.onClose();
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.fill(0, 0, this.width, this.height, 0x44000000);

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
                    this.currentTab = this.pendingTab;
                    this.pendingTab = null;
                    this.switchingTab = false;
                    this.closing = false;
                    this.playedOpenSound = false;
                    triggerOpenSound();
                } else {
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

        float leftRaw = this.unrollProgress;
        float rightRaw = Math.max(0.0F, Math.min(1.0F, (this.unrollProgress - RIGHT_SCROLL_DELAY) / (1.0F - RIGHT_SCROLL_DELAY)));

        float leftEased = easeOutCubic(leftRaw);
        float rightEased = easeOutCubic(rightRaw);

        if (this.currentTab == SubTab.STATS) {
            drawVerticalUnrollingScroll(guiGraphics, leftX, panelTop, panelWidth, panelHeight, leftEased);
            drawVerticalUnrollingScroll(guiGraphics, rightX, panelTop, panelWidth, panelHeight, rightEased);
        } else {
            int singleWidth = Math.min(this.width - (marginX * 2), Math.max(panelWidth * 2, Math.round(this.width * 0.56F)));
            int singleX = (this.width - singleWidth) / 2;
            drawVerticalUnrollingScroll(guiGraphics, singleX, panelTop, singleWidth, panelHeight, leftEased);
        }
    }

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

        drawHorizontalRoller(guiGraphics, x - 2, currentBottom, width + 4, ROLL_BAR_HEIGHT);
    }

    private void drawHorizontalRoller(GuiGraphics guiGraphics, int x, int y, int width, int height) {
        guiGraphics.fill(x - 1, y - 1, x + width + 1, y + height + 1, BORDER_OUTER);
        guiGraphics.fill(x, y, x + width, y + height, SCROLL_ROLL_COLOR);
        guiGraphics.fill(x, y + 1, x + width, y + 2, SCROLL_ROLL_HIGHLIGHT);
    }

    private static float easeOutCubic(float t) {
        float clamped = Math.max(0.0F, Math.min(1.0F, t));
        return 1.0F - (float) Math.pow(1.0F - clamped, 3.0D);
    }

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
        int maxByScreen = Math.max(120, this.height - TOP_SAFE_MARGIN - BOTTOM_SAFE_MARGIN);
        int proportional = Math.round(this.height * PANEL_HEIGHT_RATIO);
        int clamped = Math.max(MIN_PANEL_HEIGHT, Math.min(MAX_PANEL_HEIGHT, proportional));
        return Math.min(clamped, maxByScreen);
    }

    private int getPanelTop() {
        int panelHeight = getPanelHeight();
        int centeredTop = (this.height - panelHeight) / 2;
        int maxTop = this.height - panelHeight - BOTTOM_SAFE_MARGIN;
        return Math.max(TOP_SAFE_MARGIN, Math.min(centeredTop, maxTop));
    }

    private int getAttrStartY() {
        return getPanelTop() + 86;
    }

    private int getMultiplierButtonY() {
        return getAttrStartY() + (6 * ROW_STEP) + 4;
    }

    private int getTabBarY() {
        int belowPanels = getPanelTop() + getPanelHeight() + 8;
        int aboveHotbar = this.height - TAB_BAR_OFFSET_FROM_BOTTOM;
        return Math.min(aboveHotbar, Math.max(belowPanels, this.height - TAB_BAR_OFFSET_FROM_BOTTOM));
    }

    @Override
    protected void init() {
        super.init();
        this.statWidgets.clear();
        this.hoveredTooltip = null;
        this.selectedStoryChapter = null;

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

        int multY = getMultiplierButtonY();
        Button multButton = Button.builder(Component.literal("x" + stepAmount), btn -> {
                    stepAmount = (stepAmount == 1) ? 10 : (stepAmount == 10 ? 100 : 1);
                    btn.setMessage(Component.literal("x" + stepAmount));
                })
                .bounds(btnX, multY, 34, 14)
                .build();
        multButton.visible = false;
        multButton.active = false;
        this.addRenderableWidget(multButton);
        this.statWidgets.add(multButton);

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

        int singleWidth = Math.min(this.width - (getMarginX() * 2), Math.max(getPanelWidth() * 2, Math.round(this.width * 0.56F)));
        int singleX = (this.width - singleWidth) / 2;
        int actionBtnW = 130;
        int actionBtnX = singleX + (singleWidth - actionBtnW) / 2;
        int actionBtnY = getPanelTop() + getPanelHeight() - 26;

        this.startStoryButton = Button.builder(Component.literal("Iniciar Missão"), btn -> {
                    if (this.selectedStoryChapter != null) {
                        CLIENT_STARTED_CHAPTERS.add(this.selectedStoryChapter.index);
                    }
                    PacketDistributor.sendToServer(StartStoryChapterPayload.INSTANCE);
                })
                .bounds(actionBtnX, actionBtnY, actionBtnW, 16)
                .build();
        this.startStoryButton.visible = false;
        this.startStoryButton.active = false;
        this.addRenderableWidget(this.startStoryButton);

        this.claimStoryButton = Button.builder(Component.literal("Concluir Capítulo"), btn -> {
                    PacketDistributor.sendToServer(ClaimStoryChapterPayload.INSTANCE);
                    this.selectedStoryChapter = null;
                })
                .bounds(actionBtnX, actionBtnY, actionBtnW, 16)
                .build();
        this.claimStoryButton.visible = false;
        this.claimStoryButton.active = false;
        this.addRenderableWidget(this.claimStoryButton);
    }

    private void requestUpgrade(String statKey, int amount) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || amount <= 0 || !UpgradeStatPayload.isValidStatKey(statKey)) {
            return;
        }
        PacketDistributor.sendToServer(new UpgradeStatPayload(statKey, amount));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && !this.closing && this.unrollProgress >= CONTENT_REVEAL_AT && this.currentTab == SubTab.STORY) {
            StoryProgressData story = getStorySafely();
            StoryChapterLayoutHelper.ChapterTreeLayout tree = StoryChapterLayoutHelper.computeLayout(story);
            List<StoryChapterLayoutHelper.ChapterNode> nodes = tree.nodes();

            if (!nodes.isEmpty()) {
                int marginX = getMarginX();
                int panelWidth = getPanelWidth();
                int panelTop = getPanelTop();
                int singleWidth = Math.min(this.width - (marginX * 2), Math.max(panelWidth * 2, Math.round(this.width * 0.56F)));
                int singleX = (this.width - singleWidth) / 2;

                int treeTopY = panelTop + 26;
                int r = StoryChapterLayoutHelper.NODE_RADIUS;
                int nodeCenterY = treeTopY + (tree.totalHeight() / 2);

                for (int i = 0; i < nodes.size(); i++) {
                    StoryChapterLayoutHelper.ChapterNode node = nodes.get(i);
                    int cx = getStoryNodeCenterX(i, nodes.size(), singleX, singleWidth);
                    int cy = nodeCenterY;

                    if (mouseX >= cx - r - 2 && mouseX <= cx + r + 2
                            && mouseY >= cy - r - 2 && mouseY <= cy + r + 2) {
                        if (isNodeAccessible(node)) {
                            this.selectedStoryChapter = node.chapter();
                        }
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }

        this.hoveredTooltip = null;

        boolean contentReady = !this.closing && (this.unrollProgress >= CONTENT_REVEAL_AT);
        boolean showStatWidgets = contentReady && (this.currentTab == SubTab.STATS);

        for (AbstractWidget widget : this.statWidgets) {
            widget.visible = showStatWidgets;
            widget.active = showStatWidgets;
        }

        if (this.startStoryButton != null) {
            this.startStoryButton.visible = false;
            this.startStoryButton.active = false;
        }
        if (this.claimStoryButton != null) {
            this.claimStoryButton.visible = false;
            this.claimStoryButton.active = false;
        }

        if (contentReady && this.currentTab == SubTab.STORY) {
            updateStoryActionButtons();
        }

        super.render(guiGraphics, mouseX, mouseY, partialTick);

        if (!contentReady) {
            return;
        }

        if (this.currentTab == SubTab.STATS) {
            renderStatsContent(guiGraphics, mc, mouseX, mouseY);
        } else {
            renderSubTabContent(guiGraphics, this.currentTab, mouseX, mouseY);
        }

        if (this.hoveredTooltip != null && !this.hoveredTooltip.isEmpty()) {
            guiGraphics.renderComponentTooltip(this.font, this.hoveredTooltip, mouseX, mouseY);
        }
    }

    private void updateStoryActionButtons() {
        StoryProgressData story = getStorySafely();

        if (story.highestCompletedIndex() < 0 && story.getCurrentChapter() == StoryChapter.CHAPTER_1 && !story.currentChapterReady()) {
            CLIENT_STARTED_CHAPTERS.removeIf(idx -> idx > 0);
        }

        if (this.selectedStoryChapter == null || story.isAllCompleted()) {
            return;
        }

        StoryChapter current = story.getCurrentChapter();
        if (this.selectedStoryChapter != current) {
            return;
        }

        int marginX = getMarginX();
        int panelWidth = getPanelWidth();
        int panelTop = getPanelTop();
        int singleWidth = Math.min(this.width - (marginX * 2), Math.max(panelWidth * 2, Math.round(this.width * 0.56F)));
        int singleX = (this.width - singleWidth) / 2;

        StoryChapterLayoutHelper.ChapterTreeLayout tree = StoryChapterLayoutHelper.computeLayout(story);
        int y = panelTop + 26 + tree.totalHeight() + 6;
        y += 13 + 16 + 11 + (current.objectiveDefs.size() * 11) + 4 + 13 + 14;

        int btnX = singleX + (singleWidth - 130) / 2;
        int btnY = Math.min(panelTop + getPanelHeight() - 22, y);

        boolean started = story.currentChapterReady() || CLIENT_STARTED_CHAPTERS.contains(current.index);

        if (!started && this.startStoryButton != null) {
            this.startStoryButton.setX(btnX);
            this.startStoryButton.setY(btnY);
            this.startStoryButton.visible = true;
            this.startStoryButton.active = true;
        } else if (story.currentChapterReady() && this.claimStoryButton != null) {
            this.claimStoryButton.setX(btnX);
            this.claimStoryButton.setY(btnY);
            this.claimStoryButton.visible = true;
            this.claimStoryButton.active = true;
        }
    }

    private void renderStatsContent(GuiGraphics guiGraphics, Minecraft mc, int mouseX, int mouseY) {
        PlayerStats stats = getStatsSafely();
        DynamicGrowthData growth = getGrowthSafely();

        long visualLevel = stats.calculateLevel();
        long tpBoughtPoints = stats.tpBoughtPoints();
        long generalTpCost = PlayerStats.getSinglePointTpCost(tpBoughtPoints);

        int marginX = getMarginX();
        int panelWidth = getPanelWidth();
        int panelHeight = getPanelHeight();
        int panelTop = getPanelTop();

        int leftX = marginX;
        int rightX = this.width - marginX - panelWidth;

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

        String rankLabel = "Shinobi • Lv." + formatNumber(visualLevel);
        guiGraphics.drawString(
                this.font,
                Component.literal(rankLabel),
                subBoxX + (subBoxWidth - this.font.width(rankLabel)) / 2,
                subBoxY + 4,
                TEXT_BLACK,
                false
        );

        int infoTitleX = leftX + (panelWidth - this.font.width("INFORMAÇÕES")) / 2;
        guiGraphics.drawString(this.font, Component.literal("INFORMAÇÕES"), infoTitleX, panelTop + 10, TEXT_BLACK, false);

        int leftTextX = leftX + PANEL_INNER_PADDING;
        int infoY = panelTop + 26;

        guiGraphics.drawString(this.font, Component.literal("Lv: " + formatNumber(visualLevel)), leftTextX, infoY, TEXT_BLACK, false);
        guiGraphics.drawString(this.font, Component.literal("AP: " + formatNumber(stats.ap()) + "  |  TP: " + formatNumber(stats.tp())), leftTextX, infoY + 12, TEXT_BLACK, false);

        int attrHeaderY = panelTop + 66;
        int attrTitleX = leftX + (panelWidth - this.font.width("ATRIBUTOS")) / 2;
        guiGraphics.drawString(this.font, Component.literal("ATRIBUTOS"), attrTitleX, attrHeaderY + 2, TEXT_BLACK, false);

        int attrStartY = getAttrStartY();
        int attrTextX = leftX + PANEL_INNER_PADDING + BTN_SIZE + 5;
        int valOffsetX = Math.max(36, Math.round(panelWidth * 0.24F));
        int hoverWidth = panelWidth - (PANEL_INNER_PADDING * 2) - BTN_SIZE - 5;

        drawHoverableAttributeLine(
                guiGraphics, mouseX, mouseY, attrTextX, attrStartY, hoverWidth, valOffsetX,
                "STR", stats.strength(),
                "Aumenta seu dano corpo a corpo. Quanto mais dano, mais Vigor você gastará.",
                DynamicGrowthConfig.StatKind.STRENGTH, growth
        );
        drawHoverableAttributeLine(
                guiGraphics, mouseX, mouseY, attrTextX, attrStartY + ROW_STEP, hoverWidth, valOffsetX,
                "VIT", stats.vitality(),
                "Aumenta sua vida máxima e regeneração de Vigor.",
                DynamicGrowthConfig.StatKind.VITALITY, growth
        );
        drawHoverableAttributeLine(
                guiGraphics, mouseX, mouseY, attrTextX, attrStartY + ROW_STEP * 2, hoverWidth, valOffsetX,
                "RES", stats.resistance(),
                "Aumenta sua defesa física e seu Vigor máximo.",
                DynamicGrowthConfig.StatKind.RESISTANCE, growth
        );
        drawHoverableAttributeLine(
                guiGraphics, mouseX, mouseY, attrTextX, attrStartY + ROW_STEP * 3, hoverWidth, valOffsetX,
                "NIN", stats.ninjutsu(),
                "Aumenta o dano dos seus jutsus e técnicas ninja.",
                DynamicGrowthConfig.StatKind.NINJUTSU, growth
        );
        drawHoverableAttributeLine(
                guiGraphics, mouseX, mouseY, attrTextX, attrStartY + ROW_STEP * 4, hoverWidth, valOffsetX,
                "CHK", stats.chakra(),
                "Aumenta seu Chakra máximo e a velocidade de regeneração de Chakra.",
                DynamicGrowthConfig.StatKind.CHAKRA, growth
        );
        drawHoverableAttributeLine(
                guiGraphics, mouseX, mouseY, attrTextX, attrStartY + ROW_STEP * 5, hoverWidth, valOffsetX,
                "SPD", stats.speed(),
                "Aumenta sua velocidade de corrida e agilidade em combate.",
                DynamicGrowthConfig.StatKind.SPEED, growth
        );

        int multY = getMultiplierButtonY();
        int costX = leftX + PANEL_INNER_PADDING + 38;
        int costY = multY + 3;
        String costLabel = (stats.ap() > 0) ? "1 AP" : (formatNumber(generalTpCost) + " TP");
        guiGraphics.drawString(this.font, Component.literal(costLabel), costX, costY, TEXT_BLACK, false);

        int costWidth = this.font.width(costLabel);
        if (mouseX >= costX && mouseX <= costX + Math.max(24, costWidth)
                && mouseY >= costY - 2 && mouseY <= costY + this.font.lineHeight + 2) {
            this.hoveredTooltip = List.of(
                    Component.literal("Custo por ponto: " + formatNumber(generalTpCost) + " TP (ou 1 AP livre)"),
                    Component.literal("Pontos comprados com TP: " + formatNumber(tpBoughtPoints)),
                    Component.literal("AP disponíveis: " + formatNumber(stats.ap()))
            );
        }

        int statsTitleX = rightX + (panelWidth - this.font.width("ESTATÍSTICAS")) / 2;
        guiGraphics.drawString(this.font, Component.literal("ESTATÍSTICAS"), statsTitleX, panelTop + 10, TEXT_BLACK, false);

        double meleeDmg = stats.strength() * MELEE_DMG_PER_STR;
        double speedStat = stats.speed() * SPEED_STAT_PER_SPD;
        int walkSpeedPercent = (int) Math.round(PlayerStats.calculateWalkSpeedMultiplier(stats.speed()) * 100.0D);
        int sprintSpeedPercent = (int) Math.round(PlayerStats.calculateSpeedMultiplier(stats.speed()) * 100.0D);

        double staminaMax = stats.resistance() * STAMINA_PER_RES;
        double staminaRegenPerSec = STAMINA_REGEN_BASE + (stats.vitality() * STAMINA_REGEN_PER_VIT);

        double resRatio = Math.min(1.0D, Math.max(0.0D, stats.resistance() / DEFENSE_CAP_RES));
        double defensePerPoint = DEFENSE_BASE_PER_RES + ((DEFENSE_MAX_PER_RES - DEFENSE_BASE_PER_RES) * resRatio);
        double totalDefense = stats.resistance() * defensePerPoint;

        double vitRatio = Math.min(1.0D, Math.max(0.0D, stats.vitality() / VITALITY_CAP_VIT));
        double vitPerPoint = VITALITY_BASE_PER_VIT + ((VITALITY_MAX_PER_VIT - VITALITY_BASE_PER_VIT) * vitRatio);
        double calculatedVitalityPool = stats.vitality() * vitPerPoint;
        double maxHp = VitalityHealthHandler.calculateMaxHealth(stats, mc.player.getMaxHealth());

        double jutsuDmg = stats.ninjutsu() * JUTSU_DMG_PER_NIN;

        double chakraMax = stats.chakra() * CHAKRA_MAX_PER_CHK;
        double chakraRegenPerSec = CHAKRA_REGEN_BASE + (stats.chakra() * CHAKRA_REGEN_PER_CHK);

        int rightTextX = rightX + PANEL_INNER_PADDING;
        int metricWidth = panelWidth - (PANEL_INNER_PADDING * 2);
        int statY = panelTop + 28;
        int metricStep = 14;

        drawHoverableMetricLine(
                guiGraphics, mouseX, mouseY, rightTextX, statY, metricWidth,
                "Melee DMG", formatDecimal(meleeDmg),
                List.of(
                        Component.literal("Melee DMG (Taijutsu / STR)"),
                        Component.literal("Ganho: +" + formatDecimal(MELEE_DMG_PER_STR) + " por ponto de STR"),
                        Component.literal("Ex.: +1 pt = +" + formatDecimal(MELEE_DMG_PER_STR) + " | +10 pts = +" + formatDecimal(MELEE_DMG_PER_STR * 10))
                )
        );

        drawHoverableMetricLine(
                guiGraphics, mouseX, mouseY, rightTextX, statY + metricStep, metricWidth,
                "Speed", formatDecimal(speedStat),
                List.of(
                        Component.literal("Speed (Velocidade / SPD)"),
                        Component.literal("Ganho: +" + formatDecimal(SPEED_STAT_PER_SPD) + " por ponto de SPD"),
                        Component.literal("Ex.: +1 pt = +" + formatDecimal(SPEED_STAT_PER_SPD) + " | +10 pts = +" + formatDecimal(SPEED_STAT_PER_SPD * 10)),
                        Component.literal("Andando limitada a 170% (atual: " + walkSpeedPercent + "%)"),
                        Component.literal("Correndo limitada a 400% (atual: " + sprintSpeedPercent + "%)")
                )
        );

        drawHoverableMetricLine(
                guiGraphics, mouseX, mouseY, rightTextX, statY + metricStep * 2, metricWidth,
                "Stamina", formatDecimal(staminaMax),
                List.of(
                        Component.literal("Stamina (Vigor / RES)"),
                        Component.literal("Ganho: +" + formatDecimal(STAMINA_PER_RES) + " por ponto de RES"),
                        Component.literal("Ex.: +1 pt = +" + formatDecimal(STAMINA_PER_RES) + " | +10 pts = +" + formatDecimal(STAMINA_PER_RES * 10)),
                        Component.literal("Regen vigor: " + formatDecimal(STAMINA_REGEN_BASE) + "/s + " + formatRegen(STAMINA_REGEN_PER_VIT) + "/VIT"),
                        Component.literal("Regen atual: " + formatRegen(staminaRegenPerSec) + "/s")
                )
        );

        drawHoverableMetricLine(
                guiGraphics, mouseX, mouseY, rightTextX, statY + metricStep * 3, metricWidth,
                "Defense", formatDecimal(totalDefense),
                List.of(
                        Component.literal("Defense (Resistência / RES)"),
                        Component.literal("Base: +" + formatDecimal(DEFENSE_BASE_PER_RES) + "/pt -> até +" + formatDecimal(DEFENSE_MAX_PER_RES) + "/pt em 100K RES"),
                        Component.literal("Multiplicador atual: " + formatRegen(defensePerPoint) + "/pt"),
                        Component.literal("Ex. em 100K RES: cada ponto vale " + formatDecimal(DEFENSE_MAX_PER_RES) + " de Defesa")
                )
        );

        drawHoverableMetricLine(
                guiGraphics, mouseX, mouseY, rightTextX, statY + metricStep * 4, metricWidth,
                "Vitality", formatDecimal(calculatedVitalityPool),
                List.of(
                        Component.literal("Vitality (Vitalidade / VIT)"),
                        Component.literal("Base: +" + formatDecimal(VITALITY_BASE_PER_VIT) + "/pt -> até +" + formatDecimal(VITALITY_MAX_PER_VIT) + "/pt em 100K VIT"),
                        Component.literal("Ganho atual por ponto: +" + formatRegen(vitPerPoint)),
                        Component.literal("HP máximo: " + formatNumber(Math.round(maxHp)) + " HP")
                )
        );

        drawHoverableMetricLine(
                guiGraphics, mouseX, mouseY, rightTextX, statY + metricStep * 5, metricWidth,
                "Jutsu Damage", formatDecimal(jutsuDmg),
                List.of(
                        Component.literal("Jutsu Damage (Ninjutsu / NIN)"),
                        Component.literal("Ganho: +" + formatDecimal(JUTSU_DMG_PER_NIN) + " por ponto de NIN"),
                        Component.literal("Ex.: +1 pt = +" + formatDecimal(JUTSU_DMG_PER_NIN) + " | +10 pts = +" + formatDecimal(JUTSU_DMG_PER_NIN * 10))
                )
        );

        drawHoverableMetricLine(
                guiGraphics, mouseX, mouseY, rightTextX, statY + metricStep * 6, metricWidth,
                "Chakra MAX", formatDecimal(chakraMax),
                List.of(
                        Component.literal("Chakra MAX (Chakra / CHK)"),
                        Component.literal("Ganho: +" + formatDecimal(CHAKRA_MAX_PER_CHK) + " por ponto de CHK"),
                        Component.literal("Ex.: +1 pt = +" + formatDecimal(CHAKRA_MAX_PER_CHK) + " | +60 pts = +" + formatDecimal(CHAKRA_MAX_PER_CHK * 60)),
                        Component.literal("Regen base: " + formatDecimal(CHAKRA_REGEN_BASE) + "/s | 60 CHK = 1.9/s"),
                        Component.literal("Regen atual: " + formatRegen(chakraRegenPerSec) + "/s")
                )
        );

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

    private void renderSubTabContent(GuiGraphics guiGraphics, SubTab tab, int mouseX, int mouseY) {
        Minecraft mc = Minecraft.getInstance();
        int marginX = getMarginX();
        int panelWidth = getPanelWidth();
        int panelHeight = getPanelHeight();
        int panelTop = getPanelTop();

        int singleWidth = Math.min(this.width - (marginX * 2), Math.max(panelWidth * 2, Math.round(this.width * 0.56F)));
        int singleX = (this.width - singleWidth) / 2;

        if (tab == SubTab.STORY) {
            StoryProgressData story = getStorySafely();

            if (this.selectedStoryChapter != null
                    && this.selectedStoryChapter.index > story.getCurrentChapter().index
                    && !story.isAllCompleted()) {
                this.selectedStoryChapter = null;
            }

            String title = "HISTÓRIA PRINCIPAL";
            int titleX = singleX + (singleWidth - this.font.width(title)) / 2;
            guiGraphics.drawString(this.font, Component.literal(title), titleX, panelTop + 10, TEXT_BLACK, false);

            int textX = singleX + PANEL_INNER_PADDING + 6;
            int treeTopY = panelTop + 26;

            StoryChapterLayoutHelper.ChapterTreeLayout tree = StoryChapterLayoutHelper.computeLayout(story);
            int r = StoryChapterLayoutHelper.NODE_RADIUS;
            int nodeCenterY = treeTopY + (tree.totalHeight() / 2);

            for (int i = 0; i < tree.nodes().size(); i++) {
                StoryChapterLayoutHelper.ChapterNode node = tree.nodes().get(i);
                boolean accessible = isNodeAccessible(node);
                int cx = getStoryNodeCenterX(i, tree.nodes().size(), singleX, singleWidth);
                int cy = nodeCenterY;

                if (i > 0) {
                    int prevCx = getStoryNodeCenterX(i - 1, tree.nodes().size(), singleX, singleWidth);
                    guiGraphics.fill(prevCx + r, cy - 1, cx - r, cy + 1, 0xFF5A381E);
                }

                boolean isSelected = accessible && this.selectedStoryChapter == node.chapter();
                int borderColor = isSelected ? 0xFFFFD54F : BORDER_OUTER;
                int borderExpand = isSelected ? 2 : 1;

                int fillColor = node.completed()
                        ? 0xFF2E7D32
                        : (node.ready() ? 0xFF1E88E5 : (node.current() ? 0xFFC67C1B : 0xFF5C5346));

                guiGraphics.fill(cx - r - borderExpand, cy - r - borderExpand, cx + r + borderExpand, cy + r + borderExpand, borderColor);
                guiGraphics.fill(cx - r, cy - r, cx + r, cy + r, fillColor);

                String idxLabel = Integer.toString(node.chapter().index + 1);
                guiGraphics.drawString(
                        this.font,
                        Component.literal(idxLabel),
                        cx - (this.font.width(idxLabel) / 2),
                        cy - (this.font.lineHeight / 2) + 1,
                        0xFFFFFFFF,
                        false
                );

                if (mouseX >= cx - r - 1 && mouseX <= cx + r + 1 && mouseY >= cy - r - 1 && mouseY <= cy + r + 1) {
                    if (!accessible) {
                        this.hoveredTooltip = List.of(
                                Component.literal("§7Bloqueado — conclua a missão anterior primeiro")
                        );
                    } else {
                        String statusLine = node.completed()
                                ? "§aConcluído"
                                : (node.ready() ? "§bPronto para concluir" : "§6Em andamento");
                        this.hoveredTooltip = List.of(
                                Component.literal("§f§l" + node.chapter().title),
                                Component.literal("§7" + node.chapter().arc),
                                Component.literal(statusLine)
                        );
                    }
                }
            }

            int y = treeTopY + tree.totalHeight() + 6;

            if (this.selectedStoryChapter == null) {
                guiGraphics.drawString(
                        this.font,
                        Component.literal("Clique em uma missão liberada na árvore acima para ver a descrição."),
                        textX,
                        y + 6,
                        TEXT_BLACK,
                        false
                );
                return;
            }

            StoryChapter inspected = this.selectedStoryChapter;
            guiGraphics.drawString(this.font, Component.literal(inspected.title + " (" + inspected.arc + ")"), textX, y, TEXT_BLACK, false);
            y += 13;
            guiGraphics.drawString(this.font, Component.literal(inspected.summary), textX, y, TEXT_BLACK, false);
            y += 16;

            guiGraphics.drawString(this.font, Component.literal("Objetivos:"), textX, y, TEXT_BLACK, false);
            y += 11;

            boolean isCompletedChapter = inspected.index <= story.highestCompletedIndex();
            boolean isStartedChapter = isCompletedChapter
                    || story.currentChapterReady()
                    || CLIENT_STARTED_CHAPTERS.contains(inspected.index);

            for (StoryChapter.ChapterObjective def : inspected.objectiveDefs) {
                int current;
                if (isCompletedChapter) {
                    current = def.target();
                } else {
                    current = switch (def.kind()) {
                        case ITEM_COUNT -> (isStartedChapter && mc.player != null && def.itemSupplier() != null)
                                ? countClientItem(mc, def.itemSupplier().get())
                                : 0;
                        case NPC_DELIVERY -> story.currentChapterReady() ? 1 : 0;
                        case DUMMY_HITS -> isStartedChapter ? story.dummyHits() : 0;
                        case BLOCKS_WALKED -> isStartedChapter ? story.blocksWalked() : 0;
                        case BLOCKED_HITS -> isStartedChapter ? story.blockedHits() : 0;
                        case ENEMY_DEFEATED -> (isStartedChapter && "mizuki".equalsIgnoreCase(def.targetId()) && story.mizukiDefeated())
                                ? 1
                                : 0;
                    };
                }

                StoryChapter.ObjectiveProgress progressEntry =
                        new StoryChapter.ObjectiveProgress(def.label(), current, def.target());
                guiGraphics.drawString(
                        this.font,
                        Component.literal("• " + progressEntry.formatLine()),
                        textX + 6,
                        y,
                        TEXT_BLACK,
                        false
                );
                y += 11;
            }

            y += 4;
            String counters = String.format(
                    Locale.US,
                    "Abates: %d  |  Golpes: %d  |  Capítulos: %d/%d",
                    story.mobsDefeated(),
                    story.combatHitsLanded(),
                    Math.max(0, story.highestCompletedIndex() + 1),
                    StoryChapter.values().length
            );
            guiGraphics.drawString(this.font, Component.literal(counters), textX, y, TEXT_BLACK, false);
            y += 13;

            String rewards = "Recompensa: +" + inspected.rewardAp + " AP  |  +" + formatNumber(inspected.rewardTp) + " TP";
            guiGraphics.drawString(this.font, Component.literal(rewards), textX, y, TEXT_BLACK, false);
            return;
        }

        String title = tab.label.toUpperCase(Locale.ROOT);
        int titleX = singleX + (singleWidth - this.font.width(title)) / 2;
        guiGraphics.drawString(this.font, Component.literal(title), titleX, panelTop + 14, TEXT_BLACK, false);

        String info = "Aba " + tab.label + " — clique novamente ou em Status para voltar";
        int infoX = singleX + (singleWidth - this.font.width(info)) / 2;
        guiGraphics.drawString(this.font, Component.literal(info), infoX, panelTop + (panelHeight / 2) - 4, TEXT_BLACK, false);
    }

    private static int countClientItem(Minecraft mc, Item item) {
        if (mc == null || mc.player == null || item == null) {
            return 0;
        }
        int total = 0;
        for (ItemStack stack : mc.player.getInventory().items) {
            if (!stack.isEmpty() && stack.is(item)) {
                total += stack.getCount();
            }
        }
        for (ItemStack stack : mc.player.getInventory().offhand) {
            if (!stack.isEmpty() && stack.is(item)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private void drawHoverableAttributeLine(
            GuiGraphics guiGraphics,
            int mouseX,
            int mouseY,
            int x,
            int y,
            int maxWidth,
            int valOffsetX,
            String label,
            int statValue,
            String description,
            DynamicGrowthConfig.StatKind kind,
            DynamicGrowthData growth
    ) {
        guiGraphics.drawString(this.font, Component.literal(label), x, y, TEXT_BLACK, false);
        guiGraphics.drawString(this.font, Component.literal(formatNumber(statValue)), x + valOffsetX, y, TEXT_BLACK, false);

        int lineHeight = this.font.lineHeight + 2;
        if (mouseX >= x && mouseX <= x + maxWidth && mouseY >= y - 1 && mouseY <= y + lineHeight) {
            double currentXp = growth.getXp(kind);
            double requiredXp = DynamicGrowthConfig.getRequiredXpForLevel(kind, statValue);
            double pct = (requiredXp > 0.0D) ? Math.min(100.0D, (currentXp / requiredXp) * 100.0D) : 0.0D;

            String progressLine = String.format(
                    Locale.US,
                    "§a%.1f / %.0f XP (%.1f%%)",
                    currentXp,
                    requiredXp,
                    pct
            );

            List<Component> lines = new ArrayList<>();
            lines.add(Component.literal("§f§l" + label));
            lines.add(Component.literal("§7" + description));
            lines.add(Component.literal("§bCrescimento dinâmico:"));
            if (growth.isEnabled(kind)) {
                lines.add(Component.literal(progressLine));
            } else {
                lines.add(Component.literal("§cDesativado"));
            }
            this.hoveredTooltip = lines;
        }
    }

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

    private static String formatDecimal(double value) {
        double abs = Math.abs(value);
        if (abs >= 1_000_000_000.0D) {
            return String.format(Locale.US, "%.2fB", value / 1_000_000_000.0D);
        }
        if (abs >= 1_000_000.0D) {
            return String.format(Locale.US, "%.2fM", value / 1_000_000.0D);
        }
        if (abs >= 10_000.0D) {
            return String.format(Locale.US, "%.2fK", value / 10_000.0D);
        }
        if (Math.abs(value - Math.rint(value)) < 0.0001D) {
            return Long.toString(Math.round(value));
        }
        return String.format(Locale.US, "%.1f", value);
    }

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

    private static String formatNumber(long value) {
        double abs = Math.abs((double) value);
        if (abs >= 1_000_000_000.0D) {
            return String.format(Locale.US, "%.2fB", value / 1_000_000_000.0D);
        }
        if (abs >= 1_000_000.0D) {
            return String.format(Locale.US, "%.2fM", value / 1_000_000.0D);
        }
        if (abs >= 10_000.0D) {
            return String.format(Locale.US, "%.2fK", value / 10_000.0D);
        }
        return Long.toString(value);
    }

    private static PlayerStats getStatsSafely() {
        try {
            PlayerStats synced = ClientStatsData.get();
            return synced != null ? synced : PlayerStats.DEFAULT;
        } catch (Throwable ignored) {
            return PlayerStats.DEFAULT;
        }
    }

    private static DynamicGrowthData getGrowthSafely() {
        try {
            DynamicGrowthData synced = ClientGrowthData.get();
            return synced != null ? synced : DynamicGrowthData.DEFAULT;
        } catch (Throwable ignored) {
            return DynamicGrowthData.DEFAULT;
        }
    }

    private static StoryProgressData getStorySafely() {
        try {
            StoryProgressData synced = ClientStoryData.get();
            return synced != null ? synced : StoryProgressData.DEFAULT;
        } catch (Throwable ignored) {
            return StoryProgressData.DEFAULT;
        }
    }
}