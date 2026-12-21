package de.noahtheis13.shaderzen.client;

public final class HudLayoutSmoke {
	private HudLayoutSmoke() {
	}

	public static void main(String[] args) {
		require(HudLayout.boxX(HudLayout.Corner.TOP_LEFT, 800, 100) == 2, "Top-left X margin");
		require(HudLayout.boxY(HudLayout.Corner.TOP_LEFT, 600, 50) == 2, "Top-left Y margin");
		require(HudLayout.boxX(HudLayout.Corner.TOP_RIGHT, 800, 100) == 698, "Top-right X anchored right");
		require(HudLayout.boxY(HudLayout.Corner.TOP_RIGHT, 600, 50) == 2, "Top-right Y margin");
		require(HudLayout.boxX(HudLayout.Corner.BOTTOM_LEFT, 800, 100) == 2, "Bottom-left X margin");
		require(HudLayout.boxY(HudLayout.Corner.BOTTOM_LEFT, 600, 50) == 548, "Bottom-left Y anchored bottom");
		require(HudLayout.boxX(HudLayout.Corner.BOTTOM_RIGHT, 800, 100) == 698, "Bottom-right X anchored right");
		require(HudLayout.boxY(HudLayout.Corner.BOTTOM_RIGHT, 600, 50) == 548, "Bottom-right Y anchored bottom");
		require(HudLayout.boxX(HudLayout.Corner.TOP_RIGHT, 50, 100) == 2, "Clamp narrow screen X");
		require(HudLayout.boxY(HudLayout.Corner.BOTTOM_LEFT, 30, 50) == 2, "Clamp short screen Y");
		require(HudLayout.next(HudLayout.Corner.TOP_LEFT) == HudLayout.Corner.TOP_RIGHT, "Cycle to top-right");
		require(HudLayout.next(HudLayout.Corner.TOP_RIGHT) == HudLayout.Corner.BOTTOM_LEFT, "Cycle to bottom-left");
		require(HudLayout.next(HudLayout.Corner.BOTTOM_RIGHT) == HudLayout.Corner.TOP_LEFT, "Cycle wraps around");
		require(HudLayout.translationKey(HudLayout.Corner.BOTTOM_LEFT).equals("menu.shaderzen.position.bottom_left"),
				"Translation key format");
		require(HudLayout.contentHeight(3, 9, 0) == 27, "Legacy HUD content height");
		require(HudLayout.contentHeight(3, 9, 2) == 31, "HUD content height includes line spacing");
		require(HudLayout.contentHeight(1, 9, 10) == 9, "Single HUD line has no spacing");
		require(HudLayout.contentHeight(0, 9, 10) == 0, "Empty HUD has no height");
		require(HudLayout.contentHeight(-1, 9, 10) == 0, "Clamp negative HUD line count");
		require(HudLayout.contentHeight(2, 9, -1) == 18, "Clamp negative HUD line spacing");
		System.out.println("HUD layout smoke test passed.");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
