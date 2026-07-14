package com.victorio.createkineticwaypoints.client;

import com.victorio.createkineticwaypoints.CreateKineticWaypoints;
import com.victorio.createkineticwaypoints.content.menu.KineticTransitMenu;
import com.victorio.createkineticwaypoints.content.network.DestinationView;
import com.victorio.createkineticwaypoints.content.network.WaypointVisibility;
import com.victorio.createkineticwaypoints.content.waypoint.KineticWaypointBlockEntity;
import com.victorio.createkineticwaypoints.content.waypoint.KineticWaypointStatus;
import com.victorio.createkineticwaypoints.network.OpenConfigPacket;
import com.victorio.createkineticwaypoints.network.RequestTravelPacket;
import com.victorio.createkineticwaypoints.network.ToggleFavoritePacket;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

public class KineticTransitScreen extends AbstractContainerScreen<KineticTransitMenu> {
    private static final ResourceLocation BACKGROUND = ResourceLocation.fromNamespaceAndPath(CreateKineticWaypoints.MOD_ID,
            "textures/gui/transit_panel.png");
    private static final ResourceLocation WIDGETS = ResourceLocation.fromNamespaceAndPath(CreateKineticWaypoints.MOD_ID,
            "textures/gui/transit_widgets.png");
    private static final ResourceLocation CREATE_BRASS_CASING = ResourceLocation.fromNamespaceAndPath("create",
            "textures/block/brass_casing.png");
    private static final ResourceLocation CREATE_ANDESITE_CASING = ResourceLocation.fromNamespaceAndPath("create",
            "textures/block/andesite_casing.png");
    private static final ResourceLocation CREATE_COGWHEEL = ResourceLocation.fromNamespaceAndPath("create", "cogwheel");
    private static final ResourceLocation CREATE_WRENCH = ResourceLocation.fromNamespaceAndPath("create", "wrench");

    private static final Pattern DEFAULT_WAYPOINT_NAME = Pattern.compile("^Kinetic Waypoint\\s+(-?\\d+),\\s*(-?\\d+)$");

    private static final int GUI_WIDTH = 354;
    private static final int MIN_GUI_HEIGHT = 168;
    private static final int MAX_GUI_HEIGHT = 264;
    private static final int FRAME = 5;
    private static final int HEADER_X = 7;
    private static final int HEADER_Y = 6;
    private static final int HEADER_WIDTH = 340;
    private static final int HEADER_HEIGHT = 26;
    private static final int SOURCE_X = 9;
    private static final int SOURCE_Y = 36;
    private static final int SOURCE_WIDTH = 336;
    private static final int SOURCE_HEIGHT = 42;
    private static final int SEARCH_X = 9;
    private static final int SEARCH_Y = 82;
    private static final int SEARCH_WIDTH = 238;
    private static final int SORT_X = 252;
    private static final int SORT_WIDTH = 93;
    private static final int FILTER_X = 9;
    private static final int FILTER_Y = 103;
    private static final int FILTER_HEIGHT = 15;
    private static final int LIST_X = 9;
    private static final int LIST_Y = 121;
    private static final int ROW_WIDTH = 336;
    private static final int ROW_HEIGHT = 24;
    private static final int VISIBLE_ROWS = 5;
    private static final int FOOTER_HEIGHT = 13;
    private static final int CLOSE_BUTTON_SIZE = 14;
    private static final int SETTINGS_BUTTON_SIZE = 16;
    private static final int TRAVEL_WIDTH = 31;
    private static final int TRAVEL_HEIGHT = 16;
    private static final int ROW_ICON_X = 6;
    private static final int ROW_TEXT_X = 27;
    private static final int FAVORITE_COLUMN_X = 212;
    private static final int COST_COLUMN_RIGHT = 293;
    private static final int TRAVEL_COLUMN_X = 300;
    private static final int SCROLL_X = 346;
    private static final int MORE_WIDTH = 61;

    private static final int TEXT = 0xffe8ddbb;
    private static final int TEXT_BRIGHT = 0xfff1e6c9;
    private static final int MUTED = 0xffaaa28d;
    private static final int DARK_TEXT = 0xff211a11;
    private static final int DARK = 0xff292a27;
    private static final int DARK_2 = 0xff33342f;
    private static final int DARK_3 = 0xff3c3d37;
    private static final int MEDIUM = 0xff555850;
    private static final int MEDIUM_2 = 0xff676a61;
    private static final int BRASS_DARK = 0xff6f491b;
    private static final int BRASS = 0xff9c6a22;
    private static final int BRASS_MID = 0xffc59338;
    private static final int BRASS_LIGHT = 0xffdab45c;
    private static final int COPPER = 0xff9a5236;
    private static final int COPPER_LIGHT = 0xffc06f49;
    private static final int TEAL = 0xff45a592;
    private static final int TEAL_LIGHT = 0xff73c6b2;
    private static final int RED = 0xffc85a4b;
    private static final int GRAY = 0xff7d8178;

    private static final TabButton[] PRIMARY_FILTERS = {
            new TabButton("all", 34),
            new TabButton("same", 95),
            new TabButton("favorites", 66)
    };

    private EditBox search;
    private int scroll;
    private String filter = "all";
    private SortMode sortMode = SortMode.NAME;
    private boolean moreOpen;
    private boolean draggingScrollbar;

    public KineticTransitScreen(KineticTransitMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = GUI_WIDTH;
        imageHeight = MAX_GUI_HEIGHT;
    }

    @Override
    protected void init() {
        updateAdaptiveLayout();
        super.init();
        updateAdaptiveLayout();
        search = new EditBox(font, leftPos + SEARCH_X + 21, topPos + SEARCH_Y + 5, SEARCH_WIDTH - 29, 10,
                Component.translatable("screen.create_kinetic_waypoints.search"));
        search.setBordered(false);
        search.setMaxLength(80);
        search.setTextColor(TEXT & 0xffffff);
        search.setTextColorUneditable(MUTED & 0xffffff);
        search.setHint(Component.translatable("screen.create_kinetic_waypoints.search"));
        search.setResponder(value -> {
            scroll = 0;
            updateAdaptiveLayout();
        });
        addRenderableWidget(search);
    }

    @Override
    public void containerTick() {
        super.containerTick();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        updateAdaptiveLayout();
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderHoverTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        drawFrame(graphics);
        renderHeader(graphics, mouseX, mouseY);
        renderSourceBar(graphics, mouseX, mouseY);
        renderControls(graphics, mouseX, mouseY);
        renderRows(graphics, mouseX, mouseY);
        renderFooter(graphics);
    }

    private void updateAdaptiveLayout() {
        imageWidth = GUI_WIDTH;
        imageHeight = calculateGuiHeight(filteredRows().size());
        leftPos = (width - imageWidth) / 2;
        topPos = (height - imageHeight) / 2;
        if (search != null) {
            search.setX(leftPos + SEARCH_X + 21);
            search.setY(topPos + SEARCH_Y + 5);
        }
    }

    private int calculateGuiHeight(int rowCount) {
        int raw = LIST_Y + listPanelHeight(rowCount) + 4 + FOOTER_HEIGHT + 6;
        return Mth.clamp(raw, MIN_GUI_HEIGHT, MAX_GUI_HEIGHT);
    }

    private int listPanelHeight(int rowCount) {
        if (rowCount <= 0) {
            return 62;
        }
        if (rowCount == 1) {
            return ROW_HEIGHT + 4;
        }
        if (rowCount == 2) {
            return ROW_HEIGHT * 2;
        }
        if (rowCount == 3) {
            return ROW_HEIGHT * 3;
        }
        if (rowCount == 4) {
            return ROW_HEIGHT * 4;
        }
        return ROW_HEIGHT * VISIBLE_ROWS;
    }

    private int visibleRows(int rowCount) {
        return Math.min(Math.min(rowCount, VISIBLE_ROWS), Math.max(0, listPanelHeight(rowCount) / ROW_HEIGHT));
    }

    private int footerY() {
        return imageHeight - FOOTER_HEIGHT - 6;
    }

    private void drawFrame(GuiGraphics graphics) {
        graphics.blit(BACKGROUND, leftPos, topPos, 0, 0, imageWidth, imageHeight, GUI_WIDTH, MAX_GUI_HEIGHT);
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xff11110f);
        tileCreateTexture(graphics, CREATE_BRASS_CASING, leftPos + 1, topPos + 1, imageWidth - 2, imageHeight - 2);
        graphics.fill(leftPos + 1, topPos + 1, leftPos + imageWidth - 1, topPos + imageHeight - 1, 0xaa5e3d18);
        graphics.fill(leftPos + 1, topPos + 1, leftPos + imageWidth - 1, topPos + 2, 0xff6f491b);
        graphics.fill(leftPos + 1, topPos + imageHeight - 2, leftPos + imageWidth - 1, topPos + imageHeight - 1, 0xff4e3214);
        graphics.fill(leftPos + 1, topPos + 1, leftPos + 2, topPos + imageHeight - 1, 0xff4e3214);
        graphics.fill(leftPos + imageWidth - 2, topPos + 1, leftPos + imageWidth - 1, topPos + imageHeight - 1, 0xff4e3214);
        graphics.fill(leftPos + 3, topPos + 3, leftPos + imageWidth - 3, topPos + 4, 0xccdab45c);
        graphics.fill(leftPos + 3, topPos + 3, leftPos + 4, topPos + imageHeight - 3, 0xaa9c6a22);
        graphics.fill(leftPos + FRAME, topPos + FRAME, leftPos + imageWidth - FRAME, topPos + imageHeight - FRAME, DARK);
        tileCreateTexture(graphics, CREATE_ANDESITE_CASING, leftPos + FRAME, topPos + FRAME,
                imageWidth - FRAME * 2, imageHeight - FRAME * 2);
        graphics.fill(leftPos + FRAME, topPos + FRAME, leftPos + imageWidth - FRAME,
                topPos + imageHeight - FRAME, 0xf3292a27);
        drawCornerBolt(graphics, leftPos + 4, topPos + 4);
        drawCornerBolt(graphics, leftPos + imageWidth - 11, topPos + 4);
        drawCornerBolt(graphics, leftPos + 4, topPos + imageHeight - 11);
        drawCornerBolt(graphics, leftPos + imageWidth - 11, topPos + imageHeight - 11);
    }

    private void renderHeader(GuiGraphics graphics, int mouseX, int mouseY) {
        int x = leftPos + HEADER_X;
        int y = topPos + HEADER_Y;
        drawDarkPlate(graphics, x, y, HEADER_WIDTH, HEADER_HEIGHT, true);
        renderCog(graphics, x + 8, y + 6);
        graphics.drawString(font, Component.translatable("screen.create_kinetic_waypoints.transit_network"),
                x + 27, y + 9, TEXT_BRIGHT, false);

        KineticWaypointStatus status = displayStatus();
        int statusX = leftPos + GUI_WIDTH - 104;
        int lampY = y + 10;
        graphics.fill(statusX - 4, lampY - 4, statusX + 12, lampY + 12, 0xff151512);
        graphics.fill(statusX - 3, lampY - 3, statusX + 11, lampY + 11, 0xff6f491b);
        graphics.fill(statusX - 2, lampY - 2, statusX + 10, lampY + 10, 0xff292a27);
        graphics.fill(statusX, lampY, statusX + 7, lampY + 7, statusColor(status));
        graphics.fill(statusX + 1, lampY + 1, statusX + 4, lampY + 2, 0x8873c6b2);
        graphics.drawString(font, ellipsize(statusLabel(status), 58), statusX + 13, y + 9, TEXT, false);

        int closeX = leftPos + GUI_WIDTH - 24;
        boolean closeHover = inside(mouseX, mouseY, closeX, y + 6, CLOSE_BUTTON_SIZE, CLOSE_BUTTON_SIZE);
        drawCloseButton(graphics, closeX, y + 6, closeHover);
    }

    private void renderSourceBar(GuiGraphics graphics, int mouseX, int mouseY) {
        int x = leftPos + SOURCE_X;
        int y = topPos + SOURCE_Y;
        drawDarkPlate(graphics, x, y, SOURCE_WIDTH, SOURCE_HEIGHT, false);

        String sourceName = displayName(menu.getSourceName());
        String sourceLine = sourceName + " \u2022 " + sourceDimension();
        int rpm = source().map(source -> Mth.floor(source.getSpeed())).orElse(0);
        int charge = source().map(KineticWaypointBlockEntity::getRoundedTransitCharge).orElse(0);
        int maxCharge = source().map(KineticWaypointBlockEntity::getMaximumTransitCharge).orElse(1);
        int settingsX = x + SOURCE_WIDTH - SETTINGS_BUTTON_SIZE - 7;

        graphics.drawString(font, ellipsize(sourceLine, settingsX - x - 12), x + 8, y + 6, TEXT_BRIGHT, false);
        if (canConfigureSource()) {
            boolean hovered = inside(mouseX, mouseY, settingsX, y + 4, SETTINGS_BUTTON_SIZE, SETTINGS_BUTTON_SIZE);
            drawIconButton(graphics, settingsX, y + 4, SETTINGS_BUTTON_SIZE, hovered, true);
            renderCreateItem(graphics, createItemStack(CREATE_WRENCH), settingsX, y + 4, 0.75f);
        }

        String speed = formatNumber(Math.abs(rpm)) + " RPM \u2022 " + rotationLabel(rpm);
        String chargeText = formatNumber(charge) + " / " + formatNumber(maxCharge) + " TC";
        graphics.drawString(font, ellipsize(speed, 145), x + 8, y + 20, TEAL_LIGHT, false);
        graphics.drawString(font, chargeText, x + SOURCE_WIDTH - 8 - font.width(chargeText), y + 20, BRASS_LIGHT, false);
        drawChargeBar(graphics, x + 8, y + 33, SOURCE_WIDTH - 16, 5, charge, maxCharge);
    }

    private void renderControls(GuiGraphics graphics, int mouseX, int mouseY) {
        drawSearchField(graphics, leftPos + SEARCH_X, topPos + SEARCH_Y, SEARCH_WIDTH, 18);
        drawSearchIcon(graphics, leftPos + SEARCH_X + 5, topPos + SEARCH_Y + 4);
        drawSortDropdown(graphics, leftPos + SORT_X, topPos + SEARCH_Y, SORT_WIDTH, 18,
                inside(mouseX, mouseY, leftPos + SORT_X, topPos + SEARCH_Y, SORT_WIDTH, 18), sortMode.label());

        int x = leftPos + FILTER_X;
        for (TabButton tab : PRIMARY_FILTERS) {
            boolean selected = filter.equals(tab.id);
            boolean hover = inside(mouseX, mouseY, x, topPos + FILTER_Y, tab.width, FILTER_HEIGHT);
            drawTab(graphics, x, topPos + FILTER_Y, tab.width, selected, hover,
                    Component.translatable("screen.create_kinetic_waypoints.filter." + tab.id));
            x += tab.width + 4;
        }
        boolean moreSelected = "shared".equals(filter) || "global".equals(filter);
        drawTab(graphics, x, topPos + FILTER_Y, MORE_WIDTH, moreSelected, moreOpen, moreLabel());
        drawNetworkEtching(graphics, x + MORE_WIDTH + 8, topPos + FILTER_Y + 3,
                leftPos + GUI_WIDTH - (x + MORE_WIDTH + 16));
        if (moreOpen) {
            drawDropdownTab(graphics, x, topPos + FILTER_Y + FILTER_HEIGHT + 2, MORE_WIDTH, "shared".equals(filter),
                    inside(mouseX, mouseY, x, topPos + FILTER_Y + FILTER_HEIGHT + 2, MORE_WIDTH, FILTER_HEIGHT),
                    Component.translatable("screen.create_kinetic_waypoints.filter.shared"));
            drawDropdownTab(graphics, x, topPos + FILTER_Y + FILTER_HEIGHT * 2 + 4, MORE_WIDTH, "global".equals(filter),
                    inside(mouseX, mouseY, x, topPos + FILTER_Y + FILTER_HEIGHT * 2 + 4, MORE_WIDTH, FILTER_HEIGHT),
                    Component.translatable("screen.create_kinetic_waypoints.filter.global"));
        }
    }

    private void renderRows(GuiGraphics graphics, int mouseX, int mouseY) {
        List<DestinationView> rows = filteredRows();
        int rowCount = rows.size();
        int maxScroll = Math.max(0, rowCount - VISIBLE_ROWS);
        scroll = Mth.clamp(scroll, 0, maxScroll);
        int listHeight = listPanelHeight(rowCount);
        drawDarkPanel(graphics, leftPos + LIST_X, topPos + LIST_Y, ROW_WIDTH, listHeight);

        if (rows.isEmpty()) {
            renderEmptyList(graphics, listHeight);
            return;
        }

        int visibleRows = visibleRows(rowCount);
        boolean multipleUnnamed = hasMultipleUnnamed(rows);
        for (int i = 0; i < visibleRows && i + scroll < rowCount; i++) {
            DestinationView row = rows.get(i + scroll);
            int x = leftPos + LIST_X + 3;
            int y = topPos + LIST_Y + 2 + i * ROW_HEIGHT;
            boolean hover = inside(mouseX, mouseY, x, y, ROW_WIDTH - 6, ROW_HEIGHT - 1);
            drawRouteCartridge(graphics, x, y, ROW_WIDTH - 6, ROW_HEIGHT - 1, hover);
            renderWaypointIcon(graphics, row, x + ROW_ICON_X - 2, y + 5);

            int nameX = x + ROW_TEXT_X;
            int favoriteX = x + FAVORITE_COLUMN_X;
            int nameWidth = FAVORITE_COLUMN_X - ROW_TEXT_X - 8;
            String name = displayName(row, multipleUnnamed);
            graphics.drawString(font, ellipsize(name, nameWidth), nameX, y + 3, TEXT_BRIGHT, false);
            String detail = rowDetail(row, multipleUnnamed);
            graphics.drawString(font, ellipsize(detail, nameWidth + 45), nameX, y + 14, MUTED, false);

            drawFavoriteButton(graphics, favoriteX, y + 5, row.favorite(),
                    inside(mouseX, mouseY, favoriteX, y + 5, 14, 14));
            String cost = formatNumber(row.cost()) + " TC";
            graphics.drawString(font, cost, x + COST_COLUMN_RIGHT - font.width(cost), y + 8, costColor(row), false);

            boolean enabled = row.unavailableReason().isBlank();
            drawTravelButton(graphics, x + TRAVEL_COLUMN_X, y + 4, enabled,
                    inside(mouseX, mouseY, x + TRAVEL_COLUMN_X, y + 4, TRAVEL_WIDTH, TRAVEL_HEIGHT));
        }
        renderScrollbar(graphics, rowCount, maxScroll, listHeight, mouseX, mouseY);
    }

    private void renderFooter(GuiGraphics graphics) {
        int y = topPos + footerY();
        graphics.fill(leftPos + 8, y, leftPos + GUI_WIDTH - 8, y + 1, 0xff4b3821);
        Component count = destinationCountText(filteredRows().size());
        graphics.drawString(font, count, leftPos + 14, y + 3, MUTED, false);
    }

    private void renderEmptyList(GuiGraphics graphics, int listHeight) {
        int centerX = leftPos + LIST_X + ROW_WIDTH / 2;
        int centerY = topPos + LIST_Y + listHeight / 2;
        graphics.fill(centerX - 44, centerY - 12, centerX - 10, centerY - 11, 0xff4b4d46);
        graphics.fill(centerX + 10, centerY - 12, centerX + 44, centerY - 11, 0xff4b4d46);
        renderWaypointIcon(graphics, null, centerX - 7, centerY - 20);
        graphics.drawCenteredString(font, Component.translatable("screen.create_kinetic_waypoints.no_destinations"),
                centerX, centerY - 2, TEXT_BRIGHT);
        graphics.drawCenteredString(font, Component.translatable("screen.create_kinetic_waypoints.no_destinations_hint"),
                centerX, centerY + 11, MUTED);
    }

    private void renderScrollbar(GuiGraphics graphics, int totalRows, int maxScroll, int listHeight, int mouseX, int mouseY) {
        if (totalRows <= VISIBLE_ROWS) {
            return;
        }
        int x = leftPos + SCROLL_X;
        int y = topPos + LIST_Y + 2;
        int scrollHeight = listHeight - 4;
        graphics.fill(x, y, x + 5, y + scrollHeight, 0xff151512);
        graphics.fill(x + 1, y + 1, x + 4, y + scrollHeight - 1, DARK_3);
        int thumbH = Math.max(16, scrollHeight * VISIBLE_ROWS / totalRows);
        int thumbY = y + (scrollHeight - thumbH) * scroll / Math.max(1, maxScroll);
        boolean hover = inside(mouseX, mouseY, x - 2, y, 9, scrollHeight);
        graphics.fill(x - 1, thumbY, x + 6, thumbY + thumbH, hover ? BRASS_LIGHT : BRASS_MID);
        graphics.fill(x + 1, thumbY + 4, x + 4, thumbY + 5, COPPER_LIGHT);
        graphics.fill(x + 1, thumbY + thumbH - 5, x + 4, thumbY + thumbH - 4, COPPER_LIGHT);
    }

    private void renderHoverTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        List<Component> tooltip = tooltipAt(mouseX, mouseY);
        if (!tooltip.isEmpty()) {
            graphics.renderComponentTooltip(font, tooltip, mouseX, mouseY);
        }
    }

    private List<Component> tooltipAt(int mouseX, int mouseY) {
        String sourceLine = displayName(menu.getSourceName()) + " \u2022 " + sourceDimension();
        int sourceAbsX = leftPos + SOURCE_X;
        int sourceAbsY = topPos + SOURCE_Y;
        int settingsX = sourceAbsX + SOURCE_WIDTH - SETTINGS_BUTTON_SIZE - 7;
        if (inside(mouseX, mouseY, sourceAbsX + 7, sourceAbsY + 4, settingsX - sourceAbsX - 9, 13)
                && (font.width(sourceLine) > settingsX - sourceAbsX - 12 || isDefaultName(menu.getSourceName()))) {
            return sourceTooltip(menu.getSourceName(), sourceLine);
        }
        if (inside(mouseX, mouseY, sourceAbsX + 7, sourceAbsY + 18, 84, 12)) {
            return List.of(
                    Component.translatable("screen.create_kinetic_waypoints.tooltip.rpm.title"),
                    Component.translatable("screen.create_kinetic_waypoints.tooltip.rpm"));
        }
        if (inside(mouseX, mouseY, sourceAbsX + 91, sourceAbsY + 18, 76, 12)) {
            return List.of(
                    Component.translatable("screen.create_kinetic_waypoints.tooltip.direction.title"),
                    Component.translatable("screen.create_kinetic_waypoints.tooltip.direction"));
        }
        if (inside(mouseX, mouseY, sourceAbsX + 7, sourceAbsY + 31, SOURCE_WIDTH - 14, 8)) {
            return chargeTooltip();
        }
        if (canConfigureSource() && inside(mouseX, mouseY, settingsX, sourceAbsY + 4,
                SETTINGS_BUTTON_SIZE, SETTINGS_BUTTON_SIZE)) {
            return List.of(Component.translatable("screen.create_kinetic_waypoints.tooltip.settings"));
        }
        KineticWaypointStatus status = displayStatus();
        if (inside(mouseX, mouseY, leftPos + GUI_WIDTH - 109, topPos + HEADER_Y + 5, 85, 17)) {
            return List.of(
                    Component.translatable("screen.create_kinetic_waypoints.status.short." + status.name().toLowerCase(Locale.ROOT)),
                    Component.translatable("screen.create_kinetic_waypoints.status.tooltip." + status.name().toLowerCase(Locale.ROOT)));
        }
        int closeX = leftPos + GUI_WIDTH - 24;
        if (inside(mouseX, mouseY, closeX, topPos + HEADER_Y + 6, CLOSE_BUTTON_SIZE, CLOSE_BUTTON_SIZE)) {
            return List.of(Component.translatable("screen.create_kinetic_waypoints.close"));
        }
        if (inside(mouseX, mouseY, leftPos + SORT_X, topPos + SEARCH_Y, SORT_WIDTH, 18)) {
            return List.of(Component.translatable("screen.create_kinetic_waypoints.tooltip.sort"));
        }
        List<Component> filterTooltip = filterTooltipAt(mouseX, mouseY);
        if (!filterTooltip.isEmpty()) {
            return filterTooltip;
        }

        List<DestinationView> rows = filteredRows();
        int rowCount = rows.size();
        int visibleRows = visibleRows(rowCount);
        boolean multipleUnnamed = hasMultipleUnnamed(rows);
        for (int i = 0; i < visibleRows && i + scroll < rowCount; i++) {
            DestinationView row = rows.get(i + scroll);
            int x = leftPos + LIST_X + 3;
            int y = topPos + LIST_Y + 2 + i * ROW_HEIGHT;
            if (inside(mouseX, mouseY, x + ROW_ICON_X - 3, y + 3, 18, 18)) {
                return List.of(waypointIconTooltip(row));
            }
            if (inside(mouseX, mouseY, x + FAVORITE_COLUMN_X, y + 5, 14, 14)) {
                return List.of(Component.translatable(row.favorite()
                        ? "screen.create_kinetic_waypoints.remove_favorite"
                        : "screen.create_kinetic_waypoints.add_favorite"));
            }
            if (inside(mouseX, mouseY, x + COST_COLUMN_RIGHT - 58, y + 4, 58, 18)) {
                return costTooltip(row);
            }
            if (inside(mouseX, mouseY, x + TRAVEL_COLUMN_X, y + 4, TRAVEL_WIDTH, TRAVEL_HEIGHT)) {
                if (row.unavailableReason().isBlank()) {
                    return List.of(Component.translatable("screen.create_kinetic_waypoints.tooltip.travel",
                            displayName(row, multipleUnnamed)));
                }
                return List.of(Component.literal(row.unavailableReason()));
            }
            int nameX = x + ROW_TEXT_X;
            int nameWidth = FAVORITE_COLUMN_X - ROW_TEXT_X - 8;
            String name = displayName(row, multipleUnnamed);
            if (inside(mouseX, mouseY, nameX, y, nameWidth, ROW_HEIGHT)
                    && (font.width(name) > nameWidth || isDefaultName(row.name()))) {
                return rowTooltip(row, name);
            }
        }
        if (moreOpen) {
            int moreX = leftPos + filterMoreX();
            if (inside(mouseX, mouseY, moreX, topPos + FILTER_Y + FILTER_HEIGHT + 2, MORE_WIDTH,
                    FILTER_HEIGHT * 2 + 2)) {
                return List.of(Component.translatable("screen.create_kinetic_waypoints.tooltip.more_filters"));
            }
        }
        return List.of();
    }

    private List<Component> filterTooltipAt(int mouseX, int mouseY) {
        int x = leftPos + FILTER_X;
        for (TabButton tab : PRIMARY_FILTERS) {
            if (inside(mouseX, mouseY, x, topPos + FILTER_Y, tab.width, FILTER_HEIGHT)) {
                return List.of(Component.translatable("screen.create_kinetic_waypoints.tooltip.filter." + tab.id));
            }
            x += tab.width + 4;
        }
        if (inside(mouseX, mouseY, x, topPos + FILTER_Y, MORE_WIDTH, FILTER_HEIGHT)) {
            return List.of(Component.translatable("screen.create_kinetic_waypoints.tooltip.more_filters"));
        }
        return List.of();
    }

    private List<DestinationView> filteredRows() {
        String query = search == null ? "" : search.getValue().toLowerCase(Locale.ROOT).trim();
        List<DestinationView> rows = new ArrayList<>();
        for (DestinationView row : menu.getDestinations()) {
            if (row.current()) {
                continue;
            }
            String dimension = readableDimension(row.dimension());
            String visibility = row.visibility().getSerializedName();
            String haystack = (displayName(row.name()) + " " + row.name() + " " + dimension + " " + visibility)
                    .toLowerCase(Locale.ROOT);
            if (!query.isBlank() && !haystack.contains(query)) {
                continue;
            }
            if ("same".equals(filter) && row.distance() < 0) {
                continue;
            }
            if ("favorites".equals(filter) && !row.favorite()) {
                continue;
            }
            if ("shared".equals(filter) && row.visibility() != WaypointVisibility.SHARED) {
                continue;
            }
            if ("global".equals(filter) && row.visibility() != WaypointVisibility.GLOBAL) {
                continue;
            }
            rows.add(row);
        }
        if (sortMode != SortMode.RECENT) {
            rows.sort(sortMode.comparator());
        }
        return rows;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (search.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        int closeX = leftPos + GUI_WIDTH - 24;
        if (inside(mouseX, mouseY, closeX, topPos + HEADER_Y + 6, CLOSE_BUTTON_SIZE, CLOSE_BUTTON_SIZE)) {
            onClose();
            return true;
        }
        if (inside(mouseX, mouseY, leftPos + SORT_X, topPos + SEARCH_Y, SORT_WIDTH, 18)) {
            sortMode = sortMode.next();
            scroll = 0;
            return true;
        }

        int filterX = leftPos + FILTER_X;
        for (TabButton tab : PRIMARY_FILTERS) {
            if (inside(mouseX, mouseY, filterX, topPos + FILTER_Y, tab.width, FILTER_HEIGHT)) {
                filter = tab.id;
                moreOpen = false;
                scroll = 0;
                return true;
            }
            filterX += tab.width + 4;
        }
        if (inside(mouseX, mouseY, filterX, topPos + FILTER_Y, MORE_WIDTH, FILTER_HEIGHT)) {
            moreOpen = !moreOpen;
            return true;
        }
        if (moreOpen && inside(mouseX, mouseY, filterX, topPos + FILTER_Y + FILTER_HEIGHT + 2,
                MORE_WIDTH, FILTER_HEIGHT)) {
            filter = "shared";
            moreOpen = false;
            scroll = 0;
            return true;
        }
        if (moreOpen && inside(mouseX, mouseY, filterX, topPos + FILTER_Y + FILTER_HEIGHT * 2 + 4,
                MORE_WIDTH, FILTER_HEIGHT)) {
            filter = "global";
            moreOpen = false;
            scroll = 0;
            return true;
        }

        int sourceAbsX = leftPos + SOURCE_X;
        int sourceAbsY = topPos + SOURCE_Y;
        int settingsX = sourceAbsX + SOURCE_WIDTH - SETTINGS_BUTTON_SIZE - 7;
        if (canConfigureSource() && inside(mouseX, mouseY, settingsX, sourceAbsY + 4,
                SETTINGS_BUTTON_SIZE, SETTINGS_BUTTON_SIZE)) {
            PacketDistributor.sendToServer(new OpenConfigPacket());
            return true;
        }
        if (handleRowClick(mouseX, mouseY)) {
            return true;
        }
        if (filteredRows().size() > VISIBLE_ROWS
                && inside(mouseX, mouseY, leftPos + SCROLL_X - 2, topPos + LIST_Y + 2,
                9, listPanelHeight(filteredRows().size()) - 4)) {
            draggingScrollbar = true;
            updateScrollFromMouse(mouseY, filteredRows().size());
            return true;
        }
        moreOpen = false;
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean handleRowClick(double mouseX, double mouseY) {
        List<DestinationView> rows = filteredRows();
        int visibleRows = visibleRows(rows.size());
        for (int i = 0; i < visibleRows && i + scroll < rows.size(); i++) {
            DestinationView row = rows.get(i + scroll);
            int x = leftPos + LIST_X + 3;
            int y = topPos + LIST_Y + 2 + i * ROW_HEIGHT;
            if (inside(mouseX, mouseY, x + FAVORITE_COLUMN_X, y + 5, 14, 14)) {
                PacketDistributor.sendToServer(new ToggleFavoritePacket(row.id()));
                menu.setDestinationFavorite(row.id(), !row.favorite());
                if ("favorites".equals(filter)) {
                    scroll = Mth.clamp(scroll, 0, Math.max(0, filteredRows().size() - VISIBLE_ROWS));
                }
                return true;
            }
            if (inside(mouseX, mouseY, x + TRAVEL_COLUMN_X, y + 4, TRAVEL_WIDTH, TRAVEL_HEIGHT)
                    && row.unavailableReason().isBlank()) {
                PacketDistributor.sendToServer(new RequestTravelPacket(row.id()));
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int maxScroll = Math.max(0, filteredRows().size() - VISIBLE_ROWS);
        if (maxScroll <= 0) {
            return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        }
        scroll = Mth.clamp(scroll - (int) Math.signum(scrollY), 0, maxScroll);
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (draggingScrollbar) {
            updateScrollFromMouse(mouseY, filteredRows().size());
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggingScrollbar = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return search.keyPressed(keyCode, scanCode, modifiers) || super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        return search.charTyped(codePoint, modifiers) || super.charTyped(codePoint, modifiers);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
    }

    private void updateScrollFromMouse(double mouseY, int totalRows) {
        int maxScroll = Math.max(0, totalRows - VISIBLE_ROWS);
        int y = topPos + LIST_Y + 2;
        int scrollHeight = listPanelHeight(totalRows) - 4;
        float ratio = (float) ((mouseY - y) / Math.max(1.0, scrollHeight));
        scroll = Mth.clamp(Math.round(ratio * maxScroll), 0, maxScroll);
    }

    private java.util.Optional<KineticWaypointBlockEntity> source() {
        if (minecraft == null || minecraft.level == null) {
            return java.util.Optional.empty();
        }
        return menu.getSource(minecraft.level);
    }

    private boolean canConfigureSource() {
        if (minecraft == null || minecraft.player == null) {
            return false;
        }
        return source().map(source -> source.getOwner() == null
                || source.getOwner().equals(minecraft.player.getUUID())
                || minecraft.player.hasPermissions(2)).orElse(false);
    }

    private String sourceDimension() {
        if (minecraft == null || minecraft.level == null) {
            return "Unknown";
        }
        return readableDimension(minecraft.level.dimension().location().toString());
    }

    private String displayName(String raw) {
        if (raw == null || raw.isBlank()) {
            return "Unnamed Waypoint";
        }
        Matcher matcher = DEFAULT_WAYPOINT_NAME.matcher(raw.trim());
        if (matcher.matches()) {
            return "Unnamed Waypoint";
        }
        return raw;
    }

    private String displayName(DestinationView row, boolean multipleUnnamed) {
        if (multipleUnnamed && isDefaultName(row.name())) {
            Matcher matcher = DEFAULT_WAYPOINT_NAME.matcher(row.name().trim());
            if (matcher.matches()) {
                return "Waypoint " + matcher.group(1) + ", " + matcher.group(2);
            }
        }
        return displayName(row.name());
    }

    private boolean isDefaultName(String raw) {
        return raw != null && DEFAULT_WAYPOINT_NAME.matcher(raw.trim()).matches();
    }

    private boolean hasMultipleUnnamed(List<DestinationView> rows) {
        int count = 0;
        for (DestinationView row : rows) {
            if (isDefaultName(row.name()) && ++count > 1) {
                return true;
            }
        }
        return false;
    }

    private String rowDetail(DestinationView row, boolean includeCoordinates) {
        String detail = readableDimension(row.dimension()) + " \u2022 " + formatDistance(row.distance());
        if (includeCoordinates && isDefaultName(row.name())) {
            Matcher matcher = DEFAULT_WAYPOINT_NAME.matcher(row.name().trim());
            if (matcher.matches() && font.width(detail + " \u2022 " + matcher.group(1) + ", " + matcher.group(2)) <= 220) {
                detail += " \u2022 " + matcher.group(1) + ", " + matcher.group(2);
            }
        }
        return detail;
    }

    private String readableDimension(String raw) {
        if (raw == null || raw.isBlank()) {
            return "Unknown";
        }
        if ("minecraft:overworld".equals(raw)) {
            return "Overworld";
        }
        if ("minecraft:the_nether".equals(raw)) {
            return "The Nether";
        }
        if ("minecraft:the_end".equals(raw)) {
            return "The End";
        }
        String path = raw.contains(":") ? raw.substring(raw.indexOf(':') + 1) : raw;
        String[] parts = path.replace('-', '_').split("_");
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            if (part.isBlank()) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append(' ');
            }
            builder.append(Character.toUpperCase(part.charAt(0)));
            if (part.length() > 1) {
                builder.append(part.substring(1));
            }
        }
        return builder.length() == 0 ? raw : builder.toString();
    }

    private String formatDistance(int distance) {
        return distance < 0 ? Component.translatable("screen.create_kinetic_waypoints.cross_dimension").getString()
                : formatNumber(distance) + " blocks";
    }

    private String formatNumber(int value) {
        return String.format(Locale.ROOT, "%,d", value);
    }

    private Component destinationCountText(int count) {
        return Component.translatable(count == 1
                ? "screen.create_kinetic_waypoints.destination_count.one"
                : "screen.create_kinetic_waypoints.destination_count.many", count);
    }

    private String rotationLabel(int rpm) {
        if (rpm == 0) {
            return Component.translatable("screen.create_kinetic_waypoints.stopped").getString();
        }
        return Component.translatable(rpm < 0
                ? "screen.create_kinetic_waypoints.reverse"
                : "screen.create_kinetic_waypoints.forward").getString();
    }

    private String ellipsize(String value, int maxWidth) {
        if (font.width(value) <= maxWidth) {
            return value;
        }
        int dots = font.width("...");
        return font.plainSubstrByWidth(value, Math.max(0, maxWidth - dots)) + "...";
    }

    private KineticWaypointStatus displayStatus() {
        KineticWaypointStatus status = source().map(KineticWaypointBlockEntity::getStatus)
                .orElse(KineticWaypointStatus.NO_POWER);
        int charge = source().map(KineticWaypointBlockEntity::getRoundedTransitCharge).orElse(0);
        if (status == KineticWaypointStatus.READY && charge <= 0) {
            return KineticWaypointStatus.CHARGING;
        }
        return status;
    }

    private int statusColor(KineticWaypointStatus status) {
        return switch (status) {
            case READY -> TEAL;
            case CHARGING -> COPPER_LIGHT;
            case SPEED_TOO_LOW -> 0xffd18a3d;
            case OVERSTRESSED, DISABLED -> RED;
            case NO_POWER -> GRAY;
        };
    }

    private String statusLabel(KineticWaypointStatus status) {
        return Component.translatable("screen.create_kinetic_waypoints.status.short."
                + status.name().toLowerCase(Locale.ROOT)).getString();
    }

    private Component moreLabel() {
        if ("shared".equals(filter)) {
            return Component.literal(Component.translatable("screen.create_kinetic_waypoints.filter.shared").getString() + " \u25BE");
        }
        if ("global".equals(filter)) {
            return Component.literal(Component.translatable("screen.create_kinetic_waypoints.filter.global").getString() + " \u25BE");
        }
        return Component.translatable("screen.create_kinetic_waypoints.filter.more");
    }

    private List<Component> chargeTooltip() {
        int charge = source().map(KineticWaypointBlockEntity::getRoundedTransitCharge).orElse(0);
        int maxCharge = source().map(KineticWaypointBlockEntity::getMaximumTransitCharge).orElse(1);
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("screen.create_kinetic_waypoints.transit_charge"));
        lines.add(Component.literal(formatNumber(charge) + " / " + formatNumber(maxCharge) + " TC"));
        lines.add(Component.translatable(charge >= maxCharge
                ? "screen.create_kinetic_waypoints.tooltip.charge.full"
                : "screen.create_kinetic_waypoints.tooltip.charge"));
        return lines;
    }

    private List<Component> costTooltip(DestinationView row) {
        int charge = source().map(KineticWaypointBlockEntity::getRoundedTransitCharge).orElse(0);
        String reason = row.unavailableReason().toLowerCase(Locale.ROOT);
        List<Component> lines = new ArrayList<>();
        if (charge < row.cost() && (reason.contains("charge") || reason.contains("lading"))) {
            int missing = Math.max(0, row.cost() - charge);
            lines.add(Component.translatable("screen.create_kinetic_waypoints.tooltip.cost.short", formatNumber(row.cost())));
            lines.add(Component.translatable("screen.create_kinetic_waypoints.tooltip.cost.available", formatNumber(charge)));
            lines.add(Component.translatable("screen.create_kinetic_waypoints.tooltip.cost.missing", formatNumber(missing)));
        } else {
            lines.add(Component.translatable("screen.create_kinetic_waypoints.tooltip.cost", formatNumber(row.cost())));
        }
        return lines;
    }

    private int costColor(DestinationView row) {
        String reason = row.unavailableReason().toLowerCase(Locale.ROOT);
        if (!reason.isBlank() && !(reason.contains("charge") || reason.contains("lading"))) {
            return MUTED;
        }
        int charge = source().map(KineticWaypointBlockEntity::getRoundedTransitCharge).orElse(0);
        return charge < row.cost() ? COPPER_LIGHT : BRASS_LIGHT;
    }

    private Component waypointIconTooltip(DestinationView row) {
        String reason = row.unavailableReason().toLowerCase(Locale.ROOT);
        if (reason.contains("missing") || reason.contains("ontbreekt") || reason.contains("safe arrival")) {
            return Component.translatable("screen.create_kinetic_waypoints.tooltip.icon.missing");
        }
        if (reason.contains("permission") || reason.contains("toegang")) {
            return Component.translatable("screen.create_kinetic_waypoints.tooltip.icon.locked");
        }
        if (row.distance() < 0) {
            return Component.translatable("screen.create_kinetic_waypoints.tooltip.icon.cross_dimension");
        }
        return Component.translatable("block.create_kinetic_waypoints.kinetic_waypoint");
    }

    private List<Component> sourceTooltip(String rawName, String sourceLine) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.literal(sourceLine));
        source().ifPresent(source -> {
            BlockPos pos = source.getBlockPos();
            lines.add(Component.literal("Position: " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ()));
        });
        if (lines.size() == 1) {
            addDefaultPositionLine(lines, rawName);
        }
        return lines;
    }

    private List<Component> rowTooltip(DestinationView row, String displayName) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.literal(displayName));
        lines.add(Component.literal(readableDimension(row.dimension()) + " \u2022 " + formatDistance(row.distance())));
        addDefaultPositionLine(lines, row.name());
        return lines;
    }

    private void addDefaultPositionLine(List<Component> lines, String rawName) {
        if (rawName == null) {
            return;
        }
        Matcher matcher = DEFAULT_WAYPOINT_NAME.matcher(rawName.trim());
        if (matcher.matches()) {
            lines.add(Component.literal("Position: " + matcher.group(1) + ", " + matcher.group(2)));
        }
    }

    private void drawChargeBar(GuiGraphics graphics, int x, int y, int width, int height, int charge, int maxCharge) {
        graphics.fill(x - 1, y - 1, x + width + 1, y + height + 1, 0xff151512);
        graphics.fill(x, y, x + width, y + height, 0xff1f201d);
        int fill = Mth.clamp((int) ((width - 2) * (charge / (float) Math.max(1, maxCharge))), 0, width - 2);
        graphics.fill(x + 1, y + 1, x + 1 + fill, y + height - 1, BRASS_MID);
        if (fill > 4) {
            graphics.fill(x + 2, y + 1, x + fill, y + 2, BRASS_LIGHT);
            graphics.fill(x + 2, y + height - 2, x + fill, y + height - 1, COPPER);
        }
        if (fill >= width - 3) {
            graphics.fill(x + width - 3, y, x + width - 1, y + height, TEAL_LIGHT);
        }
    }

    private void drawRouteCartridge(GuiGraphics graphics, int x, int y, int width, int height, boolean hovered) {
        graphics.fill(x, y, x + width, y + height, 0xff181915);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, hovered ? DARK_3 : DARK_2);
        graphics.fill(x + 2, y + 2, x + width - 2, y + 3, hovered ? MEDIUM : 0xff3c3d37);
        graphics.fill(x + 2, y + height - 2, x + width - 2, y + height - 1, BRASS_DARK);
        graphics.fill(x + 4, y + 5, x + 6, y + 7, COPPER);
        graphics.fill(x + 4, y + height - 7, x + 6, y + height - 5, COPPER);
        if (hovered) {
            graphics.fill(x + 1, y + height - 3, x + width - 1, y + height - 2, TEAL);
        }
    }

    private void drawDarkPlate(GuiGraphics graphics, int x, int y, int width, int height, boolean brassTop) {
        graphics.fill(x, y, x + width, y + height, 0xff151512);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, brassTop ? 0xff4b3821 : DARK_3);
        graphics.fill(x + 2, y + 2, x + width - 2, y + height - 2, DARK_2);
        graphics.fill(x + 2, y + 2, x + width - 2, y + 3, brassTop ? BRASS : MEDIUM);
        graphics.fill(x + 2, y + height - 2, x + width - 2, y + height - 1, 0xff1f201d);
    }

    private void drawDarkPanel(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + height, 0xff151512);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, 0xff1f201d);
        graphics.fill(x + 2, y + 2, x + width - 2, y + height - 2, DARK);
    }

    private void drawSearchField(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.fill(x, y, x + width, y + height, 0xff151512);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, DARK_3);
        graphics.fill(x + 2, y + 2, x + width - 2, y + 3, MEDIUM);
        graphics.fill(x + 2, y + height - 2, x + width - 2, y + height - 1, 0xff1f201d);
        if (search != null && search.isFocused()) {
            graphics.fill(x + 1, y + height - 2, x + width - 1, y + height - 1, BRASS_LIGHT);
        }
    }

    private void drawTab(GuiGraphics graphics, int x, int y, int width, boolean selected, boolean hovered,
                         Component label) {
        graphics.fill(x, y, x + width, y + FILTER_HEIGHT, 0xff151512);
        if (selected) {
            graphics.fill(x + 1, y + 1, x + width - 1, y + FILTER_HEIGHT - 1, 0xff8d652c);
            graphics.fill(x + 2, y + 1, x + width - 2, y + 2, BRASS_MID);
            graphics.fill(x + 2, y + 2, x + width - 2, y + 3, 0xffa97833);
            graphics.fill(x + 5, y + FILTER_HEIGHT + 1, x + width - 5, y + FILTER_HEIGHT + 3, TEAL);
            graphics.drawCenteredString(font, ellipsize(label.getString(), width - 4), x + width / 2, y + 4, DARK_TEXT);
        } else {
            graphics.fill(x + 1, y + 1, x + width - 1, y + FILTER_HEIGHT - 1, hovered ? MEDIUM : DARK_3);
            graphics.fill(x + 2, y + FILTER_HEIGHT - 2, x + width - 2, y + FILTER_HEIGHT - 1, 0xff1f201d);
            graphics.drawCenteredString(font, ellipsize(label.getString(), width - 4), x + width / 2, y + 4, TEXT);
        }
    }

    private void drawDropdownTab(GuiGraphics graphics, int x, int y, int width, boolean selected, boolean hovered,
                                 Component label) {
        graphics.fill(x, y, x + width, y + FILTER_HEIGHT, 0xff151512);
        graphics.fill(x + 1, y + 1, x + width - 1, y + FILTER_HEIGHT - 1,
                selected ? 0xff8d652c : (hovered ? MEDIUM : DARK_3));
        if (selected) {
            graphics.fill(x + 2, y + 1, x + width - 2, y + 2, BRASS_MID);
        }
        graphics.drawCenteredString(font, ellipsize(label.getString(), width - 4), x + width / 2, y + 4,
                selected ? DARK_TEXT : TEXT);
    }

    private void drawSortDropdown(GuiGraphics graphics, int x, int y, int width, int height, boolean hovered,
                                  Component label) {
        drawMechanicalButton(graphics, x, y, width, height, true, hovered);
        graphics.fill(x + width - 14, y + 3, x + width - 13, y + height - 3, BRASS_DARK);
        graphics.drawCenteredString(font, ellipsize(label.getString(), width - 18), x + (width - 14) / 2, y + 5, TEXT);
        graphics.blit(WIDGETS, x + width - 11, y + 6, 112, 0, 7, 5, 256, 256);
    }

    private void drawTravelButton(GuiGraphics graphics, int x, int y, boolean active, boolean hovered) {
        drawMechanicalButton(graphics, x, y, TRAVEL_WIDTH, TRAVEL_HEIGHT, active, hovered);
        graphics.blit(WIDGETS, x + 11, y + 5, active ? 120 : 132, 0, 9, 7, 256, 256);
    }

    private void drawCloseButton(GuiGraphics graphics, int x, int y, boolean hovered) {
        drawMechanicalButton(graphics, x, y, CLOSE_BUTTON_SIZE, CLOSE_BUTTON_SIZE, true, hovered);
        graphics.blit(WIDGETS, x + 4, y + 4, 144, 0, 6, 6, 256, 256);
    }

    private void drawMechanicalButton(GuiGraphics graphics, int x, int y, int width, int height, boolean active,
                                      boolean hovered) {
        graphics.fill(x, y, x + width, y + height, 0xff151512);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, active ? BRASS : 0xff51493b);
        graphics.fill(x + 2, y + 2, x + width - 2, y + height - 2, active ? (hovered ? MEDIUM : DARK_3) : 0xff30312d);
        if (active && hovered) {
            graphics.fill(x + 2, y + height - 3, x + width - 2, y + height - 2, TEAL);
        }
    }

    private void drawFavoriteButton(GuiGraphics graphics, int x, int y, boolean favorite, boolean hovered) {
        if (hovered) {
            drawMechanicalButton(graphics, x, y, 14, 14, true, hovered);
        }
        graphics.blit(WIDGETS, x + 1, y + 1, favorite ? 48 : 32, 0, 12, 12, 256, 256);
    }

    private void drawNetworkEtching(GuiGraphics graphics, int x, int y, int width) {
        if (width < 20) {
            return;
        }
        int mid = y + 4;
        graphics.fill(x, mid, x + width, mid + 1, 0xff242520);
        graphics.fill(x + 8, mid - 3, x + 9, mid + 4, 0xff242520);
        graphics.fill(x + width - 10, mid - 2, x + width - 9, mid + 5, 0xff242520);
        graphics.fill(x + 6, mid - 4, x + 11, mid - 3, 0xff3c3d37);
        graphics.fill(x + width - 12, mid + 5, x + width - 7, mid + 6, 0xff3c3d37);
        graphics.fill(x + width / 2 - 1, mid - 1, x + width / 2 + 2, mid + 2, 0xff6f491b);
        graphics.fill(x + width / 2, mid, x + width / 2 + 1, mid + 1, TEAL);
    }

    private void drawIconButton(GuiGraphics graphics, int x, int y, int size, boolean hovered, boolean active) {
        drawMechanicalButton(graphics, x, y, size, size, active, hovered);
    }

    private void drawCornerBolt(GuiGraphics graphics, int x, int y) {
        graphics.fill(x, y, x + 7, y + 7, 0xff4d2619);
        graphics.fill(x + 2, y + 2, x + 5, y + 5, COPPER_LIGHT);
    }

    private void renderWaypointIcon(GuiGraphics graphics, DestinationView row, int x, int y) {
        int u = 0;
        if (row != null) {
            String reason = row.unavailableReason().toLowerCase(Locale.ROOT);
            if (reason.contains("missing") || reason.contains("ontbreekt") || reason.contains("safe arrival")) {
                u = 72;
            } else if (reason.contains("permission") || reason.contains("toegang")) {
                u = 90;
            } else if (row.distance() < 0) {
                u = 18;
            } else if (row.favorite()) {
                u = 36;
            } else if (row.visibility() == WaypointVisibility.SHARED || row.visibility() == WaypointVisibility.GLOBAL) {
                u = 54;
            }
        }
        graphics.blit(WIDGETS, x, y, u, 20, 14, 14, 256, 256);
    }

    private void drawSearchIcon(GuiGraphics graphics, int x, int y) {
        graphics.blit(WIDGETS, x, y, 0, 0, 12, 12, 256, 256);
    }

    private void renderCog(GuiGraphics graphics, int x, int y) {
        renderCreateItem(graphics, createItemStack(CREATE_COGWHEEL), x, y, 1.0f);
    }

    private void renderCreateItem(GuiGraphics graphics, ItemStack stack, int x, int y, float scale) {
        if (stack.isEmpty()) {
            return;
        }
        graphics.pose().pushPose();
        graphics.pose().translate(x + 8, y + 8, 0);
        graphics.pose().scale(scale, scale, 1.0f);
        graphics.renderItem(stack, -8, -8);
        graphics.pose().popPose();
    }

    private ItemStack createItemStack(ResourceLocation id) {
        Item item = BuiltInRegistries.ITEM.get(id);
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }

    private void tileCreateTexture(GuiGraphics graphics, ResourceLocation texture, int x, int y, int width, int height) {
        for (int tx = x; tx < x + width; tx += 16) {
            for (int ty = y; ty < y + height; ty += 16) {
                int copyW = Math.min(16, x + width - tx);
                int copyH = Math.min(16, y + height - ty);
                graphics.blit(texture, tx, ty, 0, 0, copyW, copyH, 16, 16);
            }
        }
    }

    private int filterMoreX() {
        int x = FILTER_X;
        for (TabButton tab : PRIMARY_FILTERS) {
            x += tab.width + 4;
        }
        return x;
    }

    private boolean inside(double mouseX, double mouseY, int x, int y, int w, int h) {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }

    private record TabButton(String id, int width) {
    }

    private enum SortMode {
        NAME,
        DISTANCE,
        DIMENSION,
        RECENT;

        Component label() {
            return Component.translatable("screen.create_kinetic_waypoints.sort.short." + name().toLowerCase(Locale.ROOT));
        }

        SortMode next() {
            return values()[(ordinal() + 1) % values().length];
        }

        Comparator<DestinationView> comparator() {
            return switch (this) {
                case NAME -> Comparator.comparing(row -> row.name().toLowerCase(Locale.ROOT));
                case DISTANCE -> Comparator.<DestinationView>comparingInt(row -> row.distance() < 0 ? Integer.MAX_VALUE : row.distance())
                        .thenComparing(row -> row.name().toLowerCase(Locale.ROOT));
                case DIMENSION -> Comparator.comparing(DestinationView::dimension)
                        .thenComparing(row -> row.name().toLowerCase(Locale.ROOT));
                case RECENT -> (first, second) -> 0;
            };
        }
    }
}
