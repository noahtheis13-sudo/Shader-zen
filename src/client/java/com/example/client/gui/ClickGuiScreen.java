package com.example.client.gui;

import com.example.client.module.Category;
import com.example.client.module.Module;
import com.example.client.module.ModuleRegistry;
import com.example.client.module.Setting;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Util;

public final class ClickGuiScreen extends Screen {
	private enum Filter {
		ALL("Alle"),
		ENABLED("Aktiv"),
		DISABLED("Inaktiv");

		private final String label;

		Filter(String label) {
			this.label = label;
		}
	}

	private record HitRegion(String id, int x, int y, int width, int height) {
		private boolean contains(double mouseX, double mouseY) {
			return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
		}
	}

	private final ModuleRegistry registry;
	private final Screen parent;
	private final List<HitRegion> hitRegions = new ArrayList<>();
	private final Map<String, Float> animations = new HashMap<>();
	private Category category = Category.ALL;
	private Filter filter = Filter.ALL;
	private String search = "";
	private boolean searchFocused;
	private boolean suppressSearchChar;
	private Module selectedModule;
	private String draggingSlider;
	private boolean draggingWindow;
	private boolean listeningForKey;
	private boolean dirty;
	private double windowOffsetX;
	private double windowOffsetY;
	private double windowGrabX;
	private double windowGrabY;
	private int panelX;
	private int panelY;
	private int panelWidth;
	private int panelHeight;
	private int sidebarWidth;
	private int contentX;
	private int contentY;
	private int contentWidth;
	private int contentHeight;
	private int contentBottom;
	private int contentPadding;
	private int headerHeight;
	private int filterHeight;
	private int footerHeight;
	private boolean denseLayout;
	private boolean tinyLayout;
	private int footerY;
	private int scrollOffset;
	private int maxScroll;
	private int currentMouseX;
	private int currentMouseY;
	private float frameStep;
	private float contentAnimation = 1;
	private float openAnimation;
	private long lastFrame = Util.getMillis();
	private String toast = "";
	private int toastColor = Theme.ACCENT;
	private long toastTime;

	public ClickGuiScreen(ModuleRegistry registry, Screen parent) {
		super(Component.literal("ShaderZen Click GUI"));
		this.registry = registry;
		this.parent = parent;
	}

	@Override
	protected void init() {
		hitRegions.clear();
		updateLayout();
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		graphics.fillGradient(0, 0, width, height, 0xD805070D, 0xE00D1424);
		for (int x = 0; x < width; x += 40) {
			graphics.fill(x, 0, x + 1, height, 0x05FFFFFF);
		}
		for (int y = 0; y < height; y += 40) {
			graphics.fill(0, y, width, y + 1, 0x04FFFFFF);
		}
		GuiRenderer.circle(graphics, -150, -180, 420, Theme.alpha(Theme.ACCENT, 9));
		GuiRenderer.circle(graphics, width - 190, height - 250, 460, Theme.alpha(Theme.CYAN, 7));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		long now = Util.getMillis();
		frameStep = Math.min(0.05F, (now - lastFrame) / 1000.0F) * 12.0F;
		lastFrame = now;
		currentMouseX = mouseX;
		currentMouseY = mouseY;
		openAnimation = animate("open", 1);
		contentAnimation = animate("content", 1);
		updateLayout();
		scrollOffset = clamp(scrollOffset, 0, maxScroll);
		hitRegions.clear();
		addHit("window_drag", panelX, panelY, panelWidth, 58);
		drawWindow(graphics);
		drawSidebar(graphics);
		drawHeader(graphics);
		if (selectedModule == null) {
			drawModuleGrid(graphics);
		} else {
			drawModuleDetails(graphics);
		}
		drawFooter(graphics);
		drawToast(graphics, now);
	}

	private void drawWindow(GuiGraphicsExtractor graphics) {
		for (int layer = 7; layer >= 1; layer--) {
			GuiRenderer.roundedRect(graphics, panelX - layer, panelY - layer + 5, panelWidth + layer * 2,
				panelHeight + layer * 2, 14 + layer, Theme.alpha(0xFF000000, 12 + layer * 3));
		}
		GuiRenderer.panel(graphics, panelX, panelY, panelWidth, panelHeight, 14, Theme.PANEL, Theme.BORDER);
		int accentWidth = Math.round((panelWidth - 28) * openAnimation);
		GuiRenderer.roundedRect(graphics, panelX + 14, panelY, accentWidth, 2, 1, Theme.ACCENT);
		if (accentWidth > panelWidth / 2) {
			GuiRenderer.roundedRect(graphics, panelX + 14 + panelWidth / 2, panelY,
				accentWidth - panelWidth / 2, 2, 1, Theme.CYAN);
		}
	}

	private void drawSidebar(GuiGraphicsExtractor graphics) {
		boolean compact = sidebarWidth < 100;
		GuiRenderer.roundedRect(graphics, panelX + 1, panelY + 1, sidebarWidth, panelHeight - 2, 13, Theme.SIDEBAR);
		graphics.fill(panelX + sidebarWidth - 16, panelY + 1, panelX + sidebarWidth, panelY + panelHeight - 1,
			Theme.SIDEBAR);
		graphics.fill(panelX + sidebarWidth, panelY + 12, panelX + sidebarWidth + 1, panelY + panelHeight - 12,
			Theme.BORDER_SOFT);

		int logoSize = tinyLayout ? 28 : 32;
		int logoX = compact ? panelX + (sidebarWidth - logoSize) / 2 : panelX + 18;
		GuiIcons.logo(graphics, logoX, panelY + (tinyLayout ? 7 : 17), logoSize);
		if (!compact) {
			int brandX = panelX + 60;
			GuiRenderer.text(graphics, font, "SHADER", brandX, panelY + 20, Theme.TEXT);
			GuiRenderer.text(graphics, font, "ZEN", brandX + font.width("SHADER "), panelY + 20, Theme.ACCENT_BRIGHT);
			if (panelHeight > 390) {
				GuiRenderer.text(graphics, font, "CLIENT COLLECTION", brandX, panelY + 35, Theme.FAINT);
			}
			if (!denseLayout) {
				GuiRenderer.text(graphics, font, "WORKSPACE", panelX + 18, panelY + 61, Theme.FAINT);
			}
		}

		int navigationY = panelY + (tinyLayout ? 40 : compact ? 64 : 76);
		int buttonHeight = tinyLayout ? 22 : Math.max(22, Math.min(36, (panelHeight - 170) / Category.values().length));
		int gap = tinyLayout ? 1 : panelHeight < 420 ? 2 : 4;
		for (Category entry : Category.values()) {
			String id = "category:" + entry.name();
			int x = panelX + 8;
			int width = sidebarWidth - 16;
			float hover = hover(id, x, navigationY, width, buttonHeight);
			boolean selected = category == entry;
			if (selected || hover > 0.01F) {
				int fill = Theme.mix(Theme.SIDEBAR, Theme.CARD_HOVER, Math.max(hover * 0.65F, selected ? 0.8F : 0));
				GuiRenderer.roundedRect(graphics, x, navigationY, width, buttonHeight, 7, fill);
			}
			if (selected) {
				GuiRenderer.roundedRect(graphics, x, navigationY + 7, 3, buttonHeight - 14, 2, entry.color());
			}
			int iconSize = buttonHeight >= 30 ? 16 : 14;
			int iconX = compact ? x + (width - iconSize) / 2 : x + 11;
			GuiIcons.draw(graphics, icon(entry), iconX, navigationY + (buttonHeight - iconSize) / 2, iconSize,
				selected ? entry.color() : Theme.mix(Theme.MUTED, Theme.TEXT_SOFT, hover));
			if (!compact) {
				GuiRenderer.text(graphics, font, entry.label(), x + 36, navigationY + (buttonHeight - 9) / 2,
					selected ? Theme.TEXT : Theme.mix(Theme.MUTED, Theme.TEXT_SOFT, hover));
				String count = Integer.toString(categoryCount(entry));
				GuiRenderer.rightText(graphics, font, count, x + width - 10,
					navigationY + (buttonHeight - 9) / 2, selected ? entry.color() : Theme.FAINT);
			} else if (hover > 0.5F) {
				graphics.setTooltipForNextFrame(Component.literal(entry.label()), currentMouseX, currentMouseY);
			}
			addHit(id, x, navigationY, width, buttonHeight);
			navigationY += buttonHeight + gap;
		}

		if (panelHeight >= 320) {
			int profileY = panelY + panelHeight - 58;
			int x = panelX + 10;
			int width = sidebarWidth - 20;
			GuiRenderer.panel(graphics, x, profileY, width, 42, 8, Theme.alpha(Theme.CARD, 180), Theme.BORDER_SOFT);
			GuiRenderer.circle(graphics, x + 12, profileY + 17, 6, Theme.GREEN);
			if (!compact) {
				GuiRenderer.text(graphics, font, "LOKALES PROFIL", x + 26, profileY + 9, Theme.TEXT_SOFT);
				GuiRenderer.text(graphics, font, "System bereit", x + 26, profileY + 23, Theme.MUTED);
			}
		}
	}

	private void drawHeader(GuiGraphicsExtractor graphics) {
		int closeX = panelX + panelWidth - 34;
		int titleX = contentX + contentPadding;
		int titleWidth = contentWidth - contentPadding * 2 - 42;
		boolean stackedSearch = headerHeight > 68;
		int searchHeight = tinyLayout ? 28 : denseLayout ? 32 : 34;
		int searchY = panelY + (stackedSearch ? 61 : tinyLayout ? 7 : denseLayout ? 10 : 17);
		int closeY = searchY + (searchHeight - 22) / 2;
		int searchWidth;
		if (stackedSearch) {
			searchWidth = contentWidth - contentPadding * 2;
		} else if (denseLayout) {
			searchWidth = Math.min(tinyLayout ? 160 : 190, Math.max(112, contentWidth - (tinyLayout ? 180 : 220)));
		} else {
			searchWidth = Math.min(224, contentWidth - 270);
		}
		int searchX = stackedSearch ? titleX : closeX - 10 - searchWidth;
		if (!stackedSearch) {
			titleWidth = Math.max(50, searchX - titleX - 12);
		}
		String title = selectedModule == null ? category.label() : tinyLayout ? selectedModule.name() : "Modul-Konfiguration";
		int titleY = panelY + (denseLayout ? 8 : 17);
		GuiRenderer.text(graphics, font, GuiRenderer.ellipsize(font, title, titleWidth), titleX, titleY, Theme.TEXT);
		if (!tinyLayout) {
			String subtitle;
			if (selectedModule == null) {
				subtitle = filteredModules().size() + " Module · " + registry.activeCount() + " insgesamt aktiv";
			} else {
				subtitle = selectedModule.category().label() + "  /  " + selectedModule.name();
			}
			GuiRenderer.text(graphics, font, GuiRenderer.ellipsize(font, subtitle, titleWidth), titleX,
				panelY + (denseLayout ? 27 : 36), Theme.MUTED);
		}

		String searchId = "search";
		float searchHover = hover(searchId, searchX, searchY, searchWidth, searchHeight);
		GuiRenderer.panel(graphics, searchX, searchY, searchWidth, searchHeight, 8,
			Theme.mix(0xFF0A101B, Theme.CARD_HOVER, searchHover * 0.35F),
			searchFocused ? Theme.ACCENT : Theme.mix(Theme.BORDER_SOFT, Theme.BORDER, searchHover));
		int searchIconSize = tinyLayout ? 14 : 16;
		GuiIcons.draw(graphics, GuiIcons.Icon.SEARCH, searchX + 8, searchY + (searchHeight - searchIconSize) / 2,
			searchIconSize, searchFocused ? Theme.ACCENT_BRIGHT : Theme.MUTED);
		int textX = searchX + (tinyLayout ? 27 : 33);
		int textWidth = searchWidth - (tinyLayout ? 38 : 48);
		int textY = searchY + (searchHeight - 9) / 2;
		if (search.isEmpty() && !searchFocused) {
			GuiRenderer.text(graphics, font, GuiRenderer.ellipsize(font, "Module durchsuchen …", textWidth), textX,
				textY, Theme.FAINT);
		} else {
			String shown = GuiRenderer.ellipsize(font, search, textWidth);
			GuiRenderer.text(graphics, font, shown, textX, textY, Theme.TEXT_SOFT);
			if (searchFocused && Util.getMillis() % 1000 < 500) {
				int cursorX = textX + font.width(shown) + 1;
				graphics.fill(cursorX, searchY + 7, cursorX + 1, searchY + searchHeight - 7, Theme.ACCENT_BRIGHT);
			}
		}
		if (!searchFocused && search.isEmpty() && searchWidth > 170) {
			int keyY = searchY + (searchHeight - 18) / 2;
			GuiRenderer.panel(graphics, searchX + searchWidth - 24, keyY, 16, 18, 4, Theme.CARD, Theme.BORDER_SOFT);
			GuiRenderer.centerText(graphics, font, "/", searchX + searchWidth - 16, keyY + 5, Theme.FAINT);
		}
		addHit(searchId, searchX, searchY, searchWidth, searchHeight);

		float closeHover = hover("close", closeX, closeY, 22, 22);
		if (closeHover > 0.01F) {
			GuiRenderer.roundedRect(graphics, closeX, closeY, 22, 22, 6,
				Theme.mix(Theme.PANEL, Theme.RED, closeHover * 0.18F));
		}
		GuiIcons.draw(graphics, GuiIcons.Icon.CLOSE, closeX + 4, closeY + 4, 14,
			Theme.mix(Theme.MUTED, Theme.RED, closeHover));
		addHit("close", closeX, closeY, 22, 22);
		graphics.fill(contentX, panelY + headerHeight, panelX + panelWidth - 1, panelY + headerHeight + 1,
			Theme.BORDER_SOFT);
	}

	private void drawModuleGrid(GuiGraphicsExtractor graphics) {
		int filterY = panelY + headerHeight;
		int x = contentX + contentPadding;
		int chipHeight = denseLayout ? 24 : 26;
		int chipY = filterY + (filterHeight - chipHeight) / 2;
		for (Filter entry : Filter.values()) {
			String id = "filter:" + entry.name();
			int chipWidth = font.width(entry.label) + (denseLayout ? 18 : 24);
			float hover = hover(id, x, chipY, chipWidth, chipHeight);
			boolean selected = filter == entry;
			GuiRenderer.panel(graphics, x, chipY, chipWidth, chipHeight, 7,
				selected ? Theme.mix(Theme.CARD, Theme.ACCENT, 0.16F) : Theme.mix(Theme.PANEL, Theme.CARD_HOVER, hover),
				selected ? Theme.alpha(Theme.ACCENT, 150) : Theme.BORDER_SOFT);
			GuiRenderer.centerText(graphics, font, entry.label, x + chipWidth / 2, chipY + (chipHeight - 9) / 2,
				selected ? Theme.ACCENT_BRIGHT : Theme.mix(Theme.MUTED, Theme.TEXT_SOFT, hover));
			addHit(id, x, chipY, chipWidth, chipHeight);
			x += chipWidth + (denseLayout ? 6 : 8);
		}
		GuiIcons.draw(graphics, GuiIcons.Icon.FILTER, panelX + panelWidth - 28, chipY + (chipHeight - 16) / 2, 16,
			Theme.FAINT);

		List<Module> modules = filteredModules();
		int gridX = contentX + contentPadding;
		int gridWidth = contentWidth - contentPadding * 2;
		int columns = tinyLayout ? 1 : denseLayout ? gridWidth >= 360 ? 2 : 1 : gridWidth >= 560 ? 3 : gridWidth >= 390 ? 2 : 1;
		int gap = denseLayout ? 6 : 12;
		int cardWidth = (gridWidth - gap * (columns - 1)) / columns;
		int cardHeight = tinyLayout ? 56 : denseLayout ? 92 : columns == 3 ? 132 : 124;
		int rows = (modules.size() + columns - 1) / columns;
		int totalHeight = rows == 0 ? 0 : rows * cardHeight + (rows - 1) * gap;
		maxScroll = Math.max(0, totalHeight - contentHeight);
		scrollOffset = clamp(scrollOffset, 0, maxScroll);

		if (modules.isEmpty()) {
			drawEmptyState(graphics, gridX, gridWidth);
			return;
		}

		graphics.enableScissor(gridX, contentY, gridX + gridWidth, contentBottom);
		for (int index = 0; index < modules.size(); index++) {
			int column = index % columns;
			int row = index / columns;
			int cardX = gridX + column * (cardWidth + gap);
			int cardY = contentY + row * (cardHeight + gap) - scrollOffset + Math.round((1 - contentAnimation) * 8);
			if (cardY + cardHeight < contentY || cardY > contentBottom) {
				continue;
			}
			drawModuleCard(graphics, modules.get(index), cardX, cardY, cardWidth, cardHeight);
		}
		graphics.disableScissor();
		drawScrollbar(graphics, totalHeight, contentY, contentHeight);
	}

	private void drawModuleCard(GuiGraphicsExtractor graphics, Module module, int x, int y, int width, int height) {
		if (height < 100) {
			drawDenseModuleCard(graphics, module, x, y, width, height);
			return;
		}
		String id = "module:" + module.id();
		float hover = hover(id, x, y, width, height);
		float enabled = animate("toggle:" + module.id(), module.enabled() ? 1 : 0);
		y -= Math.round(hover * 2);
		int fill = Theme.mix(Theme.CARD, Theme.CARD_HOVER, hover);
		fill = Theme.mix(fill, Theme.CARD_ACTIVE, enabled * 0.75F);
		int border = Theme.mix(Theme.BORDER_SOFT, module.category().color(),
			Math.max(hover * 0.42F, enabled * 0.55F));
		GuiRenderer.panel(graphics, x, y, width, height, 10, fill, border);
		if (enabled > 0.01F) {
			GuiRenderer.roundedRect(graphics, x, y + 13, 3, height - 26, 2,
				Theme.alpha(module.category().color(), Math.round(220 * enabled)));
		}
		addClippedHit(id, x, y, width, height, contentX, contentY, contentWidth, contentHeight);

		int iconBoxX = x + 13;
		int iconBoxY = y + 13;
		GuiRenderer.panel(graphics, iconBoxX, iconBoxY, 34, 34, 8,
			Theme.mix(Theme.PANEL, module.category().color(), 0.08F + enabled * 0.08F),
			Theme.alpha(module.category().color(), Math.round(45 + enabled * 80)));
		GuiIcons.draw(graphics, icon(module.category()), iconBoxX + 9, iconBoxY + 9, 16,
			Theme.mix(Theme.MUTED, module.category().color(), Math.max(hover, enabled)));
		int nameX = x + 57;
		int nameWidth = width - 57 - 48;
		GuiRenderer.text(graphics, font, GuiRenderer.ellipsize(font, module.name(), nameWidth), nameX, y + 16,
			Theme.mix(Theme.TEXT_SOFT, Theme.TEXT, Math.max(hover, enabled)));
		GuiRenderer.text(graphics, font, module.enabled() ? "AKTIV" : "BEREIT", nameX, y + 31,
			module.enabled() ? module.category().color() : Theme.FAINT);

		String toggleId = "toggle:" + module.id();
		GuiRenderer.toggle(graphics, x + width - 45, y + 17, enabled, module.category().color());
		addClippedHit(toggleId, x + width - 49, y + 12, 40, 26, contentX, contentY, contentWidth, contentHeight);

		List<FormattedCharSequence> description = font.split(Component.literal(module.description()), width - 26);
		for (int line = 0; line < Math.min(2, description.size()); line++) {
			graphics.text(font, description.get(line), x + 13, y + 57 + line * 11,
				Theme.mix(Theme.MUTED, Theme.TEXT_SOFT, hover * 0.55F), false);
		}

		int bottomY = y + height - 19;
		GuiRenderer.circle(graphics, x + 13, bottomY + 3, 5, module.category().color());
		GuiRenderer.text(graphics, font, module.category().label(), x + 23, bottomY, Theme.MUTED);
		String settingsId = "settings:" + module.id();
		int settingsX = x + width - 31;
		int settingsY = y + height - 31;
		float settingsHover = hover(settingsId, settingsX, settingsY, 24, 24);
		if (settingsHover > 0.01F) {
			GuiRenderer.roundedRect(graphics, settingsX, settingsY, 24, 24, 6,
				Theme.alpha(module.category().color(), Math.round(35 * settingsHover)));
		}
		GuiIcons.draw(graphics, GuiIcons.Icon.SETTINGS, settingsX + 4, settingsY + 4, 16,
			Theme.mix(Theme.FAINT, module.category().color(), settingsHover));
		addClippedHit(settingsId, settingsX, settingsY, 24, 24, contentX, contentY, contentWidth, contentHeight);
	}

	private void drawDenseModuleCard(GuiGraphicsExtractor graphics, Module module, int x, int y, int width, int height) {
		boolean tiny = height < 70;
		String id = "module:" + module.id();
		float hover = hover(id, x, y, width, height);
		float enabled = animate("toggle:" + module.id(), module.enabled() ? 1 : 0);
		y -= Math.round(hover);
		int fill = Theme.mix(Theme.CARD, Theme.CARD_HOVER, hover);
		fill = Theme.mix(fill, Theme.CARD_ACTIVE, enabled * 0.75F);
		int border = Theme.mix(Theme.BORDER_SOFT, module.category().color(), Math.max(hover * 0.42F, enabled * 0.55F));
		GuiRenderer.panel(graphics, x, y, width, height, 8, fill, border);
		if (enabled > 0.01F) {
			GuiRenderer.roundedRect(graphics, x, y + 8, 3, height - 16, 2,
				Theme.alpha(module.category().color(), Math.round(220 * enabled)));
		}
		addClippedHit(id, x, y, width, height, contentX, contentY, contentWidth, contentHeight);

		int boxSize = tiny ? 28 : 30;
		int boxX = x + 10;
		int boxY = y + (tiny ? (height - boxSize) / 2 : 12);
		GuiRenderer.panel(graphics, boxX, boxY, boxSize, boxSize, 7,
			Theme.mix(Theme.PANEL, module.category().color(), 0.08F + enabled * 0.08F),
			Theme.alpha(module.category().color(), Math.round(45 + enabled * 80)));
		GuiIcons.draw(graphics, icon(module.category()), boxX + (boxSize - 16) / 2, boxY + (boxSize - 16) / 2, 16,
			Theme.mix(Theme.MUTED, module.category().color(), Math.max(hover, enabled)));
		int nameX = x + (tiny ? 48 : 52);
		int nameWidth = width - (tiny ? 48 : 52) - 46;
		GuiRenderer.text(graphics, font, GuiRenderer.ellipsize(font, module.name(), nameWidth), nameX, y + (tiny ? 8 : 12),
			Theme.mix(Theme.TEXT_SOFT, Theme.TEXT, Math.max(hover, enabled)));
		if (!tiny) {
			GuiRenderer.text(graphics, font, module.enabled() ? "AKTIV" : "BEREIT", nameX, y + 28,
				module.enabled() ? module.category().color() : Theme.FAINT);
		}

		String toggleId = "toggle:" + module.id();
		int toggleY = y + (tiny ? 8 : 12);
		GuiRenderer.toggle(graphics, x + width - 45, toggleY, enabled, module.category().color());
		addClippedHit(toggleId, x + width - 49, toggleY - 5, 40, 26, contentX, contentY, contentWidth, contentHeight);

		String description = GuiRenderer.ellipsize(font, module.description(), tiny ? width - 84 : width - 24);
		GuiRenderer.text(graphics, font, description, tiny ? nameX : x + 12, y + (tiny ? 27 : 52),
			Theme.mix(Theme.MUTED, Theme.TEXT_SOFT, hover * 0.55F));
		if (!tiny) {
			int bottomY = y + height - 18;
			GuiRenderer.circle(graphics, x + 12, bottomY + 3, 5, module.category().color());
			GuiRenderer.text(graphics, font, module.category().label(), x + 22, bottomY, Theme.MUTED);
		}

		String settingsId = "settings:" + module.id();
		int settingsSize = tiny ? 20 : 24;
		int settingsX = x + width - settingsSize - 7;
		int settingsY = y + height - settingsSize - 5;
		float settingsHover = hover(settingsId, settingsX, settingsY, settingsSize, settingsSize);
		GuiIcons.draw(graphics, GuiIcons.Icon.SETTINGS, settingsX + (settingsSize - 14) / 2,
			settingsY + (settingsSize - 14) / 2, 14, Theme.mix(Theme.FAINT, module.category().color(), settingsHover));
		addClippedHit(settingsId, settingsX, settingsY, settingsSize, settingsSize, contentX, contentY, contentWidth,
			contentHeight);
	}

	private void drawEmptyState(GuiGraphicsExtractor graphics, int x, int width) {
		maxScroll = 0;
		int centerX = x + width / 2;
		if (tinyLayout) {
			int top = contentY + 2;
			GuiRenderer.circle(graphics, centerX - 16, top, 32, Theme.alpha(Theme.ACCENT, 18));
			GuiIcons.draw(graphics, GuiIcons.Icon.SEARCH, centerX - 12, top + 4, 24, Theme.MUTED);
			GuiRenderer.centerText(graphics, font, "Keine Module gefunden", centerX, top + 38, Theme.TEXT_SOFT);
			GuiRenderer.centerText(graphics, font, "Suche oder Filter anpassen.", centerX, top + 52, Theme.MUTED);
			String id = "reset_filters";
			int buttonX = centerX - 75;
			int buttonY = top + 68;
			float hover = hover(id, buttonX, buttonY, 150, 26);
			GuiRenderer.panel(graphics, buttonX, buttonY, 150, 26, 7,
				Theme.mix(Theme.CARD, Theme.CARD_HOVER, hover), Theme.mix(Theme.BORDER, Theme.ACCENT, hover * 0.6F));
			GuiRenderer.centerText(graphics, font, "Filter zurücksetzen", centerX, buttonY + 9,
				Theme.mix(Theme.TEXT_SOFT, Theme.ACCENT_BRIGHT, hover));
			addHit(id, buttonX, buttonY, 150, 26);
			return;
		}
		int centerY = contentY + Math.max(70, contentHeight / 2 - 30);
		GuiRenderer.circle(graphics, centerX - 24, centerY - 24, 48, Theme.alpha(Theme.ACCENT, 18));
		GuiIcons.draw(graphics, GuiIcons.Icon.SEARCH, centerX - 16, centerY - 16, 32, Theme.MUTED);
		GuiRenderer.centerText(graphics, font, "Keine Module gefunden", centerX, centerY + 38, Theme.TEXT_SOFT);
		GuiRenderer.centerText(graphics, font, "Passe Suche oder Filter an.", centerX, centerY + 54, Theme.MUTED);
		String id = "reset_filters";
		int buttonWidth = 150;
		int buttonX = centerX - buttonWidth / 2;
		int buttonY = centerY + 76;
		float hover = hover(id, buttonX, buttonY, buttonWidth, 30);
		GuiRenderer.panel(graphics, buttonX, buttonY, buttonWidth, 30, 7,
			Theme.mix(Theme.CARD, Theme.CARD_HOVER, hover), Theme.mix(Theme.BORDER, Theme.ACCENT, hover * 0.6F));
		GuiRenderer.centerText(graphics, font, "Filter zurücksetzen", centerX, buttonY + 11,
			Theme.mix(Theme.TEXT_SOFT, Theme.ACCENT_BRIGHT, hover));
		addHit(id, buttonX, buttonY, buttonWidth, 30);
	}

	private void drawTinyModuleDetails(GuiGraphicsExtractor graphics) {
		Module module = selectedModule;
		int detailX = contentX + contentPadding;
		int detailWidth = contentWidth - contentPadding * 2;
		String backId = "back";
		float backHover = hover(backId, detailX, contentY, 74, 24);
		GuiIcons.draw(graphics, GuiIcons.Icon.CHEVRON_LEFT, detailX, contentY + 4, 16,
			Theme.mix(Theme.MUTED, Theme.ACCENT_BRIGHT, backHover));
		GuiRenderer.text(graphics, font, "Zurück", detailX + 19, contentY + 8,
			Theme.mix(Theme.MUTED, Theme.TEXT, backHover));
		addHit(backId, detailX, contentY, 74, 24);
		float enabled = animate("toggle:" + module.id(), module.enabled() ? 1 : 0);
		GuiRenderer.toggle(graphics, detailX + detailWidth - 32, contentY + 4, enabled, module.category().color());
		addHit("detail_toggle", detailX + detailWidth - 38, contentY, 40, 24);

		int viewportY = contentY + 30;
		int viewportHeight = contentBottom - viewportY;
		int settingsHeight = module.settings().stream().mapToInt(setting -> setting.type() == Setting.Type.SLIDER ? 56 : 46)
			.sum();
		int totalHeight = 20 + settingsHeight + 24 + 52 + 10 + 34;
		maxScroll = Math.max(0, totalHeight - viewportHeight);
		scrollOffset = clamp(scrollOffset, 0, maxScroll);
		graphics.enableScissor(detailX, viewportY, detailX + detailWidth, contentBottom);
		int y = viewportY - scrollOffset + Math.round((1 - contentAnimation) * 6);
		GuiRenderer.text(graphics, font, "EINSTELLUNGEN", detailX + 2, y + 2, Theme.FAINT);
		y += 20;
		for (Setting setting : module.settings()) {
			int rowHeight = setting.type() == Setting.Type.SLIDER ? 56 : 46;
			drawSetting(graphics, module, setting, detailX, y, detailWidth, rowHeight, viewportY, viewportHeight);
			y += rowHeight;
		}
		GuiRenderer.text(graphics, font, "STEUERUNG", detailX + 2, y + 2, Theme.FAINT);
		y += 24;
		String keyId = "keybind";
		float keyHover = hover(keyId, detailX, y, detailWidth, 52);
		GuiRenderer.panel(graphics, detailX, y, detailWidth, 52, 8,
			Theme.mix(Theme.CARD, Theme.CARD_HOVER, keyHover),
			listeningForKey ? Theme.ACCENT : Theme.mix(Theme.BORDER_SOFT, Theme.ACCENT, keyHover * 0.5F));
		GuiIcons.draw(graphics, GuiIcons.Icon.KEY, detailX + 12, y + 17, 18,
			listeningForKey ? Theme.ACCENT_BRIGHT : Theme.MUTED);
		GuiRenderer.text(graphics, font, "Tastenbelegung", detailX + 40, y + 10, Theme.TEXT_SOFT);
		GuiRenderer.text(graphics, font, listeningForKey ? "Taste drücken oder Entf" : "Globale Umschalttaste",
			detailX + 40, y + 27, Theme.MUTED);
		String keyLabel = listeningForKey ? "…" : module.keyLabel();
		int keyWidth = Math.max(64, font.width(keyLabel) + 20);
		GuiRenderer.panel(graphics, detailX + detailWidth - keyWidth - 10, y + 13, keyWidth, 26, 6,
			listeningForKey ? Theme.mix(Theme.CARD, Theme.ACCENT, 0.18F) : Theme.PANEL,
			listeningForKey ? Theme.ACCENT : Theme.BORDER);
		GuiRenderer.centerText(graphics, font, GuiRenderer.ellipsize(font, keyLabel, keyWidth - 10),
			detailX + detailWidth - keyWidth / 2 - 10, y + 22,
			listeningForKey ? Theme.ACCENT_BRIGHT : Theme.TEXT_SOFT);
		addClippedHit(keyId, detailX, y, detailWidth, 52, detailX, viewportY, detailWidth, viewportHeight);
		y += 62;
		String resetId = "reset_details";
		float resetHover = hover(resetId, detailX, y, detailWidth, 34);
		GuiRenderer.panel(graphics, detailX, y, detailWidth, 34, 7,
			Theme.mix(Theme.PANEL, Theme.CARD_HOVER, resetHover),
			Theme.mix(Theme.BORDER_SOFT, Theme.RED, resetHover * 0.45F));
		GuiRenderer.centerText(graphics, font, "Einstellungen zurücksetzen", detailX + detailWidth / 2, y + 13,
			Theme.mix(Theme.MUTED, Theme.TEXT_SOFT, resetHover));
		addClippedHit(resetId, detailX, y, detailWidth, 34, detailX, viewportY, detailWidth, viewportHeight);
		graphics.disableScissor();
		drawScrollbar(graphics, totalHeight, viewportY, viewportHeight);
	}

	private void drawModuleDetails(GuiGraphicsExtractor graphics) {
		if (tinyLayout) {
			drawTinyModuleDetails(graphics);
			return;
		}
		Module module = selectedModule;
		int detailX = contentX + contentPadding;
		int detailWidth = Math.min(560, contentWidth - contentPadding * 2);
		detailX = contentX + (contentWidth - detailWidth) / 2;
		String backId = "back";
		float backHover = hover(backId, detailX, contentY, 154, 26);
		GuiIcons.draw(graphics, GuiIcons.Icon.CHEVRON_LEFT, detailX, contentY + 5, 16,
			Theme.mix(Theme.MUTED, Theme.ACCENT_BRIGHT, backHover));
		GuiRenderer.text(graphics, font, "Zurück zur Übersicht", detailX + 20, contentY + 9,
			Theme.mix(Theme.MUTED, Theme.TEXT, backHover));
		addHit(backId, detailX, contentY, 154, 26);

		int viewportY = contentY + 36;
		int viewportHeight = contentBottom - viewportY;
		int headerHeight = 100;
		int settingsHeight = module.settings().stream().mapToInt(setting -> setting.type() == Setting.Type.SLIDER ? 68 : 56)
			.sum();
		int totalHeight = headerHeight + 30 + settingsHeight + 30 + 58 + 16 + 36;
		maxScroll = Math.max(0, totalHeight - viewportHeight);
		scrollOffset = clamp(scrollOffset, 0, maxScroll);
		graphics.enableScissor(detailX, viewportY, detailX + detailWidth, contentBottom);
		int y = viewportY - scrollOffset + Math.round((1 - contentAnimation) * 8);

		float enabled = animate("toggle:" + module.id(), module.enabled() ? 1 : 0);
		GuiRenderer.panel(graphics, detailX, y, detailWidth, 92, 10,
			Theme.mix(Theme.CARD, Theme.CARD_ACTIVE, enabled * 0.75F),
			Theme.mix(Theme.BORDER_SOFT, module.category().color(), enabled * 0.55F));
		GuiRenderer.panel(graphics, detailX + 14, y + 14, 42, 42, 10,
			Theme.mix(Theme.PANEL, module.category().color(), 0.12F),
			Theme.alpha(module.category().color(), 100));
		GuiIcons.draw(graphics, icon(module.category()), detailX + 27, y + 27, 16, module.category().color());
		GuiRenderer.text(graphics, font, module.name(), detailX + 68, y + 15, Theme.TEXT);
		GuiRenderer.text(graphics, font, module.category().label(), detailX + 68, y + 30, module.category().color());
		List<FormattedCharSequence> description = font.split(Component.literal(module.description()), detailWidth - 96);
		for (int line = 0; line < Math.min(2, description.size()); line++) {
			graphics.text(font, description.get(line), detailX + 14, y + 65 + line * 11, Theme.MUTED, false);
		}
		GuiRenderer.toggle(graphics, detailX + detailWidth - 46, y + 17, enabled, module.category().color());
		addClippedHit("detail_toggle", detailX + detailWidth - 50, y + 12, 42, 28, detailX, viewportY, detailWidth,
			viewportHeight);
		y += headerHeight;

		GuiRenderer.text(graphics, font, "EINSTELLUNGEN", detailX + 2, y + 8, Theme.FAINT);
		y += 30;
		for (Setting setting : module.settings()) {
			int rowHeight = setting.type() == Setting.Type.SLIDER ? 68 : 56;
			drawSetting(graphics, module, setting, detailX, y, detailWidth, rowHeight, viewportY, viewportHeight);
			y += rowHeight;
		}

		GuiRenderer.text(graphics, font, "STEUERUNG", detailX + 2, y + 8, Theme.FAINT);
		y += 30;
		String keyId = "keybind";
		float keyHover = hover(keyId, detailX, y, detailWidth, 52);
		GuiRenderer.panel(graphics, detailX, y, detailWidth, 52, 8,
			Theme.mix(Theme.CARD, Theme.CARD_HOVER, keyHover),
			listeningForKey ? Theme.ACCENT : Theme.mix(Theme.BORDER_SOFT, Theme.ACCENT, keyHover * 0.5F));
		GuiIcons.draw(graphics, GuiIcons.Icon.KEY, detailX + 13, y + 17, 18,
			listeningForKey ? Theme.ACCENT_BRIGHT : Theme.MUTED);
		GuiRenderer.text(graphics, font, "Tastenbelegung", detailX + 42, y + 10, Theme.TEXT_SOFT);
		GuiRenderer.text(graphics, font, listeningForKey ? "Drücke eine Taste oder Entf zum Entfernen" : "Globale Umschalttaste",
			detailX + 42, y + 27, Theme.MUTED);
		String keyLabel = listeningForKey ? "Taste drücken …" : module.keyLabel();
		int keyWidth = Math.max(82, font.width(keyLabel) + 22);
		GuiRenderer.panel(graphics, detailX + detailWidth - keyWidth - 10, y + 13, keyWidth, 26, 6,
			listeningForKey ? Theme.mix(Theme.CARD, Theme.ACCENT, 0.18F) : Theme.PANEL,
			listeningForKey ? Theme.ACCENT : Theme.BORDER);
		GuiRenderer.centerText(graphics, font, GuiRenderer.ellipsize(font, keyLabel, keyWidth - 12),
			detailX + detailWidth - keyWidth / 2 - 10, y + 22,
			listeningForKey ? Theme.ACCENT_BRIGHT : Theme.TEXT_SOFT);
		addClippedHit(keyId, detailX, y, detailWidth, 52, detailX, viewportY, detailWidth, viewportHeight);
		y += 68;

		String resetId = "reset_details";
		float resetHover = hover(resetId, detailX, y, detailWidth, 34);
		GuiRenderer.panel(graphics, detailX, y, detailWidth, 34, 7,
			Theme.mix(Theme.PANEL, Theme.CARD_HOVER, resetHover),
			Theme.mix(Theme.BORDER_SOFT, Theme.RED, resetHover * 0.45F));
		GuiIcons.draw(graphics, GuiIcons.Icon.RESET, detailX + 12, y + 9, 16,
			Theme.mix(Theme.MUTED, Theme.RED, resetHover));
		GuiRenderer.centerText(graphics, font, "Einstellungen zurücksetzen", detailX + detailWidth / 2, y + 13,
			Theme.mix(Theme.MUTED, Theme.TEXT_SOFT, resetHover));
		addClippedHit(resetId, detailX, y, detailWidth, 34, detailX, viewportY, detailWidth, viewportHeight);
		graphics.disableScissor();
		drawScrollbar(graphics, totalHeight, viewportY, viewportHeight);
	}

	private void drawSetting(GuiGraphicsExtractor graphics, Module module, Setting setting, int x, int y, int width,
			int height, int viewportY, int viewportHeight) {
		String id = "setting:" + module.id() + ":" + setting.id();
		float hover = hover(id, x, y, width, height - 6);
		GuiRenderer.panel(graphics, x, y, width, height - 6, 8, Theme.mix(Theme.CARD, Theme.CARD_HOVER, hover * 0.55F),
			Theme.mix(Theme.BORDER_SOFT, Theme.BORDER, hover));
		GuiRenderer.text(graphics, font, setting.label(), x + 14, y + 11, Theme.TEXT_SOFT);
		if (setting.type() == Setting.Type.SLIDER) {
			GuiRenderer.rightText(graphics, font, setting.displayValue(), x + width - 14, y + 11,
				module.category().color());
			GuiRenderer.slider(graphics, x + 14, y + 43, width - 28, (float) setting.ratio(), module.category().color(),
				draggingSlider != null && draggingSlider.equals(id));
		} else if (setting.type() == Setting.Type.BOOLEAN) {
			GuiRenderer.toggle(graphics, x + width - 46, y + 17, animate(id, setting.booleanValue() ? 1 : 0),
				module.category().color());
		} else {
			String value = setting.modeLabel();
			int valueWidth = Math.max(94, font.width(value) + 34);
			GuiRenderer.panel(graphics, x + width - valueWidth - 10, y + 12, valueWidth, 26, 6, Theme.PANEL,
				Theme.mix(Theme.BORDER, module.category().color(), hover * 0.5F));
			GuiRenderer.centerText(graphics, font, value, x + width - valueWidth / 2 - 20, y + 21, Theme.TEXT_SOFT);
			GuiIcons.draw(graphics, GuiIcons.Icon.CHEVRON_RIGHT, x + width - 27, y + 18, 12, Theme.MUTED);
		}
		addClippedHit(id, x, y, width, height - 6, x, viewportY, width, viewportHeight);
	}

	private void drawFooter(GuiGraphicsExtractor graphics) {
		graphics.fill(panelX + sidebarWidth, footerY, panelX + panelWidth - 1, footerY + 1, Theme.BORDER_SOFT);
		String hint;
		if (selectedModule != null) {
			hint = denseLayout ? "Links: ändern   Scrollen: navigieren" : "Links: ändern   Rechts: zurücksetzen   Scrollen: navigieren";
		} else {
			hint = contentWidth < 480 ? "Links: Toggle   Rechts: Details" : "Links: umschalten   Rechts: Einstellungen   Scrollen: navigieren";
		}
		int textY = footerY + (footerHeight - 9) / 2;
		GuiRenderer.text(graphics, font, GuiRenderer.ellipsize(font, hint, contentWidth - contentPadding * 2 - 100),
			contentX + contentPadding, textY, Theme.FAINT);
		if (contentWidth >= 480) {
			String key = "R-SHIFT";
			int keyWidth = font.width(key) + 14;
			int keyX = panelX + panelWidth - contentPadding - keyWidth;
			int keyY = footerY + (footerHeight - 18) / 2;
			GuiRenderer.panel(graphics, keyX, keyY, keyWidth, 18, 4, Theme.CARD, Theme.BORDER_SOFT);
			GuiRenderer.centerText(graphics, font, key, keyX + keyWidth / 2, keyY + 5, Theme.MUTED);
		}
	}

	private void drawScrollbar(GuiGraphicsExtractor graphics, int totalHeight, int viewportY, int viewportHeight) {
		if (maxScroll <= 0 || totalHeight <= 0) {
			return;
		}
		int x = panelX + panelWidth - 5;
		GuiRenderer.roundedRect(graphics, x, viewportY, 2, viewportHeight, 1, Theme.BORDER_SOFT);
		int thumbHeight = Math.max(24, viewportHeight * viewportHeight / totalHeight);
		int thumbY = viewportY + (viewportHeight - thumbHeight) * scrollOffset / maxScroll;
		GuiRenderer.roundedRect(graphics, x, thumbY, 2, thumbHeight, 1, Theme.alpha(Theme.ACCENT, 150));
	}

	private void drawToast(GuiGraphicsExtractor graphics, long now) {
		long age = now - toastTime;
		if (toast.isEmpty() || age > 2400) {
			return;
		}
		int alpha = age > 1900 ? Math.round(255 * (1 - (age - 1900) / 500.0F)) : 255;
		alpha = clamp(alpha, 0, 255);
		int toastWidth = font.width(toast) + 48;
		int x = panelX + panelWidth - toastWidth - 16;
		int y = panelY + panelHeight - 82 + Math.round((1 - Math.min(1, age / 180.0F)) * 8);
		GuiRenderer.panel(graphics, x, y, toastWidth, 36, 8, Theme.alpha(Theme.CARD_HOVER, alpha),
			Theme.alpha(toastColor, alpha / 2));
		GuiRenderer.circle(graphics, x + 14, y + 15, 7, Theme.alpha(toastColor, alpha));
		GuiRenderer.text(graphics, font, toast, x + 30, y + 14, Theme.alpha(Theme.TEXT, alpha));
	}

	private List<Module> filteredModules() {
		String query = search.trim().toLowerCase(Locale.ROOT);
		return registry.modules().stream()
			.filter(module -> category == Category.ALL || module.category() == category)
			.filter(module -> filter == Filter.ALL || filter == Filter.ENABLED && module.enabled()
				|| filter == Filter.DISABLED && !module.enabled())
			.filter(module -> query.isEmpty() || module.name().toLowerCase(Locale.ROOT).contains(query)
				|| module.description().toLowerCase(Locale.ROOT).contains(query)
				|| module.category().label().toLowerCase(Locale.ROOT).contains(query))
			.toList();
	}

	private int categoryCount(Category entry) {
		return (int) registry.modules().stream().filter(module -> entry == Category.ALL || module.category() == entry).count();
	}

	private GuiIcons.Icon icon(Category entry) {
		return switch (entry) {
			case ALL -> GuiIcons.Icon.GRID;
			case COMBAT -> GuiIcons.Icon.COMBAT;
			case MOVEMENT -> GuiIcons.Icon.MOVEMENT;
			case RENDER -> GuiIcons.Icon.RENDER;
			case PLAYER -> GuiIcons.Icon.PLAYER;
			case WORLD -> GuiIcons.Icon.WORLD;
			case SYSTEM -> GuiIcons.Icon.SYSTEM;
		};
	}

	private void updateLayout() {
		tinyLayout = height <= 280;
		denseLayout = height <= 380;
		panelWidth = Math.min(880, width - (denseLayout ? 16 : 20));
		panelHeight = Math.min(560, height - (denseLayout ? 16 : 20));
		if (panelWidth < 280) {
			panelWidth = Math.max(1, width - 8);
		}
		if (panelHeight < 240 && !denseLayout) {
			panelHeight = Math.max(1, height - 8);
		}
		sidebarWidth = tinyLayout || panelWidth < 560 ? 64 : 176;
		contentWidth = panelWidth - sidebarWidth;
		contentPadding = denseLayout ? 10 : contentWidth < 420 ? 14 : 20;
		headerHeight = tinyLayout ? 42 : denseLayout ? 52 : contentWidth < 400 ? 104 : 68;
		filterHeight = tinyLayout ? 34 : denseLayout ? 36 : 48;
		footerHeight = tinyLayout ? 26 : denseLayout ? 28 : 32;
		int baseX = (width - panelWidth) / 2;
		int baseY = (height - panelHeight) / 2;
		panelX = clamp(baseX + (int) windowOffsetX, 4, Math.max(4, width - panelWidth - 4));
		panelY = clamp(baseY + (int) windowOffsetY, 4, Math.max(4, height - panelHeight - 4));
		contentX = panelX + sidebarWidth;
		contentY = panelY + headerHeight + (selectedModule == null ? filterHeight : denseLayout ? 10 : 14);
		footerY = panelY + panelHeight - footerHeight;
		contentBottom = footerY - (denseLayout ? 4 : 8);
		contentHeight = Math.max(0, contentBottom - contentY);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		for (int index = hitRegions.size() - 1; index >= 0; index--) {
			HitRegion region = hitRegions.get(index);
			if (region.contains(event.x(), event.y())) {
				handleHit(region, event.button(), event.x());
				return true;
			}
		}
		return false;
	}

	private void handleHit(HitRegion region, int button, double mouseX) {
		String id = region.id();
		if (searchFocused && !id.equals("search")) {
			setSearchFocused(false);
		}
		if (listeningForKey && !id.equals("keybind")) {
			listeningForKey = false;
		}
		if (id.equals("window_drag") && button == InputConstants.MOUSE_BUTTON_LEFT) {
			draggingWindow = true;
			windowGrabX = currentMouseX - panelX;
			windowGrabY = currentMouseY - panelY;
			return;
		}
		if (id.equals("close") && button == InputConstants.MOUSE_BUTTON_LEFT) {
			onClose();
			return;
		}
		if (id.equals("search") && button == InputConstants.MOUSE_BUTTON_LEFT) {
			setSearchFocused(true);
			playClick();
			return;
		}
		if (id.startsWith("category:") && button == InputConstants.MOUSE_BUTTON_LEFT) {
			category = Category.valueOf(id.substring("category:".length()));
			selectedModule = null;
			changeContent();
			playClick();
			return;
		}
		if (id.startsWith("filter:") && button == InputConstants.MOUSE_BUTTON_LEFT) {
			filter = Filter.valueOf(id.substring("filter:".length()));
			changeContent();
			playClick();
			return;
		}
		if (id.equals("reset_filters") && button == InputConstants.MOUSE_BUTTON_LEFT) {
			search = "";
			filter = Filter.ALL;
			changeContent();
			playClick();
			return;
		}
		if (id.startsWith("settings:")) {
			openDetails(registry.byId(id.substring("settings:".length())));
			return;
		}
		if (id.startsWith("module:")) {
			Module module = registry.byId(id.substring("module:".length()));
			if (button == InputConstants.MOUSE_BUTTON_RIGHT) {
				openDetails(module);
			} else if (button == InputConstants.MOUSE_BUTTON_LEFT) {
				toggleModule(module);
			}
			return;
		}
		if (id.startsWith("toggle:") && button == InputConstants.MOUSE_BUTTON_LEFT) {
			toggleModule(registry.byId(id.substring("toggle:".length())));
			return;
		}
		if (id.equals("detail_toggle") && button == InputConstants.MOUSE_BUTTON_LEFT && selectedModule != null) {
			toggleModule(selectedModule);
			return;
		}
		if (id.equals("back") && button == InputConstants.MOUSE_BUTTON_LEFT) {
			selectedModule = null;
			listeningForKey = false;
			changeContent();
			playClick();
			return;
		}
		if (id.equals("keybind") && button == InputConstants.MOUSE_BUTTON_LEFT) {
			listeningForKey = true;
			setSearchFocused(false);
			playClick();
			return;
		}
		if (id.equals("reset_details") && button == InputConstants.MOUSE_BUTTON_LEFT && selectedModule != null) {
			selectedModule.resetSettings();
			registry.save();
			showToast("Einstellungen zurückgesetzt", Theme.RED);
			playClick();
			return;
		}
		if (id.startsWith("setting:")) {
			String[] parts = id.split(":", 3);
			Module module = registry.byId(parts[1]);
			Setting setting = module.setting(parts[2]);
			if (button == InputConstants.MOUSE_BUTTON_RIGHT) {
				setting.reset();
				registry.save();
				playClick();
			} else if (button == InputConstants.MOUSE_BUTTON_LEFT) {
				switch (setting.type()) {
					case BOOLEAN -> {
						setting.setBooleanValue(!setting.booleanValue());
						registry.save();
						playClick();
					}
					case MODE -> {
						setting.cycleMode();
						registry.save();
						playClick();
					}
					case SLIDER -> {
						draggingSlider = id;
						updateSlider(region, mouseX);
					}
				}
			}
		}
	}

	private void toggleModule(Module module) {
		registry.toggle(module, minecraft, false);
		showToast(module.name() + (module.enabled() ? " aktiviert" : " deaktiviert"), module.category().color());
		playClick();
	}

	private void openDetails(Module module) {
		selectedModule = module;
		setSearchFocused(false);
		listeningForKey = false;
		changeContent();
		playClick();
	}

	private void changeContent() {
		scrollOffset = 0;
		maxScroll = 0;
		contentAnimation = 0;
		animations.put("content", 0.0F);
	}

	private void updateSlider(HitRegion region, double mouseX) {
		if (draggingSlider == null) {
			return;
		}
		String[] parts = draggingSlider.split(":", 3);
		Setting setting = registry.byId(parts[1]).setting(parts[2]);
		setting.setRatio((mouseX - region.x() - 14) / (region.width() - 28));
		dirty = true;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
		if (draggingWindow) {
			windowOffsetX = event.x() - windowGrabX - (width - panelWidth) / 2.0;
			windowOffsetY = event.y() - windowGrabY - (height - panelHeight) / 2.0;
			updateLayout();
			return true;
		}
		if (draggingSlider != null) {
			for (HitRegion region : hitRegions) {
				if (region.id().equals(draggingSlider)) {
					updateSlider(region, event.x());
					break;
				}
			}
			return true;
		}
		return super.mouseDragged(event, deltaX, deltaY);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		if (draggingWindow || draggingSlider != null) {
			draggingWindow = false;
			draggingSlider = null;
			if (dirty) {
				registry.save();
				dirty = false;
			}
			return true;
		}
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		if (mouseX >= contentX && mouseX < contentX + contentWidth && mouseY >= contentY && mouseY < contentBottom) {
			scrollOffset = clamp(scrollOffset - (int) Math.round(vertical * 28), 0, maxScroll);
			return true;
		}
		return false;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (listeningForKey) {
			if (event.isEscape()) {
				listeningForKey = false;
			} else if (selectedModule != null) {
				selectedModule.setKeyCode(event.key() == InputConstants.KEY_BACKSPACE
					|| event.key() == InputConstants.KEY_DELETE ? -1 : event.key());
				listeningForKey = false;
				registry.save();
				playClick();
			}
			return true;
		}
		if (event.isEscape()) {
			if (searchFocused) {
				setSearchFocused(false);
			} else if (selectedModule != null) {
				selectedModule = null;
				changeContent();
			} else {
				onClose();
			}
			return true;
		}
		if (event.key() == InputConstants.KEY_RSHIFT) {
			onClose();
			return true;
		}
		if (event.key() == InputConstants.KEY_SLASH || event.key() == InputConstants.KEY_F && event.hasControlDown()) {
			setSearchFocused(true);
			suppressSearchChar = event.key() == InputConstants.KEY_SLASH;
			selectedModule = null;
			changeContent();
			return true;
		}
		if (searchFocused) {
			if (event.key() == InputConstants.KEY_BACKSPACE && !search.isEmpty()) {
				int count = Character.charCount(search.codePointBefore(search.length()));
				search = search.substring(0, search.length() - count);
				changeContent();
				return true;
			}
			if (event.key() == InputConstants.KEY_DELETE) {
				search = "";
				changeContent();
				return true;
			}
			if (event.key() == InputConstants.KEY_RETURN) {
				setSearchFocused(false);
				return true;
			}
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		if (suppressSearchChar) {
			suppressSearchChar = false;
			if (event.codepointAsString().equals("/")) {
				return true;
			}
		}
		if (searchFocused && event.isAllowedChatCharacter() && search.length() < 48) {
			search += event.codepointAsString();
			selectedModule = null;
			changeContent();
			return true;
		}
		return super.charTyped(event);
	}

	@Override
	public void onClose() {
		registry.save();
		setSearchFocused(false);
		listeningForKey = false;
		minecraft.gui.setScreen(parent);
	}

	@Override
	public void removed() {
		registry.save();
		super.removed();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public boolean isInputCaptured() {
		return searchFocused || super.isInputCaptured();
	}

	private void setSearchFocused(boolean focused) {
		if (searchFocused == focused) {
			return;
		}
		searchFocused = focused;
		if (!focused) {
			suppressSearchChar = false;
		}
		minecraft.onTextInputFocusChange(this, focused);
	}

	private float hover(String id, int x, int y, int width, int height) {
		boolean hovered = currentMouseX >= x && currentMouseX < x + width && currentMouseY >= y
			&& currentMouseY < y + height;
		return animate("hover:" + id, hovered ? 1 : 0);
	}

	private float animate(String id, float target) {
		float current = animations.getOrDefault(id, 0.0F);
		float next;
		if (current < target) {
			next = Math.min(target, current + frameStep);
		} else {
			next = Math.max(target, current - frameStep);
		}
		animations.put(id, next);
		return next;
	}

	private void addHit(String id, int x, int y, int width, int height) {
		hitRegions.add(new HitRegion(id, x, y, width, height));
	}

	private void addClippedHit(String id, int x, int y, int width, int height, int clipX, int clipY, int clipWidth,
			int clipHeight) {
		int left = Math.max(x, clipX);
		int top = Math.max(y, clipY);
		int right = Math.min(x + width, clipX + clipWidth);
		int bottom = Math.min(y + height, clipY + clipHeight);
		if (right > left && bottom > top) {
			addHit(id, left, top, right - left, bottom - top);
		}
	}

	private void showToast(String message, int color) {
		toast = message;
		toastColor = color;
		toastTime = Util.getMillis();
	}

	private void playClick() {
		minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
	}

	private static int clamp(int value, int min, int max) {
		return Math.max(min, Math.min(max, value));
	}
}
