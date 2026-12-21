package de.noahtheis13.shaderzen.client;

import java.util.Locale;

public final class HudLayout {
	public static final int MARGIN = 2;
	public static final int PADDING = 3;

	private HudLayout() {
	}

	public enum Corner {
		TOP_LEFT,
		TOP_RIGHT,
		BOTTOM_LEFT,
		BOTTOM_RIGHT
	}

	public static int boxX(Corner corner, int screenWidth, int boxWidth) {
		return switch (corner) {
			case TOP_LEFT, BOTTOM_LEFT -> MARGIN;
			case TOP_RIGHT, BOTTOM_RIGHT -> Math.max(MARGIN, screenWidth - MARGIN - boxWidth);
		};
	}

	public static int boxY(Corner corner, int screenHeight, int boxHeight) {
		return switch (corner) {
			case TOP_LEFT, TOP_RIGHT -> MARGIN;
			case BOTTOM_LEFT, BOTTOM_RIGHT -> Math.max(MARGIN, screenHeight - MARGIN - boxHeight);
		};
	}

	public static Corner next(Corner corner) {
		Corner[] corners = Corner.values();
		return corners[(corner.ordinal() + 1) % corners.length];
	}

	public static int contentHeight(int lineCount, int lineHeight, int lineSpacing) {
		int safeLines = Math.max(0, lineCount);
		if (safeLines == 0) {
			return 0;
		}
		return safeLines * Math.max(0, lineHeight) + (safeLines - 1) * Math.max(0, lineSpacing);
	}

	public static int backgroundColor(int opacity) {
		if (opacity < CheatConfig.HUD_BACKGROUND_OPACITY_MIN
				|| opacity > CheatConfig.HUD_BACKGROUND_OPACITY_MAX) {
			throw new IllegalArgumentException("HUD background opacity must be between 0 and 100");
		}
		int alpha = Math.round(opacity * 255 / 100.0F);
		return alpha << 24;
	}

	public static String translationKey(Corner corner) {
		return "menu.shaderzen.position." + corner.name().toLowerCase(Locale.ROOT);
	}
}
