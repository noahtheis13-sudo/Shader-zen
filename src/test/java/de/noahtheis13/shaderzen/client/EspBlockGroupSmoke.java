package de.noahtheis13.shaderzen.client;

import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;

public final class EspBlockGroupSmoke {
	private EspBlockGroupSmoke() {
	}

	public static void main(String[] args) throws Exception {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		require(EspBlockGroup.ORES.matchesType(Blocks.ANCIENT_DEBRIS.defaultBlockState()),
				"Ancient debris matches ore group explicitly");
		require(!EspBlockGroup.ORES.matchesType(Blocks.STONE.defaultBlockState()),
				"Stone does not match ore group");
		require(EspBlockGroup.BUILDING.matchesType(Blocks.STONE.defaultBlockState()),
				"Solid stone matches building group");
		require(EspBlockGroup.REDSTONE.matchesType(Blocks.REDSTONE_WIRE.defaultBlockState()),
				"Redstone wire matches redstone group");
		require(EspBlockGroup.REDSTONE.matchesType(Blocks.REDSTONE_LAMP.defaultBlockState()),
				"Redstone lamp matches redstone group");
		require(!EspBlockGroup.REDSTONE.matchesType(Blocks.STONE.defaultBlockState()),
				"Stone does not match redstone group");
		require(EspBlockGroup.ALL.matches(false, false, false, false, false), "All includes every block");
		require(EspBlockGroup.ORES.matches(true, false, false, false, false), "Ores accepts ore feature");
		require(!EspBlockGroup.ORES.matches(false, true, true, true, true), "Ores rejects other features");
		require(EspBlockGroup.CONTAINERS.matches(false, true, false, false, false),
				"Containers accepts inventory feature");
		require(!EspBlockGroup.CONTAINERS.matches(true, false, true, true, true),
				"Containers rejects missing inventory");
		require(EspBlockGroup.BUILDING.matches(false, false, true, false, false),
				"Building accepts building feature");
		require(!EspBlockGroup.BUILDING.matches(true, true, false, true, true),
				"Building rejects missing building feature");
		require(EspBlockGroup.NATURAL.matches(false, false, false, true, false),
				"Natural accepts natural feature");
		require(!EspBlockGroup.NATURAL.matches(true, true, true, false, true),
				"Natural rejects missing natural feature");
		require(EspBlockGroup.REDSTONE.matches(false, false, false, false, true),
				"Redstone accepts redstone feature");
		require(!EspBlockGroup.REDSTONE.matches(true, true, true, true, false),
				"Redstone rejects missing redstone feature");
		require(EspBlockGroup.ALL.next() == EspBlockGroup.ORES, "Cycle from all to ores");
		require(EspBlockGroup.REDSTONE.next() == EspBlockGroup.ALL, "Cycle wraps to all");
		require(EspBlockGroup.fromString(" containers ") == EspBlockGroup.CONTAINERS, "Parse block group");
		require(EspBlockGroup.fromString("invalid") == EspBlockGroup.ALL, "Invalid group falls back to all");
		require(EspBlockGroup.fromString(null) == EspBlockGroup.ALL, "Missing group falls back to all");
		require(EspBlockGroup.BUILDING.translationKey().equals("menu.shaderzen.esp_block_group.building"),
				"Block group translation key");

		Path directory = Files.createTempDirectory("shaderzen-block-group-test-");
		try {
			Path file = directory.resolve("shaderzen.json");
			CheatConfig config = new CheatConfig(file, 4);
			require(config.blockEspGroup() == EspBlockGroup.ALL, "Default block group");
			require(config.entityEspGroup() == EspEntityGroup.ALL, "Independent entity group default");
			require(config.cycleBlockEspGroup() == EspBlockGroup.ORES, "Cycle configured block group");
			config.setBlockEspGroup(EspBlockGroup.BUILDING);
			CheatConfig loaded = new CheatConfig(file, 4);
			require(loaded.blockEspGroup() == EspBlockGroup.BUILDING, "Persist block group");
			require(loaded.entityEspGroup() == EspEntityGroup.ALL, "Block group does not change entity group");
			String exported = loaded.exportJson();
			require(exported.contains("blockEspGroup"), "Export block group");
			Files.writeString(file, "{}");
			CheatConfig imported = new CheatConfig(file, 4);
			require(imported.importJson(exported), "Import block group profile");
			require(imported.blockEspGroup() == EspBlockGroup.BUILDING, "Profile restores block group");
			imported.setBlockEspGroup(null);
			require(imported.blockEspGroup() == EspBlockGroup.ALL, "Null group resets to all");
			long revision = imported.revision();
			imported.setBlockEspGroup(null);
			require(imported.revision() == revision, "Unchanged group does not save again");

			Files.writeString(file, "{\"blockEspGroup\":\"invalid\"}");
			CheatConfig invalid = new CheatConfig(file, 4);
			require(invalid.blockEspGroup() == EspBlockGroup.ALL, "Invalid persisted group falls back to all");
			require(invalid.entityEspGroup() == EspEntityGroup.ALL, "Missing entity group remains independent");
		} finally {
			try (var paths = Files.list(directory)) {
				for (Path path : paths.toList()) {
					Files.deleteIfExists(path);
				}
			}
			Files.deleteIfExists(directory);
		}
		System.out.println("ESP block group smoke test passed.");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
