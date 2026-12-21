package de.noahtheis13.shaderzen.client;

import com.mojang.blaze3d.platform.InputConstants;
import de.noahtheis13.shaderzen.client.rust.NativeCheatState;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.MultilineTextField;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public final class ShaderZenMenuScreen extends Screen {
	private static final int ROW_HEIGHT = 24;
	private static final int ROW_GAP = 6;
	private static final int ESP_BULK_HEIGHT = 72;
	private static final int CARD_HEADER = 30;
	private static final int CARD_PADDING = 8;
	private static final int WINDOW_MARGIN = 12;
	private static final int MAX_WINDOW_WIDTH = 860;
	private static final int MAX_WINDOW_HEIGHT = 500;
	private static final String[] TABS = {"features", "esp", "blocks", "extras", "combat"};

	private final CheatController controller;
	private final CheatConfig config;
	private final ProfileStore profileStore;
	private final EspTargetPresetStore espTargetPresetStore;
	private final KeyMapping menuKey;
	private final KeyMapping masterKey;
	private final Identifier initialEntityId;
	private final Identifier initialBlockId;
	private final List<Card> cards = new ArrayList<>();
	private final Map<String, FeatureControl> featureControls = new HashMap<>();
	private final List<FeatureControl> featureCatalog = new ArrayList<>();
	private final List<Renderable> contentRenderables = new ArrayList<>();
	private final List<Renderable> chromeRenderables = new ArrayList<>();
	private final List<GuiEventListener> contentListeners = new ArrayList<>();
	private String page = "features";
	private String selectedFeature;
	private String returnPage;
	private int returnScroll;
	private EditBox entityEspColorEditor;
	private EditBox blockEspColorEditor;
	private EditBox espTargetIdEditor;
	private MultiLineEditBox espBulkEditor;
	private EditBox espTargetSearchEditor;
	private EspTargetTable espTargetTable;
	private UiButton espActiveListButton;
	private UiButton espRemoveFilteredButton;
	private List<EspTargetFilter.Entry> espActiveEntries = List.of();
	private Boolean espTargetEntity;
	private boolean espActiveList;
	private int espActiveReturnScroll;
	private String espEditTarget;
	private int espOverrideReturnScroll;
	private EditBox espOverrideColorEditor;
	private EditBox espOverrideRangeEditor;
	private boolean espOverrideColorEnabled;
	private boolean espOverrideRangeEnabled;
	private String entityEspSearch = "";
	private String blockEspSearch = "";
	private String entityEspActiveSearch = "";
	private String blockEspActiveSearch = "";
	private EditBox blockListEditor;
	private boolean xrayImportAppend;
	private boolean xrayTemplateRemove;
	private EditBox recipeEditor;
	private int recipeHistoryIndex;
	private EditBox cheatSearchEditor;
	private EditBox profileNameEditor;
	private EditBox profileSearchEditor;
	private String profileSearch = "";
	private boolean profileRecentFirst;
	private EditBox espPresetNameEditor;
	private EditBox espPresetSearchEditor;
	private String espPresetSearch = "";
	private boolean espPresetRecentFirst;
	private boolean espPresetImportAppend;
	private boolean espTemplateRemove;
	private String cheatSearchQuery = "";
	private String cheatSearchPage = "all";
	private Component listStatus;
	private int listStatusColor = UiTheme.GREEN;
	private int windowX;
	private int windowY;
	private int windowWidth;
	private int windowHeight;
	private int sidebarWidth;
	private int contentX;
	private int contentTop;
	private int contentWidth;
	private int footerY;
	private int left;
	private int right;
	private int columnWidth;
	private boolean twoColumns;
	private int contentExtent;
	private int scrollOffset;

	public ShaderZenMenuScreen(
			Minecraft minecraft,
			CheatController controller,
			CheatConfig config,
			KeyMapping menuKey,
			KeyMapping masterKey
	) {
		super(minecraft, minecraft.font, Component.translatable("menu.shaderzen.title"));
		this.controller = controller;
		this.config = config;
		this.profileStore = new ProfileStore(
				FabricLoader.getInstance().getConfigDir().resolve("shaderzen-profiles")
		);
		this.espTargetPresetStore = new EspTargetPresetStore(
				FabricLoader.getInstance().getConfigDir().resolve("shaderzen-esp-presets")
		);
		this.menuKey = menuKey;
		this.masterKey = masterKey;
		this.initialEntityId = targetedEntityId(minecraft.hitResult);
		this.initialBlockId = targetedBlockId(minecraft);
		if (isValidPage(config.lastMenuPage())) {
			page = config.lastMenuPage();
		}
	}

	@Override
	protected void init() {
		buildWidgets();
	}

	@Override
	protected void repositionElements() {
		scrollOffset = 0;
		super.repositionElements();
	}

	private void buildWidgets() {
		calculateLayout();
		scrollOffset = clampScrollOffset(scrollOffset, contentExtent, viewportHeight());
		contentExtent = 0;
		cards.clear();
		contentRenderables.clear();
		chromeRenderables.clear();
		contentListeners.clear();
		registerFeatureCatalog();
		entityEspColorEditor = null;
		blockEspColorEditor = null;
		espTargetIdEditor = null;
		espBulkEditor = null;
		espTargetSearchEditor = null;
		espTargetTable = null;
		espActiveListButton = null;
		espRemoveFilteredButton = null;
		espActiveEntries = List.of();
		espOverrideColorEditor = null;
		espOverrideRangeEditor = null;
		blockListEditor = null;
		recipeEditor = null;
		cheatSearchEditor = null;
		profileNameEditor = null;
		profileSearchEditor = null;
		espPresetNameEditor = null;
		espPresetSearchEditor = null;
		buildSidebar();
		if (espTargetEntity != null) {
			if (espEditTarget != null) {
				buildEspTargetOverridePage(espTargetEntity, espEditTarget);
			} else if (espActiveList) {
				buildEspActiveListPage(espTargetEntity);
			} else {
				buildEspTargetPage(espTargetEntity);
			}
		} else if (selectedFeature != null) {
			buildFeatureDetailPage();
		} else {
			switch (page) {
				case "esp" -> buildEspPage();
				case "blocks" -> buildBlockListPage();
				case "extras" -> buildExtrasPage();
				case "combat" -> buildCombatPage();
				default -> buildFeaturePage();
			}
		}
		buildFooter();
	}

	private void calculateLayout() {
		windowWidth = Math.max(1, Math.min(MAX_WINDOW_WIDTH, width - WINDOW_MARGIN * 2));
		windowHeight = Math.max(1, Math.min(MAX_WINDOW_HEIGHT, height - WINDOW_MARGIN * 2));
		windowX = (width - windowWidth) / 2;
		windowY = (height - windowHeight) / 2;
		sidebarWidth = Math.max(88, Math.min(168, windowWidth / 5));
		sidebarWidth = Math.min(sidebarWidth, windowWidth / 2);
		contentX = windowX + sidebarWidth + 12;
		contentWidth = Math.max(1, windowX + windowWidth - contentX - 12);
		contentTop = windowY + contentTopOffset(windowHeight);
		footerY = windowY + windowHeight - footerBottomOffset(windowHeight);
		twoColumns = contentWidth >= 240;
		columnWidth = twoColumns ? (contentWidth - 10) / 2 : contentWidth;
		left = contentX;
		right = twoColumns ? contentX + columnWidth + 10 : contentX;
	}

	static int contentTopOffset(int windowHeight) {
		return windowHeight < 320 ? 60 : 70;
	}

	static int footerBottomOffset(int windowHeight) {
		return windowHeight < 320 ? 30 : 36;
	}

	static int pageHeadingHeight(int windowHeight) {
		return windowHeight < 320 ? 24 : 32;
	}

	private int viewportTop() {
		return contentTop + pageHeadingHeight(windowHeight);
	}

	private int viewportBottom() {
		return Math.max(viewportTop(), footerY - 12);
	}

	private int viewportHeight() {
		return Math.max(0, viewportBottom() - viewportTop());
	}

	private int maxScrollOffset() {
		return Math.max(0, contentExtent - viewportHeight());
	}

	static int clampScrollOffset(double offset, int contentExtent, int viewportHeight) {
		int maximum = Math.max(0, contentExtent - Math.max(0, viewportHeight));
		return (int) Math.max(0, Math.min(maximum, offset));
	}

	private int pageY() {
		return viewportTop() - scrollOffset;
	}

	private static int cardHeight(int rows) {
		return CARD_HEADER + CARD_PADDING + rows * ROW_HEIGHT + Math.max(0, rows - 1) * ROW_GAP;
	}

	private static int rowY(int cardY, int row) {
		return cardY + CARD_HEADER + row * (ROW_HEIGHT + ROW_GAP);
	}

	private void addCard(int x, int y, int width, int rows, String titleKey) {
		addCardWithHeight(x, y, width, cardHeight(rows), titleKey);
	}

	private void addCardWithHeight(int x, int y, int width, int height, String titleKey) {
		cards.add(new Card(x, y, width, height, titleKey));
		contentExtent = Math.max(contentExtent, y + height + scrollOffset - viewportTop());
	}

	private void buildSidebar() {
		int navGap = windowHeight < 340 ? 2 : ROW_GAP;
		int navY = windowY + 70;
		int availableHeight = Math.max(0, footerY - 8 - navY);
		int navHeight = Math.max(10, Math.min(ROW_HEIGHT,
				(availableHeight - navGap * (TABS.length - 1)) / TABS.length));
		for (int index = 0; index < TABS.length; index++) {
			String tab = TABS[index];
			addChromeWidget(new UiButton(
					font,
					windowX + 10,
					navY + index * (navHeight + navGap),
					Math.max(1, sidebarWidth - 20),
					navHeight,
					Component.translatable("menu.shaderzen.tab." + tab),
					null,
					UiButton.Style.NAV,
					page.equals(tab),
					() -> setPage(tab)
			));
		}
	}

	private void buildFooter() {
		int closeWidth = Math.min(100, Math.max(64, windowWidth / 4));
		int panicWidth = Math.min(110, Math.max(72, windowWidth / 4));
		addChromeWidget(new UiButton(
				font,
				windowX + 10,
				footerY,
				closeWidth,
				ROW_HEIGHT,
				Component.translatable("menu.shaderzen.close"),
				null,
				UiButton.Style.GHOST,
				false,
				this::onClose
		));
		addChromeWidget(new UiButton(
				font,
				windowX + windowWidth - panicWidth - 10,
				footerY,
				panicWidth,
				ROW_HEIGHT,
				Component.translatable("menu.shaderzen.panic"),
				null,
				UiButton.Style.DANGER,
				false,
				() -> {
					controller.panic(minecraft);
					rebuildWidgets();
				}
		));
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		UiDraw.verticalGradient(graphics, 0, 0, width, height, UiTheme.BACKDROP_TOP, UiTheme.BACKDROP_BOTTOM);
		for (int gridX = 0; gridX < width; gridX += 48) {
			graphics.fill(gridX, 0, gridX + 1, height, UiTheme.GRID);
		}
		for (int gridY = 0; gridY < height; gridY += 48) {
			graphics.fill(0, gridY, width, gridY + 1, UiTheme.GRID);
		}
		UiDraw.roundedRect(
				graphics,
				windowX + 5,
				windowY + 7,
				windowWidth,
				windowHeight,
				16,
				UiTheme.SHADOW
		);
		UiDraw.roundedVerticalGradient(
				graphics,
				windowX,
				windowY,
				windowWidth,
				windowHeight,
				14,
				UiTheme.WINDOW_TOP,
				UiTheme.WINDOW_BOTTOM
		);
		UiDraw.roundedRect(
				graphics,
				windowX + 6,
				windowY + 62,
				Math.max(0, sidebarWidth - 12),
				Math.max(0, windowHeight - 70),
				10,
				UiTheme.SIDEBAR
		);
		UiDraw.roundedVerticalGradient(
				graphics,
				windowX,
				windowY,
				windowWidth,
				60,
				14,
				UiTheme.HEADER_TOP,
				UiTheme.HEADER_BOTTOM
		);
		graphics.fill(windowX, windowY + 46, windowX + windowWidth, windowY + 60, UiTheme.HEADER_BOTTOM);
		graphics.fill(windowX + 14, windowY, windowX + windowWidth - 14, windowY + 1, UiTheme.ACCENT);
		graphics.fill(windowX + 12, windowY + 55, windowX + windowWidth - 12, windowY + 56, UiTheme.BORDER);
		graphics.fill(windowX + sidebarWidth, windowY + 62, windowX + sidebarWidth + 1, footerY - 8, UiTheme.BORDER);
		graphics.fill(windowX + 12, footerY - 8, windowX + windowWidth - 12, footerY - 7, UiTheme.BORDER);
		UiDraw.roundedOutline(graphics, windowX, windowY, windowWidth, windowHeight, 14, 1, UiTheme.BORDER);
		UiDraw.roundedVerticalGradient(
				graphics,
				windowX + 14,
				windowY + 14,
				32,
				32,
				10,
				UiTheme.ACCENT_BRIGHT,
				UiTheme.ACCENT
		);
		UiDraw.roundedOutline(graphics, windowX + 14, windowY + 14, 32, 32, 10, 1, UiTheme.ACCENT_BRIGHT);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		if (viewportHeight() > 0) {
			graphics.enableScissor(contentX, viewportTop(), contentX + contentWidth, viewportBottom());
			try {
				drawCards(graphics);
				drawContentDetails(graphics);
				for (Renderable renderable : contentRenderables) {
					renderable.extractRenderState(graphics, mouseX, mouseY, delta);
				}
			} finally {
				graphics.disableScissor();
			}
		}
		for (Renderable renderable : chromeRenderables) {
			renderable.extractRenderState(graphics, mouseX, mouseY, delta);
		}
		drawPageHeading(graphics);
		drawChromeText(graphics);
		drawScrollBar(graphics);
		drawStatus(graphics);
	}

	private void drawCards(GuiGraphicsExtractor graphics) {
		for (Card card : cards) {
			UiDraw.roundedRect(graphics, card.x + 2, card.y + 4, card.width, card.height, 12, UiTheme.SHADOW);
			UiDraw.roundedVerticalGradient(
					graphics,
					card.x,
					card.y,
					card.width,
					card.height,
					12,
					UiTheme.CARD_TOP,
					UiTheme.CARD_BOTTOM
			);
			UiDraw.roundedOutline(graphics, card.x, card.y, card.width, card.height, 12, 1, UiTheme.BORDER);
			UiDraw.roundedRect(graphics, card.x + 10, card.y + 9, 3, 15, 2, UiTheme.ACCENT);
			graphics.fill(card.x + 10, card.y + CARD_HEADER - 6, card.x + card.width - 10,
					card.y + CARD_HEADER - 5, UiTheme.BORDER);
			String title = font.plainSubstrByWidth(
					Component.translatable(card.titleKey).getString(),
					Math.max(1, card.width - 34)
			);
			graphics.text(font, title, card.x + 20, card.y + 9, UiTheme.ACCENT_BRIGHT);
		}
	}

	private void drawContentDetails(GuiGraphicsExtractor graphics) {
		if (page.equals("blocks")) {
			graphics.text(
					font,
					Component.translatable("menu.shaderzen.list_help"),
					contentX + 12,
					pageY() + 62,
					UiTheme.MUTED
			);
		}
	}

	private void drawPageHeading(GuiGraphicsExtractor graphics) {
		Component heading;
		Component description;
		if (espTargetEntity != null) {
			if (espEditTarget != null) {
				heading = Component.translatable("menu.shaderzen.esp_override_title", espEditTarget);
				description = Component.translatable("menu.shaderzen.description.esp_override");
			} else if (espActiveList) {
				heading = Component.translatable("menu.shaderzen.esp_active_title", currentEspTargets(espTargetEntity).size());
				description = Component.translatable("menu.shaderzen.description.esp_active");
			} else {
				heading = Component.translatable(espTargetEntity
						? "menu.shaderzen.esp_entity_targets"
						: "menu.shaderzen.esp_block_targets");
				description = Component.translatable("menu.shaderzen.description.esp_targets");
			}
		} else {
			heading = selectedFeature == null
					? Component.translatable("menu.shaderzen.tab." + page)
					: Component.translatable("feature.shaderzen." + selectedFeature);
			description = Component.translatable(
					selectedFeature != null
							? "menu.shaderzen.description.feature_detail"
							: page.equals("features") && !CheatSearch.normalize(cheatSearchQuery).isEmpty()
									? "menu.shaderzen.description.search"
									: "menu.shaderzen.description." + page
			);
		}
		Component hint = Component.translatable("menu.shaderzen.scroll_hint");
		int hintWidth = maxScrollOffset() > 0 ? font.width(hint) + 8 : 0;
		int textX = contentX + 10;
		int textWidth = Math.max(1, contentWidth - 10);
		UiDraw.roundedRect(graphics, contentX, contentTop + 2, 3, 24, 2, UiTheme.ACCENT);
		graphics.text(
				font,
				font.plainSubstrByWidth(heading.getString(), textWidth),
				textX,
				contentTop,
				UiTheme.TEXT
		);
		graphics.text(
				font,
				font.plainSubstrByWidth(description.getString(), Math.max(1, textWidth - hintWidth)),
				textX,
				contentTop + 14,
				UiTheme.MUTED
		);
		if (maxScrollOffset() > 0) {
			graphics.text(font, hint, contentX + contentWidth - font.width(hint), contentTop + 14, UiTheme.CYAN);
		}
	}

	private void drawChromeText(GuiGraphicsExtractor graphics) {
		graphics.centeredText(font, "RP", windowX + 30, windowY + 23, UiTheme.TEXT);
		graphics.text(font, title, windowX + 56, windowY + 13, UiTheme.TEXT);
		graphics.text(
				font,
				Component.translatable("menu.shaderzen.subtitle"),
				windowX + 56,
				windowY + 29,
				UiTheme.MUTED
		);
		graphics.text(
				font,
				Component.translatable("menu.shaderzen.navigation"),
				windowX + 12,
				windowY + 58,
				UiTheme.DIM
		);
		int activeCount = Long.bitCount(controller.flags() & CheatController.ENABLED_FEATURES);
		if (windowWidth > 480) {
			Component status = Component.translatable(
					"menu.shaderzen.active_count",
					activeCount,
					Long.bitCount(CheatController.ENABLED_FEATURES)
				);
			int statusWidth = font.width(status) + 26;
			int statusX = windowX + windowWidth - statusWidth - 14;
			UiDraw.roundedRect(graphics, statusX, windowY + 15, statusWidth, 22, 8,
					activeCount > 0 ? UiTheme.TOGGLE_TOP : UiTheme.BUTTON_TOP);
			UiDraw.roundedOutline(graphics, statusX, windowY + 15, statusWidth, 22, 8, 1,
					activeCount > 0 ? UiTheme.GREEN : UiTheme.BORDER);
			UiDraw.roundedRect(graphics, statusX + 8, windowY + 23, 6, 6, 3,
					activeCount > 0 ? UiTheme.GREEN : UiTheme.DIM);
			graphics.centeredText(font, status, statusX + statusWidth / 2 + 4, windowY + 22,
					activeCount > 0 ? UiTheme.GREEN : UiTheme.MUTED);
		}
		if (windowWidth > 560) {
			graphics.centeredText(
					font,
					Component.translatable("menu.shaderzen.footer_hint"),
					windowX + windowWidth / 2,
					footerY + 7,
					UiTheme.MUTED
			);
		}
	}

	private void drawScrollBar(GuiGraphicsExtractor graphics) {
		int maximum = maxScrollOffset();
		if (maximum <= 0 || viewportHeight() <= 0) {
			return;
		}
		int x = contentX + contentWidth + 4;
		int y = viewportTop();
		int height = viewportHeight();
		UiDraw.roundedRect(graphics, x, y, 3, height, 2, UiTheme.SLIDER_TRACK);
		int thumbHeight = Math.max(12, height * viewportHeight() / Math.max(1, contentExtent));
		int thumbY = y + (height - thumbHeight) * scrollOffset / maximum;
		UiDraw.roundedRect(graphics, x, thumbY, 3, thumbHeight, 2, UiTheme.ACCENT);
	}

	private void drawStatus(GuiGraphicsExtractor graphics) {
		if (listStatus != null) {
			String status = font.plainSubstrByWidth(listStatus.getString(), Math.max(1, contentWidth - 16));
			int statusWidth = Math.min(contentWidth, font.width(status) + 12);
			UiDraw.roundedRect(graphics, contentX, footerY - 25, statusWidth, 18, 7, UiTheme.BUTTON_TOP);
			UiDraw.roundedOutline(graphics, contentX, footerY - 25, statusWidth, 18, 7, 1, UiTheme.BORDER);
			graphics.text(font, status, contentX + 6, footerY - 20, listStatusColor);
		}
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		if (espBulkEditor != null && vertical != 0 && isInsideViewport(mouseX, mouseY)
				&& espBulkEditor.isMouseOver(mouseX, mouseY)) {
			return espBulkEditor.mouseScrolled(mouseX, mouseY, horizontal, vertical);
		}
		if (espTargetTable != null && vertical != 0 && isInsideViewport(mouseX, mouseY)
				&& espTargetTable.isMouseOver(mouseX, mouseY)) {
			return espTargetTable.mouseScrolled(mouseX, mouseY, horizontal, vertical);
		}
		if (isInsideViewport(mouseX, mouseY) && vertical != 0 && !isEditing()) {
			int newOffset = clampScrollOffset(scrollOffset - vertical * 32, contentExtent, viewportHeight());
			if (newOffset != scrollOffset) {
				scrollOffset = newOffset;
				rebuildWidgets();
			}
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
	}

	@Override
	public Optional<GuiEventListener> getChildAt(double mouseX, double mouseY) {
		List<? extends GuiEventListener> children = children();
		for (int index = children.size() - 1; index >= 0; index--) {
			GuiEventListener listener = children.get(index);
			if (contentListeners.contains(listener) && !isInsideViewport(mouseX, mouseY)) {
				continue;
			}
			if (listener.isMouseOver(mouseX, mouseY)) {
				return Optional.of(listener);
			}
		}
		return Optional.empty();
	}

	private boolean isInsideViewport(double mouseX, double mouseY) {
		return mouseX >= contentX && mouseX <= contentX + contentWidth
				&& mouseY >= viewportTop() && mouseY <= viewportBottom();
	}

	private boolean isEditing() {
		return isFocused(entityEspColorEditor)
				|| isFocused(blockEspColorEditor)
				|| isFocused(espTargetIdEditor)
				|| isFocused(espBulkEditor)
				|| isFocused(espTargetSearchEditor)
				|| isFocused(espOverrideColorEditor)
				|| isFocused(espOverrideRangeEditor)
				|| isFocused(blockListEditor)
				|| isFocused(recipeEditor)
				|| isFocused(profileNameEditor)
				|| isFocused(profileSearchEditor)
				|| isFocused(espPresetNameEditor)
				|| isFocused(espPresetSearchEditor)
				|| isFocused(cheatSearchEditor);
	}

	private static boolean isFocused(GuiEventListener editor) {
		return editor != null && editor.isFocused();
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (matchesMenuKey(menuKey, event)) {
			onClose();
			return true;
		}
		if (matchesMasterKey(masterKey, event, isEditing())) {
			controller.toggleMaster(minecraft);
			rebuildWidgets();
			return true;
		}
		if (cheatSearchEditor != null && cheatSearchEditor.isFocused()
				&& (event.key() == InputConstants.KEY_RETURN || event.key() == InputConstants.KEY_NUMPADENTER)) {
			applyCheatSearch();
			return true;
		}
		if (profileSearchEditor != null && profileSearchEditor.isFocused()
				&& (event.key() == InputConstants.KEY_RETURN || event.key() == InputConstants.KEY_NUMPADENTER)) {
			applyProfileSearch();
			return true;
		}
		if (espPresetSearchEditor != null && espPresetSearchEditor.isFocused()
				&& (event.key() == InputConstants.KEY_RETURN || event.key() == InputConstants.KEY_NUMPADENTER)) {
			applyEspPresetSearch();
			return true;
		}
		return super.keyPressed(event);
	}

	static boolean matchesMenuKey(KeyMapping mapping, KeyEvent event) {
		return mapping.matches(event);
	}

	static boolean matchesMasterKey(KeyMapping mapping, KeyEvent event, boolean editing) {
		return !editing && mapping.matches(event);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(null);
	}

	private void buildFeatureDetailPage() {
		FeatureControl control = featureControls.get(selectedFeature);
		if (control == null) {
			throw new IllegalStateException("Unknown cheat detail: " + selectedFeature);
		}
		int y = pageY();
		int backWidth = Math.max(1, Math.min(140, contentWidth / 2));
		addContentButton(
				contentX,
				y,
				backWidth,
				"menu.shaderzen.back",
				UiButton.Style.GHOST,
				this::closeFeature
		);
		addContentButton(
				contentX + backWidth + ROW_GAP,
				y,
				Math.max(1, contentWidth - backWidth - ROW_GAP),
				config.isFavoriteFeature(selectedFeature)
						? "menu.shaderzen.favorite_remove"
						: "menu.shaderzen.favorite_add",
				UiButton.Style.GHOST,
				this::toggleSelectedFavorite
		);
		int cardY = y + ROW_HEIGHT + ROW_GAP;
		addCard(contentX, cardY, contentWidth, detailRows(selectedFeature), "menu.shaderzen.section.settings");
		addToggleControl(
				contentX,
				rowY(cardY, 0),
				contentWidth,
				selectedFeature,
				control.flag(),
				control.toggle(),
				false
		);
		buildDetailSettings(cardY);
	}

	static int detailRows(String feature) {
		return switch (feature) {
			case "entity_esp" -> 29;
			case "block_esp" -> 29;
			case "freecam" -> 8;
			case "auto_craft" -> 8;
			case "xray" -> 4;
			case "aim_assist" -> 6;
			case "auto_attack", "hitbox_size", "auto_gap" -> 3;
			case "speed", "reach", "fast_break", "high_jump", "step", "fake_lag", "auto_click",
					"auto_eat", "auto_totem", "auto_respawn", "anti_afk" -> 2;
			case "fly", "fullbright", "noclip", "no_fall", "auto_sprint", "auto_crit",
					"auto_breach_swap", "auto_mace", "no_fog", "inv_move", "anti_hunger",
					"auto_stun_slam" -> 1;
			default -> throw new IllegalArgumentException("Unknown cheat detail: " + feature);
		};
	}

	private void buildDetailSettings(int cardY) {
		switch (selectedFeature) {
			case "speed" -> addValueAt(contentX, rowY(cardY, 1), contentWidth, "speed",
					() -> format(controller.speedMultiplier(), 1), () -> {
						config.cycleSpeedLevel();
						controller.settingsChanged(minecraft);
					});
			case "reach" -> addValueAt(contentX, rowY(cardY, 1), contentWidth, "reach",
					() -> format(config.reachMultiplier(), 2), () -> {
						config.cycleReachLevel();
						controller.settingsChanged(minecraft);
					});
			case "fast_break" -> addValueAt(contentX, rowY(cardY, 1), contentWidth, "fast_break",
					() -> format(config.fastBreakMultiplier(), 1), () -> {
						config.cycleFastBreakLevel();
						controller.settingsChanged(minecraft);
					});
			case "high_jump" -> addValueAt(contentX, rowY(cardY, 1), contentWidth, "high_jump",
					() -> format(config.highJumpMultiplier(), 2), () -> {
						config.cycleHighJumpLevel();
						controller.settingsChanged(minecraft);
					});
			case "step" -> addValueAt(contentX, rowY(cardY, 1), contentWidth, "step",
					() -> format(config.stepHeightBlocks(), 1), () -> {
						config.cycleStepHeight();
						controller.settingsChanged(minecraft);
					});
			case "fake_lag" -> addRangeAt(contentX, rowY(cardY, 1), contentWidth, "fake_lag_ticks",
					CheatConfig.FAKE_LAG_TICKS_MIN, CheatConfig.FAKE_LAG_TICKS_MAX, config.fakeLagTicks(), value -> {
						config.setFakeLagTicks(value);
						controller.settingsChanged(minecraft);
					});
			case "auto_click" -> addRangeAt(contentX, rowY(cardY, 1), contentWidth, "auto_click_cps",
					CheatConfig.AUTO_CLICK_CPS_MIN, CheatConfig.AUTO_CLICK_CPS_MAX, config.autoClickCps(), value -> {
						config.setAutoClickCps(value);
						controller.settingsChanged(minecraft);
					});
			case "auto_respawn" -> addRangeAt(contentX, rowY(cardY, 1), contentWidth, "auto_respawn_interval",
					CheatConfig.AUTO_RESPAWN_INTERVAL_MIN, CheatConfig.AUTO_RESPAWN_INTERVAL_MAX,
					config.autoRespawnIntervalTicks(), value -> {
						config.setAutoRespawnIntervalTicks(value);
						controller.settingsChanged(minecraft);
					});
			case "anti_afk" -> addRangeAt(contentX, rowY(cardY, 1), contentWidth, "anti_afk_interval",
					CheatConfig.ANTI_AFK_INTERVAL_MIN, CheatConfig.ANTI_AFK_INTERVAL_MAX,
					config.antiAfkIntervalTicks(), value -> {
						config.setAntiAfkIntervalTicks(value);
						controller.settingsChanged(minecraft);
					});
			case "auto_attack" -> {
				addValueAt(contentX, rowY(cardY, 1), contentWidth, "auto_attack_range",
						() -> format(config.autoAttackRange(), 0), () -> {
							config.cycleAutoAttackRange();
							controller.settingsChanged(minecraft);
						});
				addRangeAt(contentX, rowY(cardY, 2), contentWidth, "auto_attack_cps",
						CheatConfig.AUTO_ATTACK_CPS_MIN, CheatConfig.AUTO_ATTACK_CPS_MAX, config.autoAttackCps(), value -> {
							config.setAutoAttackCps(value);
							controller.settingsChanged(minecraft);
						});
			}
			case "auto_eat" -> addRangeAt(contentX, rowY(cardY, 1), contentWidth, "auto_eat_food",
					CheatConfig.AUTO_EAT_FOOD_MIN, CheatConfig.AUTO_EAT_FOOD_MAX, config.autoEatFoodLevel(), value -> {
						config.setAutoEatFoodLevel(value);
						controller.settingsChanged(minecraft);
					});
			case "auto_gap" -> {
				addRangeAt(contentX, rowY(cardY, 1), contentWidth, "auto_gap_health",
						CheatConfig.AUTO_GAP_HEALTH_MIN, CheatConfig.AUTO_GAP_HEALTH_MAX, config.autoGapHealth(), value -> {
							config.setAutoGapHealth(value);
							controller.settingsChanged(minecraft);
						});
				addRangeAt(contentX, rowY(cardY, 2), contentWidth, "auto_gap_cooldown",
						CheatConfig.AUTO_GAP_COOLDOWN_MIN, CheatConfig.AUTO_GAP_COOLDOWN_MAX,
						config.autoGapCooldownTicks(), value -> {
							config.setAutoGapCooldownTicks(value);
							controller.settingsChanged(minecraft);
						});
			}
			case "auto_totem" -> addRangeAt(contentX, rowY(cardY, 1), contentWidth, "auto_totem_health",
					CheatConfig.AUTO_TOTEM_HEALTH_MIN, CheatConfig.AUTO_TOTEM_HEALTH_MAX,
					(int) config.autoTotemHealth(), value -> {
						config.setAutoTotemHealth(value);
						controller.settingsChanged(minecraft);
					});
			case "hitbox_size" -> {
				addValueAt(contentX, rowY(cardY, 1), contentWidth, "hitbox_height_scale",
						() -> format(config.hitboxHeightScale(), 2), () -> {
							config.cycleHitboxHeightScale();
							controller.settingsChanged(minecraft);
						});
				addValueAt(contentX, rowY(cardY, 2), contentWidth, "hitbox_width_scale",
						() -> format(config.hitboxWidthScale(), 2), () -> {
							config.cycleHitboxWidthScale();
							controller.settingsChanged(minecraft);
						});
			}
			case "aim_assist" -> {
				addValueAt(contentX, rowY(cardY, 1), contentWidth, "aim_assist_range",
						() -> format(config.aimAssistRange(), 0), () -> {
							config.cycleAimAssistRange();
							controller.settingsChanged(minecraft);
						});
				addValueAt(contentX, rowY(cardY, 2), contentWidth, "aim_assist_strength",
						() -> format(config.aimAssistStrength() * 100.0F, 0), () -> {
							config.cycleAimAssistStrength();
							controller.settingsChanged(minecraft);
						});
				addValueAt(contentX, rowY(cardY, 3), contentWidth, "aim_assist_fov",
						() -> format(config.aimAssistFov(), 0), () -> {
							config.cycleAimAssistFov();
							controller.settingsChanged(minecraft);
						});
				addValueAt(contentX, rowY(cardY, 4), contentWidth, "aim_assist_max_step",
						() -> format(config.aimAssistMaxStep(), 0), () -> {
							config.cycleAimAssistMaxStep();
							controller.settingsChanged(minecraft);
						});
				addValueAt(contentX, rowY(cardY, 5), contentWidth, "aim_assist_target_margin",
						() -> format(config.aimAssistTargetMargin() * 100.0F, 0), () -> {
							config.cycleAimAssistTargetMargin();
							controller.settingsChanged(minecraft);
						});
			}
			case "freecam" -> {
				addRangeAt(contentX, rowY(cardY, 1), contentWidth, "freecam_speed",
						CheatConfig.FREECAM_SPEED_MIN, CheatConfig.FREECAM_SPEED_MAX, config.freecamSpeed(), value -> {
							config.setFreecamSpeed(value);
							controller.settingsChanged(minecraft);
						});
				addRangeAt(contentX, rowY(cardY, 2), contentWidth, "freecam_distance",
						CheatConfig.FREECAM_DISTANCE_MIN, CheatConfig.FREECAM_DISTANCE_MAX, config.freecamDistance(), value -> {
							config.setFreecamDistance(value);
							controller.settingsChanged(minecraft);
						});
				addBooleanValueAt(contentX, rowY(cardY, 3), contentWidth, "freecam_show_player",
						config.freecamShowPlayer(), () -> {
							config.toggleFreecamShowPlayer();
							controller.settingsChanged(minecraft);
						});
				addContentButton(contentX, rowY(cardY, 4), contentWidth, "menu.shaderzen.freecam_reset",
						UiButton.Style.PRIMARY, () -> controller.resetFreecam(minecraft));
				addValueAt(contentX, rowY(cardY, 5), contentWidth, "freecam_sprint_multiplier",
						() -> format(config.freecamSprintMultiplier(), 1), () -> {
							config.cycleFreecamSprintMultiplier();
							controller.settingsChanged(minecraft);
						});
				addValueAt(contentX, rowY(cardY, 6), contentWidth, "freecam_turn_sensitivity",
						() -> format(config.freecamTurnSensitivity(), 2), () -> {
							config.cycleFreecamTurnSensitivity();
							controller.settingsChanged(minecraft);
						});
				addContentButton(contentX, rowY(cardY, 7), contentWidth, "menu.shaderzen.freecam_settings_reset",
						UiButton.Style.GHOST, this::resetFreecamSettings);
			}
			case "entity_esp" -> buildEspDetailSettings(cardY, true);
			case "block_esp" -> buildEspDetailSettings(cardY, false);
			case "xray" -> buildXrayDetailSettings(cardY);
			case "auto_craft" -> buildAutoCraftDetailSettings(cardY);
			default -> {
			}
		}
	}

	private void buildEspDetailSettings(int cardY, boolean entity) {
		if (entity) {
			addRangeAt(contentX, rowY(cardY, 1), contentWidth, "entity_esp_range",
					CheatConfig.ESP_RANGE_MIN, CheatConfig.ESP_RANGE_MAX, (int) config.entityEspRange(), value -> {
						config.setEntityEspRange(value);
						controller.settingsChanged(minecraft);
					});
		} else {
			addRangeAt(contentX, rowY(cardY, 1), contentWidth, "block_esp_range",
					CheatConfig.ESP_RANGE_MIN, CheatConfig.ESP_RANGE_MAX, config.blockEspRange(), value -> {
						config.setBlockEspRange(value);
						controller.settingsChanged(minecraft);
					});
		}
		addColorPalette(contentX, cardY, 2, entity, contentWidth);
		addColorEditor(contentX, cardY, entity, contentWidth);
		addContentButton(contentX, rowY(cardY, 4), contentWidth,
				entity ? "menu.shaderzen.esp_add_entity" : "menu.shaderzen.esp_add_block",
				UiButton.Style.PRIMARY, () -> {
					if (entity) {
						updateTargetedEntity(true);
					} else {
						updateTargetedBlock(true);
					}
				});
		addContentButton(contentX, rowY(cardY, 5), contentWidth,
				entity ? "menu.shaderzen.esp_remove_entity" : "menu.shaderzen.esp_remove_block",
				UiButton.Style.GHOST, () -> {
					if (entity) {
						updateTargetedEntity(false);
					} else {
						updateTargetedBlock(false);
					}
				});
		addContentButton(contentX, rowY(cardY, 6), contentWidth,
				entity ? "menu.shaderzen.esp_browse_entity" : "menu.shaderzen.esp_browse_block",
				UiButton.Style.PRIMARY, () -> openEspTargets(entity));
		addBooleanValueAt(contentX, rowY(cardY, 7), contentWidth, "esp_through_walls",
				entity ? config.entityEspThroughWalls() : config.blockEspThroughWalls(), () -> {
					if (entity) {
						config.toggleEntityEspThroughWalls();
					} else {
						config.toggleBlockEspThroughWalls();
					}
					controller.settingsChanged(minecraft);
				});
		if (entity) {
			addValueAt(contentX, rowY(cardY, 8), contentWidth, "esp_entity_group",
					() -> Component.translatable(config.entityEspGroup().translationKey()).getString(), () -> {
						config.cycleEntityEspGroup();
						controller.settingsChanged(minecraft);
					});
		} else {
			addValueAt(contentX, rowY(cardY, 8), contentWidth, "esp_block_group",
					() -> Component.translatable(config.blockEspGroup().translationKey()).getString(), () -> {
						config.cycleBlockEspGroup();
						controller.settingsChanged(minecraft);
					});
		}
		addEspPerformanceSettings(contentX, cardY, 9, entity, contentWidth);
		addEspRenderSettings(contentX, cardY, 12, entity, contentWidth);
		addContentButton(contentX, rowY(cardY, 28), contentWidth, "menu.shaderzen.esp_overrides_clear",
				UiButton.Style.GHOST, () -> clearEspTargetOverrides(entity));
	}

	private void resetFreecamSettings() {
		boolean changed = config.resetFreecamSettings();
		if (changed) {
			controller.settingsChanged(minecraft);
		}
		listStatus = Component.translatable(changed
				? "menu.shaderzen.freecam_settings_reset_done"
				: "menu.shaderzen.freecam_settings_reset_no_changes");
		listStatusColor = changed ? UiTheme.GREEN : UiTheme.MUTED;
		rebuildWidgets();
	}

	private void buildXrayDetailSettings(int cardY) {
		blockListEditor = createBlockListEditor(contentX, rowY(cardY, 1), contentWidth);
		int buttonY = rowY(cardY, 2);
		int firstWidth = Math.max(1, (contentWidth - 6) / 2);
		addContentButton(contentX, buttonY, firstWidth, "menu.shaderzen.save_list",
				UiButton.Style.PRIMARY, this::saveBlockList);
		addContentButton(contentX + firstWidth + 6, buttonY, Math.max(1, contentWidth - firstWidth - 6),
				"menu.shaderzen.reset_list", UiButton.Style.GHOST, this::resetBlockList);
		addXrayClipboardFormat(contentX, rowY(cardY, 3), contentWidth);
	}

	private void addXrayClipboardFormat(int x, int y, int width) {
		addValueAt(x, y, width, "xray_clipboard_format",
				() -> Component.translatable(config.xrayClipboardJson()
						? "menu.shaderzen.xray_format_json"
						: "menu.shaderzen.xray_format_ids").getString(),
				config::toggleXrayClipboardJson);
	}

	private void buildAutoCraftDetailSettings(int cardY) {
		addRangeAt(contentX, rowY(cardY, 1), contentWidth, "auto_craft_interval",
				CheatConfig.AUTO_CRAFT_INTERVAL_MIN, CheatConfig.AUTO_CRAFT_INTERVAL_MAX,
				config.autoCraftIntervalTicks(), value -> {
					config.setAutoCraftIntervalTicks(value);
					controller.settingsChanged(minecraft);
				});
		recipeEditor = createRecipeEditor(contentX, rowY(cardY, 2), contentWidth);
		addContentButton(contentX, rowY(cardY, 3), contentWidth, "menu.shaderzen.save_recipe",
				UiButton.Style.PRIMARY, this::saveRecipe);
		int transferWidth = Math.max(1, (contentWidth - ROW_GAP) / 2);
		addContentButton(contentX, rowY(cardY, 4), transferWidth, "menu.shaderzen.recipe_export",
				UiButton.Style.GHOST, this::exportRecipe);
		addContentButton(contentX + transferWidth + ROW_GAP, rowY(cardY, 4),
				Math.max(1, contentWidth - transferWidth - ROW_GAP), "menu.shaderzen.recipe_import",
				UiButton.Style.PRIMARY, this::importRecipe);
		addContentButton(contentX, rowY(cardY, 5), contentWidth, "menu.shaderzen.recipe_reset",
				UiButton.Style.GHOST, this::resetRecipe);
		addContentButton(contentX, rowY(cardY, 6), contentWidth, "menu.shaderzen.recipe_history",
				UiButton.Style.GHOST, this::cycleRecipeHistory);
		addContentButton(contentX, rowY(cardY, 7), contentWidth, "menu.shaderzen.recipe_history_clear",
				UiButton.Style.GHOST, this::clearRecipeHistory);
	}

	private void registerFeatureCatalog() {
		featureControls.clear();
		featureCatalog.clear();
		registerFeature("fly", "features", NativeCheatState.FLY_ENABLED, controller::toggleFly);
		registerFeature("speed", "features", NativeCheatState.SPEED_ENABLED, controller::toggleSpeed);
		registerFeature("fullbright", "features", NativeCheatState.FULLBRIGHT_ENABLED, controller::toggleFullbright);
		registerFeature("noclip", "features", NativeCheatState.NOCLIP_ENABLED, controller::toggleNoclip);
		registerFeature("xray", "blocks", NativeCheatState.XRAY_ENABLED, controller::toggleXray);
		registerFeature("reach", "features", NativeCheatState.REACH_ENABLED, controller::toggleReach);
		registerFeature("no_fall", "features", NativeCheatState.NO_FALL_ENABLED, controller::toggleNoFall);
		registerFeature("fast_break", "features", NativeCheatState.FAST_BREAK_ENABLED, controller::toggleFastBreak);
		registerFeature("auto_sprint", "features", NativeCheatState.AUTO_SPRINT_ENABLED, controller::toggleAutoSprint);
		registerFeature("high_jump", "features", NativeCheatState.HIGH_JUMP_ENABLED, controller::toggleHighJump);
		registerFeature("step", "features", NativeCheatState.STEP_ENABLED, controller::toggleStep);
		registerFeature("fake_lag", "features", NativeCheatState.FAKE_LAG_ENABLED, controller::toggleFakeLag);
		registerFeature("entity_esp", "esp", NativeCheatState.ENTITY_ESP_ENABLED, controller::toggleEntityEsp);
		registerFeature("block_esp", "esp", NativeCheatState.BLOCK_ESP_ENABLED, controller::toggleBlockEsp);
		registerFeature("auto_click", "features", NativeCheatState.AUTO_CLICK_ENABLED, controller::toggleAutoClick);
		registerFeature("freecam", "features", NativeCheatState.FREECAM_ENABLED, controller::toggleFreecam);
		registerFeature("auto_crit", "extras", NativeCheatState.AUTO_CRIT_ENABLED, controller::toggleAutoCrit);
		registerFeature("auto_breach_swap", "extras", NativeCheatState.AUTO_BREACH_SWAP_ENABLED,
				controller::toggleAutoBreachSwap);
		registerFeature("auto_mace", "extras", NativeCheatState.AUTO_MACE_ENABLED, controller::toggleAutoMace);
		registerFeature("auto_eat", "extras", NativeCheatState.AUTO_EAT_ENABLED, controller::toggleAutoEat);
		registerFeature("auto_totem", "extras", NativeCheatState.AUTO_TOTEM_ENABLED, controller::toggleAutoTotem);
		registerFeature("no_fog", "extras", NativeCheatState.NO_FOG_ENABLED, controller::toggleNoFog);
		registerFeature("auto_gap", "extras", NativeCheatState.AUTO_GAP_ENABLED, controller::toggleAutoGap);
		registerFeature("inv_move", "extras", NativeCheatState.INV_MOVE_ENABLED, controller::toggleInvMove);
		registerFeature("hitbox_size", "extras", NativeCheatState.HITBOX_SIZE_ENABLED, controller::toggleHitboxSize);
		registerFeature("auto_attack", "extras", NativeCheatState.AUTO_ATTACK_ENABLED, controller::toggleAutoAttack);
		registerFeature("auto_craft", "extras", NativeCheatState.AUTO_CRAFT_ENABLED, controller::toggleAutoCraft);
		registerFeature("anti_hunger", "extras", NativeCheatState.ANTI_HUNGER_ENABLED, controller::toggleAntiHunger);
		registerFeature("auto_respawn", "extras", NativeCheatState.AUTO_RESPAWN_ENABLED, controller::toggleAutoRespawn);
		registerFeature("anti_afk", "extras", NativeCheatState.ANTI_AFK_ENABLED, controller::toggleAntiAfk);
		registerFeature("auto_stun_slam", "combat", NativeCheatState.AUTO_STUN_SLAM_ENABLED,
				controller::toggleAutoStunSlam);
		registerFeature("aim_assist", "combat", NativeCheatState.AIM_ASSIST_ENABLED, controller::toggleAimAssist);
	}

	private void registerFeature(String feature, String featurePage, long flag, Consumer<Minecraft> toggle) {
		FeatureControl control = new FeatureControl(feature, featurePage, flag, toggle);
		featureControls.put(feature, control);
		featureCatalog.add(control);
	}

	private int buildCheatSearch(int y) {
		boolean compact = contentWidth < 220;
		int buttonWidth = Math.max(56, Math.min(82, contentWidth / 4));
		int editorWidth = compact ? contentWidth : Math.max(1, contentWidth - buttonWidth * 2 - 12);
		cheatSearchEditor = new UiEditBox(
				font,
				contentX,
				y,
				editorWidth,
				ROW_HEIGHT,
				Component.translatable("menu.shaderzen.search_label")
		);
		cheatSearchEditor.setMaxLength(64);
		cheatSearchEditor.setHint(Component.translatable("menu.shaderzen.search_hint"));
		cheatSearchEditor.setValue(cheatSearchQuery);
		cheatSearchEditor.setTextColor(UiTheme.TEXT);
		addContentWidget(cheatSearchEditor);
		if (compact) {
			int buttonY = y + ROW_HEIGHT + ROW_GAP;
			int firstWidth = Math.max(1, (contentWidth - 6) / 2);
			addContentButton(contentX, buttonY, firstWidth, "menu.shaderzen.search",
					UiButton.Style.PRIMARY, this::applyCheatSearch);
			addContentButton(contentX + firstWidth + 6, buttonY, Math.max(1, contentWidth - firstWidth - 6),
					"menu.shaderzen.search_clear", UiButton.Style.GHOST, this::clearCheatSearch);
			return buttonY + ROW_HEIGHT + ROW_GAP;
		}
		int searchX = contentX + editorWidth + 6;
		addContentButton(searchX, y, buttonWidth, "menu.shaderzen.search",
				UiButton.Style.PRIMARY, this::applyCheatSearch);
		addContentButton(searchX + buttonWidth + 6, y, buttonWidth, "menu.shaderzen.search_clear",
				UiButton.Style.GHOST, this::clearCheatSearch);
		return y + ROW_HEIGHT + ROW_GAP;
	}

	private void applyCheatSearch() {
		if (cheatSearchEditor == null) {
			return;
		}
		cheatSearchQuery = cheatSearchEditor.getValue();
		scrollOffset = 0;
		listStatus = null;
		rebuildWidgets();
	}

	private void clearCheatSearch() {
		cheatSearchQuery = "";
		cheatSearchPage = "all";
		scrollOffset = 0;
		listStatus = null;
		rebuildWidgets();
	}

	private void cycleCheatSearchCategory() {
		cheatSearchPage = switch (cheatSearchPage) {
			case "all" -> "favorites";
			case "favorites" -> "features";
			case "features" -> "esp";
			case "esp" -> "blocks";
			case "blocks" -> "extras";
			case "extras" -> "combat";
			default -> "all";
		};
		scrollOffset = 0;
		rebuildWidgets();
	}

	private String cheatSearchCategoryKey() {
		return switch (cheatSearchPage) {
			case "all" -> "menu.shaderzen.search_category_all";
			case "favorites" -> "menu.shaderzen.search_category_favorites";
			default -> "menu.shaderzen.tab." + cheatSearchPage;
		};
	}

	private void buildCheatSearchResults(int y) {
		List<CheatSearch.Entry> entries = featureCatalog.stream()
				.map(control -> new CheatSearch.Entry(
						control.feature(),
						control.page(),
						Component.translatable("feature.shaderzen." + control.feature()).getString()
				))
				.toList();
		List<CheatSearch.Entry> filtered = cheatSearchPage.equals("favorites")
				? CheatSearch.filterByFavorites(entries, config.favoriteFeatures())
				: CheatSearch.filterByPage(entries, cheatSearchPage);
		List<CheatSearch.Entry> matches = CheatSearch.filter(filtered, cheatSearchQuery);
		addTranslatableValueAt(contentX, y, contentWidth, "search_category",
				() -> Component.translatable(cheatSearchCategoryKey())
						.append(Component.literal(" • " + matches.size())),
				this::cycleCheatSearchCategory);
		int resultsY = y + ROW_HEIGHT + ROW_GAP;
		if (matches.isEmpty()) {
			addCard(contentX, resultsY, contentWidth, 1, "menu.shaderzen.search_results");
			addContentButton(contentX, rowY(resultsY, 0), contentWidth, "menu.shaderzen.search_empty",
					UiButton.Style.GHOST, this::clearCheatSearch);
			return;
		}
		addCard(contentX, resultsY, contentWidth, matches.size(), "menu.shaderzen.search_results");
		for (int index = 0; index < matches.size(); index++) {
			CheatSearch.Entry match = matches.get(index);
			FeatureControl control = featureControls.get(match.feature());
			int rowY = rowY(resultsY, index);
			int toggleWidth = Math.max(1, Math.min(58, contentWidth / 3));
			int settingsWidth = Math.max(1, contentWidth - toggleWidth - 6);
			addContentWidget(new UiButton(
					font,
					contentX,
					rowY,
					settingsWidth,
					ROW_HEIGHT,
					Component.literal(config.isFavoriteFeature(match.feature()) ? "★ " : "")
							.append(Component.translatable("feature.shaderzen." + match.feature())),
					Component.translatable("menu.shaderzen.tab." + match.page()),
					UiButton.Style.VALUE,
					false,
					() -> openFeature(match.feature())
			));
			addToggleControl(
					contentX + settingsWidth + 6,
					rowY,
					toggleWidth,
					match.feature(),
					control.flag(),
					control.toggle(),
					true
			);
		}
	}

	private void buildFeaturePage() {
		int contentY = buildCheatSearch(pageY());
		if (CheatSearch.normalize(cheatSearchQuery).isEmpty()) {
			buildFeatureCards(contentY);
		} else {
			buildCheatSearchResults(contentY);
		}
	}

	private void buildFeatureCards(int y) {
		int rightY = twoColumns ? y : y + cardHeight(8) + ROW_GAP;
		addCard(left, y, columnWidth, 8, "menu.shaderzen.section.basic");
		addCard(right, rightY, columnWidth, 39, "menu.shaderzen.section.advanced");
		addToggle(left, y, 0, "fly", NativeCheatState.FLY_ENABLED, controller::toggleFly);
		addToggle(left, y, 1, "speed", NativeCheatState.SPEED_ENABLED, controller::toggleSpeed);
		addToggle(left, y, 2, "fullbright", NativeCheatState.FULLBRIGHT_ENABLED, controller::toggleFullbright);
		addToggle(left, y, 3, "noclip", NativeCheatState.NOCLIP_ENABLED, controller::toggleNoclip);
		addToggle(left, y, 4, "xray", NativeCheatState.XRAY_ENABLED, controller::toggleXray);
		addToggle(left, y, 5, "reach", NativeCheatState.REACH_ENABLED, controller::toggleReach);
		addToggle(left, y, 6, "no_fall", NativeCheatState.NO_FALL_ENABLED, controller::toggleNoFall);
		addToggle(left, y, 7, "fast_break", NativeCheatState.FAST_BREAK_ENABLED, controller::toggleFastBreak);
		addToggle(right, rightY, 0, "auto_sprint", NativeCheatState.AUTO_SPRINT_ENABLED, controller::toggleAutoSprint);
		addToggle(right, rightY, 1, "high_jump", NativeCheatState.HIGH_JUMP_ENABLED, controller::toggleHighJump);
		addToggle(right, rightY, 2, "step", NativeCheatState.STEP_ENABLED, controller::toggleStep);
		addToggle(right, rightY, 3, "fake_lag", NativeCheatState.FAKE_LAG_ENABLED, controller::toggleFakeLag);
		addToggle(right, rightY, 4, "entity_esp", NativeCheatState.ENTITY_ESP_ENABLED, controller::toggleEntityEsp);
		addToggle(right, rightY, 5, "block_esp", NativeCheatState.BLOCK_ESP_ENABLED, controller::toggleBlockEsp);
		addToggle(right, rightY, 6, "auto_click", NativeCheatState.AUTO_CLICK_ENABLED, controller::toggleAutoClick);
		addToggle(right, rightY, 7, "freecam", NativeCheatState.FREECAM_ENABLED, controller::toggleFreecam);
		addHudToggle(right, rightY, 8);
		addCoordsHudToggle(right, rightY, 9);
		addTranslatableValueAt(right, rowY(rightY, 10), columnWidth, "hud_position",
				() -> Component.translatable(HudLayout.translationKey(config.hudPosition())),
				() -> config.cycleHudPosition());
		addTranslatableValueAt(right, rowY(rightY, 11), columnWidth, "coords_hud_position",
				() -> Component.translatable(HudLayout.translationKey(config.coordsHudPosition())),
				() -> config.cycleCoordsHudPosition());
		addBooleanValueAt(right, rowY(rightY, 12), columnWidth, "hud_background",
				config.hudBackgroundEnabled(), config::toggleHudBackground);
		addRangeAt(
				right,
				rowY(rightY, 13),
				columnWidth,
				"hud_background_opacity",
				CheatConfig.HUD_BACKGROUND_OPACITY_MIN,
				CheatConfig.HUD_BACKGROUND_OPACITY_MAX,
				config.hudBackgroundOpacity(),
				value -> config.setHudBackgroundOpacity(value)
		);
		addValueAt(right, rowY(rightY, 14), columnWidth, "hud_padding",
				() -> Integer.toString(config.hudPadding()), config::cycleHudPadding);
		addValueAt(right, rowY(rightY, 15), columnWidth, "hud_line_spacing",
				() -> Integer.toString(config.hudLineSpacing()), config::cycleHudLineSpacing);
		addBooleanValueAt(right, rowY(rightY, 16), columnWidth, "coords_hud_background",
				config.coordsHudBackgroundEnabled(), config::toggleCoordsHudBackground);
		addRangeAt(
				right,
				rowY(rightY, 17),
				columnWidth,
				"coords_hud_background_opacity",
				CheatConfig.HUD_BACKGROUND_OPACITY_MIN,
				CheatConfig.HUD_BACKGROUND_OPACITY_MAX,
				config.coordsHudBackgroundOpacity(),
				value -> config.setCoordsHudBackgroundOpacity(value)
		);
		addValueAt(right, rowY(rightY, 18), columnWidth, "coords_hud_padding",
				() -> Integer.toString(config.coordsHudPadding()), config::cycleCoordsHudPadding);
		addBooleanValueAt(right, rowY(rightY, 19), columnWidth, "coords_hud_direction",
				config.coordsHudShowDirection(), config::toggleCoordsHudShowDirection);
		addBooleanValueAt(right, rowY(rightY, 20), columnWidth, "coords_hud_fps",
				config.coordsHudShowFps(), config::toggleCoordsHudShowFps);
		addBooleanValueAt(right, rowY(rightY, 21), columnWidth, "coords_hud_dimension",
				config.coordsHudShowDimension(), config::toggleCoordsHudShowDimension);
		addBooleanValueAt(right, rowY(rightY, 22), columnWidth, "coords_hud_biome",
				config.coordsHudShowBiome(), config::toggleCoordsHudShowBiome);
		addBooleanValueAt(right, rowY(rightY, 23), columnWidth, "coords_hud_time",
				config.coordsHudShowTime(), config::toggleCoordsHudShowTime);
		addBooleanValueAt(right, rowY(rightY, 24), columnWidth, "coords_hud_chunk",
				config.coordsHudShowChunk(), config::toggleCoordsHudShowChunk);
		addValueAt(right, rowY(rightY, 25), columnWidth, "coords_hud_line_spacing",
				() -> Integer.toString(config.coordsHudLineSpacing()), config::cycleCoordsHudLineSpacing);
		addCoordsHudColorPalette(right, rightY, 26, columnWidth);
		addValueAt(right, rowY(rightY, 27), columnWidth, "coords_hud_decimals",
				() -> Integer.toString(config.coordsHudDecimalPlaces()), config::cycleCoordsHudDecimalPlaces);
		addBooleanValueAt(right, rowY(rightY, 28), columnWidth, "coords_hud_text_shadow",
				config.coordsHudTextShadow(), config::toggleCoordsHudTextShadow);
		addValueAt(right, rowY(rightY, 29), columnWidth, "hud_max_lines",
				() -> config.hudMaxLines() == 0
						? Component.translatable("menu.shaderzen.esp_unlimited").getString()
						: Integer.toString(config.hudMaxLines()),
				config::cycleHudMaxLines);
		addBooleanValueAt(right, rowY(rightY, 30), columnWidth, "hud_text_shadow",
				config.hudTextShadow(), config::toggleHudTextShadow);
		addBooleanValueAt(right, rowY(rightY, 31), columnWidth, "hud_show_title",
				config.hudShowTitle(), config::toggleHudShowTitle);
		addBooleanValueAt(right, rowY(rightY, 32), columnWidth, "hud_show_title_count",
				config.hudShowTitleCount(), config::toggleHudShowTitleCount);
		addBooleanValueAt(right, rowY(rightY, 33), columnWidth, "hud_show_panic",
				config.hudShowPanic(), config::toggleHudShowPanic);
		addBooleanValueAt(right, rowY(rightY, 34), columnWidth, "coords_hud_block_light",
				config.coordsHudShowBlockLight(), config::toggleCoordsHudShowBlockLight);
		addBooleanValueAt(right, rowY(rightY, 35), columnWidth, "coords_hud_sky_light",
				config.coordsHudShowSkyLight(), config::toggleCoordsHudShowSkyLight);
		addBooleanValueAt(right, rowY(rightY, 36), columnWidth, "hud_sort_alphabetically",
				config.hudSortAlphabetically(), config::toggleHudSortAlphabetically);
		addBooleanValueAt(right, rowY(rightY, 37), columnWidth, "coords_hud_day",
				config.coordsHudShowDay(), config::toggleCoordsHudShowDay);
		addValueAt(right, rowY(rightY, 38), columnWidth, "hud_sort_direction",
				() -> Component.translatable(config.hudSortDescending()
						? "menu.shaderzen.hud_sort_descending"
						: "menu.shaderzen.hud_sort_ascending").getString(),
				config::toggleHudSortDescending);
		int profilesY = Math.max(y + cardHeight(8), rightY + cardHeight(39)) + ROW_GAP;
		buildProfileCard(profilesY);
	}

	private void buildProfileCard(int y) {
		List<String> allProfiles = profileStore.listProfiles();
		List<String> profiles = profileStore.filterProfiles(profileSearch, profileRecentFirst);
		int rows = 5 + Math.max(1, profiles.size() * 4);
		addCard(contentX, y, contentWidth, rows, "menu.shaderzen.section.profiles");
		int buttonWidth = Math.max(64, Math.min(96, contentWidth / 4));
		int editorWidth = Math.max(1, contentWidth - buttonWidth - 6);
		UiEditBox editor = new UiEditBox(
				font,
				contentX,
				rowY(y, 0),
				editorWidth,
				ROW_HEIGHT,
				Component.translatable("menu.shaderzen.profile_name_hint")
		);
		editor.setMaxLength(32);
		editor.setHint(Component.translatable("menu.shaderzen.profile_name_hint"));
		editor.setTextColor(UiTheme.TEXT);
		addContentWidget(editor);
		profileNameEditor = editor;
		addContentButton(
				contentX + editorWidth + 6,
				rowY(y, 0),
				buttonWidth,
				"menu.shaderzen.profile_save",
				UiButton.Style.PRIMARY,
				this::saveProfile
		);
		int searchButtonWidth = Math.max(48, Math.min(72, contentWidth / 5));
		int searchEditorWidth = Math.max(1, contentWidth - searchButtonWidth * 2 - ROW_GAP * 2);
		profileSearchEditor = new UiEditBox(
				font,
				contentX,
				rowY(y, 1),
				searchEditorWidth,
				ROW_HEIGHT,
				Component.translatable("menu.shaderzen.profile_search_hint")
		);
		profileSearchEditor.setMaxLength(64);
		profileSearchEditor.setHint(Component.translatable("menu.shaderzen.profile_search_hint"));
		profileSearchEditor.setValue(profileSearch);
		profileSearchEditor.setTextColor(UiTheme.TEXT);
		addContentWidget(profileSearchEditor);
		addContentButton(
				contentX + searchEditorWidth + ROW_GAP,
				rowY(y, 1),
				searchButtonWidth,
				"menu.shaderzen.search",
				UiButton.Style.PRIMARY,
				this::applyProfileSearch
		);
		addContentButton(
				contentX + searchEditorWidth + searchButtonWidth + ROW_GAP * 2,
				rowY(y, 1),
				Math.max(1, contentWidth - searchEditorWidth - searchButtonWidth - ROW_GAP * 2),
				"menu.shaderzen.search_clear",
				UiButton.Style.GHOST,
				this::clearProfileSearch
		);
		int transferWidth = Math.max(1, (contentWidth - ROW_GAP) / 2);
		addContentButton(
				contentX,
				rowY(y, 2),
				transferWidth,
				"menu.shaderzen.profile_export",
				UiButton.Style.GHOST,
				this::exportProfile
		);
		addContentButton(
				contentX + transferWidth + ROW_GAP,
				rowY(y, 2),
				Math.max(1, contentWidth - transferWidth - ROW_GAP),
				"menu.shaderzen.profile_import",
				UiButton.Style.PRIMARY,
				this::importProfile
		);
		addTranslatableValueAt(contentX, rowY(y, 3), contentWidth, "profile_sort",
				() -> Component.translatable(profileRecentFirst
						? "menu.shaderzen.profile_sort_recent"
						: "menu.shaderzen.profile_sort_name"),
				() -> {
					profileRecentFirst = !profileRecentFirst;
					rebuildWidgets();
				});
		addContentButton(contentX, rowY(y, 4), transferWidth, "menu.shaderzen.config_export",
				UiButton.Style.GHOST, this::exportActiveConfig);
		addContentButton(contentX + transferWidth + ROW_GAP, rowY(y, 4),
				Math.max(1, contentWidth - transferWidth - ROW_GAP), "menu.shaderzen.config_import",
				UiButton.Style.PRIMARY, this::importActiveConfig);
		if (profiles.isEmpty()) {
			String emptyKey = allProfiles.isEmpty()
					? "menu.shaderzen.no_profiles"
					: "menu.shaderzen.profile_search_empty";
			addContentWidget(new UiButton(
					font,
					contentX,
					rowY(y, 5),
					contentWidth,
					ROW_HEIGHT,
					Component.translatable(emptyKey),
					null,
					UiButton.Style.GHOST,
					false,
					() -> {
					}
			));
			return;
		}
		for (int index = 0; index < profiles.size(); index++) {
			String profile = profiles.get(index);
			int entryRow = 5 + index * 4;
			int entryY = rowY(y, entryRow);
			int deleteWidth = Math.max(48, Math.min(72, contentWidth / 5));
			int loadWidth = deleteWidth;
			int nameWidth = Math.max(1, contentWidth - loadWidth - deleteWidth - 12);
			addContentWidget(new UiButton(
					font,
					contentX,
					entryY,
					nameWidth,
					ROW_HEIGHT,
					Component.literal(profile),
					null,
					UiButton.Style.VALUE,
					false,
					() -> loadProfile(profile)
			));
			addContentButton(
					contentX + nameWidth + 6,
					entryY,
					loadWidth,
					"menu.shaderzen.profile_load",
					UiButton.Style.PRIMARY,
					() -> loadProfile(profile)
			);
			addContentButton(
					contentX + nameWidth + 6 + loadWidth + 6,
					entryY,
					deleteWidth,
					"menu.shaderzen.profile_delete",
					UiButton.Style.DANGER,
					() -> deleteProfile(profile)
			);
			int actionWidth = Math.max(1, (contentWidth - ROW_GAP) / 2);
			addContentButton(
					contentX,
					rowY(y, entryRow + 1),
					actionWidth,
					"menu.shaderzen.profile_duplicate",
					UiButton.Style.GHOST,
					() -> duplicateProfile(profile)
			);
			addContentButton(
					contentX + actionWidth + ROW_GAP,
					rowY(y, entryRow + 1),
					Math.max(1, contentWidth - actionWidth - ROW_GAP),
					"menu.shaderzen.profile_rename",
					UiButton.Style.GHOST,
					() -> renameProfile(profile)
			);
			UiButton restoreButton = new UiButton(
					font,
					contentX,
					rowY(y, entryRow + 2),
					contentWidth,
					ROW_HEIGHT,
					Component.translatable("menu.shaderzen.profile_restore"),
					null,
					UiButton.Style.GHOST,
					false,
					() -> restoreProfileBackup(profile)
			);
			restoreButton.active = profileStore.hasBackup(profile);
			addContentWidget(restoreButton);
			UiButton exportBackupButton = new UiButton(
					font,
					contentX,
					rowY(y, entryRow + 3),
					actionWidth,
					ROW_HEIGHT,
					Component.translatable("menu.shaderzen.profile_backup_export"),
					null,
					UiButton.Style.GHOST,
					false,
					() -> exportProfileBackup(profile)
			);
			exportBackupButton.active = profileStore.hasBackup(profile);
			addContentWidget(exportBackupButton);
			UiButton deleteBackupButton = new UiButton(
					font,
					contentX + actionWidth + ROW_GAP,
					rowY(y, entryRow + 3),
					Math.max(1, contentWidth - actionWidth - ROW_GAP),
					ROW_HEIGHT,
					Component.translatable("menu.shaderzen.profile_backup_delete"),
					null,
					UiButton.Style.DANGER,
					false,
					() -> deleteProfileBackup(profile)
			);
			deleteBackupButton.active = profileStore.hasBackup(profile);
			addContentWidget(deleteBackupButton);
		}
	}

	private void applyProfileSearch() {
		profileSearch = profileSearchEditor == null ? "" : profileSearchEditor.getValue();
		scrollOffset = 0;
		rebuildWidgets();
	}

	private void clearProfileSearch() {
		profileSearch = "";
		scrollOffset = 0;
		rebuildWidgets();
	}

	private void saveProfile() {
		String name;
		try {
			name = normalizedProfileName();
		} catch (IllegalArgumentException exception) {
			listStatus = Component.translatable("menu.shaderzen.profile_invalid_name");
			listStatusColor = UiTheme.RED;
			return;
		}
		try {
			profileStore.saveProfile(name, config.exportJson());
			listStatus = Component.translatable("menu.shaderzen.profile_saved", name);
			listStatusColor = UiTheme.GREEN;
		} catch (IOException | RuntimeException exception) {
			listStatus = Component.translatable("menu.shaderzen.profile_save_failed");
			listStatusColor = UiTheme.RED;
			return;
		}
		rebuildWidgets();
	}

	private void duplicateProfile(String sourceName) {
		String newName;
		try {
			newName = normalizedProfileName();
		} catch (IllegalArgumentException exception) {
			listStatus = Component.translatable("menu.shaderzen.profile_invalid_name");
			listStatusColor = UiTheme.RED;
			return;
		}
		try {
			profileStore.duplicateProfile(sourceName, newName);
			listStatus = Component.translatable("menu.shaderzen.profile_duplicated", sourceName, newName);
			listStatusColor = UiTheme.GREEN;
		} catch (FileAlreadyExistsException exception) {
			listStatus = Component.translatable("menu.shaderzen.profile_duplicate_conflict", newName);
			listStatusColor = UiTheme.RED;
			return;
		} catch (IOException | RuntimeException exception) {
			listStatus = Component.translatable("menu.shaderzen.profile_duplicate_failed");
			listStatusColor = UiTheme.RED;
			return;
		}
		rebuildWidgets();
	}

	private void renameProfile(String oldName) {
		String newName;
		try {
			newName = normalizedProfileName();
		} catch (IllegalArgumentException exception) {
			listStatus = Component.translatable("menu.shaderzen.profile_invalid_name");
			listStatusColor = UiTheme.RED;
			return;
		}
		try {
			profileStore.renameProfile(oldName, newName);
			listStatus = Component.translatable("menu.shaderzen.profile_renamed", oldName, newName);
			listStatusColor = UiTheme.GREEN;
		} catch (FileAlreadyExistsException exception) {
			listStatus = Component.translatable("menu.shaderzen.profile_rename_conflict", newName);
			listStatusColor = UiTheme.RED;
			return;
		} catch (IOException | RuntimeException exception) {
			listStatus = Component.translatable("menu.shaderzen.profile_rename_failed");
			listStatusColor = UiTheme.RED;
			return;
		}
		rebuildWidgets();
	}

	private void exportProfile() {
		String name;
		try {
			name = normalizedProfileName();
		} catch (IllegalArgumentException exception) {
			listStatus = Component.translatable("menu.shaderzen.profile_invalid_name");
			listStatusColor = UiTheme.RED;
			return;
		}
		try {
			String json = profileStore.exportProfile(name, NativeCheatState.SPEED_LEVEL_COUNT);
			minecraft.keyboardHandler.setClipboard(json);
			listStatus = Component.translatable("menu.shaderzen.profile_exported", name);
			listStatusColor = UiTheme.GREEN;
		} catch (IOException | RuntimeException exception) {
			listStatus = Component.translatable("menu.shaderzen.profile_export_failed");
			listStatusColor = UiTheme.RED;
		}
	}

	private void importProfile() {
		String name;
		try {
			name = normalizedProfileName();
		} catch (IllegalArgumentException exception) {
			listStatus = Component.translatable("menu.shaderzen.profile_invalid_name");
			listStatusColor = UiTheme.RED;
			return;
		}
		try {
			profileStore.importProfile(
					name,
					minecraft.keyboardHandler.getClipboard(),
					NativeCheatState.SPEED_LEVEL_COUNT
			);
			listStatus = Component.translatable("menu.shaderzen.profile_imported", name);
			listStatusColor = UiTheme.GREEN;
		} catch (IOException | RuntimeException exception) {
			listStatus = Component.translatable("menu.shaderzen.profile_import_failed");
			listStatusColor = UiTheme.RED;
			return;
		}
		rebuildWidgets();
	}

	private void exportActiveConfig() {
		minecraft.keyboardHandler.setClipboard(config.exportJson());
		listStatus = Component.translatable("menu.shaderzen.config_exported");
		listStatusColor = UiTheme.GREEN;
	}

	private void importActiveConfig() {
		if (!config.importJson(minecraft.keyboardHandler.getClipboard())) {
			listStatus = Component.translatable("menu.shaderzen.config_import_failed");
			listStatusColor = UiTheme.RED;
			return;
		}
		controller.settingsChanged(minecraft);
		listStatus = Component.translatable("menu.shaderzen.config_imported");
		listStatusColor = UiTheme.GREEN;
		rebuildWidgets();
	}

	private String normalizedProfileName() {
		EditBox editor = profileNameEditor;
		return ProfileStore.normalizeName(editor == null ? "" : editor.getValue());
	}

	private void restoreProfileBackup(String name) {
		try {
			profileStore.restoreProfileBackup(name, NativeCheatState.SPEED_LEVEL_COUNT);
			listStatus = Component.translatable("menu.shaderzen.profile_restored", name);
			listStatusColor = UiTheme.GREEN;
		} catch (IOException | RuntimeException exception) {
			listStatus = Component.translatable("menu.shaderzen.profile_restore_failed", name);
			listStatusColor = UiTheme.RED;
			return;
		}
		rebuildWidgets();
	}

	private void exportProfileBackup(String name) {
		try {
			String json = profileStore.exportProfileBackup(name, NativeCheatState.SPEED_LEVEL_COUNT);
			minecraft.keyboardHandler.setClipboard(json);
			listStatus = Component.translatable("menu.shaderzen.profile_backup_exported", name);
			listStatusColor = UiTheme.GREEN;
		} catch (IOException | RuntimeException exception) {
			listStatus = Component.translatable("menu.shaderzen.profile_backup_export_failed", name);
			listStatusColor = UiTheme.RED;
		}
	}

	private void deleteProfileBackup(String name) {
		boolean deleted;
		try {
			deleted = profileStore.deleteProfileBackup(name);
		} catch (RuntimeException exception) {
			deleted = false;
		}
		if (!deleted) {
			listStatus = Component.translatable("menu.shaderzen.profile_backup_delete_failed", name);
			listStatusColor = UiTheme.RED;
			return;
		}
		listStatus = Component.translatable("menu.shaderzen.profile_backup_deleted", name);
		listStatusColor = UiTheme.GREEN;
		rebuildWidgets();
	}

	private void loadProfile(String name) {
		boolean loaded;
		try {
			loaded = config.importJson(profileStore.loadProfile(name));
		} catch (IOException | RuntimeException exception) {
			loaded = false;
		}
		if (!loaded) {
			listStatus = Component.translatable("menu.shaderzen.profile_load_failed");
			listStatusColor = UiTheme.RED;
			return;
		}
		controller.settingsChanged(minecraft);
		listStatus = Component.translatable("menu.shaderzen.profile_loaded", name);
		listStatusColor = UiTheme.GREEN;
		rebuildWidgets();
	}

	private void deleteProfile(String name) {
		boolean deleted;
		try {
			deleted = profileStore.deleteProfile(name);
		} catch (RuntimeException exception) {
			deleted = false;
		}
		if (!deleted) {
			listStatus = Component.translatable("menu.shaderzen.profile_delete_failed");
			listStatusColor = UiTheme.RED;
			return;
		}
		listStatus = Component.translatable("menu.shaderzen.profile_deleted", name);
		listStatusColor = UiTheme.GREEN;
		rebuildWidgets();
	}

	private void buildExtrasPage() {
		int y = pageY();
		int rightY = twoColumns ? y : y + cardHeight(7) + ROW_GAP;
		addCard(left, y, columnWidth, 7, "menu.shaderzen.section.automation");
		addCard(right, rightY, columnWidth, 7, "menu.shaderzen.section.combat_world");
		addToggle(left, y, 0, "auto_crit", NativeCheatState.AUTO_CRIT_ENABLED, controller::toggleAutoCrit);
		addToggle(left, y, 1, "auto_breach_swap", NativeCheatState.AUTO_BREACH_SWAP_ENABLED, controller::toggleAutoBreachSwap);
		addToggle(left, y, 2, "auto_mace", NativeCheatState.AUTO_MACE_ENABLED, controller::toggleAutoMace);
		addToggle(left, y, 3, "auto_eat", NativeCheatState.AUTO_EAT_ENABLED, controller::toggleAutoEat);
		addToggle(left, y, 4, "auto_totem", NativeCheatState.AUTO_TOTEM_ENABLED, controller::toggleAutoTotem);
		addToggle(left, y, 5, "no_fog", NativeCheatState.NO_FOG_ENABLED, controller::toggleNoFog);
		addToggle(left, y, 6, "auto_gap", NativeCheatState.AUTO_GAP_ENABLED, controller::toggleAutoGap);
		addToggle(right, rightY, 0, "inv_move", NativeCheatState.INV_MOVE_ENABLED, controller::toggleInvMove);
		addToggle(right, rightY, 1, "hitbox_size", NativeCheatState.HITBOX_SIZE_ENABLED, controller::toggleHitboxSize);
		addToggle(right, rightY, 2, "auto_attack", NativeCheatState.AUTO_ATTACK_ENABLED, controller::toggleAutoAttack);
		addToggle(right, rightY, 3, "auto_craft", NativeCheatState.AUTO_CRAFT_ENABLED, controller::toggleAutoCraft);
		addToggle(right, rightY, 4, "anti_hunger", NativeCheatState.ANTI_HUNGER_ENABLED, controller::toggleAntiHunger);
		addToggle(right, rightY, 5, "auto_respawn", NativeCheatState.AUTO_RESPAWN_ENABLED, controller::toggleAutoRespawn);
		addToggle(right, rightY, 6, "anti_afk", NativeCheatState.ANTI_AFK_ENABLED, controller::toggleAntiAfk);
		int recipeY = rightY + cardHeight(7) + ROW_GAP;
		addCard(contentX, recipeY, contentWidth, 6, "menu.shaderzen.section.recipe");
		int recipeWidth = Math.max(1, contentWidth - 24);
		recipeEditor = createRecipeEditor(contentX + 12, rowY(recipeY, 0), recipeWidth);
		addContentButton(
				contentX + 12,
				rowY(recipeY, 1),
				recipeWidth,
				"menu.shaderzen.save_recipe",
				UiButton.Style.PRIMARY,
				this::saveRecipe
		);
		int transferWidth = Math.max(1, (recipeWidth - ROW_GAP) / 2);
		addContentButton(
				contentX + 12,
				rowY(recipeY, 2),
				transferWidth,
				"menu.shaderzen.recipe_export",
				UiButton.Style.GHOST,
				this::exportRecipe
		);
		addContentButton(
				contentX + 12 + transferWidth + ROW_GAP,
				rowY(recipeY, 2),
				Math.max(1, recipeWidth - transferWidth - ROW_GAP),
				"menu.shaderzen.recipe_import",
				UiButton.Style.PRIMARY,
				this::importRecipe
		);
		addContentButton(
				contentX + 12,
				rowY(recipeY, 3),
				recipeWidth,
				"menu.shaderzen.recipe_reset",
				UiButton.Style.GHOST,
				this::resetRecipe
		);
		addContentButton(
				contentX + 12,
				rowY(recipeY, 4),
				recipeWidth,
				"menu.shaderzen.recipe_history",
				UiButton.Style.GHOST,
				this::cycleRecipeHistory
		);
		addContentButton(
				contentX + 12,
				rowY(recipeY, 5),
				recipeWidth,
				"menu.shaderzen.recipe_history_clear",
				UiButton.Style.GHOST,
				this::clearRecipeHistory
		);
	}

	private void buildCombatPage() {
		int y = pageY();
		int rightY = twoColumns ? y : y + cardHeight(1) + ROW_GAP;
		addCard(left, y, columnWidth, 1, "menu.shaderzen.section.stun");
		addCard(right, rightY, columnWidth, 6, "menu.shaderzen.section.aim");
		addToggle(left, y, 0, "auto_stun_slam", NativeCheatState.AUTO_STUN_SLAM_ENABLED, controller::toggleAutoStunSlam);
		addToggle(right, rightY, 0, "aim_assist", NativeCheatState.AIM_ASSIST_ENABLED, controller::toggleAimAssist);
		addValue(right, rightY, 1, "aim_assist_range", () -> format(config.aimAssistRange(), 0), () -> {
			config.cycleAimAssistRange();
			controller.settingsChanged(minecraft);
		});
		addValue(right, rightY, 2, "aim_assist_strength", () -> format(config.aimAssistStrength() * 100.0F, 0), () -> {
			config.cycleAimAssistStrength();
			controller.settingsChanged(minecraft);
		});
		addValue(right, rightY, 3, "aim_assist_fov", () -> format(config.aimAssistFov(), 0), () -> {
			config.cycleAimAssistFov();
			controller.settingsChanged(minecraft);
		});
		addValue(right, rightY, 4, "aim_assist_max_step", () -> format(config.aimAssistMaxStep(), 0), () -> {
			config.cycleAimAssistMaxStep();
			controller.settingsChanged(minecraft);
		});
		addValue(right, rightY, 5, "aim_assist_target_margin",
				() -> format(config.aimAssistTargetMargin() * 100.0F, 0), () -> {
					config.cycleAimAssistTargetMargin();
					controller.settingsChanged(minecraft);
				});
	}

	private void buildEspPage() {
		int y = pageY();
		int rightY = twoColumns ? y : y + cardHeight(28) + ROW_GAP;
		addCard(left, y, columnWidth, 28, "menu.shaderzen.section.entity_esp");
		addCard(right, rightY, columnWidth, 28, "menu.shaderzen.section.block_esp");
		addToggle(left, y, 0, "entity_esp", NativeCheatState.ENTITY_ESP_ENABLED, controller::toggleEntityEsp);
		addToggle(right, rightY, 0, "block_esp", NativeCheatState.BLOCK_ESP_ENABLED, controller::toggleBlockEsp);
		addRangeAt(left, rowY(y, 1), columnWidth, "entity_esp_range",
				CheatConfig.ESP_RANGE_MIN, CheatConfig.ESP_RANGE_MAX, (int) config.entityEspRange(), value -> {
					config.setEntityEspRange(value);
					controller.settingsChanged(minecraft);
				});
		addRangeAt(right, rowY(rightY, 1), columnWidth, "block_esp_range",
				CheatConfig.ESP_RANGE_MIN, CheatConfig.ESP_RANGE_MAX, config.blockEspRange(), value -> {
					config.setBlockEspRange(value);
					controller.settingsChanged(minecraft);
				});
		addColorPalette(left, y, 2, true, columnWidth);
		addColorPalette(right, rightY, 2, false, columnWidth);
		addColorEditor(left, y, true, columnWidth);
		addColorEditor(right, rightY, false, columnWidth);
		addContentButton(
				left,
				rowY(y, 4),
				columnWidth,
				"menu.shaderzen.esp_add_entity",
				UiButton.Style.PRIMARY,
				() -> updateTargetedEntity(true)
		);
		addContentButton(
				right,
				rowY(rightY, 4),
				columnWidth,
				"menu.shaderzen.esp_add_block",
				UiButton.Style.PRIMARY,
				() -> updateTargetedBlock(true)
		);
		addContentButton(
				left,
				rowY(y, 5),
				columnWidth,
				"menu.shaderzen.esp_remove_entity",
				UiButton.Style.GHOST,
				() -> updateTargetedEntity(false)
		);
		addContentButton(
				right,
				rowY(rightY, 5),
				columnWidth,
				"menu.shaderzen.esp_remove_block",
				UiButton.Style.GHOST,
				() -> updateTargetedBlock(false)
		);
		addContentButton(
				left,
				rowY(y, 6),
				columnWidth,
				"menu.shaderzen.esp_browse_entity",
				UiButton.Style.PRIMARY,
				() -> openEspTargets(true)
		);
		addContentButton(
				right,
				rowY(rightY, 6),
				columnWidth,
				"menu.shaderzen.esp_browse_block",
				UiButton.Style.PRIMARY,
				() -> openEspTargets(false)
		);
		addBooleanValueAt(left, rowY(y, 7), columnWidth, "esp_through_walls",
				config.entityEspThroughWalls(), () -> {
					config.toggleEntityEspThroughWalls();
					controller.settingsChanged(minecraft);
				});
		addBooleanValueAt(right, rowY(rightY, 7), columnWidth, "esp_through_walls",
				config.blockEspThroughWalls(), () -> {
					config.toggleBlockEspThroughWalls();
					controller.settingsChanged(minecraft);
				});
		addValueAt(left, rowY(y, 8), columnWidth, "esp_entity_group",
				() -> Component.translatable(config.entityEspGroup().translationKey()).getString(), () -> {
					config.cycleEntityEspGroup();
					controller.settingsChanged(minecraft);
				});
		addValueAt(right, rowY(rightY, 8), columnWidth, "esp_block_group",
				() -> Component.translatable(config.blockEspGroup().translationKey()).getString(), () -> {
					config.cycleBlockEspGroup();
					controller.settingsChanged(minecraft);
				});
		addEspPerformanceSettings(left, y, 9, true, columnWidth);
		addEspPerformanceSettings(right, rightY, 9, false, columnWidth);
		addEspRenderSettings(left, y, 12, true, columnWidth);
		addEspRenderSettings(right, rightY, 12, false, columnWidth);
		int presetsY = Math.max(y + cardHeight(28), rightY + cardHeight(28)) + ROW_GAP;
		int presetRows = buildEspPresetCard(presetsY);
		buildEspTemplateCard(presetsY + cardHeight(presetRows) + ROW_GAP);
	}

	private int buildEspPresetCard(int y) {
		List<String> allPresets = espTargetPresetStore.listPresets();
		List<String> presets = espTargetPresetStore.filterPresets(espPresetSearch, espPresetRecentFirst);
		int rows = 5 + Math.max(1, presets.size() * 3);
		addCard(contentX, y, contentWidth, rows, "menu.shaderzen.section.esp_presets");
		int saveWidth = Math.max(64, Math.min(112, contentWidth / 4));
		int editorWidth = Math.max(1, contentWidth - saveWidth - 6);
		UiEditBox editor = new UiEditBox(
				font,
				contentX,
				rowY(y, 0),
				editorWidth,
				ROW_HEIGHT,
				Component.translatable("menu.shaderzen.esp_preset_name_hint")
		);
		editor.setMaxLength(32);
		editor.setHint(Component.translatable("menu.shaderzen.esp_preset_name_hint"));
		editor.setTextColor(UiTheme.TEXT);
		addContentWidget(editor);
		espPresetNameEditor = editor;
		addContentButton(
				contentX + editorWidth + 6,
				rowY(y, 0),
				saveWidth,
				"menu.shaderzen.esp_preset_save",
				UiButton.Style.PRIMARY,
				this::saveEspPreset
		);
		int searchButtonWidth = Math.max(48, Math.min(72, contentWidth / 5));
		int searchEditorWidth = Math.max(1, contentWidth - searchButtonWidth * 2 - ROW_GAP * 2);
		espPresetSearchEditor = new UiEditBox(
				font,
				contentX,
				rowY(y, 1),
				searchEditorWidth,
				ROW_HEIGHT,
				Component.translatable("menu.shaderzen.esp_preset_search_hint")
		);
		espPresetSearchEditor.setMaxLength(64);
		espPresetSearchEditor.setHint(Component.translatable("menu.shaderzen.esp_preset_search_hint"));
		espPresetSearchEditor.setValue(espPresetSearch);
		espPresetSearchEditor.setTextColor(UiTheme.TEXT);
		addContentWidget(espPresetSearchEditor);
		addContentButton(
				contentX + searchEditorWidth + ROW_GAP,
				rowY(y, 1),
				searchButtonWidth,
				"menu.shaderzen.search",
				UiButton.Style.PRIMARY,
				this::applyEspPresetSearch
		);
		addContentButton(
				contentX + searchEditorWidth + searchButtonWidth + ROW_GAP * 2,
				rowY(y, 1),
				Math.max(1, contentWidth - searchEditorWidth - searchButtonWidth - ROW_GAP * 2),
				"menu.shaderzen.search_clear",
				UiButton.Style.GHOST,
				this::clearEspPresetSearch
		);
		int transferWidth = Math.max(1, (contentWidth - ROW_GAP) / 2);
		addContentButton(
				contentX,
				rowY(y, 2),
				transferWidth,
				"menu.shaderzen.esp_preset_export",
				UiButton.Style.GHOST,
				this::exportEspPreset
		);
		addContentButton(
				contentX + transferWidth + ROW_GAP,
				rowY(y, 2),
				Math.max(1, contentWidth - transferWidth - ROW_GAP),
				"menu.shaderzen.esp_preset_import",
				UiButton.Style.PRIMARY,
				this::importEspPreset
		);
		addValueAt(contentX, rowY(y, 3), contentWidth, "esp_preset_sort",
				() -> Component.translatable(espPresetRecentFirst
						? "menu.shaderzen.esp_preset_sort_recent"
						: "menu.shaderzen.esp_preset_sort_name").getString(),
				() -> {
					espPresetRecentFirst = !espPresetRecentFirst;
				});
		addBooleanValueAt(contentX, rowY(y, 4), contentWidth, "esp_preset_import_append",
				espPresetImportAppend, () -> espPresetImportAppend = !espPresetImportAppend);
		if (presets.isEmpty()) {
			String emptyKey = allPresets.isEmpty()
					? "menu.shaderzen.no_esp_presets"
					: "menu.shaderzen.esp_preset_search_empty";
			addContentWidget(new UiButton(
					font,
					contentX,
					rowY(y, 5),
					contentWidth,
					ROW_HEIGHT,
					Component.translatable(emptyKey),
					null,
					UiButton.Style.GHOST,
					false,
					() -> {
					}
			));
			return rows;
		}
		for (int index = 0; index < presets.size(); index++) {
			String preset = presets.get(index);
			int entryRow = 5 + index * 3;
			int entryY = rowY(y, entryRow);
			int loadWidth = Math.max(48, Math.min(72, contentWidth / 4));
			int nameWidth = Math.max(1, contentWidth - loadWidth - ROW_GAP);
			addContentWidget(new UiButton(
					font,
					contentX,
					entryY,
					nameWidth,
					ROW_HEIGHT,
					Component.literal(preset),
					null,
					UiButton.Style.VALUE,
					false,
					() -> loadEspPreset(preset)
			));
			addContentButton(
					contentX + nameWidth + ROW_GAP,
					entryY,
					loadWidth,
					"menu.shaderzen.esp_preset_load",
					UiButton.Style.PRIMARY,
					() -> loadEspPreset(preset)
			);
			int actionY = rowY(y, entryRow + 1);
			int actionWidth = Math.max(1, (contentWidth - ROW_GAP * 2) / 3);
			addContentButton(
					contentX,
					actionY,
					actionWidth,
					"menu.shaderzen.esp_preset_duplicate",
					UiButton.Style.GHOST,
					() -> duplicateEspPreset(preset)
			);
			addContentButton(
					contentX + actionWidth + ROW_GAP,
					actionY,
					actionWidth,
					"menu.shaderzen.esp_preset_rename",
					UiButton.Style.GHOST,
					() -> renameEspPreset(preset)
			);
			addContentButton(
					contentX + (actionWidth + ROW_GAP) * 2,
					actionY,
					Math.max(1, contentWidth - (actionWidth + ROW_GAP) * 2),
					"menu.shaderzen.esp_preset_delete",
					UiButton.Style.DANGER,
					() -> deleteEspPreset(preset)
			);
			int backupY = rowY(y, entryRow + 2);
			boolean hasBackup = espTargetPresetStore.hasPresetBackup(preset);
			addContentButton(
					contentX,
					backupY,
					actionWidth,
					"menu.shaderzen.esp_preset_backup_restore",
					UiButton.Style.GHOST,
					hasBackup,
					() -> restoreEspPresetBackup(preset)
			);
			addContentButton(
					contentX + actionWidth + ROW_GAP,
					backupY,
					actionWidth,
					"menu.shaderzen.esp_preset_backup_export",
					UiButton.Style.GHOST,
					hasBackup,
					() -> exportEspPresetBackup(preset)
			);
			addContentButton(
					contentX + (actionWidth + ROW_GAP) * 2,
					backupY,
					Math.max(1, contentWidth - (actionWidth + ROW_GAP) * 2),
					"menu.shaderzen.esp_preset_backup_delete",
					UiButton.Style.DANGER,
					hasBackup,
					() -> deleteEspPresetBackup(preset)
			);
		}
		return rows;
	}

	private void applyEspPresetSearch() {
		espPresetSearch = espPresetSearchEditor == null ? "" : espPresetSearchEditor.getValue();
		rebuildWidgets();
	}

	private void clearEspPresetSearch() {
		espPresetSearch = "";
		rebuildWidgets();
	}

	private void saveEspPreset() {
		String name;
		try {
			name = normalizedEspPresetName();
		} catch (IllegalArgumentException exception) {
			listStatus = Component.translatable("menu.shaderzen.esp_preset_invalid_name");
			listStatusColor = UiTheme.RED;
			return;
		}
		try {
			espTargetPresetStore.savePreset(new EspTargetPreset(
					name,
					config.entityEspEntityIds(),
					config.blockEspBlockIds()
			));
			listStatus = Component.translatable("menu.shaderzen.esp_preset_saved", name);
			listStatusColor = UiTheme.GREEN;
		} catch (IOException | RuntimeException exception) {
			listStatus = Component.translatable("menu.shaderzen.esp_preset_save_failed");
			listStatusColor = UiTheme.RED;
			return;
		}
		rebuildWidgets();
	}

	private void exportEspPreset() {
		String name;
		try {
			name = normalizedEspPresetName();
		} catch (IllegalArgumentException exception) {
			listStatus = Component.translatable("menu.shaderzen.esp_preset_invalid_name");
			listStatusColor = UiTheme.RED;
			return;
		}
		try {
			minecraft.keyboardHandler.setClipboard(espTargetPresetStore.exportPreset(name));
			listStatus = Component.translatable("menu.shaderzen.esp_preset_exported", name);
			listStatusColor = UiTheme.GREEN;
		} catch (IOException | RuntimeException exception) {
			listStatus = Component.translatable("menu.shaderzen.esp_preset_export_failed");
			listStatusColor = UiTheme.RED;
		}
	}

	private void importEspPreset() {
		try {
			EspTargetPreset preset = espTargetPresetStore.importPreset(
					minecraft.keyboardHandler.getClipboard(),
					espPresetImportAppend
			);
			listStatus = Component.translatable("menu.shaderzen.esp_preset_imported", preset.name());
			listStatusColor = UiTheme.GREEN;
		} catch (IOException | RuntimeException exception) {
			listStatus = Component.translatable("menu.shaderzen.esp_preset_import_failed");
			listStatusColor = UiTheme.RED;
			return;
		}
		rebuildWidgets();
	}

	private void duplicateEspPreset(String sourceName) {
		String newName;
		try {
			newName = normalizedEspPresetName();
		} catch (IllegalArgumentException exception) {
			listStatus = Component.translatable("menu.shaderzen.esp_preset_invalid_name");
			listStatusColor = UiTheme.RED;
			return;
		}
		try {
			espTargetPresetStore.duplicatePreset(sourceName, newName);
			listStatus = Component.translatable("menu.shaderzen.esp_preset_duplicated", sourceName, newName);
			listStatusColor = UiTheme.GREEN;
		} catch (FileAlreadyExistsException exception) {
			listStatus = Component.translatable("menu.shaderzen.esp_preset_duplicate_conflict", newName);
			listStatusColor = UiTheme.RED;
			return;
		} catch (IOException | RuntimeException exception) {
			listStatus = Component.translatable("menu.shaderzen.esp_preset_duplicate_failed");
			listStatusColor = UiTheme.RED;
			return;
		}
		rebuildWidgets();
	}

	private void loadEspPreset(String name) {
		try {
			EspTargetPreset preset = espTargetPresetStore.loadPreset(name);
			config.setEspTargetLists(preset.entityIds(), preset.blockIds());
		} catch (IOException | RuntimeException exception) {
			listStatus = Component.translatable("menu.shaderzen.esp_preset_load_failed");
			listStatusColor = UiTheme.RED;
			return;
		}
		controller.settingsChanged(minecraft);
		listStatus = Component.translatable("menu.shaderzen.esp_preset_loaded", name);
		listStatusColor = UiTheme.GREEN;
		rebuildWidgets();
	}

	private void renameEspPreset(String oldName) {
		String newName;
		try {
			newName = normalizedEspPresetName();
		} catch (IllegalArgumentException exception) {
			listStatus = Component.translatable("menu.shaderzen.esp_preset_invalid_name");
			listStatusColor = UiTheme.RED;
			return;
		}
		try {
			espTargetPresetStore.renamePreset(oldName, newName);
			listStatus = Component.translatable("menu.shaderzen.esp_preset_renamed", oldName, newName);
			listStatusColor = UiTheme.GREEN;
		} catch (FileAlreadyExistsException exception) {
			listStatus = Component.translatable("menu.shaderzen.esp_preset_rename_conflict", newName);
			listStatusColor = UiTheme.RED;
			return;
		} catch (IOException | RuntimeException exception) {
			listStatus = Component.translatable("menu.shaderzen.esp_preset_rename_failed");
			listStatusColor = UiTheme.RED;
			return;
		}
		rebuildWidgets();
	}

	private void deleteEspPreset(String name) {
		boolean deleted;
		try {
			deleted = espTargetPresetStore.deletePreset(name);
		} catch (RuntimeException exception) {
			deleted = false;
		}
		if (!deleted) {
			listStatus = Component.translatable("menu.shaderzen.esp_preset_delete_failed");
			listStatusColor = UiTheme.RED;
			return;
		}
		listStatus = Component.translatable("menu.shaderzen.esp_preset_deleted", name);
		listStatusColor = UiTheme.GREEN;
		rebuildWidgets();
	}

	private void restoreEspPresetBackup(String name) {
		try {
			espTargetPresetStore.restorePresetBackup(name);
			listStatus = Component.translatable("menu.shaderzen.esp_preset_backup_restored", name);
			listStatusColor = UiTheme.GREEN;
		} catch (IOException | RuntimeException exception) {
			listStatus = Component.translatable("menu.shaderzen.esp_preset_backup_restore_failed", name);
			listStatusColor = UiTheme.RED;
			return;
		}
		rebuildWidgets();
	}

	private void exportEspPresetBackup(String name) {
		try {
			minecraft.keyboardHandler.setClipboard(espTargetPresetStore.exportPresetBackup(name));
			listStatus = Component.translatable("menu.shaderzen.esp_preset_backup_exported", name);
			listStatusColor = UiTheme.GREEN;
		} catch (IOException | RuntimeException exception) {
			listStatus = Component.translatable("menu.shaderzen.esp_preset_backup_export_failed", name);
			listStatusColor = UiTheme.RED;
		}
	}

	private void deleteEspPresetBackup(String name) {
		boolean deleted;
		try {
			deleted = espTargetPresetStore.deletePresetBackup(name);
		} catch (RuntimeException exception) {
			deleted = false;
		}
		if (!deleted) {
			listStatus = Component.translatable("menu.shaderzen.esp_preset_backup_delete_failed", name);
			listStatusColor = UiTheme.RED;
			return;
		}
		listStatus = Component.translatable("menu.shaderzen.esp_preset_backup_deleted", name);
		listStatusColor = UiTheme.GREEN;
		rebuildWidgets();
	}

	private String normalizedEspPresetName() {
		EditBox editor = espPresetNameEditor;
		return ProfileStore.normalizeName(editor == null ? "" : editor.getValue());
	}

	private void buildEspTemplateCard(int y) {
		List<EspTargetTemplates.Template> templates = EspTargetTemplates.templates();
		addCard(contentX, y, contentWidth, 3, "menu.shaderzen.section.esp_templates");
		addBooleanValueAt(contentX, rowY(y, 0), contentWidth, "esp_template_remove", espTemplateRemove, () -> {
			espTemplateRemove = !espTemplateRemove;
		});
		int buttonWidth = Math.max(1, (contentWidth - ROW_GAP) / 2);
		for (int index = 0; index < templates.size(); index++) {
			EspTargetTemplates.Template template = templates.get(index);
			int column = index % 2;
			int x = contentX + column * (buttonWidth + ROW_GAP);
			int width = column == 0
					? buttonWidth
					: Math.max(1, contentWidth - buttonWidth - ROW_GAP);
			addContentButton(
					x,
					rowY(y, 1 + index / 2),
					width,
					template.nameKey(),
					UiButton.Style.PRIMARY,
					() -> applyEspTemplate(template)
			);
		}
	}

	private void applyEspTemplate(EspTargetTemplates.Template template) {
		EspTargetTemplates.Update update = EspTargetTemplates.apply(
				config.entityEspEntityIds(),
				config.blockEspBlockIds(),
				template,
				!espTemplateRemove
		);
		String templateName = Component.translatable(template.nameKey()).getString();
		if (update.changed() == 0) {
			listStatus = Component.translatable(
					espTemplateRemove
							? "menu.shaderzen.esp_template_remove_no_changes"
							: "menu.shaderzen.esp_template_no_changes",
					templateName
			);
			listStatusColor = UiTheme.MUTED;
			return;
		}
		config.setEspTargetLists(update.entityIds(), update.blockIds());
		controller.settingsChanged(minecraft);
		listStatus = Component.translatable(
				espTemplateRemove
						? "menu.shaderzen.esp_template_removed"
						: "menu.shaderzen.esp_template_applied",
				templateName,
				update.entityChanged(),
				update.blockChanged()
		);
		listStatusColor = UiTheme.GREEN;
		rebuildWidgets();
	}

	private void addEspPerformanceSettings(int x, int cardY, int row, boolean entity, int width) {
		addValueAt(x, rowY(cardY, row), width, "esp_scan_interval",
				() -> espScanIntervalText(entity), () -> {
					if (entity) {
						config.cycleEntityEspScanInterval();
					} else {
						config.cycleBlockEspScanInterval();
					}
					controller.settingsChanged(minecraft);
				});
		addValueAt(x, rowY(cardY, row + 1), width, "esp_max_targets",
				() -> espMaxTargetsText(entity), () -> {
					if (entity) {
						config.cycleEntityEspMaxTargets();
					} else {
						config.cycleBlockEspMaxTargets();
					}
					controller.settingsChanged(minecraft);
				});
		addValueAt(x, rowY(cardY, row + 2), width, "esp_priority",
				() -> Component.translatable(entity
						? config.entityEspPriority().translationKey()
						: config.blockEspPriority().translationKey()).getString(), () -> {
					if (entity) {
						config.cycleEntityEspPriority();
					} else {
						config.cycleBlockEspPriority();
					}
					controller.settingsChanged(minecraft);
				});
	}

	private void addEspRenderSettings(int x, int cardY, int row, boolean entity, int width) {
		addBooleanValueAt(x, rowY(cardY, row), width, "esp_show_names",
				entity ? config.entityEspShowNames() : config.blockEspShowNames(), () -> {
					if (entity) {
						config.toggleEntityEspShowNames();
					} else {
						config.toggleBlockEspShowNames();
					}
					controller.settingsChanged(minecraft);
				});
		addBooleanValueAt(x, rowY(cardY, row + 1), width, "esp_show_distance",
				entity ? config.entityEspShowDistance() : config.blockEspShowDistance(), () -> {
					if (entity) {
						config.toggleEntityEspShowDistance();
					} else {
						config.toggleBlockEspShowDistance();
					}
					controller.settingsChanged(minecraft);
				});
		addValueAt(x, rowY(cardY, row + 2), width, "esp_outline_mode",
				() -> Component.translatable(entity
						? config.entityEspOutlineMode().translationKey()
						: config.blockEspOutlineMode().translationKey()).getString(), () -> {
					if (entity) {
						config.cycleEntityEspOutlineMode();
					} else {
						config.cycleBlockEspOutlineMode();
					}
					controller.settingsChanged(minecraft);
				});
		addBooleanValueAt(x, rowY(cardY, row + 3), width, "esp_fill",
				entity ? config.entityEspFill() : config.blockEspFill(), () -> {
					if (entity) {
						config.toggleEntityEspFill();
					} else {
						config.toggleBlockEspFill();
					}
					controller.settingsChanged(minecraft);
				});
		addValueAt(x, rowY(cardY, row + 4), width, "esp_text_style",
				() -> Component.translatable(entity
						? config.entityEspTextStyle().translationKey()
						: config.blockEspTextStyle().translationKey()).getString(), () -> {
					if (entity) {
						config.cycleEntityEspTextStyle();
					} else {
						config.cycleBlockEspTextStyle();
					}
					controller.settingsChanged(minecraft);
				});
		addBooleanValueAt(x, rowY(cardY, row + 5), width, "esp_tracers",
				entity ? config.entityEspTracers() : config.blockEspTracers(), () -> {
					if (entity) {
						config.toggleEntityEspTracers();
					} else {
						config.toggleBlockEspTracers();
					}
					controller.settingsChanged(minecraft);
				});
		addRangeAt(
				x,
				rowY(cardY, row + 6),
				width,
				"esp_tracer_opacity",
				CheatConfig.ESP_TRACER_OPACITY_MIN,
				CheatConfig.ESP_TRACER_OPACITY_MAX,
				entity ? config.entityEspTracerOpacity() : config.blockEspTracerOpacity(),
				value -> {
					if (entity) {
						config.setEntityEspTracerOpacity(value);
					} else {
						config.setBlockEspTracerOpacity(value);
					}
					controller.settingsChanged(minecraft);
				}
		);
		addRangeAt(
				x,
				rowY(cardY, row + 7),
				width,
				"esp_outline_opacity",
				CheatConfig.ESP_OUTLINE_OPACITY_MIN,
				CheatConfig.ESP_OUTLINE_OPACITY_MAX,
				entity ? config.entityEspOutlineOpacity() : config.blockEspOutlineOpacity(),
				value -> {
					if (entity) {
						config.setEntityEspOutlineOpacity(value);
					} else {
						config.setBlockEspOutlineOpacity(value);
					}
					controller.settingsChanged(minecraft);
				}
		);
		addValueAt(x, rowY(cardY, row + 8), width, "esp_outline_thickness",
				() -> Integer.toString(entity
						? config.entityEspOutlineThickness()
						: config.blockEspOutlineThickness()), () -> {
					if (entity) {
						config.cycleEntityEspOutlineThickness();
					} else {
						config.cycleBlockEspOutlineThickness();
					}
					controller.settingsChanged(minecraft);
				});
		addValueAt(x, rowY(cardY, row + 9), width, "esp_distance_decimals",
				() -> Integer.toString(entity
						? config.entityEspDistanceDecimals()
						: config.blockEspDistanceDecimals()), () -> {
					if (entity) {
						config.cycleEntityEspDistanceDecimals();
					} else {
						config.cycleBlockEspDistanceDecimals();
					}
					controller.settingsChanged(minecraft);
				});
		addRangeAt(
				x,
				rowY(cardY, row + 10),
				width,
				"esp_fill_opacity",
				CheatConfig.ESP_FILL_OPACITY_MIN,
				CheatConfig.ESP_FILL_OPACITY_MAX,
				entity ? config.entityEspFillOpacity() : config.blockEspFillOpacity(),
				value -> {
					if (entity) {
						config.setEntityEspFillOpacity(value);
					} else {
						config.setBlockEspFillOpacity(value);
					}
					controller.settingsChanged(minecraft);
				}
		);
		addBooleanValueAt(x, rowY(cardY, row + 11), width, "esp_text_shadow",
				entity ? config.entityEspTextShadow() : config.blockEspTextShadow(), () -> {
					if (entity) {
						config.toggleEntityEspTextShadow();
					} else {
						config.toggleBlockEspTextShadow();
					}
					controller.settingsChanged(minecraft);
				});
		addRangeAt(
				x,
				rowY(cardY, row + 12),
				width,
				"esp_text_background_opacity",
				CheatConfig.ESP_TEXT_BACKGROUND_OPACITY_MIN,
				CheatConfig.ESP_TEXT_BACKGROUND_OPACITY_MAX,
				entity ? config.entityEspTextBackgroundOpacity() : config.blockEspTextBackgroundOpacity(),
				value -> {
					if (entity) {
						config.setEntityEspTextBackgroundOpacity(value);
					} else {
						config.setBlockEspTextBackgroundOpacity(value);
					}
					controller.settingsChanged(minecraft);
				}
		);
		addValueAt(x, rowY(cardY, row + 13), width, "esp_corner_length",
				() -> Integer.toString(entity ? config.entityEspCornerLength() : config.blockEspCornerLength()), () -> {
					if (entity) {
						config.cycleEntityEspCornerLength();
					} else {
						config.cycleBlockEspCornerLength();
					}
					controller.settingsChanged(minecraft);
				});
		addRangeAt(
				x,
				rowY(cardY, row + 14),
				width,
				"esp_text_opacity",
				CheatConfig.ESP_TEXT_OPACITY_MIN,
				CheatConfig.ESP_TEXT_OPACITY_MAX,
				entity ? config.entityEspTextOpacity() : config.blockEspTextOpacity(),
				value -> {
					if (entity) {
						config.setEntityEspTextOpacity(value);
					} else {
						config.setBlockEspTextOpacity(value);
					}
					controller.settingsChanged(minecraft);
				}
		);
		addRangeAt(
				x,
				rowY(cardY, row + 15),
				width,
				"esp_text_background_padding",
				CheatConfig.ESP_TEXT_BACKGROUND_PADDING_MIN,
				CheatConfig.ESP_TEXT_BACKGROUND_PADDING_MAX,
				entity ? config.entityEspTextBackgroundPadding() : config.blockEspTextBackgroundPadding(),
				value -> {
					if (entity) {
						config.setEntityEspTextBackgroundPadding(value);
					} else {
						config.setBlockEspTextBackgroundPadding(value);
					}
					controller.settingsChanged(minecraft);
				}
		);
	}

	private String espScanIntervalText(boolean entity) {
		int interval = entity ? config.entityEspScanInterval() : config.blockEspScanInterval();
		return interval == 0
				? Component.translatable("menu.shaderzen.esp_every_frame").getString()
				: Component.translatable("menu.shaderzen.esp_ticks", interval).getString();
	}

	private String espMaxTargetsText(boolean entity) {
		int maximum = entity ? config.entityEspMaxTargets() : config.blockEspMaxTargets();
		return maximum == 0
				? Component.translatable("menu.shaderzen.esp_unlimited").getString()
				: Integer.toString(maximum);
	}

	private void buildEspTargetPage(boolean entity) {
		int y = pageY();
		int buttonWidth = Math.max(1, (contentWidth - ROW_GAP * 3) / 4);
		int activeX = contentX + buttonWidth + ROW_GAP;
		int sortX = activeX + buttonWidth + ROW_GAP;
		int clearX = sortX + buttonWidth + ROW_GAP;
		int clearWidth = Math.max(1, contentX + contentWidth - clearX);
		addContentButton(contentX, y, buttonWidth, "menu.shaderzen.back",
				UiButton.Style.GHOST, this::closeEspTargets);
		espActiveListButton = addContentWidget(new UiButton(
				font,
				activeX,
				y,
				buttonWidth,
				ROW_HEIGHT,
				Component.translatable("menu.shaderzen.esp_active_list", currentEspTargets(entity).size()),
				null,
				UiButton.Style.PRIMARY,
				false,
				() -> openEspActiveList(entity)
		));
		addContentButton(sortX, y, buttonWidth, "menu.shaderzen.esp_sort",
				UiButton.Style.GHOST, () -> sortEspTargets(entity));
		addContentButton(clearX, y, clearWidth, "menu.shaderzen.esp_clear",
				UiButton.Style.GHOST, () -> clearEspTargets(entity));
		int cardY = y + ROW_HEIGHT + ROW_GAP;
		int cardHeight = Math.max(300, viewportBottom() - cardY);
		addCardWithHeight(contentX, cardY, contentWidth, cardHeight,
				entity ? "menu.shaderzen.esp_entity_targets" : "menu.shaderzen.esp_block_targets");
		int editorX = contentX + 12;
		int editorWidth = Math.max(1, contentWidth - 24);
		int manualY = cardY + CARD_HEADER;
		int actionWidth = Math.max(1, Math.min(110, (editorWidth - ROW_GAP * 2) / 3));
		int manualEditorWidth = Math.max(1, editorWidth - actionWidth * 2 - ROW_GAP * 2);
		espTargetIdEditor = new UiEditBox(
				font,
				editorX,
				manualY,
				manualEditorWidth,
				ROW_HEIGHT,
				Component.translatable("menu.shaderzen.esp_id_editor")
		);
		espTargetIdEditor.setMaxLength(32767);
		espTargetIdEditor.setHint(Component.translatable(entity
				? "menu.shaderzen.esp_id_entity_hint"
				: "menu.shaderzen.esp_id_block_hint"));
		espTargetIdEditor.setTextColor(UiTheme.TEXT);
		addContentWidget(espTargetIdEditor);
		int removeX = editorX + editorWidth - actionWidth;
		int addX = removeX - actionWidth - ROW_GAP;
		addContentButton(addX, manualY, actionWidth, "menu.shaderzen.esp_add_short",
				UiButton.Style.PRIMARY, () -> updateManualEspTarget(entity, true));
		addContentButton(removeX, manualY, actionWidth, "menu.shaderzen.esp_remove_short",
				UiButton.Style.GHOST, () -> updateManualEspTarget(entity, false));
		int bulkY = manualY + ROW_HEIGHT + ROW_GAP;
		espBulkEditor = MultiLineEditBox.builder()
				.setX(editorX)
				.setY(bulkY)
				.setPlaceholder(Component.translatable(entity
						? "menu.shaderzen.esp_bulk_entity_hint"
						: "menu.shaderzen.esp_bulk_block_hint"))
				.setTextColor(UiTheme.TEXT)
				.setCursorColor(UiTheme.ACCENT_BRIGHT)
				.setShowBackground(true)
				.setShowDecorations(true)
				.build(
						font,
						editorWidth,
						ESP_BULK_HEIGHT,
						Component.translatable("menu.shaderzen.esp_bulk_editor")
				);
		espBulkEditor.setCharacterLimit(32767);
		espBulkEditor.setLineLimit(MultilineTextField.NO_LIMIT);
		addContentWidget(espBulkEditor);
		int bulkButtonsY = bulkY + ESP_BULK_HEIGHT + ROW_GAP;
		int bulkButtonWidth = Math.max(1, (editorWidth - ROW_GAP * 3) / 4);
		int bulkButtonX = editorX;
		addContentButton(bulkButtonX, bulkButtonsY, bulkButtonWidth, "menu.shaderzen.esp_bulk_add",
				UiButton.Style.PRIMARY, () -> updateBulkEspTargets(entity, true));
		bulkButtonX += bulkButtonWidth + ROW_GAP;
		addContentButton(bulkButtonX, bulkButtonsY, bulkButtonWidth, "menu.shaderzen.esp_bulk_remove",
				UiButton.Style.GHOST, () -> updateBulkEspTargets(entity, false));
		bulkButtonX += bulkButtonWidth + ROW_GAP;
		addContentButton(bulkButtonX, bulkButtonsY, bulkButtonWidth, "menu.shaderzen.esp_bulk_export",
				UiButton.Style.GHOST, () -> exportEspTargets(entity));
		bulkButtonX += bulkButtonWidth + ROW_GAP;
		addContentButton(bulkButtonX, bulkButtonsY, Math.max(1, editorX + editorWidth - bulkButtonX),
				"menu.shaderzen.esp_bulk_import", UiButton.Style.PRIMARY, () -> importEspTargets(entity));
		int searchY = bulkButtonsY + ROW_HEIGHT + ROW_GAP;
		String query = espSearch(entity);
		espTargetSearchEditor = new UiEditBox(
				font,
				editorX,
				searchY,
				editorWidth,
				ROW_HEIGHT,
				Component.translatable(entity
						? "menu.shaderzen.esp_entity_targets"
						: "menu.shaderzen.esp_block_targets")
		);
		espTargetSearchEditor.setMaxLength(128);
		espTargetSearchEditor.setHint(Component.translatable(entity
				? "menu.shaderzen.esp_search_entity_hint"
				: "menu.shaderzen.esp_search_block_hint"));
		espTargetSearchEditor.setValue(query);
		espTargetSearchEditor.setTextColor(UiTheme.TEXT);
		int tableY = searchY + ROW_HEIGHT + ROW_GAP;
		int tableHeight = Math.max(
				EspTargetTable.HEADER_HEIGHT + EspTargetTable.ROW_HEIGHT,
				cardHeight - (tableY - cardY) - 8
		);
		EspTargetTable table = new EspTargetTable(
				font,
				editorX,
				tableY,
				editorWidth,
				tableHeight,
				entity ? entityTargetEntries() : blockTargetEntries(),
				() -> entity ? config.entityEspEntityIds() : config.blockEspBlockIds(),
				identifier -> toggleEspTarget(entity, identifier),
				identifier -> openEspTargetOverride(entity, identifier),
				query
		);
		espTargetTable = table;
		addContentWidget(table);
		espTargetSearchEditor.setResponder(value -> {
			setEspSearch(entity, value);
			table.setQuery(value);
		});
		addContentWidget(espTargetSearchEditor);
	}

	private void buildEspActiveListPage(boolean entity) {
		int y = pageY();
		int backWidth = Math.min(140, Math.max(1, (contentWidth - ROW_GAP) / 2));
		int clearWidth = Math.min(160, Math.max(1, contentWidth - backWidth - ROW_GAP));
		addContentButton(contentX, y, backWidth, "menu.shaderzen.esp_all_targets",
				UiButton.Style.GHOST, this::closeEspActiveList);
		addContentButton(contentX + contentWidth - clearWidth, y, clearWidth, "menu.shaderzen.esp_clear",
				UiButton.Style.GHOST, () -> clearEspTargets(entity));
		int cardY = y + ROW_HEIGHT + ROW_GAP;
		int cardHeight = Math.max(220, viewportBottom() - cardY);
		addCardWithHeight(contentX, cardY, contentWidth, cardHeight, "menu.shaderzen.esp_active_card");
		int editorX = contentX + 12;
		int editorWidth = Math.max(1, contentWidth - 24);
		espActiveEntries = EspActiveTargets.entries(
				currentEspTargets(entity),
				entity ? entityTargetEntries() : blockTargetEntries()
		);
		String query = espActiveSearch(entity);
		int filteredCount = EspTargetFilter.filter(espActiveEntries, query).size();
		int removeY = cardY + CARD_HEADER;
		espRemoveFilteredButton = addContentWidget(new UiButton(
				font,
				editorX,
				removeY,
				editorWidth,
				ROW_HEIGHT,
				Component.translatable("menu.shaderzen.esp_active_remove_filtered", filteredCount),
				null,
				UiButton.Style.GHOST,
				false,
				() -> removeFilteredEspTargets(entity)
		));
		updateEspRemoveFilteredButton(entity);
		int searchY = removeY + ROW_HEIGHT + ROW_GAP;
		espTargetSearchEditor = new UiEditBox(
				font,
				editorX,
				searchY,
				editorWidth,
				ROW_HEIGHT,
				Component.translatable("menu.shaderzen.esp_active_card")
		);
		espTargetSearchEditor.setMaxLength(128);
		espTargetSearchEditor.setHint(Component.translatable("menu.shaderzen.esp_active_search_hint"));
		espTargetSearchEditor.setValue(query);
		espTargetSearchEditor.setTextColor(UiTheme.TEXT);
		int tableY = searchY + ROW_HEIGHT + ROW_GAP;
		int tableHeight = Math.max(
				EspTargetTable.HEADER_HEIGHT + EspTargetTable.ROW_HEIGHT,
				cardHeight - (tableY - cardY) - CARD_PADDING
		);
		EspTargetTable table = new EspTargetTable(
				font,
				editorX,
				tableY,
				editorWidth,
				tableHeight,
				espActiveEntries,
				() -> currentEspTargets(entity),
				identifier -> toggleEspTarget(entity, identifier),
				identifier -> openEspTargetOverride(entity, identifier),
				query
		);
		espTargetTable = table;
		addContentWidget(table);
		espTargetSearchEditor.setResponder(value -> {
			setEspActiveSearch(entity, value);
			table.setQuery(value);
			updateEspRemoveFilteredButton(entity);
		});
		addContentWidget(espTargetSearchEditor);
	}

	private void buildEspTargetOverridePage(boolean entity, String identifier) {
		int y = pageY();
		int backWidth = Math.min(140, Math.max(1, (contentWidth - 6) / 2));
		int resetWidth = Math.min(180, Math.max(1, contentWidth - backWidth - 6));
		addContentButton(contentX, y, backWidth, "menu.shaderzen.back",
				UiButton.Style.GHOST, this::closeEspTargetOverride);
		addContentButton(contentX + contentWidth - resetWidth, y, resetWidth,
				"menu.shaderzen.esp_override_reset", UiButton.Style.GHOST,
				() -> resetEspTargetOverride(entity, identifier));
		int cardY = y + ROW_HEIGHT + ROW_GAP;
		addCard(contentX, cardY, contentWidth, 6, "menu.shaderzen.esp_override_settings");
		int editorX = contentX + 12;
		int editorWidth = Math.max(1, contentWidth - 24);
		EspTargetOverride override = entity
				? config.entityEspTargetOverride(identifier)
				: config.blockEspTargetOverride(identifier);
		addOverrideToggle(rowY(cardY, 0), "menu.shaderzen.esp_override_color",
				espOverrideColorEnabled, this::toggleEspOverrideColor);
		int fallbackColor = entity ? config.entityEspColor() : config.blockEspColor();
		int color = override != null && override.color() != null
				? 0xFF000000 | override.color()
				: fallbackColor;
		espOverrideColorEditor = createOverrideEditor(
				editorX,
				rowY(cardY, 1),
				editorWidth,
				"menu.shaderzen.esp_override_color_editor",
				"menu.shaderzen.esp_override_color_hint",
				String.format(Locale.ROOT, "#%06X", color & 0xFFFFFF),
				espOverrideColorEnabled
		);
		espOverrideColorEditor.setMaxLength(7);
		addOverrideToggle(rowY(cardY, 2), "menu.shaderzen.esp_override_range",
				espOverrideRangeEnabled, this::toggleEspOverrideRange);
		int fallbackRange = entity ? (int) config.entityEspRange() : config.blockEspRange();
		int range = override != null && override.range() != null ? override.range() : fallbackRange;
		espOverrideRangeEditor = createOverrideEditor(
				editorX,
				rowY(cardY, 3),
				editorWidth,
				"menu.shaderzen.esp_override_range_editor",
				"menu.shaderzen.esp_override_range_hint",
				Integer.toString(range),
				espOverrideRangeEnabled
		);
		espOverrideRangeEditor.setMaxLength(4);
		addContentButton(editorX, rowY(cardY, 4), editorWidth, "menu.shaderzen.esp_override_save",
				UiButton.Style.PRIMARY, () -> saveEspTargetOverride(entity, identifier));
		int transferWidth = Math.max(1, (editorWidth - ROW_GAP) / 2);
		addContentButton(editorX, rowY(cardY, 5), transferWidth, "menu.shaderzen.esp_override_export",
				UiButton.Style.GHOST, () -> exportEspTargetOverride(entity, identifier));
		addContentButton(editorX + transferWidth + ROW_GAP, rowY(cardY, 5),
				Math.max(1, editorWidth - transferWidth - ROW_GAP), "menu.shaderzen.esp_override_import",
				UiButton.Style.PRIMARY, () -> importEspTargetOverride(entity, identifier));
	}

	private UiEditBox createOverrideEditor(
			int x,
			int y,
			int width,
			String narrationKey,
			String hintKey,
			String value,
			boolean enabled
	) {
		UiEditBox editor = new UiEditBox(
				font,
				x,
				y,
				width,
				ROW_HEIGHT,
				Component.translatable(narrationKey)
		);
		editor.setHint(Component.translatable(hintKey));
		editor.setValue(value);
		editor.setEditable(enabled);
		editor.setTextColor(enabled ? UiTheme.TEXT : UiTheme.MUTED);
		addContentWidget(editor);
		return editor;
	}

	private void addOverrideToggle(int y, String labelKey, boolean enabled, Runnable action) {
		addContentWidget(new UiButton(
				font,
				contentX + 12,
				y,
				Math.max(1, contentWidth - 24),
				ROW_HEIGHT,
				Component.translatable(labelKey),
				Component.translatable(enabled ? "menu.shaderzen.on" : "menu.shaderzen.off"),
				UiButton.Style.VALUE,
				enabled,
				action
		));
	}

	private void toggleEspOverrideColor() {
		toggleEspOverride(true);
	}

	private void toggleEspOverrideRange() {
		toggleEspOverride(false);
	}

	private void toggleEspOverride(boolean color) {
		String colorValue = espOverrideColorEditor.getValue();
		String rangeValue = espOverrideRangeEditor.getValue();
		if (color) {
			espOverrideColorEnabled = !espOverrideColorEnabled;
		} else {
			espOverrideRangeEnabled = !espOverrideRangeEnabled;
		}
		rebuildWidgets();
		espOverrideColorEditor.setValue(colorValue);
		espOverrideRangeEditor.setValue(rangeValue);
	}

	private void openEspTargetOverride(boolean entity, String identifier) {
		espOverrideReturnScroll = scrollOffset;
		espEditTarget = identifier;
		EspTargetOverride override = entity
				? config.entityEspTargetOverride(identifier)
				: config.blockEspTargetOverride(identifier);
		espOverrideColorEnabled = override != null && override.color() != null;
		espOverrideRangeEnabled = override != null && override.range() != null;
		listStatus = null;
		scrollOffset = 0;
		rebuildWidgets();
	}

	private void closeEspTargetOverride() {
		espEditTarget = null;
		listStatus = null;
		scrollOffset = 0;
		rebuildWidgets();
		scrollOffset = clampScrollOffset(espOverrideReturnScroll, contentExtent, viewportHeight());
		if (scrollOffset != 0) {
			rebuildWidgets();
		}
	}

	private void saveEspTargetOverride(boolean entity, String identifier) {
		try {
			Integer color = null;
			Integer range = null;
			if (espOverrideColorEnabled) {
				color = parseRgb(espOverrideColorEditor.getValue());
			}
			if (espOverrideRangeEnabled) {
				range = parseEspRange(espOverrideRangeEditor.getValue());
			}
			EspTargetOverride override = new EspTargetOverride(color, range);
			if (entity) {
				config.setEntityEspTargetOverride(identifier, override);
			} else {
				config.setBlockEspTargetOverride(identifier, override);
			}
			espOverrideColorEnabled = color != null;
			espOverrideRangeEnabled = range != null;
			listStatus = Component.translatable("menu.shaderzen.esp_override_saved", identifier);
			listStatusColor = UiTheme.GREEN;
			rebuildWidgets();
		} catch (IllegalArgumentException exception) {
			setEspStatus("menu.shaderzen.esp_override_invalid", null, UiTheme.RED);
		}
	}

	private void exportEspTargetOverride(boolean entity, String identifier) {
		EspTargetOverride override = entity
				? config.entityEspTargetOverride(identifier)
				: config.blockEspTargetOverride(identifier);
		String json = override == null ? new EspTargetOverride(null, null).toJson() : override.toJson();
		minecraft.keyboardHandler.setClipboard(json);
		listStatus = Component.translatable("menu.shaderzen.esp_override_exported", identifier);
		listStatusColor = UiTheme.GREEN;
	}

	private void importEspTargetOverride(boolean entity, String identifier) {
		try {
			EspTargetOverride imported = EspTargetOverride.fromJson(minecraft.keyboardHandler.getClipboard());
			long revision = config.revision();
			if (entity) {
				config.setEntityEspTargetOverride(identifier, imported);
			} else {
				config.setBlockEspTargetOverride(identifier, imported);
			}
			if (config.revision() != revision) {
				controller.settingsChanged(minecraft);
			}
			espOverrideColorEnabled = imported.color() != null;
			espOverrideRangeEnabled = imported.range() != null;
			listStatus = Component.translatable("menu.shaderzen.esp_override_imported", identifier);
			listStatusColor = UiTheme.GREEN;
			rebuildWidgets();
		} catch (IllegalArgumentException exception) {
			listStatus = Component.translatable("menu.shaderzen.esp_override_invalid");
			listStatusColor = UiTheme.RED;
		}
	}

	private void resetEspTargetOverride(boolean entity, String identifier) {
		if (entity) {
			config.setEntityEspTargetOverride(identifier, null);
		} else {
			config.setBlockEspTargetOverride(identifier, null);
		}
		espOverrideColorEnabled = false;
		espOverrideRangeEnabled = false;
		listStatus = Component.translatable("menu.shaderzen.esp_override_reset_done", identifier);
		listStatusColor = UiTheme.GREEN;
		rebuildWidgets();
	}

	private void clearEspTargetOverrides(boolean entity) {
		int cleared = entity ? config.clearEntityEspTargetOverrides() : config.clearBlockEspTargetOverrides();
		if (cleared == 0) {
			listStatus = Component.translatable("menu.shaderzen.esp_overrides_clear_no_changes");
			listStatusColor = UiTheme.MUTED;
			return;
		}
		controller.settingsChanged(minecraft);
		listStatus = Component.translatable("menu.shaderzen.esp_overrides_cleared", cleared);
		listStatusColor = UiTheme.GREEN;
		rebuildWidgets();
	}

	private static List<EspTargetFilter.Entry> entityTargetEntries() {
		List<EspTargetFilter.Entry> entries = new ArrayList<>();
		for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
			Identifier identifier = BuiltInRegistries.ENTITY_TYPE.getKey(type);
			entries.add(new EspTargetFilter.Entry(identifier.toString(), type.getDescription().getString()));
		}
		return entries;
	}

	private static List<EspTargetFilter.Entry> blockTargetEntries() {
		List<EspTargetFilter.Entry> entries = new ArrayList<>();
		for (Block block : BuiltInRegistries.BLOCK) {
			Identifier identifier = BuiltInRegistries.BLOCK.getKey(block);
			entries.add(new EspTargetFilter.Entry(identifier.toString(), block.getName().getString()));
		}
		return entries;
	}

	private String espSearch(boolean entity) {
		return entity ? entityEspSearch : blockEspSearch;
	}

	private void setEspSearch(boolean entity, String value) {
		if (entity) {
			entityEspSearch = value;
		} else {
			blockEspSearch = value;
		}
	}

	private String espActiveSearch(boolean entity) {
		return entity ? entityEspActiveSearch : blockEspActiveSearch;
	}

	private void setEspActiveSearch(boolean entity, String value) {
		if (entity) {
			entityEspActiveSearch = value;
		} else {
			blockEspActiveSearch = value;
		}
	}

	private void openEspTargets(boolean entity) {
		returnScroll = scrollOffset;
		espTargetEntity = entity;
		espActiveList = false;
		espEditTarget = null;
		scrollOffset = 0;
		listStatus = null;
		rebuildWidgets();
	}

	private void openEspActiveList(boolean entity) {
		espActiveReturnScroll = scrollOffset;
		espTargetEntity = entity;
		espActiveList = true;
		espEditTarget = null;
		scrollOffset = 0;
		listStatus = null;
		rebuildWidgets();
	}

	private void closeEspActiveList() {
		espActiveList = false;
		espEditTarget = null;
		scrollOffset = 0;
		listStatus = null;
		rebuildWidgets();
		scrollOffset = clampScrollOffset(espActiveReturnScroll, contentExtent, viewportHeight());
		if (scrollOffset != 0) {
			rebuildWidgets();
		}
	}

	private void closeEspTargets() {
		espTargetEntity = null;
		espActiveList = false;
		espEditTarget = null;
		scrollOffset = 0;
		listStatus = null;
		rebuildWidgets();
		scrollOffset = clampScrollOffset(returnScroll, contentExtent, viewportHeight());
		if (scrollOffset != 0) {
			rebuildWidgets();
		}
	}

	private void sortEspTargets(boolean entity) {
		List<String> current = currentEspTargets(entity);
		List<String> sorted = EspTargetBulk.sorted(current);
		if (sorted.equals(current)) {
			listStatus = Component.translatable("menu.shaderzen.esp_sort_no_changes");
			listStatusColor = UiTheme.MUTED;
			return;
		}
		setEspTargets(entity, sorted);
		controller.settingsChanged(minecraft);
		listStatus = Component.translatable("menu.shaderzen.esp_sorted", sorted.size());
		listStatusColor = UiTheme.GREEN;
		rebuildWidgets();
	}

	private void clearEspTargets(boolean entity) {
		setEspTargets(entity, List.of());
		listStatus = Component.translatable("menu.shaderzen.esp_cleared");
		listStatusColor = UiTheme.GREEN;
		if (espActiveList) {
			rebuildWidgets();
		}
	}

	private void removeFilteredEspTargets(boolean entity) {
		EspActiveTargets.Removal removal = EspActiveTargets.removeFiltered(
				currentEspTargets(entity),
				espActiveEntries,
				espActiveSearch(entity)
		);
		if (removal.removed() == 0) {
			listStatus = Component.translatable("menu.shaderzen.esp_active_empty");
			listStatusColor = UiTheme.MUTED;
			return;
		}
		setEspTargets(entity, removal.identifiers());
		listStatus = Component.translatable("menu.shaderzen.esp_active_removed", removal.removed());
		listStatusColor = UiTheme.GREEN;
		rebuildWidgets();
	}

	private void updateEspActiveListButton(boolean entity) {
		if (espActiveListButton != null) {
			espActiveListButton.setMessage(Component.translatable(
					"menu.shaderzen.esp_active_list",
					currentEspTargets(entity).size()
			));
		}
	}

	private void updateEspRemoveFilteredButton(boolean entity) {
		if (espRemoveFilteredButton != null) {
			int count = EspTargetFilter.filter(espActiveEntries, espActiveSearch(entity)).size();
			espRemoveFilteredButton.setMessage(Component.translatable(
					"menu.shaderzen.esp_active_remove_filtered",
					count
			));
			espRemoveFilteredButton.active = count > 0;
		}
	}

	private void updateManualEspTarget(boolean entity, boolean add) {
		try {
			String identifier = CheatConfig.normalizeIdentifier(espTargetIdEditor.getValue());
			boolean changed = add
					? (entity ? config.addEntityEspEntity(identifier) : config.addBlockEspBlock(identifier))
					: (entity ? config.removeEntityEspEntity(identifier) : config.removeBlockEspBlock(identifier));
			setEspStatus(espTargetStatusKey(add, changed), Identifier.parse(identifier),
					changed ? UiTheme.GREEN : UiTheme.MUTED);
			if (changed) {
				rebuildWidgets();
			}
		} catch (IllegalArgumentException exception) {
			setEspStatus("menu.shaderzen.esp_id_invalid", null, UiTheme.RED);
		}
	}

	private List<String> currentEspTargets(boolean entity) {
		return entity ? config.entityEspEntityIds() : config.blockEspBlockIds();
	}

	private void setEspTargets(boolean entity, Collection<String> identifiers) {
		if (entity) {
			config.setEntityEspEntityIds(identifiers);
		} else {
			config.setBlockEspBlockIds(identifiers);
		}
		updateEspActiveListButton(entity);
	}

	private void updateBulkEspTargets(boolean entity, boolean add) {
		try {
			EspTargetBulk.Update update = EspTargetBulk.update(
					currentEspTargets(entity),
					espBulkEditor.getValue(),
					add
			);
			if (update.changed() > 0) {
				setEspTargets(entity, update.identifiers());
				espBulkEditor.setValue("");
			}
			listStatus = Component.translatable(
					add ? "menu.shaderzen.esp_bulk_added" : "menu.shaderzen.esp_bulk_removed",
					update.changed(),
					update.requested()
			);
			listStatusColor = update.changed() > 0 ? UiTheme.GREEN : UiTheme.MUTED;
		} catch (IllegalArgumentException exception) {
			setEspStatus("menu.shaderzen.esp_bulk_invalid", null, UiTheme.RED);
		}
	}

	private void exportEspTargets(boolean entity) {
		List<String> identifiers = currentEspTargets(entity);
		String exported = EspTargetBulk.export(identifiers);
		minecraft.keyboardHandler.setClipboard(exported);
		espBulkEditor.setValue(exported);
		listStatus = Component.translatable("menu.shaderzen.esp_exported", identifiers.size());
		listStatusColor = UiTheme.GREEN;
	}

	private void importEspTargets(boolean entity) {
		try {
			List<String> identifiers = EspTargetBulk.parse(espBulkEditor.getValue());
			if (!currentEspTargets(entity).equals(identifiers)) {
				setEspTargets(entity, identifiers);
			}
			espBulkEditor.setValue(EspTargetBulk.export(identifiers));
			listStatus = Component.translatable("menu.shaderzen.esp_imported", identifiers.size());
			listStatusColor = UiTheme.GREEN;
		} catch (IllegalArgumentException exception) {
			setEspStatus("menu.shaderzen.esp_bulk_invalid", null, UiTheme.RED);
		}
	}

	private void toggleEspTarget(boolean entity, String identifier) {
		boolean remove = (entity ? config.entityEspEntityIds() : config.blockEspBlockIds()).contains(identifier);
		boolean changed = remove
				? (entity ? config.removeEntityEspEntity(identifier) : config.removeBlockEspBlock(identifier))
				: (entity ? config.addEntityEspEntity(identifier) : config.addBlockEspBlock(identifier));
		setEspStatus(espTargetStatusKey(!remove, changed), Identifier.parse(identifier),
				changed ? UiTheme.GREEN : UiTheme.MUTED);
		if (changed) {
			updateEspActiveListButton(entity);
			if (espActiveList) {
				rebuildWidgets();
			}
		}
	}

	static String espTargetStatusKey(boolean add, boolean changed) {
		if (add) {
			return changed ? "menu.shaderzen.esp_added" : "menu.shaderzen.esp_duplicate";
		}
		return changed ? "menu.shaderzen.esp_removed" : "menu.shaderzen.esp_not_present";
	}

	private void addCoordsHudColorPalette(int x, int cardY, int row, int width) {
		addContentWidget(new ColorPaletteWidget(
				font,
				x,
				rowY(cardY, row),
				width,
				ROW_HEIGHT,
				Component.translatable("value.shaderzen.coords_hud_color"),
				CheatConfig.espPaletteColors(),
				config.coordsHudPaletteIndex(),
				index -> {
					config.setCoordsHudPaletteIndex(index);
					rebuildWidgets();
				}
		));
	}

	private void addColorPalette(int x, int cardY, int row, boolean entity, int width) {
		int selected = entity ? config.entityEspPaletteIndex() : config.blockEspPaletteIndex();
		addContentWidget(new ColorPaletteWidget(
				font,
				x,
				rowY(cardY, row),
				width,
				ROW_HEIGHT,
				Component.translatable("value.shaderzen.esp_color"),
				CheatConfig.espPaletteColors(),
				selected,
				index -> {
					if (entity) {
						config.setEntityEspPaletteIndex(index);
					} else {
						config.setBlockEspPaletteIndex(index);
					}
					rebuildWidgets();
				}
		));
	}

	private void addColorEditor(int x, int cardY, boolean entity, int width) {
		int color = entity ? config.entityEspColor() : config.blockEspColor();
		int buttonWidth = Math.max(40, Math.min(72, width / 3));
		int editorWidth = Math.max(1, width - buttonWidth - 6);
		EditBox editor = new UiEditBox(
				font,
				x,
				rowY(cardY, 3),
				editorWidth,
				ROW_HEIGHT,
				Component.translatable("menu.shaderzen.esp_color_hex")
		);
		editor.setMaxLength(7);
		editor.setHint(Component.literal("#RRGGBB"));
		editor.setValue(String.format(Locale.ROOT, "#%06X", color & 0xFFFFFF));
		editor.setTextColor(UiTheme.TEXT);
		addContentWidget(editor);
		if (entity) {
			entityEspColorEditor = editor;
		} else {
			blockEspColorEditor = editor;
		}
		addContentButton(
				x + editorWidth + 6,
				rowY(cardY, 3),
				buttonWidth,
				"menu.shaderzen.esp_set_color",
				UiButton.Style.PRIMARY,
				() -> saveCustomColor(entity)
		);
	}

	private void saveCustomColor(boolean entity) {
		EditBox editor = entity ? entityEspColorEditor : blockEspColorEditor;
		try {
			int rgb = parseRgb(editor.getValue());
			if (entity) {
				config.setEntityEspColor(rgb);
			} else {
				config.setBlockEspColor(rgb);
			}
			listStatus = Component.translatable(
					"menu.shaderzen.esp_color_saved",
					String.format(Locale.ROOT, "#%06X", rgb)
			);
			listStatusColor = UiTheme.GREEN;
			rebuildWidgets();
		} catch (IllegalArgumentException exception) {
			listStatus = Component.translatable("menu.shaderzen.esp_color_invalid");
			listStatusColor = UiTheme.RED;
		}
	}

	static int parseEspRange(String value) {
		if (value == null) {
			throw new IllegalArgumentException("ESP range must not be null");
		}
		final int parsed;
		try {
			parsed = Integer.parseInt(value.trim());
		} catch (NumberFormatException exception) {
			throw new IllegalArgumentException("ESP range must be an integer", exception);
		}
		if (parsed < CheatConfig.ESP_RANGE_MIN || parsed > CheatConfig.ESP_RANGE_MAX) {
			throw new IllegalArgumentException("ESP range is outside the allowed bounds");
		}
		return parsed;
	}

	static int parseRgb(String value) {
		if (value == null) {
			throw new IllegalArgumentException("Color must not be null");
		}
		String trimmed = value.trim();
		String hex = trimmed.startsWith("#") ? trimmed.substring(1) : trimmed;
		if (hex.length() != 6) {
			throw new IllegalArgumentException("Color must contain exactly six hexadecimal digits");
		}
		for (int index = 0; index < hex.length(); index++) {
			if (Character.digit(hex.charAt(index), 16) < 0) {
				throw new IllegalArgumentException("Invalid hexadecimal color");
			}
		}
		return (int) Long.parseLong(hex, 16);
	}

	private void updateTargetedEntity(boolean add) {
		Identifier identifier = initialEntityId;
		if (identifier == null) {
			setEspStatus("menu.shaderzen.esp_no_entity", null, UiTheme.RED);
			return;
		}
		boolean changed = add
				? config.addEntityEspEntity(identifier.toString())
				: config.removeEntityEspEntity(identifier.toString());
		String key = add
				? (changed ? "menu.shaderzen.esp_added" : "menu.shaderzen.esp_duplicate")
				: (changed ? "menu.shaderzen.esp_removed" : "menu.shaderzen.esp_not_present");
		setEspStatus(key, identifier, changed ? UiTheme.GREEN : UiTheme.MUTED);
		if (changed) {
			rebuildWidgets();
		}
	}

	private void updateTargetedBlock(boolean add) {
		Identifier identifier = initialBlockId;
		if (identifier == null) {
			setEspStatus("menu.shaderzen.esp_no_block", null, UiTheme.RED);
			return;
		}
		boolean changed = add
				? config.addBlockEspBlock(identifier.toString())
				: config.removeBlockEspBlock(identifier.toString());
		String key = add
				? (changed ? "menu.shaderzen.esp_added" : "menu.shaderzen.esp_duplicate")
				: (changed ? "menu.shaderzen.esp_removed" : "menu.shaderzen.esp_not_present");
		setEspStatus(key, identifier, changed ? UiTheme.GREEN : UiTheme.MUTED);
		if (changed) {
			rebuildWidgets();
		}
	}

	private static Identifier targetedEntityId(HitResult hitResult) {
		if (hitResult instanceof EntityHitResult hit) {
			return BuiltInRegistries.ENTITY_TYPE.getKey(hit.getEntity().getType());
		}
		return null;
	}

	private static Identifier targetedBlockId(Minecraft minecraft) {
		if (minecraft.hitResult instanceof BlockHitResult hit && minecraft.level != null) {
			return BuiltInRegistries.BLOCK.getKey(minecraft.level.getBlockState(hit.getBlockPos()).getBlock());
		}
		return null;
	}

	private void setEspStatus(String key, Identifier identifier, int color) {
		listStatus = identifier == null
				? Component.translatable(key)
				: Component.translatable(key, identifier.toString());
		listStatusColor = color;
	}

	private void buildBlockListPage() {
		int y = pageY();
		addCardWithHeight(contentX, y, contentWidth, 230, "menu.shaderzen.section.blocks");
		blockListEditor = createBlockListEditor(
				contentX + 12,
				y + CARD_HEADER,
				Math.max(1, contentWidth - 24)
		);
		int buttonY = y + 86;
		int firstWidth = Math.max(1, (contentWidth - 30) / 2);
		int secondWidth = Math.max(1, contentWidth - 24 - firstWidth - 6);
		addContentButton(contentX + 12, buttonY, firstWidth, "menu.shaderzen.save_list", UiButton.Style.PRIMARY, this::saveBlockList);
		addContentButton(
				contentX + 12 + firstWidth + 6,
				buttonY,
				secondWidth,
				"menu.shaderzen.reset_list",
				UiButton.Style.GHOST,
				this::resetBlockList
		);
		int transferY = buttonY + ROW_HEIGHT + ROW_GAP;
		int transferWidth = Math.max(1, (contentWidth - 36) / 3);
		int transferX = contentX + 12;
		addContentButton(
				transferX,
				transferY,
				transferWidth,
				"menu.shaderzen.list_export",
				UiButton.Style.GHOST,
				this::exportBlockList
		);
		addContentButton(
				transferX + transferWidth + ROW_GAP,
				transferY,
				transferWidth,
				"menu.shaderzen.list_import",
				UiButton.Style.PRIMARY,
				this::importBlockList
		);
		addContentButton(
				transferX + (transferWidth + ROW_GAP) * 2,
				transferY,
				Math.max(1, contentWidth - 24 - (transferWidth + ROW_GAP) * 2),
				"menu.shaderzen.esp_sort",
				UiButton.Style.GHOST,
				this::sortBlockList
		);
		int importModeY = transferY + ROW_HEIGHT + ROW_GAP;
		addBooleanValueAt(contentX + 12, importModeY, Math.max(1, contentWidth - 24), "xray_import_append",
				xrayImportAppend, () -> {
					xrayImportAppend = !xrayImportAppend;
					rebuildWidgets();
				});
		addXrayClipboardFormat(
				contentX + 12,
				importModeY + ROW_HEIGHT + ROW_GAP,
				Math.max(1, contentWidth - 24)
		);
		buildXrayTemplateCard(y + 230 + ROW_GAP);
	}

	private void buildXrayTemplateCard(int y) {
		List<XrayTemplates.Template> templates = XrayTemplates.templates();
		addCard(contentX, y, contentWidth, 2, "menu.shaderzen.section.xray_templates");
		addBooleanValueAt(contentX, rowY(y, 0), contentWidth, "xray_template_remove", xrayTemplateRemove, () -> {
			xrayTemplateRemove = !xrayTemplateRemove;
			rebuildWidgets();
		});
		int buttonWidth = Math.max(1, (contentWidth - ROW_GAP) / 2);
		for (int index = 0; index < templates.size(); index++) {
			XrayTemplates.Template template = templates.get(index);
			int x = contentX + index * (buttonWidth + ROW_GAP);
			int width = index == 0 ? buttonWidth : Math.max(1, contentWidth - buttonWidth - ROW_GAP);
			addContentButton(
					x,
					rowY(y, 1),
					width,
					xrayTemplateNameKey(template),
					UiButton.Style.PRIMARY,
					() -> applyXrayTemplate(template)
			);
		}
	}

	private String xrayTemplateNameKey(XrayTemplates.Template template) {
		return xrayTemplateRemove
				? "menu.shaderzen.xray_template_remove_" + template.id()
				: template.nameKey();
	}

	private void applyXrayTemplate(XrayTemplates.Template template) {
		EspTargetBulk.Update update = EspTargetBulk.update(
				config.xrayBlockIds(),
				String.join("\n", template.blockIds()),
				!xrayTemplateRemove
		);
		String templateName = Component.translatable(xrayTemplateNameKey(template)).getString();
		if (update.changed() == 0) {
			listStatus = Component.translatable(xrayTemplateRemove
						? "menu.shaderzen.xray_template_remove_no_changes"
						: "menu.shaderzen.xray_template_no_changes", templateName);
			listStatusColor = UiTheme.MUTED;
			return;
		}
		if (update.identifiers().isEmpty()) {
			listStatus = Component.translatable("menu.shaderzen.xray_template_empty_blocked");
			listStatusColor = UiTheme.RED;
			return;
		}
		config.setXrayBlockIds(update.identifiers());
		controller.settingsChanged(minecraft);
		listStatus = Component.translatable(xrayTemplateRemove
					? "menu.shaderzen.xray_template_removed"
					: "menu.shaderzen.xray_template_applied", templateName, update.changed());
		listStatusColor = UiTheme.GREEN;
		rebuildWidgets();
	}

	private void sortBlockList() {
		List<String> current = config.xrayBlockIds();
		List<String> sorted = EspTargetBulk.sorted(current);
		if (sorted.equals(current)) {
			listStatus = Component.translatable("menu.shaderzen.xray_sort_no_changes");
			listStatusColor = UiTheme.MUTED;
			return;
		}
		config.setXrayBlockIds(sorted);
		controller.settingsChanged(minecraft);
		listStatus = Component.translatable("menu.shaderzen.xray_sorted", sorted.size());
		listStatusColor = UiTheme.GREEN;
		rebuildWidgets();
	}

	private EditBox createRecipeEditor(int x, int y, int width) {
		recipeHistoryIndex = 0;
		EditBox editor = new UiEditBox(
				font,
				x,
				y,
				width,
				ROW_HEIGHT,
				Component.translatable("menu.shaderzen.recipe_label")
		);
		editor.setMaxLength(256);
		editor.setHint(Component.translatable("menu.shaderzen.recipe_hint"));
		editor.setValue(config.autoCraftRecipe());
		editor.setTextColor(UiTheme.TEXT);
		addContentWidget(editor);
		return editor;
	}

	private EditBox createBlockListEditor(int x, int y, int width) {
		EditBox editor = new UiEditBox(
				font,
				x,
				y,
				width,
				ROW_HEIGHT,
				Component.translatable("menu.shaderzen.block_list")
		);
		editor.setMaxLength(32767);
		editor.setHint(Component.translatable("menu.shaderzen.list_hint"));
		editor.setValue(String.join(", ", config.xrayBlockIds()));
		editor.setTextColor(UiTheme.TEXT);
		addContentWidget(editor);
		return editor;
	}

	private void resetBlockList() {
		config.resetXrayBlockIds();
		controller.settingsChanged(minecraft);
		listStatus = Component.translatable("menu.shaderzen.list_reset");
		listStatusColor = UiTheme.GREEN;
		rebuildWidgets();
	}

	private void saveRecipe() {
		try {
			config.setAutoCraftRecipe(recipeEditor.getValue());
			recipeHistoryIndex = 0;
			controller.settingsChanged(minecraft);
			listStatus = Component.translatable("menu.shaderzen.recipe_saved");
			listStatusColor = UiTheme.GREEN;
		} catch (IllegalArgumentException exception) {
			listStatus = Component.translatable("menu.shaderzen.recipe_invalid");
			listStatusColor = UiTheme.RED;
		}
	}

	private void cycleRecipeHistory() {
		List<String> history = config.autoCraftRecipeHistory();
		if (history.size() <= 1) {
			listStatus = Component.translatable("menu.shaderzen.recipe_history_empty");
			listStatusColor = UiTheme.MUTED;
			return;
		}
		recipeHistoryIndex = Math.floorMod(recipeHistoryIndex + 1, history.size());
		String recipe = history.get(recipeHistoryIndex);
		if (recipeEditor != null) {
			recipeEditor.setValue(recipe);
		}
		listStatus = Component.translatable(
				"menu.shaderzen.recipe_history_selected",
				recipe,
				recipeHistoryIndex + 1,
				history.size()
		);
		listStatusColor = UiTheme.GREEN;
	}

	private void clearRecipeHistory() {
		recipeHistoryIndex = 0;
		int removed = config.clearAutoCraftRecipeHistory();
		listStatus = Component.translatable(removed == 0
				? "menu.shaderzen.recipe_history_clear_empty"
				: "menu.shaderzen.recipe_history_cleared", removed);
		listStatusColor = removed == 0 ? UiTheme.MUTED : UiTheme.GREEN;
	}

	private void resetRecipe() {
		recipeHistoryIndex = 0;
		boolean changed = config.resetAutoCraftRecipe();
		if (changed) {
			controller.settingsChanged(minecraft);
		}
		if (recipeEditor != null) {
			recipeEditor.setValue(config.autoCraftRecipe());
		}
		listStatus = Component.translatable(changed
				? "menu.shaderzen.recipe_reset_done"
				: "menu.shaderzen.recipe_reset_no_changes");
		listStatusColor = changed ? UiTheme.GREEN : UiTheme.MUTED;
	}

	private void exportRecipe() {
		String recipe = RecipeTransfer.export(config);
		minecraft.keyboardHandler.setClipboard(recipe);
		listStatus = Component.translatable("menu.shaderzen.recipe_exported", recipe);
		listStatusColor = UiTheme.GREEN;
	}

	private void importRecipe() {
		try {
			RecipeTransfer.Import imported = RecipeTransfer.importRecipe(config, minecraft.keyboardHandler.getClipboard());
			recipeHistoryIndex = 0;
			if (imported.changed()) {
				controller.settingsChanged(minecraft);
			}
			if (recipeEditor != null) {
				recipeEditor.setValue(imported.recipe());
			}
			listStatus = Component.translatable("menu.shaderzen.recipe_imported", imported.recipe());
			listStatusColor = UiTheme.GREEN;
		} catch (RuntimeException exception) {
			listStatus = Component.translatable("menu.shaderzen.recipe_invalid");
			listStatusColor = UiTheme.RED;
		}
	}

	private void saveBlockList() {
		try {
			String value = blockListEditor.getValue().trim();
			config.setXrayBlockIds(Arrays.asList(value.split("[,\\s]+")));
			controller.settingsChanged(minecraft);
			listStatus = Component.translatable("menu.shaderzen.list_saved");
			listStatusColor = UiTheme.GREEN;
		} catch (IllegalArgumentException exception) {
			listStatus = Component.translatable("menu.shaderzen.list_invalid");
			listStatusColor = UiTheme.RED;
		}
	}

	private void exportBlockList() {
		List<String> identifiers = config.xrayBlockIds();
		minecraft.keyboardHandler.setClipboard(XrayTransfer.export(identifiers, config.xrayClipboardJson()));
		listStatus = Component.translatable("menu.shaderzen.list_exported", identifiers.size());
		listStatusColor = UiTheme.GREEN;
	}

	private void importBlockList() {
		try {
			String clipboard = minecraft.keyboardHandler.getClipboard();
			if (xrayImportAppend) {
				EspTargetBulk.Update update = XrayTransfer.update(
						config.xrayBlockIds(), clipboard, true, config.xrayClipboardJson());
				if (update.changed() > 0) {
					config.setXrayBlockIds(update.identifiers());
					controller.settingsChanged(minecraft);
				}
				blockListEditor.setValue(String.join(", ", config.xrayBlockIds()));
				if (update.changed() == 0) {
					listStatus = Component.translatable("menu.shaderzen.list_append_no_changes");
					listStatusColor = UiTheme.MUTED;
				} else {
					listStatus = Component.translatable(
							"menu.shaderzen.list_appended", update.changed(), update.requested());
					listStatusColor = UiTheme.GREEN;
				}
				return;
			}
			List<String> identifiers = XrayTransfer.parse(clipboard, config.xrayClipboardJson());
			if (!config.xrayBlockIds().equals(identifiers)) {
				config.setXrayBlockIds(identifiers);
				controller.settingsChanged(minecraft);
			}
			blockListEditor.setValue(String.join(", ", config.xrayBlockIds()));
			listStatus = Component.translatable("menu.shaderzen.list_imported", identifiers.size());
			listStatusColor = UiTheme.GREEN;
		} catch (IllegalArgumentException exception) {
			listStatus = Component.translatable("menu.shaderzen.list_invalid");
			listStatusColor = UiTheme.RED;
		}
	}

	private void addToggle(int x, int cardY, int row, String feature, long flag, Consumer<Minecraft> toggle) {
		int gap = Math.min(6, Math.max(0, columnWidth - 2));
		int toggleWidth = Math.max(1, Math.min(58, (columnWidth - gap) / 3));
		int settingsWidth = Math.max(1, columnWidth - gap - toggleWidth);
		int y = rowY(cardY, row);
		addContentWidget(new UiButton(
				font,
				x,
				y,
				settingsWidth,
				ROW_HEIGHT,
				Component.translatable("feature.shaderzen." + feature),
				Component.literal(">"),
				UiButton.Style.VALUE,
				false,
				() -> openFeature(feature)
		));
		addToggleControl(x + settingsWidth + gap, y, toggleWidth, feature, flag, toggle, true);
	}

	private void addToggleControl(
			int x,
			int y,
			int width,
			String feature,
			long flag,
			Consumer<Minecraft> toggle,
			boolean compact
	) {
		boolean enabled = (controller.flags() & flag) != 0;
		Component state = Component.translatable(enabled ? "menu.shaderzen.on" : "menu.shaderzen.off");
		addContentWidget(new UiButton(
				font,
				x,
				y,
				width,
				ROW_HEIGHT,
				compact ? state : Component.translatable("feature.shaderzen." + feature),
				compact ? null : state,
				UiButton.Style.TOGGLE,
				enabled,
				() -> {
					toggle.accept(minecraft);
					rebuildWidgets();
				}
		));
	}

	private void addHudToggle(int x, int cardY, int row) {
		boolean enabled = config.hudEnabled();
		addContentWidget(new UiButton(
				font,
				x,
				rowY(cardY, row),
				columnWidth,
				ROW_HEIGHT,
				Component.translatable("feature.shaderzen.hud"),
				Component.translatable(enabled ? "menu.shaderzen.on" : "menu.shaderzen.off"),
				UiButton.Style.TOGGLE,
				enabled,
				() -> {
					controller.toggleHud(minecraft);
					rebuildWidgets();
				}
		));
	}

	private void addCoordsHudToggle(int x, int cardY, int row) {
		boolean enabled = config.coordsHudEnabled();
		addContentWidget(new UiButton(
				font,
				x,
				rowY(cardY, row),
				columnWidth,
				ROW_HEIGHT,
				Component.translatable("feature.shaderzen.coords_hud"),
				Component.translatable(enabled ? "menu.shaderzen.on" : "menu.shaderzen.off"),
				UiButton.Style.TOGGLE,
				enabled,
				() -> {
					controller.toggleCoordsHud(minecraft);
					rebuildWidgets();
				}
		));
	}

	private void addBooleanValueAt(
			int x,
			int y,
			int width,
			String setting,
			boolean enabled,
			Runnable toggle
	) {
		addContentWidget(new UiButton(
				font,
				x,
				y,
				width,
				ROW_HEIGHT,
				Component.translatable("value.shaderzen." + setting),
				Component.translatable(enabled ? "menu.shaderzen.on" : "menu.shaderzen.off"),
				UiButton.Style.TOGGLE,
				enabled,
				() -> {
					toggle.run();
					rebuildWidgets();
				}
		));
	}

	private void addRangeAt(
			int x,
			int y,
			int width,
			String setting,
			int min,
			int max,
			int value,
			IntConsumer onChange
	) {
		addContentWidget(new IntRangeSlider(
				font,
				x,
				y,
				width,
				ROW_HEIGHT,
				setting,
				min,
				max,
				value,
				onChange
		));
	}

	private void addValue(int x, int cardY, int row, String setting, Supplier<String> value, Runnable cycle) {
		addValueAt(x, rowY(cardY, row), columnWidth, setting, value, cycle);
	}

	private void addValueAt(int x, int y, int width, String setting, Supplier<String> value, Runnable cycle) {
		addContentWidget(new UiButton(
				font,
				x,
				y,
				width,
				ROW_HEIGHT,
				Component.translatable("value.shaderzen." + setting),
				Component.literal(value.get()),
				UiButton.Style.VALUE,
				false,
				() -> {
					cycle.run();
					rebuildWidgets();
				}
		));
	}

	private void addTranslatableValueAt(
			int x,
			int y,
			int width,
			String setting,
			Supplier<Component> value,
			Runnable cycle
	) {
		addContentWidget(new UiButton(
				font,
				x,
				y,
				width,
				ROW_HEIGHT,
				Component.translatable("value.shaderzen." + setting),
				value.get(),
				UiButton.Style.VALUE,
				false,
				() -> {
					cycle.run();
					rebuildWidgets();
				}
		));
	}

	private void addContentButton(int x, int y, int width, String translation, UiButton.Style style, Runnable action) {
		addContentButton(x, y, width, translation, style, true, action);
	}

	private void addContentButton(
		int x,
		int y,
		int width,
		String translation,
		UiButton.Style style,
		boolean active,
		Runnable action
	) {
		UiButton button = new UiButton(
				font,
				x,
				y,
				width,
				ROW_HEIGHT,
				Component.translatable(translation),
				null,
				style,
				false,
				action
		);
		button.active = active;
		addContentWidget(button);
	}

	private <T extends AbstractWidget> T addContentWidget(T widget) {
		contentRenderables.add(widget);
		contentListeners.add(widget);
		return addRenderableWidget(widget);
	}

	private <T extends AbstractWidget> T addChromeWidget(T widget) {
		chromeRenderables.add(widget);
		return addRenderableWidget(widget);
	}

	private void setPage(String newPage) {
		if (!isValidPage(newPage)) {
			throw new IllegalArgumentException("Unknown menu page: " + newPage);
		}
		page = newPage;
		config.setLastMenuPage(newPage);
		selectedFeature = null;
		espTargetEntity = null;
		espActiveList = false;
		espEditTarget = null;
		cheatSearchQuery = "";
		cheatSearchPage = "all";
		scrollOffset = 0;
		listStatus = null;
		rebuildWidgets();
	}

	static boolean isValidPage(String page) {
		return Arrays.asList(TABS).contains(page);
	}

	private void openFeature(String feature) {
		returnPage = page;
		returnScroll = scrollOffset;
		espTargetEntity = null;
		espActiveList = false;
		espEditTarget = null;
		selectedFeature = feature;
		scrollOffset = 0;
		listStatus = null;
		rebuildWidgets();
	}

	private void closeFeature() {
		page = returnPage;
		espTargetEntity = null;
		espActiveList = false;
		selectedFeature = null;
		scrollOffset = 0;
		listStatus = null;
		rebuildWidgets();
		scrollOffset = clampScrollOffset(returnScroll, contentExtent, viewportHeight());
		if (scrollOffset != 0) {
			rebuildWidgets();
		}
	}

	private void toggleSelectedFavorite() {
		if (selectedFeature == null) {
			return;
		}
		config.toggleFavoriteFeature(selectedFeature);
		rebuildWidgets();
	}

	private static String format(float value, int decimals) {
		return String.format(Locale.ROOT, "%." + decimals + "f", value);
	}

	private record Card(int x, int y, int width, int height, String titleKey) {
	}

	private record FeatureControl(String feature, String page, long flag, Consumer<Minecraft> toggle) {
	}
}
