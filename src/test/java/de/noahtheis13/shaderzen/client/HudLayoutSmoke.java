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
		System.out.println("HUD layout smoke test passed.");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
