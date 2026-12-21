package de.noahtheis13.shaderzen.client;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.resources.Identifier;

public final class EspTargetOverrideSmoke {
	private EspTargetOverrideSmoke() {
	}

	public static void main(String[] args) throws Exception {
		require(new EspTargetOverride(null, null).isEmpty(), "Empty override");
		require(!new EspTargetOverride(0x123ABC, null).isEmpty(), "Color-only override");
		require(!new EspTargetOverride(null, 64).isEmpty(), "Range-only override");
		rejectOverride(-1, null);
		rejectOverride(0x1000000, null);
		rejectOverride(null, 0);
		rejectOverride(null, 1001);

		EspTargetOverride transfer = new EspTargetOverride(0x0012AB, 64);
		String transferJson = transfer.toJson();
		require(transferJson.contains("#0012AB"), "Export override color with leading zeros");
		require(EspTargetOverride.fromJson(transferJson).equals(transfer), "Override JSON roundtrip");
		require(EspTargetOverride.fromJson("{\"color\":\"12aBcF\"}").equals(
				new EspTargetOverride(0x12ABCf, null)), "Import color without hash");
		require(EspTargetOverride.fromJson("{}").isEmpty(), "Import empty override");
		require(EspTargetOverride.fromJson("{\"color\":null,\"range\":null}").isEmpty(),
				"Import nullable override fields");
		rejectTransfer(null);
		rejectTransfer("{");
		rejectTransfer("[]");
		rejectTransfer("{\"unknown\":1}");
		rejectTransfer("{\"color\":123}");
		rejectTransfer("{\"color\":\"#FFF\"}");
		rejectTransfer("{\"range\":\"64\"}");
		rejectTransfer("{\"range\":1.5}");
		rejectTransfer("{\"range\":1001}");

		Path directory = Files.createTempDirectory("shaderzen-override-test-");
		try {
			Path file = directory.resolve("shaderzen.json");
			CheatConfig config = new CheatConfig(file, 4);
			config.setEntityEspRange(100);
			config.setBlockEspRange(16);
			config.addEntityEspEntity("zombie");
			config.addEntityEspEntity("player");
			config.addBlockEspBlock("chest");
			config.addBlockEspBlock("stone");
			Identifier zombie = Identifier.parse("minecraft:zombie");
			Identifier player = Identifier.parse("minecraft:player");
			Identifier chest = Identifier.parse("minecraft:chest");
			Identifier stone = Identifier.parse("minecraft:stone");
			int entityFallback = config.entityEspColor();
			int blockFallback = config.blockEspColor();
			require(config.entityEspColorFor(zombie) == entityFallback, "Entity color fallback");
			require(config.entityEspRangeFor(zombie) == 100.0F, "Entity range fallback");
			require(config.blockEspColorFor(chest) == blockFallback, "Block color fallback");
			require(config.blockEspRangeFor(chest) == 16, "Block range fallback");

			EspTargetOverride entityOverride = new EspTargetOverride(0x123ABC, 64);
			config.setEntityEspTargetOverride("zombie", entityOverride);
			config.setBlockEspTargetOverride("chest", new EspTargetOverride(null, 64));
			config.setBlockEspTargetOverride("stone", new EspTargetOverride(0xFF0000, null));
			require(config.entityEspColorFor(zombie) == 0xFF123ABC, "Override entity color");
			require(config.entityEspRangeFor(zombie) == 64.0F, "Override entity range");
			require(config.entityEspColorFor(player) == entityFallback, "Other entity keeps fallback color");
			require(config.entityEspRangeFor(player) == 100.0F, "Other entity keeps fallback range");
			require(config.blockEspColorFor(chest) == blockFallback, "Range-only block keeps fallback color");
			require(config.blockEspRangeFor(chest) == 64, "Override block range");
			require(config.blockEspColorFor(stone) == 0xFFFF0000, "Color-only block color");
			require(config.blockEspRangeFor(stone) == 16, "Color-only block keeps fallback range");
			require(config.blockEspScanRange() == 64, "Scan range includes largest override");
			config.setBlockEspTargetOverride("stone", new EspTargetOverride(0xFF0000, 128));
			require(config.blockEspScanRange() == 128, "Scan range follows larger override");

			long revision = config.revision();
			config.setEntityEspTargetOverride("minecraft:zombie", entityOverride);
			require(config.revision() == revision, "Unchanged override does not save again");
			CheatConfig loaded = new CheatConfig(file, 4);
			require(loaded.entityEspTargetOverride("zombie").equals(entityOverride),
					"Persist entity override");
			require(loaded.blockEspTargetOverride("chest").equals(new EspTargetOverride(null, 64)),
					"Persist range-only block override");
			require(loaded.blockEspTargetOverride("stone").equals(new EspTargetOverride(0xFF0000, 128)),
					"Persist color and range block override");

			String exported = loaded.exportJson();
			require(exported.contains("entityEspTargetOverrides"), "Export entity override map");
			require(exported.contains("blockEspTargetOverrides"), "Export block override map");
			Files.writeString(file, "{}");
			CheatConfig imported = new CheatConfig(file, 4);
			require(imported.importJson(exported), "Import profile with overrides");
			require(imported.entityEspTargetOverride("zombie").equals(entityOverride),
					"Profile import restores entity override");
			require(imported.blockEspTargetOverride("stone").equals(new EspTargetOverride(0xFF0000, 128)),
					"Profile import restores block override");

			imported.removeEntityEspEntity("zombie");
			require(imported.entityEspTargetOverride("zombie") == null,
					"Removing entity prunes its override");
			require(imported.entityEspColorFor(player) == entityFallback,
					"Other entity keeps fallback after removal");
			imported.setBlockEspBlockIds(List.of("minecraft:chest"));
			require(imported.blockEspTargetOverride("stone") == null,
					"Replacing block list prunes removed overrides");
			require(imported.blockEspTargetOverride("chest").equals(new EspTargetOverride(null, 64)),
					"Replacing block list retains selected override");
			require(imported.blockEspScanRange() == 64, "Scan range after pruning");
			imported.setBlockEspTargetOverride("chest", null);
			require(imported.blockEspTargetOverride("chest") == null, "Clear block override");
			require(imported.blockEspColorFor(chest) == blockFallback, "Cleared color uses fallback");
			require(imported.blockEspRangeFor(chest) == 16, "Cleared range uses fallback");
			require(imported.blockEspScanRange() == 16, "Scan range returns to category value");

			long beforeRejected = imported.revision();
			boolean rejected = false;
			try {
				imported.setEntityEspTargetOverride("zombie", entityOverride);
			} catch (IllegalArgumentException exception) {
				rejected = true;
			}
			require(rejected, "Reject override for unselected target");
			require(imported.revision() == beforeRejected, "Rejected override does not save");

			Files.writeString(file, "{\"entityEspEntities\":[\"minecraft:zombie\"],"
					+ "\"entityEspTargetOverrides\":{\"minecraft:zombie\":{\"color\":null,\"range\":32},"
					+ "\"minecraft:player\":{\"color\":123,\"range\":64}}}");
			CheatConfig pruned = new CheatConfig(file, 4);
			require(pruned.entityEspTargetOverride("zombie").equals(new EspTargetOverride(null, 32)),
					"Read nullable override fields");
			require(pruned.entityEspTargetOverride("player") == null,
					"Read prunes overrides for unselected targets");

			Path clearFile = directory.resolve("clear.json");
			CheatConfig cleared = new CheatConfig(clearFile, 4);
			cleared.setEntityEspRange(100);
			cleared.setBlockEspRange(16);
			cleared.setEntityEspEntityIds(List.of("zombie", "player"));
			cleared.setBlockEspBlockIds(List.of("chest", "stone"));
			cleared.setEntityEspTargetOverride("zombie", new EspTargetOverride(0x123ABC, 64));
			cleared.setEntityEspTargetOverride("player", new EspTargetOverride(null, 32));
			cleared.setBlockEspTargetOverride("chest", new EspTargetOverride(null, 64));
			cleared.setBlockEspTargetOverride("stone", new EspTargetOverride(0xFF0000, null));
			List<String> entityTargets = cleared.entityEspEntityIds();
			List<String> blockTargets = cleared.blockEspBlockIds();
			long beforeClear = cleared.revision();
			require(cleared.clearEntityEspTargetOverrides() == 2, "Count cleared entity overrides");
			require(cleared.revision() == beforeClear + 1, "Clear entity overrides saves once");
			require(cleared.entityEspTargetOverride("zombie") == null, "Clear first entity override");
			require(cleared.entityEspTargetOverride("player") == null, "Clear second entity override");
			require(cleared.blockEspTargetOverride("chest") != null, "Entity reset preserves block overrides");
			require(cleared.entityEspEntityIds().equals(entityTargets), "Entity reset preserves targets");
			require(cleared.entityEspRangeFor(zombie) == 100.0F, "Entity reset restores range fallback");
			long emptyEntityRevision = cleared.revision();
			require(cleared.clearEntityEspTargetOverrides() == 0, "Empty entity reset reports no changes");
			require(cleared.revision() == emptyEntityRevision, "Empty entity reset does not save");

			require(cleared.clearBlockEspTargetOverrides() == 2, "Count cleared block overrides");
			require(cleared.blockEspTargetOverride("chest") == null, "Clear first block override");
			require(cleared.blockEspTargetOverride("stone") == null, "Clear second block override");
			require(cleared.blockEspBlockIds().equals(blockTargets), "Block reset preserves targets");
			require(cleared.entityEspEntityIds().equals(entityTargets), "Block reset preserves entity targets");
			require(cleared.blockEspScanRange() == 16, "Block reset restores category scan range");
			CheatConfig clearedReloaded = new CheatConfig(clearFile, 4);
			require(clearedReloaded.entityEspTargetOverride("zombie") == null, "Persist entity override reset");
			require(clearedReloaded.blockEspTargetOverride("stone") == null, "Persist block override reset");
			require(clearedReloaded.entityEspEntityIds().equals(entityTargets), "Reload retained entity targets");
			require(clearedReloaded.blockEspBlockIds().equals(blockTargets), "Reload retained block targets");
			long emptyRevision = clearedReloaded.revision();
			require(clearedReloaded.clearBlockEspTargetOverrides() == 0, "Empty block reset reports no changes");
			require(clearedReloaded.revision() == emptyRevision, "Empty block reset does not save");
		} finally {
			try (var paths = Files.list(directory)) {
				for (Path path : paths.toList()) {
					Files.deleteIfExists(path);
				}
			}
			Files.deleteIfExists(directory);
		}
		System.out.println("ESP target override smoke test passed.");
	}

	private static void rejectTransfer(String json) {
		boolean rejected = false;
		try {
			EspTargetOverride.fromJson(json);
		} catch (IllegalArgumentException exception) {
			rejected = true;
		}
		require(rejected, "Reject invalid override JSON: " + json);
	}

	private static void rejectOverride(Integer color, Integer range) {
		boolean rejected = false;
		try {
			new EspTargetOverride(color, range);
		} catch (IllegalArgumentException exception) {
			rejected = true;
		}
		require(rejected, "Reject invalid override");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
