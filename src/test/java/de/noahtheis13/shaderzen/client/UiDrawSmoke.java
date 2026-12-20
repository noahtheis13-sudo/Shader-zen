package de.noahtheis13.shaderzen.client;

import net.minecraft.network.chat.Component;

public final class UiDrawSmoke {
	private UiDrawSmoke() {
	}

	public static void main(String[] args) {
		require(UiDraw.lerpColor(0xFF102030, 0xFF405060, 0.0) == 0xFF102030, "Preserve gradient start color");
		require(UiDraw.lerpColor(0xFF102030, 0xFF405060, 1.0) == 0xFF405060, "Preserve gradient end color");
		require(UiDraw.lerpColor(0xFF000000, 0xFFFFFFFF, 0.5) == 0xFF808080, "Interpolate all color channels");
		require(UiDraw.lerpColor(0xFF102030, 0xFF405060, -1.0) == 0xFF102030, "Clamp gradient fraction minimum");
		require(UiDraw.lerpColor(0xFF102030, 0xFF405060, 2.0) == 0xFF405060, "Clamp gradient fraction maximum");
		require(UiDraw.clampRadius(4, 100, 10) == 2, "Clamp radius to width");
		require(UiDraw.clampRadius(100, 4, 10) == 2, "Clamp radius to height");
		require(UiDraw.clampRadius(100, 100, -2) == 0, "Reject negative radius");
		require(UiDraw.roundedInset(0, 100, 10) == 10, "Round top row");
		require(UiDraw.roundedInset(1, 100, 10) == 6, "Round upper corner");
		require(UiDraw.roundedInset(9, 100, 10) == 1, "Approach straight edge");
		require(UiDraw.roundedInset(10, 100, 10) == 0, "Reach straight edge");
		require(UiDraw.roundedInset(50, 100, 10) == 0, "Keep middle row straight");
		require(UiDraw.roundedInset(98, 100, 10) == 6, "Mirror lower corner");
		require(UiDraw.roundedInset(99, 100, 10) == 10, "Round bottom row");
		require(UiDraw.roundedInset(-1, 100, 10) == 0, "Reject row above bounds");
		require(UiDraw.roundedInset(100, 100, 10) == 0, "Reject row below bounds");
		require(UiDraw.roundedInset(0, 100, 0) == 0, "Allow square corners");

		UiEditBox editor = new UiEditBox(null, 10, 20, 100, 24, Component.empty());
		require(editor.getX() == 18 && editor.getY() == 27, "Inset editor text bounds");
		require(editor.getWidth() == 84 && editor.getHeight() == 10, "Preserve editor padding");
		require(editor.isMouseOver(10, 20), "Accept outer editor top-left");
		require(editor.isMouseOver(109.9, 43.9), "Accept outer editor bottom-right");
		require(!editor.isMouseOver(9.9, 20), "Reject click left of editor");
		require(!editor.isMouseOver(110, 44), "Reject click outside editor");
		editor.active = false;
		require(!editor.isMouseOver(50, 30), "Reject inactive editor");
		System.out.println("UI drawing smoke test passed.");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
