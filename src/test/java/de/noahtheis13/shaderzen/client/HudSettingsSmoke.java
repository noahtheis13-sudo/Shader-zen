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

		Path directory = Files.createTempDirectory("shaderzen-hud-settings-test-");
		try {
			Path file = directory.resolve("shaderzen.json");
			CheatConfig config = new CheatConfig(file, 4);
			require(config.coordsHudShowDirection(), "Default coords HUD direction enabled");
			require(config.coordsHudShowFps(), "Default coords HUD FPS enabled");
			require(config.coordsHudShowDimension(), "Default coords HUD dimension enabled");
			require(config.hudBackgroundEnabled(), "Default HUD background enabled");
			require(config.hudBackgroundOpacity() == 50, "Default HUD background opacity");
			require(HudLayout.backgroundColor(config.hudBackgroundOpacity()) == 0x80000000,
					"Default rendering color remains compatible");
			config.toggleHudBackground();
			require(!config.hudBackgroundEnabled(), "Toggle HUD background off");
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
			long revision = config.revision();
			require(config.setHudBackgroundOpacity(50) == 50, "Unchanged HUD opacity value");
			require(config.revision() == revision, "Unchanged HUD opacity does not save");

			CheatConfig reloaded = new CheatConfig(file, 4);
			require(!reloaded.coordsHudShowDirection(), "Persist disabled coords HUD direction");
			require(!reloaded.coordsHudShowFps(), "Persist disabled coords HUD FPS");
			require(!reloaded.coordsHudShowDimension(), "Persist disabled coords HUD dimension");
			require(!reloaded.hudBackgroundEnabled(), "Persist disabled HUD background");
			require(reloaded.hudBackgroundOpacity() == 50, "Persist HUD opacity");
			String exported = reloaded.exportJson();
			require(exported.contains("\"coordsHudShowDirection\": false"), "Export coords HUD direction toggle");
			require(exported.contains("\"coordsHudShowFps\": false"), "Export coords HUD FPS toggle");
			require(exported.contains("\"coordsHudShowDimension\": false"), "Export coords HUD dimension toggle");
			require(exported.contains("\"hudBackgroundEnabled\""), "Export HUD background toggle");
			require(exported.contains("\"hudBackgroundOpacity\""), "Export HUD opacity");
			CheatConfig imported = new CheatConfig(file, 4);
			require(imported.importJson(exported), "Import HUD settings profile");
			require(!imported.coordsHudShowDirection(), "Import coords HUD direction toggle");
			require(!imported.coordsHudShowFps(), "Import coords HUD FPS toggle");
			require(!imported.coordsHudShowDimension(), "Import coords HUD dimension toggle");
			require(!imported.hudBackgroundEnabled(), "Import HUD background toggle");
			require(imported.hudBackgroundOpacity() == 50, "Import HUD opacity");

			Files.writeString(file, "{\"hudBackgroundEnabled\":false,\"hudBackgroundOpacity\":999}");
			CheatConfig clamped = new CheatConfig(file, 4);
			require(!clamped.hudBackgroundEnabled(), "Load disabled HUD background");
			require(clamped.hudBackgroundOpacity() == 100, "Clamp persisted HUD opacity");
			Files.writeString(file, "{}");
			CheatConfig legacy = new CheatConfig(file, 4);
			require(legacy.coordsHudShowDirection(), "Legacy config keeps coords HUD direction enabled");
			require(legacy.coordsHudShowFps(), "Legacy config keeps coords HUD FPS enabled");
			require(legacy.coordsHudShowDimension(), "Legacy config keeps coords HUD dimension enabled");
			require(legacy.hudBackgroundEnabled(), "Legacy config keeps HUD background enabled");
			require(legacy.hudBackgroundOpacity() == 50, "Legacy config keeps default HUD opacity");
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
