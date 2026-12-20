package de.noahtheis13.shaderzen.client;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

final class EspTargetTable extends AbstractWidget {
	static final int HEADER_HEIGHT = 20;
	static final int ROW_HEIGHT = 30;
	private static final int ACTION_PADDING = 4;
	private static final int ACTION_GAP = 4;

	private final Font font;
	private final List<EspTargetFilter.Entry> entries;
	private final Supplier<List<String>> selectedIds;
	private final Consumer<String> onToggle;
	private final Consumer<String> onEdit;
	private List<EspTargetFilter.Entry> filteredEntries;
	private int scrollOffset;

	EspTargetTable(
			Font font,
			int x,
			int y,
			int width,
			int height,
			List<EspTargetFilter.Entry> entries,
			Supplier<List<String>> selectedIds,
			Consumer<String> onToggle,
			Consumer<String> onEdit,
			String initialQuery
	) {
		super(x, y, width, height, Component.translatable("menu.shaderzen.esp_target_table"));
		this.font = font;
		this.entries = List.copyOf(entries);
		this.selectedIds = selectedIds;
		this.onToggle = onToggle;
		this.onEdit = onEdit;
		setQuery(initialQuery);
	}

	void setQuery(String query) {
		filteredEntries = EspTargetFilter.filter(entries, query);
		scrollOffset = 0;
	}

	@Override
	protected void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		int x = getX();
		int y = getY();
		int width = getWidth();
		int height = getHeight();
		if (width <= 0 || height <= 0) {
			return;
		}
		UiDraw.roundedVerticalGradient(graphics, x, y, width, height, 10,
				UiTheme.INPUT_TOP, UiTheme.INPUT_BOTTOM);
		int actionWidth = actionWidth(width);
		int nameWidth = (width - actionWidth) * 2 / 5;
		int idX = x + nameWidth;
		int actionX = x + width - actionWidth;
		UiDraw.roundedRect(graphics, x, y, width, Math.min(HEADER_HEIGHT, height), 8, UiTheme.BUTTON_TOP);
		graphics.fill(x, y + Math.min(10, height), x + width, y + Math.min(HEADER_HEIGHT, height), UiTheme.BUTTON_TOP);
		drawTranslatedText(graphics, "menu.shaderzen.esp_table_name", x + 8, y + 6, nameWidth - 14, UiTheme.MUTED);
		drawTranslatedText(graphics, "menu.shaderzen.esp_table_id", idX + 6, y + 6,
				actionX - idX - 12, UiTheme.MUTED);
		drawTranslatedText(graphics, "menu.shaderzen.esp_table_action", actionX + 6, y + 6,
				actionWidth - 12, UiTheme.MUTED);
		graphics.fill(idX - 3, y + HEADER_HEIGHT, idX - 2, y + height - 4, UiTheme.BORDER);
		graphics.fill(actionX - 3, y + HEADER_HEIGHT, actionX - 2, y + height - 4, UiTheme.BORDER);

		List<String> selected = selectedIds.get();
		int rows = visibleRows(height);
		scrollOffset = clampScroll(scrollOffset, filteredEntries.size(), height);
		for (int row = 0; row < rows; row++) {
			int index = scrollOffset + row;
			if (index >= filteredEntries.size()) {
				break;
			}
			EspTargetFilter.Entry entry = filteredEntries.get(index);
			int rowY = y + HEADER_HEIGHT + row * ROW_HEIGHT;
			boolean isSelected = selected.contains(entry.id());
			boolean hovered = mouseX >= x && mouseX < x + width && mouseY >= rowY && mouseY < rowY + ROW_HEIGHT;
			UiDraw.roundedVerticalGradient(
					graphics,
					x + 4,
					rowY + 2,
					width - 8,
					ROW_HEIGHT - 4,
					6,
					isSelected ? UiTheme.TOGGLE_TOP : hovered ? UiTheme.BUTTON_HOVER_TOP : UiTheme.BUTTON_TOP,
					isSelected ? UiTheme.TOGGLE_BOTTOM : hovered ? UiTheme.BUTTON_HOVER_BOTTOM : UiTheme.BUTTON_BOTTOM
			);
			if (isSelected) {
				UiDraw.roundedRect(graphics, x + 4, rowY + 7, 3, ROW_HEIGHT - 14, 2, UiTheme.GREEN);
			}
			int textY = rowY + (ROW_HEIGHT - font.lineHeight) / 2;
			drawText(graphics, entry.name(), x + 12, textY, nameWidth - 18,
					isSelected ? UiTheme.GREEN : UiTheme.TEXT);
			drawText(graphics, entry.id(), idX + 6, textY, actionX - idX - 12, UiTheme.MUTED);
			if (isSelected) {
				int editX = editButtonX(x, width);
				int editWidth = editButtonWidth(width);
				int removeX = removeButtonX(x, width);
				int removeWidth = removeButtonWidth(width);
				UiDraw.roundedRect(graphics, editX, rowY + 6, editWidth, 18, 7, UiTheme.BUTTON_TOP);
				UiDraw.roundedOutline(graphics, editX, rowY + 6, editWidth, 18, 7, 1, UiTheme.ACCENT);
				drawTranslatedText(graphics, "menu.shaderzen.esp_edit_short",
						editX + 4, textY, editWidth - 8, UiTheme.ACCENT_BRIGHT);
				UiDraw.roundedRect(graphics, removeX, rowY + 6, removeWidth, 18, 7, UiTheme.TOGGLE_BOTTOM);
				UiDraw.roundedOutline(graphics, removeX, rowY + 6, removeWidth, 18, 7, 1, UiTheme.GREEN);
				drawText(graphics, "−", removeX + 4, textY, removeWidth - 8, UiTheme.GREEN);
			} else {
				UiDraw.roundedRect(graphics, actionX + 4, rowY + 6, actionWidth - 8, 18, 7, 0x208B5CF6);
				UiDraw.roundedOutline(graphics, actionX + 4, rowY + 6, actionWidth - 8, 18, 7, 1, UiTheme.ACCENT);
				drawTranslatedText(graphics, "menu.shaderzen.esp_add_short",
						actionX + 10, textY, actionWidth - 20, UiTheme.ACCENT_BRIGHT);
			}
		}
		if (filteredEntries.isEmpty() && height > HEADER_HEIGHT) {
			drawTranslatedText(graphics, "menu.shaderzen.esp_no_results", x + 10, y + HEADER_HEIGHT + 10,
					width - 20, UiTheme.MUTED);
		}
		drawScrollBar(graphics, x, y, width, height, rows);
		UiDraw.roundedOutline(graphics, x, y, width, height, 10, 1, UiTheme.BORDER);
	}

	private void drawScrollBar(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int rows) {
		int maximum = maxScroll(filteredEntries.size(), height);
		if (maximum <= 0 || rows <= 0) {
			return;
		}
		int trackY = y + HEADER_HEIGHT;
		int trackHeight = Math.max(0, height - HEADER_HEIGHT);
		int thumbHeight = Math.max(12, trackHeight * rows / filteredEntries.size());
		int thumbY = trackY + (trackHeight - thumbHeight) * scrollOffset / maximum;
		UiDraw.roundedRect(graphics, x + width - 3, trackY, 3, trackHeight, 2, UiTheme.BORDER);
		UiDraw.roundedRect(graphics, x + width - 3, thumbY, 3, thumbHeight, 2, UiTheme.ACCENT);
	}

	private void drawTranslatedText(GuiGraphicsExtractor graphics, String key, int x, int y, int width, int color) {
		drawText(graphics, Component.translatable(key).getString(), x, y, width, color);
	}

	private void drawText(GuiGraphicsExtractor graphics, String text, int x, int y, int width, int color) {
		if (width > 0) {
			graphics.text(font, font.plainSubstrByWidth(text, width), x, y, color);
		}
	}

	@Override
	public void onClick(MouseButtonEvent event, boolean doubleClick) {
		int index = rowIndex(event.y(), getY(), getHeight(), scrollOffset, filteredEntries.size());
		if (index < 0) {
			return;
		}
		String identifier = filteredEntries.get(index).id();
		if (onEdit != null && selectedIds.get().contains(identifier)
				&& isEditClick(event.x(), getX(), getWidth())) {
			onEdit.accept(identifier);
			return;
		}
		onToggle.accept(identifier);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		if (!active || !visible || vertical == 0.0 || !isMouseOver(mouseX, mouseY)) {
			return false;
		}
		int direction = vertical > 0.0 ? -2 : 2;
		scrollOffset = clampScroll(scrollOffset + direction, filteredEntries.size(), getHeight());
		return true;
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput narration) {
		defaultButtonNarrationText(narration);
	}

	static int visibleRows(int height) {
		return Math.max(0, height - HEADER_HEIGHT) / ROW_HEIGHT;
	}

	static int maxScroll(int resultCount, int height) {
		return Math.max(0, resultCount - visibleRows(height));
	}

	static int clampScroll(int scroll, int resultCount, int height) {
		return Math.max(0, Math.min(scroll, maxScroll(resultCount, height)));
	}

	static int rowIndex(double mouseY, int tableY, int height, int scrollOffset, int resultCount) {
		int relativeY = (int) Math.floor(mouseY - tableY) - HEADER_HEIGHT;
		if (relativeY < 0) {
			return -1;
		}
		int row = relativeY / ROW_HEIGHT;
		if (row >= visibleRows(height)) {
			return -1;
		}
		int index = scrollOffset + row;
		return index >= 0 && index < resultCount ? index : -1;
	}

	static int actionWidth(int width) {
		return Math.max(1, Math.min(180, width / 4));
	}

	static int editButtonX(int tableX, int width) {
		return tableX + width - actionWidth(width) + ACTION_PADDING;
	}

	static int editButtonWidth(int width) {
		return Math.max(1, actionWidth(width) - removeButtonWidth(width) - ACTION_PADDING * 2 - ACTION_GAP);
	}

	static int removeButtonX(int tableX, int width) {
		return editButtonX(tableX, width) + editButtonWidth(width) + ACTION_GAP;
	}

	static int removeButtonWidth(int width) {
		return Math.max(1, Math.min(24, actionWidth(width) / 3));
	}

	static boolean isEditClick(double mouseX, int tableX, int width) {
		int editX = editButtonX(tableX, width);
		return mouseX >= editX && mouseX < editX + editButtonWidth(width);
	}
}
