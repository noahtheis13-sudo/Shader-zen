package com.example.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class GuiIcons {
	public enum Icon {
		GRID,
		COMBAT,
		MOVEMENT,
		RENDER,
		PLAYER,
		WORLD,
		SYSTEM,
		SEARCH,
		SETTINGS,
		CHEVRON_RIGHT,
		CHEVRON_LEFT,
		CLOSE,
		CHECK,
		KEY,
		RESET,
		FILTER
	}

	private GuiIcons() {
	}

	public static void draw(GuiGraphicsExtractor graphics, Icon icon, int x, int y, int size, int color) {
		int unit = Math.max(1, size / 16);
		int offset = (size - 16 * unit) / 2;
		x += offset;
		y += offset;
		switch (icon) {
			case GRID -> {
				rect(graphics, x, y, unit, 2, 2, 5, 5, color);
				rect(graphics, x, y, unit, 9, 2, 5, 5, color);
				rect(graphics, x, y, unit, 2, 9, 5, 5, color);
				rect(graphics, x, y, unit, 9, 9, 5, 5, color);
			}
			case COMBAT -> {
				GuiRenderer.circleOutline(graphics, x + 8 * unit, y + 8 * unit, 4 * unit, color, unit);
				line(graphics, x, y, unit, 8, 1, 8, 4, color, unit);
				line(graphics, x, y, unit, 8, 12, 8, 15, color, unit);
				line(graphics, x, y, unit, 1, 8, 4, 8, color, unit);
				line(graphics, x, y, unit, 12, 8, 15, 8, color, unit);
				GuiRenderer.circle(graphics, x + 7 * unit, y + 7 * unit, 2 * unit, color);
			}
			case MOVEMENT -> {
				line(graphics, x, y, unit, 11, 1, 6, 8, color, 2 * unit);
				line(graphics, x, y, unit, 6, 8, 10, 8, color, 2 * unit);
				line(graphics, x, y, unit, 10, 8, 5, 15, color, 2 * unit);
			}
			case RENDER -> {
				line(graphics, x, y, unit, 1, 8, 4, 4, color, unit);
				line(graphics, x, y, unit, 4, 4, 8, 3, color, unit);
				line(graphics, x, y, unit, 8, 3, 12, 4, color, unit);
				line(graphics, x, y, unit, 12, 4, 15, 8, color, unit);
				line(graphics, x, y, unit, 15, 8, 12, 12, color, unit);
				line(graphics, x, y, unit, 12, 12, 8, 13, color, unit);
				line(graphics, x, y, unit, 8, 13, 4, 12, color, unit);
				line(graphics, x, y, unit, 4, 12, 1, 8, color, unit);
				GuiRenderer.circle(graphics, x + 5 * unit, y + 5 * unit, 6 * unit, color);
				GuiRenderer.circle(graphics, x + 7 * unit, y + 7 * unit, 2 * unit, Theme.PANEL);
			}
			case PLAYER -> {
				GuiRenderer.circle(graphics, x + 5 * unit, y + 1 * unit, 6 * unit, color);
				GuiRenderer.roundedRect(graphics, x + 3 * unit, y + 10 * unit, 10 * unit, 5 * unit, 3 * unit, color);
			}
			case WORLD -> {
				GuiRenderer.circleOutline(graphics, x + 8 * unit, y + 8 * unit, 6 * unit, color, unit);
				line(graphics, x, y, unit, 8, 2, 8, 14, color, unit);
				line(graphics, x, y, unit, 2, 8, 14, 8, color, unit);
				line(graphics, x, y, unit, 5, 4, 5, 12, color, unit);
				line(graphics, x, y, unit, 11, 4, 11, 12, color, unit);
			}
			case SYSTEM, SETTINGS -> {
				line(graphics, x, y, unit, 2, 4, 14, 4, color, unit);
				line(graphics, x, y, unit, 2, 8, 14, 8, color, unit);
				line(graphics, x, y, unit, 2, 12, 14, 12, color, unit);
				GuiRenderer.circle(graphics, x + 4 * unit, y + 2 * unit, 4 * unit, color);
				GuiRenderer.circle(graphics, x + 10 * unit, y + 6 * unit, 4 * unit, color);
				GuiRenderer.circle(graphics, x + 6 * unit, y + 10 * unit, 4 * unit, color);
			}
			case SEARCH -> {
				GuiRenderer.circleOutline(graphics, x + 6 * unit, y + 6 * unit, 4 * unit, color, 2 * unit);
				line(graphics, x, y, unit, 9, 9, 14, 14, color, 2 * unit);
			}
			case CHEVRON_RIGHT -> {
				line(graphics, x, y, unit, 6, 3, 11, 8, color, 2 * unit);
				line(graphics, x, y, unit, 11, 8, 6, 13, color, 2 * unit);
			}
			case CHEVRON_LEFT -> {
				line(graphics, x, y, unit, 10, 3, 5, 8, color, 2 * unit);
				line(graphics, x, y, unit, 5, 8, 10, 13, color, 2 * unit);
			}
			case CLOSE -> {
				line(graphics, x, y, unit, 4, 4, 12, 12, color, 2 * unit);
				line(graphics, x, y, unit, 12, 4, 4, 12, color, 2 * unit);
			}
			case CHECK -> {
				line(graphics, x, y, unit, 3, 8, 7, 12, color, 2 * unit);
				line(graphics, x, y, unit, 7, 12, 13, 4, color, 2 * unit);
			}
			case KEY -> {
				GuiRenderer.circleOutline(graphics, x + 5 * unit, y + 8 * unit, 3 * unit, color, 2 * unit);
				line(graphics, x, y, unit, 8, 8, 15, 8, color, 2 * unit);
				line(graphics, x, y, unit, 12, 8, 12, 11, color, 2 * unit);
				line(graphics, x, y, unit, 15, 8, 15, 10, color, 2 * unit);
			}
			case RESET -> {
				GuiRenderer.circleOutline(graphics, x + 8 * unit, y + 8 * unit, 5 * unit, color, unit);
				line(graphics, x, y, unit, 8, 1, 13, 1, color, 2 * unit);
				line(graphics, x, y, unit, 13, 1, 13, 6, color, 2 * unit);
				line(graphics, x, y, unit, 9, 5, 13, 1, color, 2 * unit);
			}
			case FILTER -> {
				line(graphics, x, y, unit, 2, 4, 14, 4, color, 2 * unit);
				line(graphics, x, y, unit, 4, 8, 12, 8, color, 2 * unit);
				line(graphics, x, y, unit, 7, 12, 9, 12, color, 2 * unit);
			}
		}
	}

	public static void logo(GuiGraphicsExtractor graphics, int x, int y, int size) {
		int unit = Math.max(1, size / 28);
		int actual = 28 * unit;
		x += (size - actual) / 2;
		y += (size - actual) / 2;
		GuiRenderer.roundedRect(graphics, x, y, actual, actual, 8 * unit, Theme.ACCENT);
		GuiRenderer.roundedRect(graphics, x + unit, y + unit, actual - 2 * unit, actual - 2 * unit, 7 * unit,
			0xFF17152B);
		line(graphics, x, y, unit, 8, 8, 20, 8, Theme.TEXT, 2 * unit);
		line(graphics, x, y, unit, 20, 8, 20, 13, Theme.TEXT, 2 * unit);
		line(graphics, x, y, unit, 20, 13, 9, 13, Theme.TEXT, 2 * unit);
		line(graphics, x, y, unit, 9, 13, 9, 19, Theme.TEXT, 2 * unit);
		line(graphics, x, y, unit, 9, 19, 20, 19, Theme.CYAN, 2 * unit);
		GuiRenderer.circle(graphics, x + 20 * unit, y + 4 * unit, 4 * unit, Theme.CYAN);
	}

	private static void rect(GuiGraphicsExtractor graphics, int x, int y, int unit, int rx, int ry, int width,
			int height, int color) {
		GuiRenderer.roundedRect(graphics, x + rx * unit, y + ry * unit, width * unit, height * unit, unit, color);
	}

	private static void line(GuiGraphicsExtractor graphics, int x, int y, int unit, int x1, int y1, int x2, int y2,
			int color, int thickness) {
		GuiRenderer.line(graphics, x + x1 * unit, y + y1 * unit, x + x2 * unit, y + y2 * unit, color, thickness);
	}
}
