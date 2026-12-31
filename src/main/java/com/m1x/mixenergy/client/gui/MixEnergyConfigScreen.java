package com.m1x.mixenergy.client.gui;

import static com.m1x.mixenergy.common.CompatibilityMath.clamp;

import com.m1x.mixenergy.MixEnergy;
import com.m1x.mixenergy.client.EnergyOverlayHandler;
import com.m1x.mixenergy.common.config.MixEnergyConfig;
import net.minecraft.ChatFormatting;
// Util moved from the root package into net.minecraft.util in 1.21.11.
//? if <1.21.11 {
import net.minecraft.Util;
//?} else {
/*import net.minecraft.util.Util;
*///?}
// GuiGraphics was renamed to GuiGraphicsExtractor in 26.1, when screen drawing became a
// two-step extract-then-render pass.
//? if <26 {
import net.minecraft.client.gui.GuiGraphics;
//?} else {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?}
// The mouse events carry a MouseButtonEvent instead of loose coordinates from 1.21.9.
//? if >=1.21.9 {
/*import net.minecraft.client.input.MouseButtonEvent;
*///?}
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
//? if <1.21.11 {
import net.minecraft.resources.ResourceLocation;
//?} else {
/*import net.minecraft.resources.Identifier;
*///?}
//? if <1.21.2 {
//?} elif <1.21.6 {
/*import net.minecraft.client.renderer.RenderType;
*///?} elif <26.4 {
/*import net.minecraft.client.renderer.RenderPipelines;
*///?} else {
/*import net.minecraft.client.gui.GuiPipeline;
*///?}
//? if forge {
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.common.ForgeConfigSpec.BooleanValue;
import net.minecraftforge.fml.ModList;
//? if <1.21 {
import net.minecraftforge.fml.ModLoadingContext;
//?}
//?} else {
/*import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
*///?}

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MixEnergyConfigScreen extends Screen {
    private static final int PANEL_MAX_WIDTH = 420;
    private static final int HEADER_HEIGHT = 54;
    private static final int FOOTER_HEIGHT = 36;
    private static final int CONTENT_PAD_X = 12;
    private static final int CONTENT_TOP_PAD = 8;
    private static final int CONTROL_WIDTH = 108;
    private static final int CONTROL_HEIGHT = 20;
    private static final int ROW_HEIGHT = 32;
    private static final int SECTION_HEADER_HEIGHT = 18;
    private static final int BANNER_HEIGHT = 22;

    // HUD tab geometry (offsets relative to contentTop + CONTENT_TOP_PAD)
    private static final int MOCKUP_HEIGHT = 86;
    private static final int MOCKUP_MAX_WIDTH = 310;
    private static final int MOCKUP_BAR_HALF_WIDTH = 22;
    private static final float PREVIEW_FILL_RATIO = 0.72f;
    private static final int POS_BUTTON_HEIGHT = 20;
    private static final int GRID_GAP = 4;
    private static final int SKIN_CARD_HEIGHT = 38;
    private static final int SKIN_PREVIEW_HALF_WIDTH = 24;

    // Slider ranges
    private static final double MAX_REGEN_SPEED_MULTIPLIER = 5.0;
    private static final double MAX_CONSUMABLE_ENERGY_RESTORE = 30.0;
    private static final double MIN_DEFAULT_MAX_ENERGY = 15.0;
    private static final double MAX_DEFAULT_MAX_ENERGY = 100.0;

    // Scroll mechanics
    private static final int SCROLLBAR_WIDTH = 4;
    private static final int SCROLL_STEP = 22;
    private static final float SCROLL_RESPONSE_MILLIS = 60.0f;
    private static final float SCROLL_SETTLE_EPSILON = 0.4f;
    private static final long MAX_SCROLL_STEP_MILLIS = 250L;
    private static final int MIN_THUMB_HEIGHT = 16;

    // Game-native opaque slate palette with warm gold accent matching the classic bar
    private static final int COLOR_OUTER_BORDER = 0xFF0A0C0F;
    private static final int COLOR_BEVEL_LIGHT = 0xFF3A414C;
    private static final int COLOR_BEVEL_DARK = 0xFF101216;
    private static final int COLOR_PANEL = 0xFF1A1D22;
    private static final int COLOR_ROW_EVEN = 0xFF22262D;
    private static final int COLOR_ROW_ODD = 0xFF1E2228;
    private static final int COLOR_ACCENT = 0xFFE6A23C;
    private static final int COLOR_RULE = 0xFF313742;
    private static final int COLOR_TEXT_PRIMARY = 0xFFEFEFF1;
    private static final int COLOR_TEXT_MUTED = 0xFFA2ABB5;
    private static final int COLOR_TEXT_SELECTED = 0xFFFFE4AE;
    private static final int COLOR_TEXT_DISABLED = 0xFF707782;
    private static final int COLOR_STATUS_ON = 0xFF48C276;
    private static final int COLOR_STATUS_OFF = 0xFFD9534F;
    private static final int COLOR_BANNER_BG = 0xFF2C2618;
    private static final int COLOR_BANNER_BORDER = 0xFF7A6128;
    private static final int COLOR_BANNER_TEXT = 0xFFEED28D;

    // 9-slice forged-metal button textures (16x16 with 3px corner slices)
    private static final int BTN_TEX_SIZE = 16;
    private static final int BTN_SLICE = 3;
    private static final int BTN_MID = BTN_TEX_SIZE - BTN_SLICE * 2;
    //? if <1.21.11 {
    private static final ResourceLocation BUTTON_NORMAL =
            MixEnergy.id("textures/gui/config/button_normal.png");
    private static final ResourceLocation BUTTON_HOVER =
            MixEnergy.id("textures/gui/config/button_hover.png");
    private static final ResourceLocation BUTTON_SELECTED =
            MixEnergy.id("textures/gui/config/button_selected.png");
    private static final ResourceLocation BUTTON_DISABLED =
            MixEnergy.id("textures/gui/config/button_disabled.png");
    //?} else {
    /*private static final Identifier BUTTON_NORMAL =
            MixEnergy.id("textures/gui/config/button_normal.png");
    private static final Identifier BUTTON_HOVER =
            MixEnergy.id("textures/gui/config/button_hover.png");
    private static final Identifier BUTTON_SELECTED =
            MixEnergy.id("textures/gui/config/button_selected.png");
    private static final Identifier BUTTON_DISABLED =
            MixEnergy.id("textures/gui/config/button_disabled.png");
    *///?}

    private final Screen parentScreen;
    private final List<AbstractWidget> chromeWidgets = new ArrayList<>();
    private final List<AbstractWidget> hudWidgets = new ArrayList<>();
    private final List<AbstractWidget> actionsWidgets = new ArrayList<>();
    private final List<AbstractWidget> balanceWidgets = new ArrayList<>();
    private final Map<AbstractWidget, Integer> widgetBaseY = new HashMap<>();

    private final Map<Button, MixEnergyConfig.EnergyBarPosition> positionButtons =
            new LinkedHashMap<>();
    private final Map<Button, MixEnergyConfig.EnergyBarSkin> skinButtons =
            new LinkedHashMap<>();
    private final Map<Button, BooleanValue> actionToggleButtons = new LinkedHashMap<>();
    private final Map<Button, BooleanValue> balanceToggleButtons = new LinkedHashMap<>();
    private final List<RowEntry> actionsRows = new ArrayList<>();
    private final List<RowEntry> balanceRows = new ArrayList<>();
    private final List<SectionHeader> hudHeaders = new ArrayList<>();
    private final List<SectionHeader> actionsHeaders = new ArrayList<>();
    private final List<SectionHeader> balanceHeaders = new ArrayList<>();

    private Tab activeTab = Tab.HUD;
    private boolean remoteServer;
    private boolean combatRollLoaded;
    private boolean betterCombatLoaded;
    private boolean epicFightLoaded;

    private int panelX;
    private int panelWidth;
    private int contentTop;
    private int viewportBottom;
    private int hudContentHeight;
    private int actionsContentHeight;
    private int balanceContentHeight;

    // HUD mockup bounds (relative to scroll=0)
    private int mockupX;
    private int mockupBaseY;
    private int mockupWidth;

    private double scrollOffset;
    private double scrollTarget;
    private int scrollPixels;
    private long lastScrollUpdateTime = Util.getMillis();
    private boolean draggingThumb;

    private Button hudTabButton;
    private Button actionsTabButton;
    private Button balanceTabButton;
    private Button resetButton;
    private RegenSpeedSlider regenSpeedSlider;
    private ConsumableRestoreSlider consumableRestoreSlider;
    private FatigueRecoverySlider fatigueRecoverySlider;
    private DefaultMaxEnergySlider defaultMaxEnergySlider;

    public MixEnergyConfigScreen(Screen parentScreen) {
        super(Component.translatable("mixenergy.config.title"));
        this.parentScreen = parentScreen;
    }

    @Override
    protected void init() {
        chromeWidgets.clear();
        hudWidgets.clear();
        actionsWidgets.clear();
        balanceWidgets.clear();
        widgetBaseY.clear();
        positionButtons.clear();
        skinButtons.clear();
        actionToggleButtons.clear();
        balanceToggleButtons.clear();
        actionsRows.clear();
        balanceRows.clear();
        hudHeaders.clear();
        actionsHeaders.clear();
        balanceHeaders.clear();

        remoteServer = minecraft.getConnection() != null && !minecraft.hasSingleplayerServer();
        //? if forge && >=26 {
        /*combatRollLoaded = ModList.isLoaded("combatroll");
        betterCombatLoaded = ModList.isLoaded("bettercombat");
        epicFightLoaded = ModList.isLoaded("epicfight");
        *///?} else {
        combatRollLoaded = ModList.get().isLoaded("combatroll");
        betterCombatLoaded = ModList.get().isLoaded("bettercombat");
        epicFightLoaded = ModList.get().isLoaded("epicfight");
        //?}

        panelWidth = Math.min(PANEL_MAX_WIDTH, width - 20);
        panelX = (width - panelWidth) / 2;
        contentTop = HEADER_HEIGHT;
        viewportBottom = Math.max(contentTop, height - FOOTER_HEIGHT);

        int tabGap = 4;
        int tabsTotalWidth = panelWidth - CONTENT_PAD_X * 2;
        int tabWidth = (tabsTotalWidth - tabGap * 2) / 3;
        int tabStartX = panelX + CONTENT_PAD_X;
        int tabY = 28;
        hudTabButton = addChromeWidget(Button.builder(
                Component.translatable("mixenergy.config.tab.hud"),
                button -> setActiveTab(Tab.HUD)
        ).bounds(tabStartX, tabY, tabWidth, 20).build());
        actionsTabButton = addChromeWidget(Button.builder(
                Component.translatable("mixenergy.config.tab.actions"),
                button -> setActiveTab(Tab.ACTIONS)
        ).bounds(tabStartX + tabWidth + tabGap, tabY, tabWidth, 20).build());
        balanceTabButton = addChromeWidget(Button.builder(
                Component.translatable("mixenergy.config.tab.balance"),
                button -> setActiveTab(Tab.BALANCE)
        ).bounds(
                tabStartX + (tabWidth + tabGap) * 2,
                tabY,
                tabsTotalWidth - (tabWidth + tabGap) * 2,
                20
        ).build());

        buildHudTab();
        buildActionsTab();
        buildBalanceTab();

        int footerY = height - 28;
        int footerButtonWidth = 104;
        resetButton = addChromeWidget(Button.builder(
                Component.translatable("mixenergy.config.reset_tab"),
                button -> resetCurrentTab()
        ).bounds(width / 2 - footerButtonWidth - 4, footerY, footerButtonWidth, 20).build());
        addChromeWidget(Button.builder(
                Component.translatable("gui.done"),
                button -> onClose()
        ).bounds(width / 2 + 4, footerY, footerButtonWidth, 20).build());

        setScroll(scrollOffset);
        updateTabState();
    }

    private <T extends AbstractWidget> T addChromeWidget(T widget) {
        chromeWidgets.add(addRenderableWidget(widget));
        return widget;
    }

    private <T extends AbstractWidget> T addContentWidget(List<AbstractWidget> tabWidgets, T widget) {
        widgetBaseY.put(widget, widget.getY());
        tabWidgets.add(addRenderableWidget(widget));
        return widget;
    }

    private void buildHudTab() {
        int innerWidth = contentInnerWidth();
        int leftX = contentLeftX();
        int y = contentTop + CONTENT_TOP_PAD;

        hudHeaders.add(new SectionHeader(y, "mixenergy.config.position"));
        y += SECTION_HEADER_HEIGHT;

        mockupWidth = Math.min(MOCKUP_MAX_WIDTH, innerWidth);
        mockupX = width / 2 - mockupWidth / 2;
        mockupBaseY = y;
        y += MOCKUP_HEIGHT + 6;

        int posButtonWidth = (innerWidth - GRID_GAP * 2) / 3;
        MixEnergyConfig.EnergyBarPosition[] rowTop = {
                MixEnergyConfig.EnergyBarPosition.TOP_LEFT,
                MixEnergyConfig.EnergyBarPosition.TOP_CENTER,
                MixEnergyConfig.EnergyBarPosition.TOP_RIGHT
        };
        MixEnergyConfig.EnergyBarPosition[] rowBottom = {
                MixEnergyConfig.EnergyBarPosition.BOTTOM_LEFT,
                MixEnergyConfig.EnergyBarPosition.ABOVE_HOTBAR,
                MixEnergyConfig.EnergyBarPosition.BOTTOM_RIGHT
        };

        for (int i = 0; i < 3; i++) {
            int bx = leftX + i * (posButtonWidth + GRID_GAP);
            int bw = (i == 2) ? (innerWidth - (posButtonWidth + GRID_GAP) * 2) : posButtonWidth;
            addPositionButton(bx, y, bw, rowTop[i]);
        }
        y += POS_BUTTON_HEIGHT + GRID_GAP;
        for (int i = 0; i < 3; i++) {
            int bx = leftX + i * (posButtonWidth + GRID_GAP);
            int bw = (i == 2) ? (innerWidth - (posButtonWidth + GRID_GAP) * 2) : posButtonWidth;
            addPositionButton(bx, y, bw, rowBottom[i]);
        }
        y += POS_BUTTON_HEIGHT + 12;

        hudHeaders.add(new SectionHeader(y, "mixenergy.config.skin"));
        y += SECTION_HEADER_HEIGHT;

        MixEnergyConfig.EnergyBarSkin[] skins = MixEnergyConfig.EnergyBarSkin.values();
        int cardGap = 6;
        int cardWidth = (innerWidth - cardGap) / 2;
        for (int i = 0; i < skins.length; i++) {
            int col = i % 2;
            int row = i / 2;
            int cx = leftX + col * (cardWidth + cardGap);
            int cw = (col == 1) ? (innerWidth - cardWidth - cardGap) : cardWidth;
            int cy = y + row * (SKIN_CARD_HEIGHT + cardGap);
            addSkinCardButton(cx, cy, cw, skins[i]);
        }
        int skinRows = (skins.length + 1) / 2;
        y += skinRows * SKIN_CARD_HEIGHT + Math.max(0, skinRows - 1) * cardGap + 8;

        hudContentHeight = y - contentTop;
        refreshPositionButtonLabels();
    }

    private void addPositionButton(
            int x,
            int y,
            int width,
            MixEnergyConfig.EnergyBarPosition position
    ) {
        Button button = Button.builder(
                positionButtonLabel(position),
                pressed -> selectPosition(position)
        ).bounds(x, y, width, POS_BUTTON_HEIGHT).build();
        button.setTooltip(Tooltip.create(positionName(position)));
        positionButtons.put(addContentWidget(hudWidgets, button), position);
    }

    private void selectPosition(MixEnergyConfig.EnergyBarPosition position) {
        MixEnergyConfig.ENERGY_BAR_POSITION.set(position);
        MixEnergyConfig.saveClient();
        refreshPositionButtonLabels();
    }

    private void refreshPositionButtonLabels() {
        MixEnergyConfig.EnergyBarPosition selected = MixEnergyConfig.ENERGY_BAR_POSITION.get();
        positionButtons.forEach((button, position) -> {
            Component text = positionButtonLabel(position);
            if (position == selected) {
                button.setMessage(text.copy().withStyle(ChatFormatting.GOLD));
            } else {
                button.setMessage(text);
            }
        });
    }

    private Component positionButtonLabel(MixEnergyConfig.EnergyBarPosition position) {
        return Component.translatable("mixenergy.config.position.short." + position.getName());
    }

    private void addSkinCardButton(
            int x,
            int y,
            int width,
            MixEnergyConfig.EnergyBarSkin skin
    ) {
        Button button = Button.builder(
                Component.empty(),
                pressed -> {
                    MixEnergyConfig.ENERGY_BAR_SKIN.set(skin);
                    MixEnergyConfig.saveClient();
                }
        ).bounds(x, y, width, SKIN_CARD_HEIGHT).build();
        button.setTooltip(Tooltip.create(skinName(skin)));
        skinButtons.put(addContentWidget(hudWidgets, button), skin);
    }

    private void buildActionsTab() {
        int y = contentTop + CONTENT_TOP_PAD;
        if (remoteServer) {
            y += BANNER_HEIGHT + 6;
        }

        actionsHeaders.add(new SectionHeader(y, "mixenergy.config.section.movement"));
        y += SECTION_HEADER_HEIGHT;
        y = addActionRow(y, "mixenergy.config.source.sprinting",
                "mixenergy.config.source.sprinting.description",
                MixEnergyConfig.ENERGY_COST_FOR_SPRINTING);
        y = addActionRow(y, "mixenergy.config.source.swimming",
                "mixenergy.config.source.swimming.description",
                MixEnergyConfig.ENERGY_COST_FOR_SWIMMING);
        y = addActionRow(y, "mixenergy.config.source.jumping",
                "mixenergy.config.source.jumping.description",
                MixEnergyConfig.ENERGY_COST_FOR_JUMPING);

        y += 8;
        actionsHeaders.add(new SectionHeader(y, "mixenergy.config.section.world_combat"));
        y += SECTION_HEADER_HEIGHT;
        y = addActionRow(y, "mixenergy.config.source.breaking",
                "mixenergy.config.source.breaking.description",
                MixEnergyConfig.ENERGY_COST_FOR_BREAKING_BLOCKS);
        y = addActionRow(y, "mixenergy.config.source.placing",
                "mixenergy.config.source.placing.description",
                MixEnergyConfig.ENERGY_COST_FOR_PLACING_BLOCKS);
        y = addActionRow(y, "mixenergy.config.source.attacks",
                "mixenergy.config.source.attacks.description",
                MixEnergyConfig.ENERGY_COST_FOR_ATTACKS);
        y = addActionRow(y, "mixenergy.config.source.shield_blocking",
                "mixenergy.config.source.shield_blocking.description",
                MixEnergyConfig.ENERGY_COST_FOR_SHIELD_BLOCKING);
        y = addActionRow(y, "mixenergy.config.source.bow_shooting",
                "mixenergy.config.source.bow_shooting.description",
                MixEnergyConfig.ENERGY_COST_FOR_BOW_SHOOTING);

        if (combatRollLoaded || betterCombatLoaded || epicFightLoaded) {
            y += 8;
            actionsHeaders.add(new SectionHeader(y, "mixenergy.config.section.integrations"));
            y += SECTION_HEADER_HEIGHT;
            if (combatRollLoaded) {
                y = addActionRow(y, "mixenergy.config.source.combat_roll",
                        "mixenergy.config.source.combat_roll.description",
                        MixEnergyConfig.ENERGY_COST_FOR_COMBAT_ROLL);
            }
            if (betterCombatLoaded) {
                y = addActionRow(y, "mixenergy.config.source.better_combat",
                        "mixenergy.config.source.better_combat.description",
                        MixEnergyConfig.ENERGY_COST_FOR_BETTER_COMBAT);
            }
            if (epicFightLoaded) {
                y = addActionRow(y, "mixenergy.config.source.epic_fight",
                        "mixenergy.config.source.epic_fight.description",
                        MixEnergyConfig.ENERGY_COST_FOR_EPIC_FIGHT);
            }
        }

        actionsContentHeight = (y - contentTop) + 8;
    }

    private void buildBalanceTab() {
        int y = contentTop + CONTENT_TOP_PAD;
        if (remoteServer) {
            y += BANNER_HEIGHT + 6;
        }

        balanceHeaders.add(new SectionHeader(y, "mixenergy.config.section.recovery"));
        y += SECTION_HEADER_HEIGHT;

        int controlX = controlX();
        regenSpeedSlider = new RegenSpeedSlider(controlX, y + 6, CONTROL_WIDTH);
        y = addSliderRow(balanceWidgets, balanceRows, y,
                "mixenergy.config.regeneration_speed",
                "mixenergy.config.regeneration_speed.description",
                regenSpeedSlider);

        consumableRestoreSlider = new ConsumableRestoreSlider(controlX, y + 6, CONTROL_WIDTH);
        y = addSliderRow(balanceWidgets, balanceRows, y,
                "mixenergy.config.consumable_restore",
                "mixenergy.config.consumable_restore.description",
                consumableRestoreSlider);

        y = addToggleRow(balanceWidgets, balanceRows, balanceToggleButtons, y,
                "mixenergy.config.scale_food_restore",
                "mixenergy.config.scale_food_restore.description",
                MixEnergyConfig.SCALE_FOOD_RESTORE);

        y = addToggleRow(balanceWidgets, balanceRows, balanceToggleButtons, y,
                "mixenergy.config.contextual_regeneration",
                "mixenergy.config.contextual_regeneration.description",
                MixEnergyConfig.CONTEXTUAL_REGENERATION);

        fatigueRecoverySlider = new FatigueRecoverySlider(controlX, y + 6, CONTROL_WIDTH);
        y = addSliderRow(balanceWidgets, balanceRows, y,
                "mixenergy.config.fatigue_recovery",
                "mixenergy.config.fatigue_recovery.description",
                fatigueRecoverySlider);

        y += 8;
        balanceHeaders.add(new SectionHeader(y, "mixenergy.config.section.bonuses_defaults"));
        y += SECTION_HEADER_HEIGHT;

        y = addToggleRow(balanceWidgets, balanceRows, balanceToggleButtons, y,
                "mixenergy.config.vanilla_synergies",
                "mixenergy.config.vanilla_synergies.description",
                MixEnergyConfig.VANILLA_SYNERGIES);

        defaultMaxEnergySlider = new DefaultMaxEnergySlider(controlX, y + 6, CONTROL_WIDTH);
        y = addSliderRow(balanceWidgets, balanceRows, y,
                "mixenergy.config.default_max_energy",
                "mixenergy.config.default_max_energy.description",
                defaultMaxEnergySlider);

        balanceContentHeight = (y - contentTop) + 8;
    }

    private int addActionRow(int y, String labelKey, String descriptionKey, BooleanValue value) {
        return addToggleRow(actionsWidgets, actionsRows, actionToggleButtons, y,
                labelKey, descriptionKey, value);
    }

    private int addToggleRow(
            List<AbstractWidget> tabWidgets,
            List<RowEntry> rows,
            Map<Button, BooleanValue> targetMap,
            int y,
            String labelKey,
            String descriptionKey,
            BooleanValue value
    ) {
        rows.add(new RowEntry(y, labelKey, descriptionKey, rows.size()));
        Button toggle = Button.builder(
                toggleLabel(value),
                button -> {
                    if (remoteServer) {
                        return;
                    }
                    value.set(!value.get());
                    MixEnergyConfig.saveCommon();
                    button.setMessage(toggleLabel(value));
                }
        ).bounds(controlX(), y + 6, CONTROL_WIDTH, CONTROL_HEIGHT).build();
        toggle.active = !remoteServer;
        toggle.setTooltip(Tooltip.create(Component.translatable(descriptionKey)));
        targetMap.put(addContentWidget(tabWidgets, toggle), value);
        return y + ROW_HEIGHT;
    }

    private int addSliderRow(
            List<AbstractWidget> tabWidgets,
            List<RowEntry> rows,
            int y,
            String labelKey,
            String descriptionKey,
            AbstractSliderButton slider
    ) {
        rows.add(new RowEntry(y, labelKey, descriptionKey, rows.size()));
        slider.active = !remoteServer;
        slider.setTooltip(Tooltip.create(Component.translatable(descriptionKey)));
        addContentWidget(tabWidgets, slider);
        return y + ROW_HEIGHT;
    }

    private Component toggleLabel(BooleanValue value) {
        boolean enabled = value.get();
        Component text = Component.translatable(
                enabled ? "mixenergy.config.enabled" : "mixenergy.config.disabled"
        );
        if (remoteServer) {
            return text.copy().withStyle(ChatFormatting.GRAY);
        }
        return text.copy().withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.RED);
    }

    private int contentLeftX() {
        return panelX + CONTENT_PAD_X;
    }

    private int contentInnerWidth() {
        return panelWidth - CONTENT_PAD_X * 2;
    }

    private int controlX() {
        return contentLeftX() + contentInnerWidth() - CONTROL_WIDTH;
    }

    private Component positionName(MixEnergyConfig.EnergyBarPosition position) {
        return Component.translatable("mixenergy.config.position." + position.getName());
    }

    private Component skinName(MixEnergyConfig.EnergyBarSkin skin) {
        return Component.translatable("mixenergy.config.skin." + skin.getName());
    }

    private void setActiveTab(Tab tab) {
        if (activeTab != tab) {
            activeTab = tab;
            setScroll(0.0);
            updateTabState();
        }
    }

    private void updateTabState() {
        hudTabButton.active = activeTab != Tab.HUD;
        actionsTabButton.active = activeTab != Tab.ACTIONS;
        balanceTabButton.active = activeTab != Tab.BALANCE;

        updateContentVisibility();

        boolean editable = activeTab == Tab.HUD || !remoteServer;
        resetButton.active = editable;
        resetButton.setTooltip(editable
                ? null
                : Tooltip.create(Component.translatable("mixenergy.config.server.tooltip")));
    }

    private void updateContentVisibility() {
        List<AbstractWidget> active = activeContentWidgets();
        setListVisibility(hudWidgets, hudWidgets == active);
        setListVisibility(actionsWidgets, actionsWidgets == active);
        setListVisibility(balanceWidgets, balanceWidgets == active);
    }

    private void setListVisibility(List<AbstractWidget> widgets, boolean isTabActive) {
        for (AbstractWidget widget : widgets) {
            boolean show = isTabActive && intersectsViewport(widget);
            //? if <26.4 {
            widget.visible = show;
            //?} else {
            /*widget.setVisible(show);
            *///?}
        }
    }

    private boolean intersectsViewport(AbstractWidget widget) {
        return widget.getY() + widget.getHeight() > contentTop && widget.getY() < viewportBottom;
    }

    private List<AbstractWidget> activeContentWidgets() {
        return switch (activeTab) {
            case HUD -> hudWidgets;
            case ACTIONS -> actionsWidgets;
            case BALANCE -> balanceWidgets;
        };
    }

    private int viewportHeight() {
        return viewportBottom - contentTop;
    }

    private int contentHeight() {
        return switch (activeTab) {
            case HUD -> hudContentHeight;
            case ACTIONS -> actionsContentHeight;
            case BALANCE -> balanceContentHeight;
        };
    }

    private int maxScroll() {
        return Math.max(0, contentHeight() - viewportHeight());
    }

    private void setScroll(double offset) {
        scrollTarget = clamp(offset, 0.0, maxScroll());
        scrollOffset = scrollTarget;
        applyScroll();
    }

    private boolean scrollByNotches(double notches) {
        if (maxScroll() <= 0) {
            return false;
        }
        scrollTarget = clamp(scrollTarget - notches * SCROLL_STEP, 0.0, maxScroll());
        return true;
    }

    private void advanceScroll() {
        long now = Util.getMillis();
        long elapsed = Math.min(MAX_SCROLL_STEP_MILLIS, Math.max(0L, now - lastScrollUpdateTime));
        lastScrollUpdateTime = now;

        scrollTarget = clamp(scrollTarget, 0.0, maxScroll());
        double difference = scrollTarget - scrollOffset;
        if (Math.abs(difference) <= SCROLL_SETTLE_EPSILON) {
            scrollOffset = scrollTarget;
        } else if (elapsed > 0L) {
            scrollOffset += difference * (1.0 - Math.exp(-elapsed / SCROLL_RESPONSE_MILLIS));
        }
        applyScroll();
    }

    private void applyScroll() {
        scrollPixels = (int) Math.round(scrollOffset);
        widgetBaseY.forEach((widget, baseY) -> widget.setY(baseY - scrollPixels));
        updateContentVisibility();
    }

    private int scrollbarX() {
        return panelX + panelWidth - 8;
    }

    private int thumbHeight() {
        int vh = viewportHeight();
        return clamp(vh * vh / Math.max(1, contentHeight()), MIN_THUMB_HEIGHT, vh);
    }

    private boolean isOverScrollbar(double mouseX, double mouseY) {
        return maxScroll() > 0
                && mouseX >= scrollbarX() - 1
                && mouseX <= scrollbarX() + SCROLLBAR_WIDTH + 1
                && mouseY >= contentTop
                && mouseY < viewportBottom;
    }

    private void scrollToThumb(double mouseY) {
        int travel = viewportHeight() - thumbHeight();
        if (travel <= 0) {
            setScroll(0.0);
            return;
        }
        setScroll((mouseY - contentTop - thumbHeight() / 2.0) / travel * maxScroll());
    }

    private boolean isInsideViewport(double mouseY) {
        return mouseY >= contentTop && mouseY < viewportBottom;
    }

    private MixEnergyConfig.EnergyBarPosition hitTestMockupZone(double mouseX, double mouseY) {
        int my = mockupBaseY - scrollPixels;
        if (mouseX < mockupX || mouseX >= mockupX + mockupWidth
                || mouseY < my || mouseY >= my + MOCKUP_HEIGHT) {
            return null;
        }
        double thirdW = mockupWidth / 3.0;
        double halfH = MOCKUP_HEIGHT / 2.0;
        int col = mouseX < mockupX + thirdW ? 0 : (mouseX < mockupX + thirdW * 2.0 ? 1 : 2);
        boolean top = mouseY < my + halfH;
        if (top) {
            return switch (col) {
                case 0 -> MixEnergyConfig.EnergyBarPosition.TOP_LEFT;
                case 1 -> MixEnergyConfig.EnergyBarPosition.TOP_CENTER;
                default -> MixEnergyConfig.EnergyBarPosition.TOP_RIGHT;
            };
        }
        return switch (col) {
            case 0 -> MixEnergyConfig.EnergyBarPosition.BOTTOM_LEFT;
            case 1 -> MixEnergyConfig.EnergyBarPosition.ABOVE_HOTBAR;
            default -> MixEnergyConfig.EnergyBarPosition.BOTTOM_RIGHT;
        };
    }

    private int[] mockupZoneRect(MixEnergyConfig.EnergyBarPosition pos, int my) {
        int thirdW = mockupWidth / 3;
        int halfH = MOCKUP_HEIGHT / 2;
        int x1;
        int x2;
        int y1;
        int y2;
        switch (pos) {
            case TOP_LEFT -> { x1 = mockupX; x2 = mockupX + thirdW; y1 = my; y2 = my + halfH; }
            case TOP_CENTER -> { x1 = mockupX + thirdW; x2 = mockupX + thirdW * 2; y1 = my; y2 = my + halfH; }
            case TOP_RIGHT -> { x1 = mockupX + thirdW * 2; x2 = mockupX + mockupWidth; y1 = my; y2 = my + halfH; }
            case BOTTOM_LEFT -> { x1 = mockupX; x2 = mockupX + thirdW; y1 = my + halfH; y2 = my + MOCKUP_HEIGHT; }
            case ABOVE_HOTBAR -> { x1 = mockupX + thirdW; x2 = mockupX + thirdW * 2; y1 = my + halfH; y2 = my + MOCKUP_HEIGHT; }
            case BOTTOM_RIGHT -> { x1 = mockupX + thirdW * 2; x2 = mockupX + mockupWidth; y1 = my + halfH; y2 = my + MOCKUP_HEIGHT; }
            default -> throw new IllegalStateException("Unknown position: " + pos);
        }
        return new int[]{x1, y1, x2, y2};
    }

    // The wheel gained a horizontal axis in 1.20.2, and mouse events were folded into
    // MouseButtonEvent in 1.21.9.
    //? if <1.20.2 {
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        return scrollByNotches(delta) || super.mouseScrolled(mouseX, mouseY, delta);
    }
    //?} else {
    /*@Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return scrollByNotches(scrollY) || super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }
    *///?}

    //? if <1.21.9 {
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isOverScrollbar(mouseX, mouseY)) {
            draggingThumb = true;
            scrollToThumb(mouseY);
            return true;
        }
        if (isInsideViewport(mouseY)) {
            if (activeTab == Tab.HUD && button == 0) {
                MixEnergyConfig.EnergyBarPosition hit = hitTestMockupZone(mouseX, mouseY);
                if (hit != null) {
                    selectPosition(hit);
                    return true;
                }
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }
        for (AbstractWidget widget : chromeWidgets) {
            if (widget.mouseClicked(mouseX, mouseY, button)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (draggingThumb) {
            scrollToThumb(mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggingThumb = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }
    //?} else {
    /*@Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (isOverScrollbar(event.x(), event.y())) {
            draggingThumb = true;
            scrollToThumb(event.y());
            return true;
        }
        if (isInsideViewport(event.y())) {
            if (activeTab == Tab.HUD && event.button() == 0) {
                MixEnergyConfig.EnergyBarPosition hit = hitTestMockupZone(event.x(), event.y());
                if (hit != null) {
                    selectPosition(hit);
                    return true;
                }
            }
            return super.mouseClicked(event, doubleClick);
        }
        for (AbstractWidget widget : chromeWidgets) {
            if (widget.mouseClicked(event, doubleClick)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (draggingThumb) {
            scrollToThumb(event.y());
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        draggingThumb = false;
        return super.mouseReleased(event);
    }
    *///?}

    private void resetCurrentTab() {
        if (activeTab == Tab.HUD) {
            MixEnergyConfig.ENERGY_BAR_POSITION.set(MixEnergyConfig.EnergyBarPosition.ABOVE_HOTBAR);
            MixEnergyConfig.ENERGY_BAR_SKIN.set(MixEnergyConfig.EnergyBarSkin.DEFAULT);
            MixEnergyConfig.saveClient();
            refreshPositionButtonLabels();
            return;
        }
        if (remoteServer) {
            return;
        }
        if (activeTab == Tab.ACTIONS) {
            actionToggleButtons.forEach((button, value) -> {
                boolean defaultEnabled = value != MixEnergyConfig.ENERGY_COST_FOR_JUMPING
                        && value != MixEnergyConfig.ENERGY_COST_FOR_SHIELD_BLOCKING
                        && value != MixEnergyConfig.ENERGY_COST_FOR_BOW_SHOOTING;
                value.set(defaultEnabled);
                button.setMessage(toggleLabel(value));
            });
            MixEnergyConfig.saveCommon();
            return;
        }
        balanceToggleButtons.forEach((button, value) -> {
            value.set(true);
            button.setMessage(toggleLabel(value));
        });
        MixEnergyConfig.ENERGY_REGEN_SPEED_MULTIPLIER.set(1.0);
        MixEnergyConfig.CONSUMABLE_ENERGY_RESTORE.set(8.0);
        MixEnergyConfig.FATIGUE_RECOVERY_THRESHOLD.set(0.25);
        MixEnergyConfig.DEFAULT_MAX_ENERGY.set(45.0);
        MixEnergyConfig.saveCommon();
        regenSpeedSlider.setConfigValue(1.0);
        consumableRestoreSlider.setConfigValue(8.0);
        fatigueRecoverySlider.setConfigValue(0.25);
        defaultMaxEnergySlider.setConfigValue(45.0);
    }

    //? if <26 {
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    //?} elif <26.4 {
    /*@Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
    *///?} else {
    /*@Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
        float partialTick = graphics.partialTicks();
    *///?}
        //? if <1.20.2 {
        renderBackground(graphics);
        //?} elif <1.21.6 {
        /*renderTransparentBackground(graphics);
        *///?}

        // Outer beveled Minecraft-style slate panel
        int panelTop = 2;
        int panelBottom = height - 2;
        graphics.fill(panelX - 1, panelTop, panelX + panelWidth + 1, panelBottom, COLOR_OUTER_BORDER);
        graphics.fill(panelX, panelTop + 1, panelX + panelWidth, panelBottom - 1, COLOR_PANEL);
        // Subtle inner top/left bevel highlight & bottom/right shadow
        graphics.fill(panelX, panelTop + 1, panelX + panelWidth, panelTop + 2, COLOR_BEVEL_LIGHT);
        graphics.fill(panelX, panelTop + 1, panelX + 1, panelBottom - 1, COLOR_BEVEL_LIGHT);
        graphics.fill(panelX, panelBottom - 2, panelX + panelWidth, panelBottom - 1, COLOR_BEVEL_DARK);
        graphics.fill(panelX + panelWidth - 1, panelTop + 1, panelX + panelWidth, panelBottom - 1, COLOR_BEVEL_DARK);

        // Title & header separator
        centeredText(graphics, title, width / 2, 11, COLOR_TEXT_PRIMARY);
        renderCustomWidgets(graphics, chromeWidgets, mouseX, mouseY, true);
        graphics.fill(panelX + 2, contentTop - 1, panelX + panelWidth - 2, contentTop, COLOR_RULE);

        advanceScroll();

        graphics.enableScissor(panelX + 1, contentTop, panelX + panelWidth - 1, viewportBottom);
        switch (activeTab) {
            case HUD -> renderHudTabBackground(graphics, mouseX, mouseY);
            case ACTIONS -> renderListTabBackground(graphics, actionsHeaders, actionsRows);
            case BALANCE -> renderListTabBackground(graphics, balanceHeaders, balanceRows);
        }
        renderCustomWidgets(graphics, activeContentWidgets(), mouseX, mouseY, false);
        if (activeTab == Tab.HUD) {
            renderHudWidgetOverlays(graphics);
        }
        graphics.disableScissor();

        renderScrollbar(graphics);
        graphics.fill(panelX + 2, viewportBottom, panelX + panelWidth - 2, viewportBottom + 1, COLOR_RULE);

        if (activeTab == Tab.ACTIONS) {
            renderRowTooltip(graphics, actionsRows, mouseX, mouseY);
        } else if (activeTab == Tab.BALANCE) {
            renderRowTooltip(graphics, balanceRows, mouseX, mouseY);
        }
        if (remoteServer && activeTab != Tab.HUD && isMouseOverWidget(resetButton, mouseX, mouseY)) {
            renderTooltipText(
                    graphics,
                    Component.translatable("mixenergy.config.server.tooltip"),
                    mouseX,
                    mouseY
            );
        }
    }

    //? if <26 {
    private void renderHudTabBackground(GuiGraphics graphics, int mouseX, int mouseY) {
    //?} else {
    /*private void renderHudTabBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
    *///?}
        renderSectionHeaders(graphics, hudHeaders);

        int my = mockupBaseY - scrollPixels;
        // Dark sky-to-ground miniature game viewport
        graphics.fill(mockupX - 1, my - 1, mockupX + mockupWidth + 1, my + MOCKUP_HEIGHT + 1, COLOR_OUTER_BORDER);
        graphics.fillGradient(mockupX, my, mockupX + mockupWidth, my + MOCKUP_HEIGHT, 0xFF1D2936, 0xFF11161C);
        // Subtle horizon & ground strip
        int horizonY = my + MOCKUP_HEIGHT - 22;
        graphics.fill(mockupX, horizonY, mockupX + mockupWidth, my + MOCKUP_HEIGHT, 0xFF19221C);
        graphics.fill(mockupX, horizonY, mockupX + mockupWidth, horizonY + 1, 0xFF28372C);

        // Stylized miniature hotbar (9 cells) + subtle hearts/hunger icons above it
        int slotCount = 9;
        int slotSize = 8;
        int hotbarW = slotCount * slotSize + 2;
        int hotbarX = width / 2 - hotbarW / 2;
        int hotbarY = my + MOCKUP_HEIGHT - slotSize - 4;
        graphics.fill(hotbarX, hotbarY, hotbarX + hotbarW, hotbarY + slotSize + 2, 0xBB0A0C0F);
        for (int i = 0; i < slotCount; i++) {
            int sx = hotbarX + 1 + i * slotSize;
            graphics.fill(sx, hotbarY + 1, sx + slotSize - 1, hotbarY + slotSize + 1, 0x66404854);
        }
        // Subtle hearts (left) and hunger (right) pips above the miniature hotbar
        for (int i = 0; i < 6; i++) {
            graphics.fill(hotbarX + 1 + i * 4, hotbarY - 4, hotbarX + 4 + i * 4, hotbarY - 2, 0x88C84242);
            graphics.fill(hotbarX + hotbarW - 4 - i * 4, hotbarY - 4, hotbarX + hotbarW - 1 - i * 4, hotbarY - 2, 0x88C68A43);
        }

        // Interactive 6-zone grid inside the mini-screen
        MixEnergyConfig.EnergyBarPosition selected = MixEnergyConfig.ENERGY_BAR_POSITION.get();
        MixEnergyConfig.EnergyBarPosition hovered = isInsideViewport(mouseY)
                ? hitTestMockupZone(mouseX, mouseY)
                : null;
        for (MixEnergyConfig.EnergyBarPosition pos : MixEnergyConfig.EnergyBarPosition.values()) {
            int[] r = mockupZoneRect(pos, my);
            if (pos == selected) {
                graphics.fill(r[0] + 1, r[1] + 1, r[2] - 1, r[3] - 1, 0x26E6A23C);
                drawRectBorder(graphics, r[0] + 1, r[1] + 1, r[2] - 1, r[3] - 1, COLOR_ACCENT);
            } else if (pos == hovered) {
                graphics.fill(r[0] + 1, r[1] + 1, r[2] - 1, r[3] - 1, 0x22FFFFFF);
                drawRectBorder(graphics, r[0] + 1, r[1] + 1, r[2] - 1, r[3] - 1, 0x66FFFFFF);
            }
        }

        // Draw live preview of the selected energy bar in its actual mockup spot
        int previewBarW = EnergyOverlayHandler.barWidthForHalfWidth(MOCKUP_BAR_HALF_WIDTH);
        int barH = EnergyOverlayHandler.PREVIEW_HEIGHT;
        int pad = 6;
        int barX;
        int barY;
        switch (selected) {
            case TOP_LEFT -> { barX = mockupX + pad; barY = my + pad; }
            case TOP_CENTER -> { barX = width / 2 - previewBarW / 2; barY = my + pad; }
            case TOP_RIGHT -> { barX = mockupX + mockupWidth - pad - previewBarW; barY = my + pad; }
            case BOTTOM_LEFT -> { barX = mockupX + pad; barY = my + MOCKUP_HEIGHT - pad - barH; }
            case ABOVE_HOTBAR -> { barX = width / 2 - previewBarW / 2; barY = hotbarY - barH - 7; }
            case BOTTOM_RIGHT -> { barX = mockupX + mockupWidth - pad - previewBarW; barY = my + MOCKUP_HEIGHT - pad - barH; }
            default -> throw new IllegalStateException("Unknown position: " + selected);
        }
        EnergyOverlayHandler.renderSkinPreview(
                graphics,
                MixEnergyConfig.ENERGY_BAR_SKIN.get(),
                barX,
                barY,
                MOCKUP_BAR_HALF_WIDTH,
                PREVIEW_FILL_RATIO
        );
    }

    //? if <26 {
    private void renderHudWidgetOverlays(GuiGraphics graphics) {
    //?} else {
    /*private void renderHudWidgetOverlays(GuiGraphicsExtractor graphics) {
    *///?}
        MixEnergyConfig.EnergyBarSkin selectedSkin = MixEnergyConfig.ENERGY_BAR_SKIN.get();
        int previewW = EnergyOverlayHandler.barWidthForHalfWidth(SKIN_PREVIEW_HALF_WIDTH);
        skinButtons.forEach((button, skin) -> {
            if (!isVisibleWidget(button)) {
                return;
            }
            int bx = button.getX();
            int by = button.getY();
            int bw = button.getWidth();
            boolean isSelected = skin == selectedSkin;

            // Skin name (centered cleanly, no checkmark/badge)
            String name = font.plainSubstrByWidth(
                    skinName(skin).getString(),
                    Math.max(20, bw - 16)
            );
            int nameColor = isSelected ? COLOR_TEXT_SELECTED : COLOR_TEXT_PRIMARY;
            text(graphics, name, bx + (bw - font.width(name)) / 2, by + 6, nameColor, true);

            // Real energy bar preview inside the card
            int barX = bx + (bw - previewW) / 2;
            int barY = by + 20;
            EnergyOverlayHandler.renderSkinPreview(
                    graphics,
                    skin,
                    barX,
                    barY,
                    SKIN_PREVIEW_HALF_WIDTH,
                    PREVIEW_FILL_RATIO
            );
        });
    }

    //? if <26 {
    private void renderListTabBackground(
            GuiGraphics graphics,
            List<SectionHeader> headers,
            List<RowEntry> rows
    ) {
    //?} else {
    /*private void renderListTabBackground(
            GuiGraphicsExtractor graphics,
            List<SectionHeader> headers,
            List<RowEntry> rows
    ) {
    *///?}
        int leftX = contentLeftX();
        int innerW = contentInnerWidth();

        if (remoteServer) {
            int by = contentTop + CONTENT_TOP_PAD - scrollPixels;
            graphics.fill(leftX, by, leftX + innerW, by + BANNER_HEIGHT, COLOR_BANNER_BG);
            drawRectBorder(graphics, leftX, by, leftX + innerW, by + BANNER_HEIGHT, COLOR_BANNER_BORDER);
            String msg = Component.translatable("mixenergy.config.server.description").getString();
            text(graphics, font.plainSubstrByWidth(msg, innerW - 14),
                    leftX + 7, by + 7, COLOR_BANNER_TEXT, false);
        }

        renderSectionHeaders(graphics, headers);

        int textMaxWidth = innerW - CONTROL_WIDTH - 16;
        for (RowEntry row : rows) {
            int ry = row.baseY - scrollPixels;
            if (ry + ROW_HEIGHT < contentTop || ry > viewportBottom) {
                continue;
            }
            graphics.fill(
                    leftX,
                    ry,
                    leftX + innerW,
                    ry + ROW_HEIGHT - 1,
                    row.index % 2 == 0 ? COLOR_ROW_EVEN : COLOR_ROW_ODD
            );
            String label = Component.translatable(row.labelKey).getString();
            String desc = Component.translatable(row.descriptionKey).getString();
            text(graphics, font.plainSubstrByWidth(label, textMaxWidth),
                    leftX + 8, ry + 5, COLOR_TEXT_PRIMARY, false);
            text(graphics, font.plainSubstrByWidth(desc, textMaxWidth),
                    leftX + 8, ry + 17, COLOR_TEXT_MUTED, false);
        }
    }

    //? if <26 {
    private void renderSectionHeaders(GuiGraphics graphics, List<SectionHeader> headers) {
    //?} else {
    /*private void renderSectionHeaders(GuiGraphicsExtractor graphics, List<SectionHeader> headers) {
    *///?}
        int leftX = contentLeftX();
        int rightX = leftX + contentInnerWidth();
        for (SectionHeader header : headers) {
            int hy = header.baseY - scrollPixels;
            if (hy + SECTION_HEADER_HEIGHT < contentTop || hy > viewportBottom) {
                continue;
            }
            String label = Component.translatable(header.labelKey).getString();
            text(graphics, label, leftX + 2, hy + 4, COLOR_ACCENT, false);
            int ruleX = leftX + font.width(label) + 8;
            if (ruleX < rightX) {
                graphics.fill(ruleX, hy + 8, rightX, hy + 9, COLOR_RULE);
            }
        }
    }

    //? if <26 {
    private void renderRowTooltip(GuiGraphics graphics, List<RowEntry> rows, int mouseX, int mouseY) {
    //?} else {
    /*private void renderRowTooltip(GuiGraphicsExtractor graphics, List<RowEntry> rows, int mouseX, int mouseY) {
    *///?}
        if (!isInsideViewport(mouseY)) {
            return;
        }
        int leftX = contentLeftX();
        int rightX = leftX + contentInnerWidth();
        if (mouseX < leftX || mouseX >= rightX) {
            return;
        }
        for (RowEntry row : rows) {
            int ry = row.baseY - scrollPixels;
            if (mouseY >= ry && mouseY < ry + ROW_HEIGHT - 1) {
                renderTooltipText(graphics, Component.translatable(row.descriptionKey), mouseX, mouseY);
                return;
            }
        }
    }

    //? if <26 {
    private void renderTooltipText(GuiGraphics graphics, Component tip, int mouseX, int mouseY) {
        //? if <1.21.6 {
        graphics.renderTooltip(font, tip, mouseX, mouseY);
        //?} else {
        /*graphics.setTooltipForNextFrame(font, tip, mouseX, mouseY);
        *///?}
    }
    //?} else {
    /*private void renderTooltipText(GuiGraphicsExtractor graphics, Component tip, int mouseX, int mouseY) {
        graphics.setTooltipForNextFrame(font, tip, mouseX, mouseY);
    }
    *///?}

    //? if <26 {
    private void renderScrollbar(GuiGraphics graphics) {
    //?} else {
    /*private void renderScrollbar(GuiGraphicsExtractor graphics) {
    *///?}
        int maxScroll = maxScroll();
        if (maxScroll <= 0) {
            return;
        }
        int trackX = scrollbarX();
        int thumbH = thumbHeight();
        int travel = viewportHeight() - thumbH;
        int thumbY = contentTop
                + (int) Math.round(travel * clamp(scrollOffset / maxScroll, 0.0, 1.0));
        graphics.fill(trackX, contentTop, trackX + SCROLLBAR_WIDTH, viewportBottom, 0x66000000);
        graphics.fill(trackX, thumbY, trackX + SCROLLBAR_WIDTH, thumbY + thumbH, COLOR_ACCENT);
    }

    //? if <26 {
    private void renderCustomWidgets(
            GuiGraphics graphics,
            List<AbstractWidget> widgets,
            int mouseX,
            int mouseY,
            boolean isChrome
    ) {
    //?} else {
    /*private void renderCustomWidgets(
            GuiGraphicsExtractor graphics,
            List<AbstractWidget> widgets,
            int mouseX,
            int mouseY,
            boolean isChrome
    ) {
    *///?}
        MixEnergyConfig.EnergyBarPosition selectedPos = MixEnergyConfig.ENERGY_BAR_POSITION.get();
        MixEnergyConfig.EnergyBarSkin selectedSkin = MixEnergyConfig.ENERGY_BAR_SKIN.get();
        Button activeTabBtn = switch (activeTab) {
            case HUD -> hudTabButton;
            case ACTIONS -> actionsTabButton;
            case BALANCE -> balanceTabButton;
        };

        for (AbstractWidget widget : widgets) {
            if (!isVisibleWidget(widget)) {
                continue;
            }
            int bx = widget.getX();
            int by = widget.getY();
            int bw = widget.getWidth();
            int bh = widget.getHeight();
            boolean hovered = isMouseOverWidget(widget, mouseX, mouseY)
                    && (isChrome || isInsideViewport(mouseY));
            boolean focused = widget.isFocused();

            if (widget instanceof ConfigSlider slider) {
                drawNineSlice(graphics, BUTTON_DISABLED, bx, by, bw, bh);
                double frac = clamp(slider.sliderFraction(), 0.0, 1.0);
                int innerMax = Math.max(0, bw - 4);
                int fillW = (int) Math.round(innerMax * frac);
                if (fillW > 0) {
                    int fillColor = widget.active ? slider.fillColor() : 0x33707782;
                    graphics.fill(bx + 2, by + 2, bx + 2 + fillW, by + bh - 2, fillColor);
                }
                int knobW = 8;
                int knobX = bx + 2 + (int) Math.round(Math.max(0, bw - 4 - knobW) * frac);
                var knobTex = !widget.active
                        ? BUTTON_DISABLED
                        : ((hovered || focused) ? BUTTON_HOVER : BUTTON_NORMAL);
                drawNineSlice(graphics, knobTex, knobX, by, knobW, bh);
                centeredText(graphics, widget.getMessage(), bx + bw / 2, by + (bh - 8) / 2, COLOR_TEXT_PRIMARY);
                continue;
            }

            boolean isSelected = widget == activeTabBtn
                    || (widget instanceof Button b && positionButtons.get(b) == selectedPos)
                    || (widget instanceof Button b && skinButtons.get(b) == selectedSkin);
            var tex = isSelected
                    ? BUTTON_SELECTED
                    : (!widget.active
                            ? BUTTON_DISABLED
                            : ((hovered || focused) ? BUTTON_HOVER : BUTTON_NORMAL));
            drawNineSlice(graphics, tex, bx, by, bw, bh);

            if (widget instanceof Button button) {
                BooleanValue toggleVal = actionToggleButtons.get(button);
                if (toggleVal == null) {
                    toggleVal = balanceToggleButtons.get(button);
                }
                if (toggleVal != null) {
                    int stripeColor = remoteServer
                            ? COLOR_TEXT_DISABLED
                            : (toggleVal.get() ? COLOR_STATUS_ON : COLOR_STATUS_OFF);
                    graphics.fill(bx + 3, by + 4, bx + 5, by + bh - 4, stripeColor);
                }
                if (!skinButtons.containsKey(button)) {
                    int msgColor = isSelected
                            ? COLOR_TEXT_SELECTED
                            : (widget.active ? COLOR_TEXT_PRIMARY : COLOR_TEXT_DISABLED);
                    centeredText(graphics, widget.getMessage(), bx + bw / 2, by + (bh - 8) / 2, msgColor);
                }
            }
        }
    }

    private static boolean isMouseOverWidget(AbstractWidget widget, int mouseX, int mouseY) {
        int x = widget.getX();
        int y = widget.getY();
        return mouseX >= x && mouseX < x + widget.getWidth()
                && mouseY >= y && mouseY < y + widget.getHeight();
    }

    private static void drawNineSlice(
            //? if <26 {
            GuiGraphics graphics,
            //?} else {
            /*GuiGraphicsExtractor graphics,
            *///?}
            //? if <1.21.11 {
            ResourceLocation texture,
            //?} else {
            /*Identifier texture,
            *///?}
            int x,
            int y,
            int width,
            int height
    ) {
        int midW = Math.max(0, width - BTN_SLICE * 2);
        int midH = Math.max(0, height - BTN_SLICE * 2);
        int rightX = x + width - BTN_SLICE;
        int bottomY = y + height - BTN_SLICE;

        // 4 crisp corners
        blitTex(graphics, texture, x, y, 0, 0, BTN_SLICE, BTN_SLICE);
        blitTex(graphics, texture, rightX, y, BTN_TEX_SIZE - BTN_SLICE, 0, BTN_SLICE, BTN_SLICE);
        blitTex(graphics, texture, x, bottomY, 0, BTN_TEX_SIZE - BTN_SLICE, BTN_SLICE, BTN_SLICE);
        blitTex(graphics, texture, rightX, bottomY, BTN_TEX_SIZE - BTN_SLICE, BTN_TEX_SIZE - BTN_SLICE, BTN_SLICE, BTN_SLICE);

        // Top & bottom tiled edges
        for (int dx = 0; dx < midW; dx += BTN_MID) {
            int segW = Math.min(BTN_MID, midW - dx);
            blitTex(graphics, texture, x + BTN_SLICE + dx, y, BTN_SLICE, 0, segW, BTN_SLICE);
            blitTex(graphics, texture, x + BTN_SLICE + dx, bottomY, BTN_SLICE, BTN_TEX_SIZE - BTN_SLICE, segW, BTN_SLICE);
        }

        // Left & right tiled edges
        for (int dy = 0; dy < midH; dy += BTN_MID) {
            int segH = Math.min(BTN_MID, midH - dy);
            blitTex(graphics, texture, x, y + BTN_SLICE + dy, 0, BTN_SLICE, BTN_SLICE, segH);
            blitTex(graphics, texture, rightX, y + BTN_SLICE + dy, BTN_TEX_SIZE - BTN_SLICE, BTN_SLICE, BTN_SLICE, segH);
        }

        // Interior tiled fill
        for (int dy = 0; dy < midH; dy += BTN_MID) {
            int segH = Math.min(BTN_MID, midH - dy);
            for (int dx = 0; dx < midW; dx += BTN_MID) {
                int segW = Math.min(BTN_MID, midW - dx);
                blitTex(graphics, texture, x + BTN_SLICE + dx, y + BTN_SLICE + dy, BTN_SLICE, BTN_SLICE, segW, segH);
            }
        }
    }

    private static void blitTex(
            //? if <26 {
            GuiGraphics graphics,
            //?} else {
            /*GuiGraphicsExtractor graphics,
            *///?}
            //? if <1.21.11 {
            ResourceLocation texture,
            //?} else {
            /*Identifier texture,
            *///?}
            int x,
            int y,
            int u,
            int v,
            int width,
            int height
    ) {
        //? if <1.21.2 {
        graphics.blit(texture, x, y, u, v, width, height, BTN_TEX_SIZE, BTN_TEX_SIZE);
        //?} elif <1.21.6 {
        /*graphics.blit(
                RenderType::guiTextured,
                texture,
                x,
                y,
                (float) u,
                (float) v,
                width,
                height,
                BTN_TEX_SIZE,
                BTN_TEX_SIZE,
                0xFFFFFFFF
        );
        *///?} elif <26.4 {
        /*graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                texture,
                x,
                y,
                (float) u,
                (float) v,
                width,
                height,
                BTN_TEX_SIZE,
                BTN_TEX_SIZE,
                0xFFFFFFFF
        );
        *///?} else {
        /*graphics.blit(
                GuiPipeline.TEXTURED,
                texture,
                x,
                y,
                (float) u,
                (float) v,
                width,
                height,
                BTN_TEX_SIZE,
                BTN_TEX_SIZE,
                0xFFFFFFFF
        );
        *///?}
    }

    private boolean isVisibleWidget(AbstractWidget widget) {
        //? if <26.4 {
        return widget.visible;
        //?} else {
        /*return widget.isVisible();
        *///?}
    }

    private static void drawRectBorder(
            //? if <26 {
            GuiGraphics graphics,
            //?} else {
            /*GuiGraphicsExtractor graphics,
            *///?}
            int x1,
            int y1,
            int x2,
            int y2,
            int color
    ) {
        graphics.fill(x1, y1, x2, y1 + 1, color);
        graphics.fill(x1, y2 - 1, x2, y2, color);
        graphics.fill(x1, y1, x1 + 1, y2, color);
        graphics.fill(x2 - 1, y1, x2, y2, color);
    }

    //? if <26 {
    private void centeredText(GuiGraphics graphics, Component text, int x, int y, int color) {
        graphics.drawCenteredString(font, text, x, y, color);
    }

    private void text(GuiGraphics graphics, String value, int x, int y, int color, boolean shadow) {
        graphics.drawString(font, value, x, y, color, shadow);
    }
    //?} else {
    /*private void centeredText(GuiGraphicsExtractor graphics, Component text, int x, int y, int color) {
        graphics.centeredText(font, text, x, y, color);
    }

    private void text(GuiGraphicsExtractor graphics, String value, int x, int y, int color, boolean shadow) {
        graphics.text(font, value, x, y, color, shadow);
    }
    *///?}

    @Override
    public void onClose() {
        //? if <26 {
        minecraft.setScreen(parentScreen);
        //?} else {
        /*minecraft.setScreenAndShow(parentScreen);
        *///?}
    }

    public static void registerConfigScreen() {
        //? if forge {
        //? if <1.21 {
        ModLoadingContext.get().registerExtensionPoint(
                ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory(
                        (minecraft, parentScreen) -> new MixEnergyConfigScreen(parentScreen)
                )
        );
        //?} elif <26 {
        /*ModList.get().getModContainerById(MixEnergy.MOD_ID).ifPresent(container ->
                container.registerExtensionPoint(
                        ConfigScreenHandler.ConfigScreenFactory.class,
                        () -> new ConfigScreenHandler.ConfigScreenFactory(
                                (minecraft, parentScreen) -> new MixEnergyConfigScreen(parentScreen)
                        )
                )
        );
        *///?} else {
        /*ModList.getModContainerById(MixEnergy.MOD_ID).ifPresent(container ->
                container.registerExtensionPoint(
                        ConfigScreenHandler.ConfigScreenFactory.class,
                        () -> new ConfigScreenHandler.ConfigScreenFactory(
                                (minecraft, parentScreen) -> new MixEnergyConfigScreen(parentScreen)
                        )
                )
        );
        *///?}
        //?} else {
        /*ModList.get().getModContainerById(MixEnergy.MOD_ID).ifPresent(container ->
                container.registerExtensionPoint(
                        IConfigScreenFactory.class,
                        (modContainer, parentScreen) -> new MixEnergyConfigScreen(parentScreen)
                )
        );
        *///?}
    }

    private enum Tab {
        HUD,
        ACTIONS,
        BALANCE
    }

    private record SectionHeader(int baseY, String labelKey) {
    }

    private record RowEntry(int baseY, String labelKey, String descriptionKey, int index) {
    }

    private interface ConfigSlider {
        double sliderFraction();

        int fillColor();
    }

    private final class RegenSpeedSlider extends AbstractSliderButton implements ConfigSlider {
        private RegenSpeedSlider(int x, int y, int width) {
            super(x, y, width, CONTROL_HEIGHT, Component.empty(),
                    clamp(MixEnergyConfig.ENERGY_REGEN_SPEED_MULTIPLIER.get() / MAX_REGEN_SPEED_MULTIPLIER, 0.0, 1.0));
            updateMessage();
        }

        @Override
        public double sliderFraction() {
            return value;
        }

        @Override
        public int fillColor() {
            return 0x4448C276;
        }

        @Override
        protected void updateMessage() {
            double v = getConfiguredValue();
            Component label = v <= 0.0
                    ? Component.translatable("mixenergy.config.disabled")
                    : Component.literal(String.format(Locale.ROOT, "×%.1f", v));
            ChatFormatting color = remoteServer ? ChatFormatting.GRAY
                    : (v <= 0.0 ? ChatFormatting.RED : ChatFormatting.GREEN);
            setMessage(label.copy().withStyle(color));
        }

        @Override
        protected void applyValue() {
            if (remoteServer) {
                return;
            }
            MixEnergyConfig.ENERGY_REGEN_SPEED_MULTIPLIER.set(getConfiguredValue());
            MixEnergyConfig.saveCommon();
        }

        private double getConfiguredValue() {
            return Math.round(value * MAX_REGEN_SPEED_MULTIPLIER * 10.0) / 10.0;
        }

        private void setConfigValue(double configuredValue) {
            value = clamp(configuredValue / MAX_REGEN_SPEED_MULTIPLIER, 0.0, 1.0);
            updateMessage();
        }
    }

    private final class ConsumableRestoreSlider extends AbstractSliderButton implements ConfigSlider {
        private ConsumableRestoreSlider(int x, int y, int width) {
            super(x, y, width, CONTROL_HEIGHT, Component.empty(),
                    clamp(MixEnergyConfig.CONSUMABLE_ENERGY_RESTORE.get() / MAX_CONSUMABLE_ENERGY_RESTORE, 0.0, 1.0));
            updateMessage();
        }

        @Override
        public double sliderFraction() {
            return value;
        }

        @Override
        public int fillColor() {
            return 0x4448C276;
        }

        @Override
        protected void updateMessage() {
            double v = getConfiguredValue();
            Component label = v <= 0.0
                    ? Component.translatable("mixenergy.config.disabled")
                    : Component.literal(String.format(Locale.ROOT, "+%.1f", v));
            ChatFormatting color = remoteServer ? ChatFormatting.GRAY
                    : (v <= 0.0 ? ChatFormatting.RED : ChatFormatting.GREEN);
            setMessage(label.copy().withStyle(color));
        }

        @Override
        protected void applyValue() {
            if (remoteServer) {
                return;
            }
            MixEnergyConfig.CONSUMABLE_ENERGY_RESTORE.set(getConfiguredValue());
            MixEnergyConfig.saveCommon();
        }

        private double getConfiguredValue() {
            return Math.round(value * MAX_CONSUMABLE_ENERGY_RESTORE * 2.0) / 2.0;
        }

        private void setConfigValue(double configuredValue) {
            value = clamp(configuredValue / MAX_CONSUMABLE_ENERGY_RESTORE, 0.0, 1.0);
            updateMessage();
        }
    }

    private final class FatigueRecoverySlider extends AbstractSliderButton implements ConfigSlider {
        private FatigueRecoverySlider(int x, int y, int width) {
            super(x, y, width, CONTROL_HEIGHT, Component.empty(),
                    clamp(MixEnergyConfig.FATIGUE_RECOVERY_THRESHOLD.get(), 0.0, 1.0));
            updateMessage();
        }

        @Override
        public double sliderFraction() {
            return value;
        }

        @Override
        public int fillColor() {
            return 0x44E6A23C;
        }

        @Override
        protected void updateMessage() {
            double v = getConfiguredValue();
            Component label = v <= 0.0
                    ? Component.translatable("mixenergy.config.disabled")
                    : Component.literal(String.format(Locale.ROOT, "%d%%", Math.round(v * 100.0)));
            ChatFormatting color = remoteServer ? ChatFormatting.GRAY
                    : (v <= 0.0 ? ChatFormatting.RED : ChatFormatting.GOLD);
            setMessage(label.copy().withStyle(color));
        }

        @Override
        protected void applyValue() {
            if (remoteServer) {
                return;
            }
            MixEnergyConfig.FATIGUE_RECOVERY_THRESHOLD.set(getConfiguredValue());
            MixEnergyConfig.saveCommon();
        }

        private double getConfiguredValue() {
            return Math.round(value * 20.0) / 20.0;
        }

        private void setConfigValue(double configuredValue) {
            value = clamp(configuredValue, 0.0, 1.0);
            updateMessage();
        }
    }

    private final class DefaultMaxEnergySlider extends AbstractSliderButton implements ConfigSlider {
        private DefaultMaxEnergySlider(int x, int y, int width) {
            super(x, y, width, CONTROL_HEIGHT, Component.empty(),
                    clamp(
                            (MixEnergyConfig.DEFAULT_MAX_ENERGY.get() - MIN_DEFAULT_MAX_ENERGY)
                                    / (MAX_DEFAULT_MAX_ENERGY - MIN_DEFAULT_MAX_ENERGY),
                            0.0,
                            1.0
                    ));
            updateMessage();
        }

        @Override
        public double sliderFraction() {
            return value;
        }

        @Override
        public int fillColor() {
            return 0x44E6A23C;
        }

        @Override
        protected void updateMessage() {
            double v = getConfiguredValue();
            Component label = Component.literal(String.format(Locale.ROOT, "%.0f", v));
            ChatFormatting color = remoteServer ? ChatFormatting.GRAY : ChatFormatting.GOLD;
            setMessage(label.copy().withStyle(color));
        }

        @Override
        protected void applyValue() {
            if (remoteServer) {
                return;
            }
            MixEnergyConfig.DEFAULT_MAX_ENERGY.set(getConfiguredValue());
            MixEnergyConfig.saveCommon();
        }

        private double getConfiguredValue() {
            double raw = MIN_DEFAULT_MAX_ENERGY
                    + value * (MAX_DEFAULT_MAX_ENERGY - MIN_DEFAULT_MAX_ENERGY);
            return Math.round(raw / 5.0) * 5.0;
        }

        private void setConfigValue(double configuredValue) {
            value = clamp(
                    (configuredValue - MIN_DEFAULT_MAX_ENERGY)
                            / (MAX_DEFAULT_MAX_ENERGY - MIN_DEFAULT_MAX_ENERGY),
                    0.0,
                    1.0
            );
            updateMessage();
        }
    }
}
