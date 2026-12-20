package de.noahtheis13.shaderzen.client;

import java.nio.file.Files;
import java.nio.file.Path;

public final class EspEntityGroupSmoke {
	private EspEntityGroupSmoke() {
	}

	public static void main(String[] args) throws Exception {
		require(EspEntityGroup.ALL.matches(false, false, false), "All includes non-living entities");
		require(EspEntityGroup.ALL.matches(true, true, true), "All includes players");
		require(EspEntityGroup.PLAYERS.matches(true, true, false), "Players includes players");
		require(!EspEntityGroup.PLAYERS.matches(false, true, true), "Players excludes other mobs");
		require(EspEntityGroup.LIVING.matches(true, true, false), "Living includes players");
		require(EspEntityGroup.LIVING.matches(false, true, true), "Living includes hostile mobs");
		require(!EspEntityGroup.LIVING.matches(false, false, false), "Living excludes non-living entities");
		require(EspEntityGroup.HOSTILE.matches(false, true, true), "Hostile includes hostile mobs");
		require(!EspEntityGroup.HOSTILE.matches(true, true, true), "Hostile excludes players");
		require(!EspEntityGroup.HOSTILE.matches(false, true, false), "Hostile excludes peaceful mobs");
		require(!EspEntityGroup.HOSTILE.matches(false, false, true), "Hostile requires a living entity");
		require(EspEntityGroup.OTHER_LIVING.matches(false, true, false), "Other living includes peaceful mobs");
		require(!EspEntityGroup.OTHER_LIVING.matches(false, true, true), "Other living excludes hostile mobs");
		require(!EspEntityGroup.OTHER_LIVING.matches(true, true, false), "Other living excludes players");
		require(EspEntityGroup.NON_LIVING.matches(false, false, false), "Non-living includes items and projectiles");
		require(!EspEntityGroup.NON_LIVING.matches(false, true, false), "Non-living excludes mobs");
		require(EspEntityGroup.ALL.next() == EspEntityGroup.PLAYERS, "Cycle from all to players");
		require(EspEntityGroup.NON_LIVING.next() == EspEntityGroup.ALL, "Cycle wraps to all");
		require(EspEntityGroup.fromString(" hostile ") == EspEntityGroup.HOSTILE, "Parse entity group");
		require(EspEntityGroup.fromString("invalid") == EspEntityGroup.ALL, "Invalid group falls back to all");
		require(EspEntityGroup.fromString(null) == EspEntityGroup.ALL, "Missing group falls back to all");
		require(EspEntityGroup.OTHER_LIVING.translationKey().equals("menu.shaderzen.esp_group.other_living"),
				"Entity group translation key");

		Path directory = Files.createTempDirectory("shaderzen-group-test-");
		try {
			Path file = directory.resolve("shaderzen.json");
			CheatConfig config = new CheatConfig(file, 4);
			require(config.entityEspThroughWalls(), "Default Entity ESP through-walls");
			require(config.blockEspThroughWalls(), "Default Block ESP through-walls");
			require(config.entityEspGroup() == EspEntityGroup.ALL, "Default entity group");
			config.toggleEntityEspThroughWalls();
			config.toggleBlockEspThroughWalls();
			require(config.cycleEntityEspGroup() == EspEntityGroup.PLAYERS, "Cycle configured entity group");
			CheatConfig loaded = new CheatConfig(file, 4);
			require(!loaded.entityEspThroughWalls(), "Persist Entity ESP through-walls");
			require(!loaded.blockEspThroughWalls(), "Persist Block ESP through-walls");
			require(loaded.entityEspGroup() == EspEntityGroup.PLAYERS, "Persist entity group");
			String exported = loaded.exportJson();
			require(exported.contains("entityEspThroughWalls"), "Export Entity ESP through-walls");
			require(exported.contains("blockEspThroughWalls"), "Export Block ESP through-walls");
			require(exported.contains("entityEspGroup"), "Export entity group");
			Files.writeString(file, "{}");
			CheatConfig imported = new CheatConfig(file, 4);
			require(imported.importJson(exported), "Import visibility profile");
			require(!imported.entityEspThroughWalls() && !imported.blockEspThroughWalls(),
					"Profile restores through-walls flags");
			require(imported.entityEspGroup() == EspEntityGroup.PLAYERS, "Profile restores entity group");
			imported.setEntityEspGroup(null);
			require(imported.entityEspGroup() == EspEntityGroup.ALL, "Null group resets to all");
			long revision = imported.revision();
			imported.setEntityEspGroup(null);
			require(imported.revision() == revision, "Unchanged group does not save again");

			Files.writeString(file, "{\"entityEspGroup\":\"invalid\"}");
			CheatConfig invalid = new CheatConfig(file, 4);
			require(invalid.entityEspGroup() == EspEntityGroup.ALL, "Invalid persisted group falls back to all");
			require(invalid.entityEspThroughWalls() && invalid.blockEspThroughWalls(),
					"Missing through-walls flags default to enabled");
		} finally {
			try (var paths = Files.list(directory)) {
				for (Path path : paths.toList()) {
					Files.deleteIfExists(path);
				}
			}
			Files.deleteIfExists(directory);
		}
		System.out.println("ESP entity group smoke test passed.");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
