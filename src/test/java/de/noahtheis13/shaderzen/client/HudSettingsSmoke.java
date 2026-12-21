package de.noahtheis13.shaderzen.client;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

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
		TranslatableContents title = (TranslatableContents) CheatHud.titleText(true, 3).getContents();
		require(title.getKey().equals("hud.shaderzen.title_count") && title.getArgs()[0].equals(3),
				"HUD title includes active feature count");
		TranslatableContents legacyTitle = (TranslatableContents) CheatHud.titleText(false, 3).getContents();
		require(legacyTitle.getKey().equals("hud.shaderzen.title"), "Legacy HUD title remains unchanged");
		TranslatableContents clampedTitle = (TranslatableContents) CheatHud.titleText(true, -2).getContents();
		require(clampedTitle.getArgs()[0].equals(0), "Clamp negative HUD feature count");
		List<CheatHud.HudLine> sortedLines = new ArrayList<>();
		sortedLines.add(new CheatHud.HudLine(Component.literal("Title"), 0));
		sortedLines.add(new CheatHud.HudLine(Component.literal("beta"), 0));
		sortedLines.add(new CheatHud.HudLine(Component.literal("alpha"), 0));
		sortedLines.add(new CheatHud.HudLine(Component.literal("Alpha"), 0));
		CheatHud.sortFeatureLines(sortedLines, true);
		require(sortedLines.get(0).text().getString().equals("Title"), "HUD sort preserves title");
		require(sortedLines.get(1).text().getString().equals("Alpha")
				&& sortedLines.get(2).text().getString().equals("alpha")
				&& sortedLines.get(3).text().getString().equals("beta"),
				"HUD sort is case-insensitive with deterministic tiebreaker");
		CheatHud.sortFeatureLines(sortedLines, true, true);
		require(sortedLines.get(0).text().getString().equals("Title"), "Descending HUD sort preserves title");
		require(sortedLines.get(1).text().getString().equals("beta")
				&& sortedLines.get(2).text().getString().equals("alpha")
				&& sortedLines.get(3).text().getString().equals("Alpha"),
				"Descending HUD sort reverses values and tiebreakers");
		List<CheatHud.HudLine> untitledLines = new ArrayList<>();
		untitledLines.add(new CheatHud.HudLine(Component.literal("beta"), 0));
		untitledLines.add(new CheatHud.HudLine(Component.literal("Alpha"), 0));
		CheatHud.sortFeatureLines(untitledLines, false);
		require(untitledLines.get(0).text().getString().equals("Alpha"), "HUD sort without title");
		CheatHud.sortFeatureLines(new ArrayList<>(), true);

		Path directory = Files.createTempDirectory("shaderzen-hud-settings-test-");
		try {
			Path file = directory.resolve("shaderzen.json");
			CheatConfig config = new CheatConfig(file, 4);
			require(config.coordsHudShowDirection(), "Default coords HUD direction enabled");
			require(config.coordsHudShowFps(), "Default coords HUD FPS enabled");
			require(config.coordsHudShowDimension(), "Default coords HUD dimension enabled");
			require(!config.coordsHudShowBiome() && !config.coordsHudShowTime() && !config.coordsHudShowChunk()
					&& !config.coordsHudShowDay(), "Default additional coords lines disabled");
			require(!config.coordsHudShowBlockLight() && !config.coordsHudShowSkyLight(),
					"Default coords light lines disabled");
			require(!config.hudSortAlphabetically(), "Default HUD order is unsorted");
			require(!config.hudSortDescending(), "Default HUD sort direction is ascending");
			require(config.coordsHudLineSpacing() == 0, "Default coords line spacing");
			require(config.hudShowTitle() && !config.hudShowTitleCount(), "Default HUD title without count");
			require(config.hudShowPanic(), "Default HUD panic line enabled");
			require(config.hudPadding() == HudLayout.PADDING, "Default HUD padding");
			require(config.hudLineSpacing() == 0, "Default HUD line spacing");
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
			config.toggleCoordsHudShowBiome();
			config.toggleCoordsHudShowTime();
			config.toggleCoordsHudShowDay();
			config.toggleCoordsHudShowChunk();
			require(config.coordsHudShowBiome() && config.coordsHudShowTime() && config.coordsHudShowChunk()
					&& config.coordsHudShowDay(), "Toggle additional coords lines on");
			config.toggleCoordsHudShowBlockLight();
			config.toggleCoordsHudShowSkyLight();
			require(config.coordsHudShowBlockLight() && config.coordsHudShowSkyLight(),
					"Toggle coords light lines on");
			config.toggleHudSortAlphabetically();
			require(config.hudSortAlphabetically(), "Toggle alphabetical HUD sorting");
			config.toggleHudSortDescending();
			require(config.hudSortDescending(), "Toggle descending HUD sorting");
			config.toggleHudShowTitleCount();
			require(config.hudShowTitleCount(), "Toggle HUD title count on");
			config.toggleHudShowPanic();
			require(!config.hudShowPanic(), "Toggle HUD panic line off");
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
			require(config.setCoordsHudLineSpacing(4) == 4, "Set coords line spacing");
			require(config.setCoordsHudLineSpacing(-1) == 0, "Clamp coords line spacing minimum");
			require(config.setCoordsHudLineSpacing(99) == 10, "Clamp coords line spacing maximum");
			require(config.cycleCoordsHudLineSpacing() == 0, "Wrap coords line spacing");
			require(config.setCoordsHudLineSpacing(4) == 4, "Restore coords line spacing");
			require(config.setHudPadding(8) == 8, "Set HUD padding");
			require(config.setHudPadding(-1) == 0, "Clamp HUD padding minimum");
			require(config.setHudPadding(99) == 20, "Clamp HUD padding maximum");
			require(config.setHudPadding(8) == 8, "Restore HUD padding");
			require(config.cycleHudPadding() == 10, "Cycle HUD padding");
			require(config.setHudPadding(8) == 8, "Restore custom HUD padding");
			require(config.setHudLineSpacing(3) == 3, "Set HUD line spacing");
			require(config.setHudLineSpacing(-1) == 0, "Clamp HUD line spacing minimum");
			require(config.setHudLineSpacing(99) == 10, "Clamp HUD line spacing maximum");
			require(config.setHudLineSpacing(3) == 3, "Restore HUD line spacing");
			long revision = config.revision();
			require(config.setHudBackgroundOpacity(50) == 50, "Unchanged HUD opacity value");
			require(config.setCoordsHudBackgroundOpacity(75) == 75, "Unchanged coords HUD opacity value");
			require(config.setCoordsHudPadding(9) == 9, "Unchanged coords HUD padding value");
			require(config.setHudMaxLines(7) == 7, "Unchanged HUD line limit value");
			require(config.setCoordsHudLineSpacing(4) == 4, "Unchanged coords line spacing value");
			require(config.setHudPadding(8) == 8, "Unchanged HUD padding value");
			require(config.setHudLineSpacing(3) == 3, "Unchanged HUD line spacing value");
			require(config.revision() == revision, "Unchanged HUD settings do not save");

			CheatConfig reloaded = new CheatConfig(file, 4);
			require(!reloaded.coordsHudShowDirection(), "Persist disabled coords HUD direction");
			require(!reloaded.coordsHudShowFps(), "Persist disabled coords HUD FPS");
			require(!reloaded.coordsHudShowDimension(), "Persist disabled coords HUD dimension");
			require(reloaded.coordsHudShowBiome() && reloaded.coordsHudShowTime() && reloaded.coordsHudShowChunk()
					&& reloaded.coordsHudShowDay(), "Persist additional coords lines");
			require(reloaded.coordsHudShowBlockLight() && reloaded.coordsHudShowSkyLight(),
					"Persist coords light lines");
			require(reloaded.hudSortAlphabetically(), "Persist alphabetical HUD sorting");
			require(reloaded.hudSortDescending(), "Persist descending HUD sorting");
			require(reloaded.coordsHudLineSpacing() == 4, "Persist coords line spacing");
			require(reloaded.hudShowTitleCount(), "Persist HUD title count");
			require(!reloaded.hudShowPanic(), "Persist disabled HUD panic line");
			require(reloaded.hudPadding() == 8, "Persist HUD padding");
			require(reloaded.hudLineSpacing() == 3, "Persist HUD line spacing");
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
			for (String key : new String[] {
				"coordsHudShowBiome", "coordsHudShowTime", "coordsHudShowDay", "coordsHudShowChunk",
				"coordsHudLineSpacing", "coordsHudShowBlockLight", "coordsHudShowSkyLight",
				"hudSortAlphabetically", "hudSortDescending", "hudShowTitleCount", "hudShowPanic",
				"hudPadding", "hudLineSpacing"
			}) {
				require(exported.contains(key), "Export additional HUD key " + key);
			}
			CheatConfig imported = new CheatConfig(file, 4);
			require(imported.importJson(exported), "Import HUD settings profile");
			require(!imported.coordsHudShowDirection(), "Import coords HUD direction toggle");
			require(!imported.coordsHudShowFps(), "Import coords HUD FPS toggle");
			require(!imported.coordsHudShowDimension(), "Import coords HUD dimension toggle");
			require(imported.coordsHudShowBiome() && imported.coordsHudShowTime() && imported.coordsHudShowChunk()
					&& imported.coordsHudShowDay(), "Import additional coords lines");
			require(imported.coordsHudShowBlockLight() && imported.coordsHudShowSkyLight(),
					"Import coords light lines");
			require(imported.hudSortAlphabetically(), "Import alphabetical HUD sorting");
			require(imported.hudSortDescending(), "Import descending HUD sorting");
			require(imported.coordsHudLineSpacing() == 4, "Import coords line spacing");
			require(imported.hudShowTitleCount(), "Import HUD title count");
			require(!imported.hudShowPanic(), "Import disabled HUD panic line");
			require(imported.hudPadding() == 8, "Import HUD padding");
			require(imported.hudLineSpacing() == 3, "Import HUD line spacing");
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
			requireAdditionalDefaults(clamped);
			Files.writeString(file, "{\"coordsHudBackgroundOpacity\":999,\"coordsHudPadding\":-4,\"hudMaxLines\":999,"
					+ "\"coordsHudLineSpacing\":99,\"hudPadding\":-2,\"hudLineSpacing\":99}");
			CheatConfig clampedCoords = new CheatConfig(file, 4);
			require(clampedCoords.coordsHudBackgroundOpacity() == 100, "Clamp persisted coords HUD opacity");
			require(clampedCoords.coordsHudPadding() == 0, "Clamp persisted coords HUD padding");
			require(clampedCoords.hudMaxLines() == 64, "Clamp persisted HUD line limit");
			require(clampedCoords.coordsHudLineSpacing() == 10, "Clamp persisted coords line spacing");
			require(clampedCoords.hudPadding() == 0, "Clamp persisted HUD padding");
			require(clampedCoords.hudLineSpacing() == 10, "Clamp persisted HUD line spacing");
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
			requireAdditionalDefaults(legacy);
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

	private static void requireAdditionalDefaults(CheatConfig config) {
		require(!config.coordsHudShowBiome() && !config.coordsHudShowTime() && !config.coordsHudShowChunk()
				&& !config.coordsHudShowDay(), "Legacy config keeps additional coords lines disabled");
		require(!config.coordsHudShowBlockLight() && !config.coordsHudShowSkyLight(),
				"Legacy config keeps coords light lines disabled");
		require(!config.hudSortAlphabetically(), "Legacy config keeps HUD order unsorted");
		require(!config.hudSortDescending(), "Legacy config keeps ascending HUD sort direction");
		require(config.coordsHudLineSpacing() == 0, "Legacy config keeps coords line spacing");
		require(!config.hudShowTitleCount(), "Legacy config keeps HUD title without count");
		require(config.hudShowPanic(), "Legacy config keeps HUD panic line");
		require(config.hudPadding() == HudLayout.PADDING, "Legacy config keeps HUD padding");
		require(config.hudLineSpacing() == 0, "Legacy config keeps HUD line spacing");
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
