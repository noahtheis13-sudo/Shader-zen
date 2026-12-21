package de.noahtheis13.shaderzen.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;

final class UiDraw {
	private UiDraw() {
	}

	static void verticalGradient(
			GuiGraphicsExtractor graphics,
			int x,
			int y,
			int width,
			int height,
			int topColor,
			int bottomColor
	) {
		if (width > 0 && height > 0) {
			graphics.fillGradient(x, y, x + width, y + height, topColor, bottomColor);
		}
	}

	static void roundedRect(
			GuiGraphicsExtractor graphics,
			int x,
			int y,
			int width,
			int height,
			int radius,
			int color
	) {
		roundedVerticalGradient(graphics, x, y, width, height, radius, color, color);
	}

	static void roundedVerticalGradient(
			GuiGraphicsExtractor graphics,
			int x,
			int y,
			int width,
			int height,
			int radius,
			int topColor,
			int bottomColor
	) {
		if (width <= 0 || height <= 0) {
			return;
		}
		int safeRadius = clampRadius(width, height, radius);
		if (height == 1) {
			graphics.fill(x, y, x + width, y + 1, topColor);
			return;
		}
		for (int row = 0; row < safeRadius; row++) {
			int color = lerpColor(topColor, bottomColor, (double) row / (height - 1));
			fillRoundedRow(graphics, x, y, width, row, height, safeRadius, color);
		}
		if (height > safeRadius * 2) {
			int middleTop = lerpColor(topColor, bottomColor, (double) safeRadius / (height - 1));
			int middleBottom = lerpColor(topColor, bottomColor, (double) (height - safeRadius - 1) / (height - 1));
			graphics.fillGradient(x, y + safeRadius, x + width, y + height - safeRadius, middleTop, middleBottom);
		}
		for (int row = height - safeRadius; row < height; row++) {
			int color = lerpColor(topColor, bottomColor, (double) row / (height - 1));
			fillRoundedRow(graphics, x, y, width, row, height, safeRadius, color);
		}
	}

	private static void fillRoundedRow(
			GuiGraphicsExtractor graphics,
			int x,
			int y,
			int width,
			int row,
			int height,
			int radius,
			int color
	) {
		int inset = roundedInset(row, height, radius);
		graphics.fill(x + inset, y + row, x + width - inset, y + row + 1, color);
	}

	static void roundedOutline(
			GuiGraphicsExtractor graphics,
			int x,
			int y,
			int width,
			int height,
			int radius,
			int thickness,
			int color
	) {
		if (width <= 0 || height <= 0) {
			return;
		}
		int safeRadius = clampRadius(width, height, radius);
		int safeThickness = Math.max(1, Math.min(thickness, Math.min(width, height) / 2));
		int topEnd = Math.min(height, Math.max(safeRadius, safeThickness));
		int bottomStart = Math.max(0, Math.min(height - safeRadius, height - safeThickness));
		if (topEnd >= bottomStart) {
			for (int row = 0; row < height; row++) {
				fillOutlineRow(graphics, x, y, width, row, height, safeRadius, safeThickness, color);
			}
			return;
		}
		for (int row = 0; row < topEnd; row++) {
			fillOutlineRow(graphics, x, y, width, row, height, safeRadius, safeThickness, color);
		}
		graphics.fill(x, y + topEnd, x + safeThickness, y + bottomStart, color);
		graphics.fill(x + width - safeThickness, y + topEnd, x + width, y + bottomStart, color);
		for (int row = bottomStart; row < height; row++) {
			fillOutlineRow(graphics, x, y, width, row, height, safeRadius, safeThickness, color);
		}
	}

	private static void fillOutlineRow(
			GuiGraphicsExtractor graphics,
			int x,
			int y,
			int width,
			int row,
			int height,
			int radius,
			int thickness,
			int color
	) {
		int inset = roundedInset(row, height, radius);
		if (row < thickness || row >= height - thickness) {
			graphics.fill(x + inset, y + row, x + width - inset, y + row + 1, color);
		} else {
			graphics.fill(x + inset, y + row, x + inset + thickness, y + row + 1, color);
			graphics.fill(x + width - inset - thickness, y + row, x + width - inset, y + row + 1, color);
		}
	}

	static int clampRadius(int width, int height, int radius) {
		return Math.max(0, Math.min(radius, Math.min(width, height) / 2));
	}

	static int roundedInset(int row, int height, int radius) {
		if (radius <= 0 || row < 0 || row >= height) {
			return 0;
		}
		int distance = 0;
		if (row < radius) {
			distance = radius - row;
		} else if (row >= height - radius) {
			distance = row - (height - radius) + 1;
		}
		if (distance <= 0) {
			return 0;
		}
		return radius - (int) Math.floor(Math.sqrt(radius * radius - distance * distance));
	}

	static int lerpColor(int topColor, int bottomColor, double fraction) {
		double safeFraction = Math.max(0.0, Math.min(1.0, fraction));
		int alpha = lerpChannel(topColor >>> 24, bottomColor >>> 24, safeFraction);
		int red = lerpChannel(topColor >>> 16 & 0xFF, bottomColor >>> 16 & 0xFF, safeFraction);
		int green = lerpChannel(topColor >>> 8 & 0xFF, bottomColor >>> 8 & 0xFF, safeFraction);
		int blue = lerpChannel(topColor & 0xFF, bottomColor & 0xFF, safeFraction);
		return alpha << 24 | red << 16 | green << 8 | blue;
	}

	private static int lerpChannel(int top, int bottom, double fraction) {
		return (int) Math.round(top + (bottom - top) * fraction);
	}
}
