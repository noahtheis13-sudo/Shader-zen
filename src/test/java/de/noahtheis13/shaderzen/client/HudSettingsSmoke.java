package de.noahtheis13.shaderzen.client;

import java.nio.file.Files;
import java.nio.file.Path;

public final class HudSettingsSmoke {
	private HudSettingsSmoke() {
	}

	public static void main(String[] args) throws Exception {
		require(HudLayout.backgroundColor(0) == 0, "Transparent HUD background");
		require(HudLayout.backgroundColor(25) == 0x40000000, "Quarter HUD background opacity");
		require(HudLayout.backgroundColor(50) == 0x80000000, "Legacy HUD background opacity");
		require(HudLayout.backgroundColor(100) == 0xFF000000, "Opaque HUD background");
		expectInvalidOpacity(-1);
		expectInvalidOpacity(101);
		require(CheatHud.omittedLineCount(10, 0) == 0, "Unlimited HUD keeps every line");
		require(CheatHud.omittedLineCount(10, 20) == 0, "Large HUD limit keeps every line");
		require(CheatHud.omittedLineCount(10, 5) == 6, "Count omitted HUD lines");
		require(CheatHud.limitedLineCount(10, 5) == 5, "HUD summary respects line limit");
		require(CheatHud.omittedLineCount(10, 1) == 10, "Single HUD line contains summary only");
		require(CheatHud.limitedLineCount(10, 1) == 1, "Single HUD summary line");
		require(CheatHud.limitedLineCount(0, 5) == 0, "Empty HUD remains empty");

		Path directory = Files.createTempDirectory("shaderzen-hud-settings-test-");
		try {
			Path file = directory.resolve("shaderzen.json");
			CheatConfig config = new CheatConfig(file, 4);
			require(config.coordsHudShowDirection(), "Default coords HUD direction enabled");
			require(config.coordsHudShowFps(), "Default coords HUD FPS enabled");
			require(config.coordsHudShowDimension(), "Default coords HUD dimension enabled");
			require(config.hudBackgroundEnabled(), "Default HUD background enabled");
			require(config.hudBackgroundOpacity() == 50, "Default HUD background opacity");
			require(config.coordsHudBackgroundEnabled(), "Default coords HUD background enabled");
			require(config.coordsHudBackgroundOpacity() == 50, "Default coords HUD background opacity");
			require(config.coordsHudPadding() == HudLayout.PADDING, "Default coords HUD padding");
			require(config.hudMaxLines() == 0, "Default HUD line limit is unlimited");
			require(HudLayout.backgroundColor(config.hudBackgroundOpacity()) == 0x80000000,
					"Default rendering color remains compatible");
			config.toggleHudBackground();
			require(!config.hudBackgroundEnabled(), "Toggle HUD background off");
			require(config.coordsHudBackgroundEnabled(), "Coords background is independent from shared toggle");
			config.toggleCoordsHudBackground();
			require(!config.coordsHudBackgroundEnabled(), "Toggle coords HUD background off");
			config.toggleCoordsHudShowDirection();
			require(!config.coordsHudShowDirection(), "Toggle coords HUD direction off");
			config.toggleCoordsHudShowFps();
			require(!config.coordsHudShowFps(), "Toggle coords HUD FPS off");
			config.toggleCoordsHudShowDimension();
			require(!config.coordsHudShowDimension(), "Toggle coords HUD dimension off");
			require(config.setHudBackgroundOpacity(0) == 0, "Set minimum HUD opacity");
			require(config.setHudBackgroundOpacity(100) == 100, "Set maximum HUD opacity");
			require(config.setHudBackgroundOpacity(-10) == 0, "Clamp HUD opacity minimum");
			require(config.setHudBackgroundOpacity(110) == 100, "Clamp HUD opacity maximum");
			require(config.setHudBackgroundOpacity(50) == 50, "Restore default HUD opacity");
			require(config.setCoordsHudBackgroundOpacity(75) == 75, "Set coords HUD opacity");
			require(config.setCoordsHudBackgroundOpacity(-1) == 0, "Clamp coords HUD opacity minimum");
			require(config.setCoordsHudBackgroundOpacity(101) == 100, "Clamp coords HUD opacity maximum");
			require(config.setCoordsHudBackgroundOpacity(75) == 75, "Restore coords HUD opacity");
			require(config.setCoordsHudPadding(9) == 9, "Set coords HUD padding");
			require(config.setCoordsHudPadding(-1) == 0, "Clamp coords HUD padding minimum");
			require(config.setCoordsHudPadding(99) == 20, "Clamp coords HUD padding maximum");
			require(config.setCoordsHudPadding(9) == 9, "Restore coords HUD padding");
			require(config.cycleCoordsHudPadding() == 10, "Cycle coords HUD padding");
			require(config.setCoordsHudPadding(9) == 9, "Restore custom coords HUD padding");
			require(config.setHudMaxLines(7) == 7, "Set HUD line limit");
			require(config.setHudMaxLines(-1) == 0, "Clamp HUD line limit minimum");
			require(config.setHudMaxLines(99) == 64, "Clamp HUD line limit maximum");
			require(config.setHudMaxLines(7) == 7, "Restore HUD line limit");
			long revision = config.revision();
			require(config.setHudBackgroundOpacity(50) == 50, "Unchanged HUD opacity value");
			require(config.setCoordsHudBackgroundOpacity(75) == 75, "Unchanged coords HUD opacity value");
			require(config.setCoordsHudPadding(9) == 9, "Unchanged coords HUD padding value");
			require(config.setHudMaxLines(7) == 7, "Unchanged HUD line limit value");
			require(config.revision() == revision, "Unchanged HUD settings do not save");

			CheatConfig reloaded = new CheatConfig(file, 4);
			require(!reloaded.coordsHudShowDirection(), "Persist disabled coords HUD direction");
			require(!reloaded.coordsHudShowFps(), "Persist disabled coords HUD FPS");
			require(!reloaded.coordsHudShowDimension(), "Persist disabled coords HUD dimension");
			require(!reloaded.hudBackgroundEnabled(), "Persist disabled HUD background");
			require(reloaded.hudBackgroundOpacity() == 50, "Persist HUD opacity");
			require(!reloaded.coordsHudBackgroundEnabled(), "Persist disabled coords HUD background");
			require(reloaded.coordsHudBackgroundOpacity() == 75, "Persist coords HUD opacity");
			require(reloaded.coordsHudPadding() == 9, "Persist coords HUD padding");
			require(reloaded.hudMaxLines() == 7, "Persist HUD line limit");
			String exported = reloaded.exportJson();
			require(exported.contains("\"coordsHudShowDirection\": false"), "Export coords HUD direction toggle");
			require(exported.contains("\"coordsHudShowFps\": false"), "Export coords HUD FPS toggle");
			require(exported.contains("\"coordsHudShowDimension\": false"), "Export coords HUD dimension toggle");
			require(exported.contains("\"hudBackgroundEnabled\""), "Export HUD background toggle");
			require(exported.contains("\"hudBackgroundOpacity\""), "Export HUD opacity");
			require(exported.contains("\"coordsHudBackgroundEnabled\": false"), "Export coords HUD background");
			require(exported.contains("\"coordsHudBackgroundOpacity\": 75"), "Export coords HUD opacity");
			require(exported.contains("\"coordsHudPadding\": 9"), "Export coords HUD padding");
			require(exported.contains("\"hudMaxLines\": 7"), "Export HUD line limit");
			CheatConfig imported = new CheatConfig(file, 4);
			require(imported.importJson(exported), "Import HUD settings profile");
			require(!imported.coordsHudShowDirection(), "Import coords HUD direction toggle");
			require(!imported.coordsHudShowFps(), "Import coords HUD FPS toggle");
			require(!imported.coordsHudShowDimension(), "Import coords HUD dimension toggle");
			require(!imported.hudBackgroundEnabled(), "Import HUD background toggle");
			require(imported.hudBackgroundOpacity() == 50, "Import HUD opacity");
			require(!imported.coordsHudBackgroundEnabled(), "Import coords HUD background toggle");
			require(imported.coordsHudBackgroundOpacity() == 75, "Import coords HUD opacity");
			require(imported.coordsHudPadding() == 9, "Import coords HUD padding");
			require(imported.hudMaxLines() == 7, "Import HUD line limit");

			Files.writeString(file, "{\"hudBackgroundEnabled\":false,\"hudBackgroundOpacity\":999}");
			CheatConfig clamped = new CheatConfig(file, 4);
			require(!clamped.hudBackgroundEnabled(), "Load disabled HUD background");
			require(clamped.hudBackgroundOpacity() == 100, "Clamp persisted HUD opacity");
			require(!clamped.coordsHudBackgroundEnabled(), "Legacy coords HUD inherits shared background toggle");
			require(clamped.coordsHudBackgroundOpacity() == 100, "Legacy coords HUD inherits shared opacity");
			require(clamped.coordsHudPadding() == HudLayout.PADDING, "Legacy coords HUD keeps default padding");
			require(clamped.hudMaxLines() == 0, "Legacy HUD keeps unlimited lines");
			Files.writeString(file, "{\"coordsHudBackgroundOpacity\":999,\"coordsHudPadding\":-4,\"hudMaxLines\":999}");
			CheatConfig clampedCoords = new CheatConfig(file, 4);
			require(clampedCoords.coordsHudBackgroundOpacity() == 100, "Clamp persisted coords HUD opacity");
			require(clampedCoords.coordsHudPadding() == 0, "Clamp persisted coords HUD padding");
			require(clampedCoords.hudMaxLines() == 64, "Clamp persisted HUD line limit");
			Files.writeString(file, "{}");
			CheatConfig legacy = new CheatConfig(file, 4);
			require(legacy.coordsHudShowDirection(), "Legacy config keeps coords HUD direction enabled");
			require(legacy.coordsHudShowFps(), "Legacy config keeps coords HUD FPS enabled");
			require(legacy.coordsHudShowDimension(), "Legacy config keeps coords HUD dimension enabled");
			require(legacy.hudBackgroundEnabled(), "Legacy config keeps HUD background enabled");
			require(legacy.hudBackgroundOpacity() == 50, "Legacy config keeps default HUD opacity");
			require(legacy.coordsHudBackgroundEnabled(), "Legacy config keeps coords HUD background enabled");
			require(legacy.coordsHudBackgroundOpacity() == 50, "Legacy config keeps coords HUD opacity");
			require(legacy.coordsHudPadding() == HudLayout.PADDING, "Legacy config keeps coords HUD padding");
			require(legacy.hudMaxLines() == 0, "Legacy config keeps unlimited HUD lines");
		} finally {
			try (var paths = Files.list(directory)) {
				for (Path path : paths.toList()) {
					Files.deleteIfExists(path);
				}
			}
			Files.deleteIfExists(directory);
		}
		System.out.println("HUD settings smoke test passed.");
	}

	private static void expectInvalidOpacity(int opacity) {
		boolean rejected = false;
		try {
			HudLayout.backgroundColor(opacity);
		} catch (IllegalArgumentException exception) {
			rejected = true;
		}
		require(rejected, "Reject invalid HUD opacity: " + opacity);
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
