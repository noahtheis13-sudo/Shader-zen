package com.example.client.gui;

public final class Theme {
	public static final int BACKGROUND = 0xFF070A12;
	public static final int PANEL = 0xFF0D121D;
	public static final int SIDEBAR = 0xFF090E17;
	public static final int CARD = 0xFF111A28;
	public static final int CARD_HOVER = 0xFF182437;
	public static final int CARD_ACTIVE = 0xFF151D31;
	public static final int BORDER = 0xFF26344A;
	public static final int BORDER_SOFT = 0xFF1B2739;
	public static final int TEXT = 0xFFF2F5FC;
	public static final int TEXT_SOFT = 0xFFB2BDD0;
	public static final int MUTED = 0xFF73819A;
	public static final int FAINT = 0xFF46556D;
	public static final int ACCENT = 0xFF9D8CFF;
	public static final int ACCENT_BRIGHT = 0xFFC0B5FF;
	public static final int CYAN = 0xFF55D6FF;
	public static final int GREEN = 0xFF5EE6A8;
	public static final int RED = 0xFFFF6B8A;
	public static final int TRACK = 0xFF273347;

	private Theme() {
	}

	public static int alpha(int color, int alpha) {
		return alpha << 24 | color & 0x00FFFFFF;
	}

	public static int mix(int from, int to, float amount) {
		float t = Math.max(0, Math.min(1, amount));
		int a = (int) ((from >>> 24) + ((to >>> 24) - (from >>> 24)) * t);
		int r = (int) (((from >> 16) & 0xFF) + (((to >> 16) & 0xFF) - ((from >> 16) & 0xFF)) * t);
		int g = (int) (((from >> 8) & 0xFF) + (((to >> 8) & 0xFF) - ((from >> 8) & 0xFF)) * t);
		int b = (int) ((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * t);
		return a << 24 | r << 16 | g << 8 | b;
	}
}
