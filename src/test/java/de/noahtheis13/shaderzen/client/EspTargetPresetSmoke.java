package de.noahtheis13.shaderzen.client;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.Comparator;
import java.util.List;

public final class EspTargetPresetSmoke {
	private EspTargetPresetSmoke() {
	}

	public static void main(String[] args) throws Exception {
		Path directory = Files.createTempDirectory("shaderzen-esp-presets-test-");
		try {
			testPresetSerialization();
			testStore(directory.resolve("store"), directory.resolve("invalid"));
			testConfig(directory.resolve("shaderzen.json"));
		} finally {
			try (var paths = Files.walk(directory)) {
				for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
					Files.deleteIfExists(path);
				}
			}
		}
		System.out.println("ESP target preset smoke test passed.");
	}

	private static void testPresetSerialization() {
		EspTargetPreset preset = new EspTargetPreset(
				"  Farm  ",
				List.of(" zombie ", "minecraft:zombie", "player"),
				List.of(" chest ", "minecraft:chest")
		);
		require(preset.name().equals("Farm"), "Normalize preset name");
		require(preset.entityIds().equals(List.of("minecraft:zombie", "minecraft:player")),
				"Normalize and deduplicate entity IDs");
		require(preset.blockIds().equals(List.of("minecraft:chest")),
				"Normalize and deduplicate block IDs");
		String json = preset.toJson();
		require(json.contains("\"entityEspEntities\""), "Serialize entity list");
		require(json.contains("\"blockEspBlocks\""), "Serialize block list");
		require(EspTargetPreset.fromJson(json).equals(preset), "Preset JSON roundtrip");
		EspTargetPreset empty = new EspTargetPreset("Leer", List.of(), List.of());
		require(EspTargetPreset.fromJson(empty.toJson()).equals(empty), "Allow empty preset lists");

		expectThrows(IllegalArgumentException.class,
				() -> new EspTargetPreset(null, List.of(), List.of()), "Reject null name");
		expectThrows(IllegalArgumentException.class,
				() -> new EspTargetPreset("../escape", List.of(), List.of()), "Reject path traversal");
		expectThrows(IllegalArgumentException.class,
				() -> new EspTargetPreset("x".repeat(33), List.of(), List.of()), "Reject long name");
		expectThrows(IllegalArgumentException.class,
				() -> new EspTargetPreset("Präsentation", List.of(), List.of()), "Reject unsupported name");
		expectThrows(IllegalArgumentException.class,
				() -> new EspTargetPreset("Farm", null, List.of()), "Reject null entity list");
		expectThrows(IllegalArgumentException.class,
				() -> new EspTargetPreset("Farm", List.of(), null), "Reject null block list");
		expectThrows(IllegalArgumentException.class,
				() -> new EspTargetPreset("Farm", List.of("not a valid id"), List.of()),
				"Reject invalid entity ID");
		expectThrows(IllegalArgumentException.class,
				() -> new EspTargetPreset("Farm", List.of(), List.of(" ")), "Reject blank block ID");
		expectThrows(IllegalArgumentException.class, () -> EspTargetPreset.fromJson("{"), "Reject malformed JSON");
		expectThrows(IllegalArgumentException.class, () -> EspTargetPreset.fromJson("[]"), "Reject JSON array");
		expectThrows(IllegalArgumentException.class,
				() -> EspTargetPreset.fromJson("{\"entityEspEntities\":[],\"blockEspBlocks\":[]}"),
				"Reject missing name");
		expectThrows(IllegalArgumentException.class,
				() -> EspTargetPreset.fromJson("{\"name\":123,\"entityEspEntities\":[],\"blockEspBlocks\":[]}"),
				"Reject non-string name");
		expectThrows(IllegalArgumentException.class,
				() -> EspTargetPreset.fromJson("{\"name\":\"Farm\",\"blockEspBlocks\":[]}"),
				"Reject missing entity list");
		expectThrows(IllegalArgumentException.class,
				() -> EspTargetPreset.fromJson("{\"name\":\"Farm\",\"entityEspEntities\":[],\"blockEspBlocks\":{}}"),
				"Reject non-array block list");
		expectThrows(IllegalArgumentException.class,
				() -> EspTargetPreset.fromJson("{\"name\":\"Farm\",\"entityEspEntities\":[1],\"blockEspBlocks\":[]}"),
				"Reject non-string identifier");
	}

	private static void testStore(Path directory, Path invalidDirectory) throws Exception {
		EspTargetPresetStore store = new EspTargetPresetStore(directory);
		require(store.listPresets().isEmpty(), "Empty store lists no presets");
		EspTargetPreset standard = new EspTargetPreset(
				"standard", List.of("zombie"), List.of("chest")
		);
		store.savePreset(standard);
		store.savePreset(new EspTargetPreset("zweites profil", List.of("player"), List.of("stone")));
		store.savePreset(new EspTargetPreset("Alpha", List.of(), List.of()));
		Files.writeString(directory.resolve("ignored.txt"), "ignored");
		require(store.listPresets().equals(List.of("Alpha", "standard", "zweites profil")),
				"List presets sorted without extension");
		require(store.filterPresets(null).equals(store.listPresets()), "Empty preset filter returns all");
		require(store.filterPresets("  ZWEITES ").equals(List.of("zweites profil")),
				"Preset filter ignores case and trims query");
		require(store.filterPresets("alpha").equals(List.of("Alpha")), "Preset filter matches substring");
		require(store.filterPresets("missing").isEmpty(), "Preset filter can return no matches");
		Files.setLastModifiedTime(directory.resolve("Alpha.json"), FileTime.fromMillis(2000));
		Files.setLastModifiedTime(directory.resolve("standard.json"), FileTime.fromMillis(3000));
		Files.setLastModifiedTime(directory.resolve("zweites profil.json"), FileTime.fromMillis(2000));
		require(store.listPresets(true).equals(List.of("standard", "Alpha", "zweites profil")),
				"Sort presets by recent modification with name tiebreaker");
		require(store.filterPresets("a", true).equals(List.of("standard", "Alpha")),
				"Preset search preserves recent sorting");
		require(store.filterPresets("alpha", true).equals(List.of("Alpha")),
				"Recent preset filter still matches substring");
		require(store.loadPreset("standard").equals(standard), "Load preset roundtrip");

		EspTargetPreset overwritten = new EspTargetPreset(
				"standard", List.of("player"), List.of("diamond_ore")
		);
		store.savePreset(overwritten);
		require(store.loadPreset("standard").equals(overwritten), "Overwrite existing preset");
		require(store.hasPresetBackup("standard"), "Overwrite creates preset backup");
		require(store.loadPresetBackup("standard").equals(standard), "Backup preserves previous preset");
		require(store.listPresets().equals(List.of("Alpha", "standard", "zweites profil")),
				"Preset backups are excluded from preset lists");
		require(store.listPresets(true).size() == 3, "Preset backups are excluded from recent sorting");
		store.renamePreset("standard", "Renamed");
		require(Files.notExists(directory.resolve("standard.json")), "Rename removes old file");
		require(Files.notExists(directory.resolve("standard.json.bak")), "Rename removes old backup");
		require(store.loadPresetBackup("Renamed").equals(standard), "Rename preserves previous backup");
		require(store.loadPreset("Renamed").equals(
				new EspTargetPreset("Renamed", overwritten.entityIds(), overwritten.blockIds())),
				"Rename updates embedded name");
		store.renamePreset("Renamed", " Renamed ");
		require(store.loadPreset("Renamed").name().equals("Renamed"), "Same-name rename is a no-op");
		store.savePreset(new EspTargetPreset("Conflict", List.of("skeleton"), List.of("stone")));
		expectThrows(FileAlreadyExistsException.class, () -> store.renamePreset("Conflict", "Renamed"),
				"Rename does not overwrite target");
		require(store.loadPreset("Conflict").name().equals("Conflict"), "Conflict preserves source");
		require(store.loadPreset("Renamed").name().equals("Renamed"), "Conflict preserves target");

		String exported = store.exportPreset("Renamed");
		require(EspTargetPreset.fromJson(exported).equals(store.loadPreset("Renamed")),
				"Export preset JSON roundtrip");
		EspTargetPreset imported = store.importPreset(new EspTargetPreset(
				"Imported", List.of("skeleton"), List.of("stone")
		).toJson());
		require(imported.name().equals("Imported"), "Import embedded preset name");
		require(store.loadPreset("Imported").equals(imported), "Persist imported preset");
		EspTargetPreset appended = store.importPreset(new EspTargetPreset(
				"Imported",
				List.of("zombie", "skeleton", "player"),
				List.of("chest", "stone", "diamond_ore")
		).toJson(), true);
		require(appended.entityIds().equals(List.of("minecraft:skeleton", "minecraft:zombie", "minecraft:player")),
				"Append merges entity IDs in existing-then-imported order");
		require(appended.blockIds().equals(List.of("minecraft:stone", "minecraft:chest", "minecraft:diamond_ore")),
				"Append merges block IDs and removes duplicates");
		require(store.loadPreset("Imported").equals(appended), "Persist appended preset");
		require(store.loadPresetBackup("Imported").equals(imported), "Append backs up replaced preset");
		EspTargetPreset appendedNew = store.importPreset(new EspTargetPreset(
				"AppendNew", List.of("player"), List.of("chest")
		).toJson(), true);
		require(store.loadPreset("AppendNew").equals(appendedNew), "Append imports a new preset");
		require(!store.hasPresetBackup("AppendNew"), "Append to new preset creates no backup");
		String beforeInvalidAppend = Files.readString(directory.resolve("Imported.json"));
		expectThrows(IOException.class, () -> store.importPreset(
				"{\"name\":\"Imported\",\"entityEspEntities\":[\"not a valid id\"],\"blockEspBlocks\":[]}",
				true
		), "Reject invalid appended preset import");
		require(Files.readString(directory.resolve("Imported.json")).equals(beforeInvalidAppend),
				"Invalid appended import preserves existing preset");
		String beforeInvalidImport = Files.readString(directory.resolve("Renamed.json"));
		expectThrows(IOException.class, () -> store.importPreset(
				"{\"name\":\"Renamed\",\"entityEspEntities\":[\"not a valid id\"],\"blockEspBlocks\":[]}"),
				"Reject invalid preset import");
		require(Files.readString(directory.resolve("Renamed.json")).equals(beforeInvalidImport),
				"Invalid import preserves existing preset");
		EspTargetPreset duplicate = store.duplicatePreset("Renamed", "Copy");
		require(duplicate.name().equals("Copy"), "Duplicate uses target name");
		require(duplicate.entityIds().equals(store.loadPreset("Renamed").entityIds()),
				"Duplicate copies entity IDs");
		require(duplicate.blockIds().equals(store.loadPreset("Renamed").blockIds()),
				"Duplicate copies block IDs");
		require(store.loadPreset("Renamed").name().equals("Renamed"), "Duplicate preserves source");
		expectThrows(FileAlreadyExistsException.class, () -> store.duplicatePreset("Renamed", "Conflict"),
				"Duplicate does not overwrite target");
		expectThrows(FileAlreadyExistsException.class, () -> store.duplicatePreset("Renamed", "Renamed"),
				"Duplicate rejects source as target");

		EspTargetPreset backupOriginal = new EspTargetPreset(
				"Backup", List.of("zombie"), List.of("chest"));
		EspTargetPreset backupCurrent = new EspTargetPreset(
				"Backup", List.of("player"), List.of("diamond_ore"));
		store.savePreset(backupOriginal);
		store.savePreset(backupCurrent);
		require(store.exportPresetBackup("Backup").equals(backupOriginal.toJson()),
				"Export raw preset backup JSON");
		store.renamePreset("Backup", "RenamedBackup");
		require(store.loadPresetBackup("RenamedBackup").name().equals("Backup"),
				"Renamed backup retains original embedded name");
		store.restorePresetBackup("RenamedBackup");
		require(store.loadPreset("RenamedBackup").equals(
				new EspTargetPreset("RenamedBackup", backupOriginal.entityIds(), backupOriginal.blockIds())),
				"Restore renamed backup using current filename");
		require(store.loadPresetBackup("RenamedBackup").equals(
				new EspTargetPreset("RenamedBackup", backupCurrent.entityIds(), backupCurrent.blockIds())),
				"Restore backs up replaced preset");
		require(store.deletePresetBackup("RenamedBackup"), "Delete existing preset backup");
		require(!store.hasPresetBackup("RenamedBackup"), "Deleted preset backup is no longer reported");
		require(store.loadPreset("RenamedBackup").name().equals("RenamedBackup"),
				"Backup deletion preserves current preset");
		require(!store.deletePresetBackup("RenamedBackup"), "Repeated preset backup deletion returns false");

		require(store.deletePreset("Alpha"), "Delete existing preset");
		require(!store.deletePreset("Alpha"), "Delete missing preset returns false");
		expectThrows(IllegalArgumentException.class, () -> store.deletePreset("../escape"),
				"Store rejects path traversal");
		require(Files.notExists(directory.resolve("escape.json")), "No file outside preset directory");

		EspTargetPresetStore invalidStore = new EspTargetPresetStore(invalidDirectory);
		Files.createDirectories(invalidDirectory);
		Files.writeString(invalidDirectory.resolve("Broken.json"), "{");
		Files.writeString(invalidDirectory.resolve("Broken.json.bak"), "{");
		expectThrows(IOException.class, () -> invalidStore.loadPreset("Broken"), "Store rejects malformed JSON");
		expectThrows(IOException.class, () -> invalidStore.loadPresetBackup("Broken"),
				"Store rejects malformed backup JSON");
		expectThrows(IOException.class, () -> invalidStore.exportPresetBackup("Broken"),
				"Backup export rejects malformed JSON");
		expectThrows(IOException.class, () -> invalidStore.restorePresetBackup("Broken"),
				"Backup restore rejects malformed JSON");
		require(invalidStore.deletePresetBackup("Broken"), "Delete malformed backup explicitly");
		Files.writeString(invalidDirectory.resolve("Missing.json"),
				"{\"name\":\"Missing\",\"entityEspEntities\":[]}");
		expectThrows(IOException.class, () -> invalidStore.loadPreset("Missing"),
				"Store rejects missing list");
		Files.writeString(invalidDirectory.resolve("Mismatch.json"),
				"{\"name\":\"Other\",\"entityEspEntities\":[],\"blockEspBlocks\":[]}");
		expectThrows(IOException.class, () -> invalidStore.loadPreset("Mismatch"),
				"Store rejects name and filename mismatch");
		expectThrows(IOException.class, () -> invalidStore.exportPreset("Mismatch"),
				"Export rejects name and filename mismatch");
		Files.writeString(invalidDirectory.resolve("InvalidId.json"),
				"{\"name\":\"InvalidId\",\"entityEspEntities\":[\"not a valid id\"],\"blockEspBlocks\":[]}");
		expectThrows(IOException.class, () -> invalidStore.loadPreset("InvalidId"),
				"Store rejects invalid identifier");
	}

	private static void testConfig(Path file) throws Exception {
		Files.writeString(file, "{}");
		CheatConfig config = new CheatConfig(file, 4);
		config.setEspTargetLists(
				List.of(" zombie ", "minecraft:zombie", "player"),
				List.of(" chest ", "stone", "chest")
		);
		require(config.entityEspEntityIds().equals(List.of("minecraft:zombie", "minecraft:player")),
				"Set normalized entity targets atomically");
		require(config.blockEspBlockIds().equals(List.of("minecraft:chest", "minecraft:stone")),
				"Set normalized block targets atomically");
		EspTargetOverride zombieOverride = new EspTargetOverride(0x123ABC, 64);
		EspTargetOverride playerOverride = new EspTargetOverride(null, 32);
		EspTargetOverride chestOverride = new EspTargetOverride(0xFF0000, null);
		EspTargetOverride stoneOverride = new EspTargetOverride(null, 128);
		config.setEntityEspTargetOverride("zombie", zombieOverride);
		config.setEntityEspTargetOverride("player", playerOverride);
		config.setBlockEspTargetOverride("chest", chestOverride);
		config.setBlockEspTargetOverride("stone", stoneOverride);

		long revision = config.revision();
		config.setEspTargetLists(
				List.of("minecraft:zombie", "player", "zombie"),
				List.of("minecraft:chest", "stone")
		);
		require(config.revision() == revision, "Unchanged preset does not save again");
		String beforeInvalid = Files.readString(file);
		expectThrows(IllegalArgumentException.class,
				() -> config.setEspTargetLists(List.of("skeleton"), List.of("not a valid id")),
				"Reject invalid second preset list");
		require(config.entityEspEntityIds().equals(List.of("minecraft:zombie", "minecraft:player")),
				"Invalid block list preserves entity targets");
		require(config.blockEspBlockIds().equals(List.of("minecraft:chest", "minecraft:stone")),
				"Invalid block list preserves block targets");
		require(config.entityEspTargetOverride("zombie").equals(zombieOverride),
				"Invalid preset preserves entity overrides");
		require(config.blockEspTargetOverride("stone").equals(stoneOverride),
				"Invalid preset preserves block overrides");
		require(config.revision() == revision, "Invalid preset does not increment revision");
		require(Files.readString(file).equals(beforeInvalid), "Invalid preset does not write config");

		config.setEspTargetLists(List.of("player"), List.of("chest"));
		require(config.revision() == revision + 1, "Preset load saves exactly once");
		require(config.entityEspEntityIds().equals(List.of("minecraft:player")), "Apply preset entity list");
		require(config.blockEspBlockIds().equals(List.of("minecraft:chest")), "Apply preset block list");
		require(config.entityEspTargetOverride("zombie") == null, "Preset prunes removed entity override");
		require(config.entityEspTargetOverride("player").equals(playerOverride),
				"Preset retains selected entity override");
		require(config.blockEspTargetOverride("stone") == null, "Preset prunes removed block override");
		require(config.blockEspTargetOverride("chest").equals(chestOverride),
				"Preset retains selected block override");
		CheatConfig reloaded = new CheatConfig(file, 4);
		require(reloaded.entityEspEntityIds().equals(List.of("minecraft:player")), "Persist preset entity list");
		require(reloaded.blockEspBlockIds().equals(List.of("minecraft:chest")), "Persist preset block list");
		require(reloaded.entityEspTargetOverride("player").equals(playerOverride),
				"Persist retained entity override");
		require(reloaded.blockEspTargetOverride("chest").equals(chestOverride),
				"Persist retained block override");
		long beforeEmpty = reloaded.revision();
		reloaded.setEspTargetLists(List.of(), List.of());
		require(reloaded.revision() == beforeEmpty + 1, "Empty preset saves exactly once");
		require(reloaded.entityEspEntityIds().isEmpty(), "Empty preset clears entity targets");
		require(reloaded.blockEspBlockIds().isEmpty(), "Empty preset clears block targets");
		require(reloaded.entityEspTargetOverride("player") == null, "Empty preset prunes entity overrides");
		require(reloaded.blockEspTargetOverride("chest") == null, "Empty preset prunes block overrides");
		CheatConfig emptyReloaded = new CheatConfig(file, 4);
		require(emptyReloaded.entityEspEntityIds().isEmpty(), "Persist empty preset entity list");
		require(emptyReloaded.blockEspBlockIds().isEmpty(), "Persist empty preset block list");
	}

	private static void expectThrows(
			Class<? extends Throwable> expected,
			ThrowingRunnable action,
			String message
	) {
		try {
			action.run();
		} catch (Throwable throwable) {
			if (expected.isInstance(throwable)) {
				return;
			}
			throw new AssertionError(message + ": wrong exception " + throwable, throwable);
		}
		throw new AssertionError(message + ": no exception");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}

	@FunctionalInterface
	private interface ThrowingRunnable {
		void run() throws Exception;
	}
}
