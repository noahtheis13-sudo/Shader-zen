package de.noahtheis13.shaderzen.client;

import java.nio.file.Files;
import java.nio.file.Path;

public final class EspRenderSettingsSmoke {
	private EspRenderSettingsSmoke() {
	}

	public static void main(String[] args) throws Exception {
		require(EspOutlineMode.FULL.next() == EspOutlineMode.CORNERS, "Cycle full to corners");
		require(EspOutlineMode.CORNERS.next() == EspOutlineMode.OFF, "Cycle corners to off");
		require(EspOutlineMode.OFF.next() == EspOutlineMode.FULL, "Cycle outline wrap");
		require(EspOutlineMode.fromString(" corners ") == EspOutlineMode.CORNERS, "Parse outline mode");
		require(EspOutlineMode.fromString("invalid") == EspOutlineMode.FULL, "Invalid outline falls back");
		require(EspOutlineMode.fromString(null) == EspOutlineMode.FULL, "Missing outline falls back");
		require(EspOutlineMode.CORNERS.translationKey().equals("menu.shaderzen.esp_outline.corners"),
				"Outline translation key");
		require(EspTextStyle.TARGET.next() == EspTextStyle.WHITE, "Cycle target to white");
		require(EspTextStyle.WHITE.next() == EspTextStyle.PLAIN, "Cycle white to plain");
		require(EspTextStyle.PLAIN.next() == EspTextStyle.TARGET, "Cycle text style wrap");
		require(EspTextStyle.fromString(" plain ") == EspTextStyle.PLAIN, "Parse text style");
		require(EspTextStyle.fromString("invalid") == EspTextStyle.TARGET, "Invalid text style falls back");
		require(EspTextStyle.fromString(null) == EspTextStyle.TARGET, "Missing text style falls back");
		require(EspTextStyle.PLAIN.translationKey().equals("menu.shaderzen.esp_text_style.plain"),
				"Text style translation key");

		Path directory = Files.createTempDirectory("shaderzen-render-test-");
		try {
			Path file = directory.resolve("shaderzen.json");
			CheatConfig config = new CheatConfig(file, 4);
			requireDefaults(config);
			require(config.cycleEntityEspOutlineMode() == EspOutlineMode.CORNERS, "Cycle entity outline");
			require(config.cycleBlockEspOutlineMode() == EspOutlineMode.CORNERS, "Cycle block outline");
			require(config.cycleEntityEspTextStyle() == EspTextStyle.WHITE, "Cycle entity text style");
			require(config.cycleBlockEspTextStyle() == EspTextStyle.WHITE, "Cycle block text style");
			config.toggleEntityEspShowNames();
			config.toggleBlockEspShowNames();
			config.toggleEntityEspShowDistance();
			config.toggleBlockEspShowDistance();
			config.toggleEntityEspFill();
			config.toggleBlockEspFill();
			config.setEntityEspOutlineMode(EspOutlineMode.CORNERS);
			config.setBlockEspOutlineMode(EspOutlineMode.OFF);
			config.setEntityEspTextStyle(EspTextStyle.WHITE);
			config.setBlockEspTextStyle(EspTextStyle.PLAIN);

			CheatConfig loaded = new CheatConfig(file, 4);
			require(!loaded.entityEspShowNames() && !loaded.blockEspShowNames(), "Persist disabled names");
			require(!loaded.entityEspShowDistance() && !loaded.blockEspShowDistance(),
					"Persist disabled distance");
			require(loaded.entityEspFill() && loaded.blockEspFill(), "Persist enabled fill");
			require(loaded.entityEspOutlineMode() == EspOutlineMode.CORNERS, "Persist entity outline");
			require(loaded.blockEspOutlineMode() == EspOutlineMode.OFF, "Persist block outline");
			require(loaded.entityEspTextStyle() == EspTextStyle.WHITE, "Persist entity text style");
			require(loaded.blockEspTextStyle() == EspTextStyle.PLAIN, "Persist block text style");
			String exported = loaded.exportJson();
			for (String key : new String[] {
				"entityEspShowNames", "blockEspShowNames", "entityEspShowDistance", "blockEspShowDistance",
				"entityEspOutlineMode", "blockEspOutlineMode", "entityEspFill", "blockEspFill",
				"entityEspTextStyle", "blockEspTextStyle"
			}) {
				require(exported.contains(key), "Export render key " + key);
			}
			Files.writeString(file, "{}");
			CheatConfig imported = new CheatConfig(file, 4);
			require(imported.importJson(exported), "Import render profile");
			require(!imported.entityEspShowNames() && !imported.blockEspShowNames(),
					"Profile restores names");
			require(!imported.entityEspShowDistance() && !imported.blockEspShowDistance(),
					"Profile restores distance");
			require(imported.entityEspFill() && imported.blockEspFill(), "Profile restores fill");
			require(imported.entityEspOutlineMode() == EspOutlineMode.CORNERS
					&& imported.blockEspOutlineMode() == EspOutlineMode.OFF, "Profile restores outlines");
			require(imported.entityEspTextStyle() == EspTextStyle.WHITE
					&& imported.blockEspTextStyle() == EspTextStyle.PLAIN, "Profile restores text styles");

			long revision = imported.revision();
			imported.setEntityEspOutlineMode(EspOutlineMode.CORNERS);
			imported.setBlockEspTextStyle(EspTextStyle.PLAIN);
			require(imported.revision() == revision, "Unchanged render enums do not save");
			imported.setEntityEspOutlineMode(null);
			imported.setBlockEspOutlineMode(null);
			imported.setEntityEspTextStyle(null);
			imported.setBlockEspTextStyle(null);
			require(imported.entityEspOutlineMode() == EspOutlineMode.FULL
					&& imported.blockEspOutlineMode() == EspOutlineMode.FULL, "Null outlines reset to full");
			require(imported.entityEspTextStyle() == EspTextStyle.TARGET
					&& imported.blockEspTextStyle() == EspTextStyle.TARGET, "Null text styles reset to target");

			Files.writeString(file, "{\"entityEspOutlineMode\":\"invalid\","
					+ "\"blockEspOutlineMode\":\"invalid\",\"entityEspTextStyle\":\"invalid\","
					+ "\"blockEspTextStyle\":\"invalid\"}");
			requireDefaults(new CheatConfig(file, 4));
		} finally {
			try (var paths = Files.list(directory)) {
				for (Path path : paths.toList()) {
					Files.deleteIfExists(path);
				}
			}
			Files.deleteIfExists(directory);
		}
		System.out.println("ESP render settings smoke test passed.");
	}

	private static void requireDefaults(CheatConfig config) {
		require(config.entityEspShowNames() && config.blockEspShowNames(), "Default names enabled");
		require(config.entityEspShowDistance() && config.blockEspShowDistance(), "Default distance enabled");
		require(config.entityEspOutlineMode() == EspOutlineMode.FULL
				&& config.blockEspOutlineMode() == EspOutlineMode.FULL, "Default full outlines");
		require(!config.entityEspFill() && !config.blockEspFill(), "Default fill disabled");
		require(config.entityEspTextStyle() == EspTextStyle.TARGET
				&& config.blockEspTextStyle() == EspTextStyle.TARGET, "Default target text style");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
