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
			config.toggleEntityEspTracers();
			config.toggleBlockEspTracers();
			require(config.cycleEntityEspOutlineThickness() == 3, "Cycle entity outline thickness");
			require(config.cycleBlockEspOutlineThickness() == 3, "Cycle block outline thickness");
			require(config.cycleEntityEspDistanceDecimals() == 2, "Cycle entity distance decimals");
			require(config.cycleBlockEspDistanceDecimals() == 2, "Cycle block distance decimals");
			config.setEntityEspFillOpacity(40);
			config.setBlockEspFillOpacity(80);
			config.setEntityEspTracerOpacity(35);
			config.setBlockEspTracerOpacity(75);
			config.setEntityEspOutlineOpacity(60);
			config.setBlockEspOutlineOpacity(90);
			config.toggleEntityEspTextShadow();
			config.setEntityEspTextBackgroundOpacity(35);
			config.setBlockEspTextBackgroundOpacity(80);
			config.setEntityEspTextOpacity(65);
			config.setBlockEspTextOpacity(85);
			config.setEntityEspTextBackgroundPadding(1);
			config.setBlockEspTextBackgroundPadding(6);
			config.setEntityEspCornerLength(4);
			config.setBlockEspCornerLength(12);
			require(config.cycleEntityEspCornerLength() == 6, "Cycle entity corner length");
			require(config.cycleBlockEspCornerLength() == 16, "Cycle block corner length independently");
			config.setEntityEspCornerLength(4);
			config.setBlockEspCornerLength(12);

			CheatConfig loaded = new CheatConfig(file, 4);
			require(!loaded.entityEspShowNames() && !loaded.blockEspShowNames(), "Persist disabled names");
			require(!loaded.entityEspShowDistance() && !loaded.blockEspShowDistance(),
					"Persist disabled distance");
			require(loaded.entityEspFill() && loaded.blockEspFill(), "Persist enabled fill");
			require(loaded.entityEspOutlineMode() == EspOutlineMode.CORNERS, "Persist entity outline");
			require(loaded.blockEspOutlineMode() == EspOutlineMode.OFF, "Persist block outline");
			require(loaded.entityEspTextStyle() == EspTextStyle.WHITE, "Persist entity text style");
			require(loaded.blockEspTextStyle() == EspTextStyle.PLAIN, "Persist block text style");
			require(loaded.entityEspTracers() && loaded.blockEspTracers(), "Persist enabled tracers");
			require(loaded.entityEspOutlineThickness() == 3 && loaded.blockEspOutlineThickness() == 3,
					"Persist outline thickness");
			require(loaded.entityEspDistanceDecimals() == 2 && loaded.blockEspDistanceDecimals() == 2,
					"Persist distance decimals");
			require(loaded.entityEspFillOpacity() == 40 && loaded.blockEspFillOpacity() == 80,
					"Persist fill opacity");
			require(loaded.entityEspTracerOpacity() == 35 && loaded.blockEspTracerOpacity() == 75,
					"Persist independent tracer opacity");
			require(loaded.entityEspOutlineOpacity() == 60 && loaded.blockEspOutlineOpacity() == 90,
					"Persist independent outline opacity");
			require(!loaded.entityEspTextShadow() && loaded.blockEspTextShadow(),
					"Persist independent text shadows");
			require(loaded.entityEspTextBackgroundOpacity() == 35
					&& loaded.blockEspTextBackgroundOpacity() == 80, "Persist text background opacity");
			require(loaded.entityEspTextOpacity() == 65 && loaded.blockEspTextOpacity() == 85,
					"Persist independent text opacity");
			require(loaded.entityEspTextBackgroundPadding() == 1 && loaded.blockEspTextBackgroundPadding() == 6,
					"Persist independent text background padding");
			require(loaded.entityEspCornerLength() == 4 && loaded.blockEspCornerLength() == 12,
					"Persist independent corner lengths");
			require(loaded.cycleEntityEspOutlineThickness() == 4, "Increase outline thickness to maximum");
			require(loaded.cycleEntityEspOutlineThickness() == 1, "Wrap outline thickness to minimum");
			require(loaded.cycleEntityEspOutlineThickness() == 2, "Cycle outline thickness independently");
			require(loaded.cycleEntityEspOutlineThickness() == 3, "Restore entity outline thickness");
			String exported = loaded.exportJson();
			for (String key : new String[] {
				"entityEspShowNames", "blockEspShowNames", "entityEspShowDistance", "blockEspShowDistance",
				"entityEspOutlineMode", "blockEspOutlineMode", "entityEspFill", "blockEspFill",
				"entityEspTextStyle", "blockEspTextStyle", "entityEspTracers", "blockEspTracers",
				"entityEspOutlineThickness", "blockEspOutlineThickness",
				"entityEspDistanceDecimals", "blockEspDistanceDecimals",
				"entityEspFillOpacity", "blockEspFillOpacity",
				"entityEspTracerOpacity", "blockEspTracerOpacity",
				"entityEspOutlineOpacity", "blockEspOutlineOpacity",
				"entityEspTextShadow", "blockEspTextShadow",
				"entityEspTextBackgroundOpacity", "blockEspTextBackgroundOpacity",
				"entityEspTextOpacity", "blockEspTextOpacity",
				"entityEspTextBackgroundPadding", "blockEspTextBackgroundPadding",
				"entityEspCornerLength", "blockEspCornerLength"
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
			require(imported.entityEspTracers() && imported.blockEspTracers(), "Profile restores tracers");
			require(imported.entityEspOutlineThickness() == 3 && imported.blockEspOutlineThickness() == 3,
					"Profile restores outline thickness");
			require(imported.entityEspDistanceDecimals() == 2 && imported.blockEspDistanceDecimals() == 2,
					"Profile restores distance decimals");
			require(imported.entityEspFillOpacity() == 40 && imported.blockEspFillOpacity() == 80,
					"Profile restores fill opacity");
			require(imported.entityEspTracerOpacity() == 35 && imported.blockEspTracerOpacity() == 75,
					"Profile restores independent tracer opacity");
			require(imported.entityEspOutlineOpacity() == 60 && imported.blockEspOutlineOpacity() == 90,
					"Profile restores independent outline opacity");
			require(!imported.entityEspTextShadow() && imported.blockEspTextShadow(),
					"Profile restores independent text shadows");
			require(imported.entityEspTextBackgroundOpacity() == 35
					&& imported.blockEspTextBackgroundOpacity() == 80, "Profile restores text background opacity");
			require(imported.entityEspTextOpacity() == 65 && imported.blockEspTextOpacity() == 85,
					"Profile restores independent text opacity");
			require(imported.entityEspTextBackgroundPadding() == 1 && imported.blockEspTextBackgroundPadding() == 6,
					"Profile restores independent text background padding");
			require(imported.entityEspCornerLength() == 4 && imported.blockEspCornerLength() == 12,
					"Profile restores independent corner lengths");

			long revision = imported.revision();
			imported.setEntityEspOutlineMode(EspOutlineMode.CORNERS);
			imported.setBlockEspTextStyle(EspTextStyle.PLAIN);
			imported.setEntityEspFillOpacity(40);
			imported.setBlockEspFillOpacity(80);
			imported.setEntityEspTracerOpacity(35);
			imported.setBlockEspTracerOpacity(75);
			imported.setEntityEspOutlineOpacity(60);
			imported.setBlockEspOutlineOpacity(90);
			imported.setEntityEspTextBackgroundOpacity(35);
			imported.setBlockEspTextBackgroundOpacity(80);
			imported.setEntityEspTextOpacity(65);
			imported.setBlockEspTextOpacity(85);
			imported.setEntityEspTextBackgroundPadding(1);
			imported.setBlockEspTextBackgroundPadding(6);
			imported.setEntityEspCornerLength(4);
			imported.setBlockEspCornerLength(12);
			require(imported.revision() == revision, "Unchanged render settings do not save");
			imported.setEntityEspOutlineMode(null);
			imported.setBlockEspOutlineMode(null);
			imported.setEntityEspTextStyle(null);
			imported.setBlockEspTextStyle(null);
			require(imported.entityEspOutlineMode() == EspOutlineMode.FULL
					&& imported.blockEspOutlineMode() == EspOutlineMode.FULL, "Null outlines reset to full");
			require(imported.entityEspTextStyle() == EspTextStyle.TARGET
					&& imported.blockEspTextStyle() == EspTextStyle.TARGET, "Null text styles reset to target");

			Files.writeString(file, "{\"entityEspOutlineThickness\":99,\"blockEspOutlineThickness\":0,"
					+ "\"entityEspDistanceDecimals\":99,\"blockEspDistanceDecimals\":-1,"
					+ "\"entityEspFillOpacity\":999,\"blockEspFillOpacity\":-5,"
					+ "\"entityEspTracerOpacity\":999,\"blockEspTracerOpacity\":-5,"
					+ "\"entityEspOutlineOpacity\":999,\"blockEspOutlineOpacity\":-5,"
					+ "\"entityEspTextShadow\":false,\"blockEspTextShadow\":false,"
					+ "\"entityEspTextBackgroundOpacity\":999,\"blockEspTextBackgroundOpacity\":-5,"
					+ "\"entityEspTextOpacity\":999,\"blockEspTextOpacity\":-5,"
					+ "\"entityEspTextBackgroundPadding\":999,\"blockEspTextBackgroundPadding\":-5,"
					+ "\"entityEspCornerLength\":999,\"blockEspCornerLength\":0}");
			CheatConfig clamped = new CheatConfig(file, 4);
			require(clamped.entityEspOutlineThickness() == 4 && clamped.blockEspOutlineThickness() == 1,
					"Clamp persisted outline thickness");
			require(clamped.entityEspDistanceDecimals() == 3 && clamped.blockEspDistanceDecimals() == 0,
					"Clamp persisted distance decimals");
			require(clamped.entityEspFillOpacity() == 100 && clamped.blockEspFillOpacity() == 0,
					"Clamp persisted fill opacity");
			require(clamped.entityEspTracerOpacity() == 100 && clamped.blockEspTracerOpacity() == 0,
					"Clamp persisted tracer opacity");
			require(clamped.entityEspOutlineOpacity() == 100 && clamped.blockEspOutlineOpacity() == 0,
					"Clamp persisted outline opacity");
			require(!clamped.entityEspTextShadow() && !clamped.blockEspTextShadow(),
					"Load disabled ESP text shadows");
			require(clamped.entityEspTextBackgroundOpacity() == 100
					&& clamped.blockEspTextBackgroundOpacity() == 0, "Clamp persisted text background opacity");
			require(clamped.entityEspTextOpacity() == 100 && clamped.blockEspTextOpacity() == 0,
					"Clamp persisted text opacity");
			require(clamped.entityEspTextBackgroundPadding() == 10 && clamped.blockEspTextBackgroundPadding() == 0,
					"Clamp persisted text background padding");
			require(clamped.entityEspCornerLength() == 32 && clamped.blockEspCornerLength() == 1,
					"Clamp persisted corner lengths");
			require(clamped.setEntityEspFillOpacity(-1) == 0, "Clamp entity fill opacity setter minimum");
			require(clamped.setBlockEspFillOpacity(101) == 100, "Clamp block fill opacity setter maximum");
			require(clamped.setEntityEspTracerOpacity(-1) == 0, "Clamp entity tracer opacity setter minimum");
			require(clamped.setBlockEspTracerOpacity(101) == 100, "Clamp block tracer opacity setter maximum");
			require(clamped.setEntityEspOutlineOpacity(-1) == 0, "Clamp entity outline opacity setter minimum");
			require(clamped.setBlockEspOutlineOpacity(101) == 100, "Clamp block outline opacity setter maximum");
			require(clamped.setEntityEspTextBackgroundOpacity(-1) == 0,
					"Clamp entity text background opacity setter minimum");
			require(clamped.setBlockEspTextBackgroundOpacity(101) == 100,
					"Clamp block text background opacity setter maximum");
			require(clamped.setEntityEspTextOpacity(-1) == 0, "Clamp entity text opacity setter minimum");
			require(clamped.setBlockEspTextOpacity(101) == 100, "Clamp block text opacity setter maximum");
			require(clamped.setEntityEspTextBackgroundPadding(-1) == 0,
					"Clamp entity text background padding setter minimum");
			require(clamped.setBlockEspTextBackgroundPadding(99) == 10,
					"Clamp block text background padding setter maximum");
			require(clamped.setEntityEspCornerLength(0) == 1, "Clamp entity corner length setter minimum");
			require(clamped.setBlockEspCornerLength(99) == 32, "Clamp block corner length setter maximum");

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
		require(!config.entityEspTracers() && !config.blockEspTracers(), "Default tracers disabled");
		require(config.entityEspTracerOpacity() == 100 && config.blockEspTracerOpacity() == 100,
				"Default tracer opacity");
		require(config.entityEspOutlineThickness() == 2 && config.blockEspOutlineThickness() == 2,
				"Default outline thickness");
		require(config.entityEspOutlineOpacity() == 100 && config.blockEspOutlineOpacity() == 100,
				"Default outline opacity");
		require(config.entityEspDistanceDecimals() == 1 && config.blockEspDistanceDecimals() == 1,
				"Default distance decimals");
		require(config.entityEspFillOpacity() == 19 && config.blockEspFillOpacity() == 19,
				"Default fill opacity");
		require(config.entityEspTextShadow() && config.blockEspTextShadow(), "Default ESP text shadows");
		require(config.entityEspTextBackgroundOpacity() == 50 && config.blockEspTextBackgroundOpacity() == 50,
				"Default ESP text background opacity");
		require(config.entityEspTextOpacity() == 100 && config.blockEspTextOpacity() == 100,
				"Default ESP text opacity");
		require(config.entityEspTextBackgroundPadding() == 2 && config.blockEspTextBackgroundPadding() == 2,
				"Default ESP text background padding");
		require(config.entityEspCornerLength() == 8 && config.blockEspCornerLength() == 8,
				"Default ESP corner lengths");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
