package com.example.client.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class GuiRenderer {
	private GuiRenderer() {
	}

	public static void roundedRect(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int radius,
			int color) {
		if (width <= 0 || height <= 0) {
			return;
		}
		int r = Math.max(0, Math.min(radius, Math.min(width / 2, height / 2)));
		if (r == 0) {
			graphics.fill(x, y, x + width, y + height, color);
			return;
		}
		graphics.fill(x + r, y, x + width - r, y + height, color);
		graphics.fill(x, y + r, x + width, y + height - r, color);
		for (int row = 0; row < r; row++) {
			int inset = cornerInset(r, row);
			graphics.fill(x + inset, y + row, x + width - inset, y + row + 1, color);
			graphics.fill(x + inset, y + height - row - 1, x + width - inset, y + height - row, color);
		}
	}

	private static int cornerInset(int radius, int row) {
		double distance = radius - row - 0.5;
		return (int) Math.ceil(radius - Math.sqrt(Math.max(0, radius * radius - distance * distance)));
	}

	public static void panel(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int radius,
			int fill, int border) {
		roundedRect(graphics, x, y, width, height, radius, border);
		roundedRect(graphics, x + 1, y + 1, width - 2, height - 2, Math.max(0, radius - 1), fill);
	}

	public static void circle(GuiGraphicsExtractor graphics, int x, int y, int size, int color) {
		roundedRect(graphics, x, y, size, size, size / 2, color);
	}

	public static void circleOutline(GuiGraphicsExtractor graphics, int centerX, int centerY, int radius, int color,
			int thickness) {
		for (int index = 0; index < 24; index++) {
			double first = index * Math.PI * 2 / 24;
			double second = (index + 1) * Math.PI * 2 / 24;
			line(graphics,
				centerX + (int) Math.round(Math.cos(first) * radius),
				centerY + (int) Math.round(Math.sin(first) * radius),
				centerX + (int) Math.round(Math.cos(second) * radius),
				centerY + (int) Math.round(Math.sin(second) * radius), color, thickness);
		}
	}

	public static void line(GuiGraphicsExtractor graphics, int x1, int y1, int x2, int y2, int color, int thickness) {
		int steps = Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));
		if (steps == 0) {
			graphics.fill(x1 - thickness / 2, y1 - thickness / 2, x1 - thickness / 2 + thickness,
				y1 - thickness / 2 + thickness, color);
			return;
		}
		for (int step = 0; step <= steps; step++) {
			int x = x1 + Math.round((x2 - x1) * step / (float) steps);
			int y = y1 + Math.round((y2 - y1) * step / (float) steps);
			graphics.fill(x - thickness / 2, y - thickness / 2, x - thickness / 2 + thickness,
				y - thickness / 2 + thickness, color);
		}
	}

	public static void toggle(GuiGraphicsExtractor graphics, int x, int y, float value, int accent) {
		int width = 32;
		int height = 16;
		int track = Theme.mix(Theme.TRACK, accent, value * 0.85f);
		roundedRect(graphics, x, y, width, height, 8, Theme.alpha(Theme.BACKGROUND, 120));
		roundedRect(graphics, x + 1, y + 1, width - 2, height - 2, 7, track);
		int knobX = x + 2 + Math.round((width - 16) * value);
		circle(graphics, knobX + 1, y + 3, 12, Theme.alpha(Theme.BACKGROUND, 100));
		circle(graphics, knobX, y + 2, 12, Theme.mix(0xFFAAB5C6, 0xFFFFFFFF, value));
		circle(graphics, knobX + 3, y + 4, 4, Theme.alpha(0xFFFFFFFF, 90));
	}

	public static void slider(GuiGraphicsExtractor graphics, int x, int y, int width, float value, int accent,
			boolean dragging) {
		roundedRect(graphics, x, y - 2, width, 4, 2, Theme.TRACK);
		int fillWidth = Math.max(4, Math.round(width * value));
		roundedRect(graphics, x, y - 2, fillWidth, 4, 2, accent);
		int knobX = x + Math.round((width - 12) * value);
		circle(graphics, knobX - 2, y - 8, 16, Theme.alpha(accent, dragging ? 45 : 25));
		circle(graphics, knobX, y - 6, 12, Theme.BORDER);
		circle(graphics, knobX + 2, y - 4, 8, dragging ? 0xFFFFFFFF : accent);
	}

	public static void text(GuiGraphicsExtractor graphics, Font font, String text, int x, int y, int color) {
		graphics.text(font, text, x, y, color, false);
	}

	public static void rightText(GuiGraphicsExtractor graphics, Font font, String text, int right, int y, int color) {
		text(graphics, font, text, right - font.width(text), y, color);
	}

	public static void centerText(GuiGraphicsExtractor graphics, Font font, String text, int centerX, int y, int color) {
		text(graphics, font, text, centerX - font.width(text) / 2, y, color);
	}

	public static String ellipsize(Font font, String text, int width) {
		if (font.width(text) <= width) {
			return text;
		}
		String suffix = "…";
		return font.plainSubstrByWidth(text, Math.max(0, width - font.width(suffix))) + suffix;
	}
}
