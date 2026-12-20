package de.noahtheis13.shaderzen.client;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.List;

public final class ProfileStoreSmoke {
	private ProfileStoreSmoke() {
	}

	public static void main(String[] args) throws Exception {
		Path directory = Files.createTempDirectory("shaderzen-profiles-test-");
		try {
			ProfileStore store = new ProfileStore(directory);
			require(store.listProfiles().isEmpty(), "Empty store lists no profiles");
			require(store.listProfilesRecent().isEmpty(), "Empty store lists no recent profiles");

			store.saveProfile("standard", "{\"a\":1}");
			store.saveProfile("zweites profil", "{\"b\":2}");
			store.saveProfile("Alpha", "{\"c\":3}");
			Files.writeString(directory.resolve("not-a-profile.txt"), "ignored");
			require(store.listProfiles().equals(List.of("Alpha", "standard", "zweites profil")),
					"Profiles are listed sorted without extension");
			require(store.filterProfiles(null).equals(store.listProfiles()), "Empty profile filter returns all");
			require(store.filterProfiles("  ZWEITES ").equals(List.of("zweites profil")),
					"Profile filter ignores case and trims query");
			require(store.filterProfiles("alpha").equals(List.of("Alpha")), "Profile filter matches substring");
			require(store.filterProfiles("missing").isEmpty(), "Profile filter can return no matches");
			Files.setLastModifiedTime(directory.resolve("standard.json"), FileTime.fromMillis(1_000));
			Files.setLastModifiedTime(directory.resolve("Alpha.json"), FileTime.fromMillis(2_000));
			Files.setLastModifiedTime(directory.resolve("zweites profil.json"), FileTime.fromMillis(3_000));
			require(store.listProfilesRecent().equals(List.of("zweites profil", "Alpha", "standard")),
					"Sort profiles by modification time descending");
			require(store.filterProfiles(null, true).equals(store.listProfilesRecent()),
					"Empty filter preserves recent profile order");
			require(store.filterProfiles("a", true).equals(List.of("Alpha", "standard")),
					"Filter preserves recent profile order");
			require(store.loadProfile("standard").equals("{\"a\":1}"), "Load roundtrip");
			require(store.loadProfile("zweites profil").equals("{\"b\":2}"), "Load name with space");

			store.saveProfile("standard", "{\"a\":99}");
			require(store.loadProfile("standard").equals("{\"a\":99}"), "Overwrite existing profile");

			require(store.deleteProfile("Alpha"), "Delete existing profile");
			require(!store.deleteProfile("Alpha"), "Delete missing profile returns false");
			require(store.listProfiles().equals(List.of("standard", "zweites profil")), "List after delete");

			store.duplicateProfile("standard", "Kopie");
			require(store.loadProfile("Kopie").equals("{\"a\":99}"), "Duplicate copies raw profile JSON");
			require(store.loadProfile("standard").equals("{\"a\":99}"), "Duplicate preserves source");
			expectDuplicateConflict(store, "standard", "Kopie");
			expectDuplicateConflict(store, "standard", "standard");
			require(store.loadProfile("Kopie").equals("{\"a\":99}"), "Duplicate conflict preserves target");

			store.renameProfile("Kopie", "Umbenannt");
			require(Files.notExists(directory.resolve("Kopie.json")), "Rename removes old profile");
			require(store.loadProfile("Umbenannt").equals("{\"a\":99}"), "Rename preserves raw JSON");
			store.renameProfile("Umbenannt", " Umbenannt ");
			require(store.loadProfile("Umbenannt").equals("{\"a\":99}"), "Same-name rename is a no-op");
			expectRenameConflict(store, "standard", "Umbenannt");
			require(store.loadProfile("standard").equals("{\"a\":99}"), "Rename conflict preserves source");
			require(store.loadProfile("Umbenannt").equals("{\"a\":99}"), "Rename conflict preserves target");

			String exported = store.exportProfile("Umbenannt", 4);
			require(exported.equals("{\"a\":99}"), "Export returns raw profile JSON");
			store.importProfile("Importiert", exported, 4);
			require(store.loadProfile("Importiert").equals(exported), "Import persists raw profile JSON");
			expectInvalidImport(store, "Importiert", "{", 4);
			expectInvalidImport(store, "Importiert", "{\"xrayBlocks\":[\"not a valid id\"]}", 4);
			require(store.loadProfile("Importiert").equals(exported), "Invalid import preserves target");
			expectInvalidImport(store, "Neu", "[]", 4);
			require(Files.notExists(directory.resolve("Neu.json")), "Invalid import creates no profile");
			store.saveProfile("Broken", "{");
			expectInvalidExport(store, "Broken", 4);

			require(ProfileStore.normalizeName("  mein Profil-1  ").equals("mein Profil-1"), "Normalize trims name");
			expectInvalid(null, "Null name");
			expectInvalid("", "Empty name");
			expectInvalid("   ", "Blank name");
			expectInvalid("../escape", "Path traversal");
			expectInvalid("a/b", "Path separator");
			expectInvalid("a\\b", "Windows path separator");
			expectInvalid("profil.json", "Extension in name");
			expectInvalid("x".repeat(33), "Too long name");
			expectInvalid("präsentation", "Unsupported characters");

			boolean rejected = false;
			try {
				store.saveProfile("../escape", "{}");
			} catch (IllegalArgumentException exception) {
				rejected = true;
			}
			require(rejected, "Save rejects invalid name");
			require(Files.notExists(directory.resolve("escape.json")), "No file outside directory");
		} finally {
			try (var paths = Files.list(directory)) {
				for (Path path : paths.toList()) {
					Files.deleteIfExists(path);
				}
			}
			Files.deleteIfExists(directory);
		}
		System.out.println("Profile store smoke test passed.");
	}

	private static void expectDuplicateConflict(ProfileStore store, String source, String target) throws Exception {
		try {
			store.duplicateProfile(source, target);
		} catch (FileAlreadyExistsException exception) {
			return;
		}
		throw new AssertionError("Duplicate should reject existing target: " + target);
	}

	private static void expectRenameConflict(ProfileStore store, String source, String target) throws Exception {
		try {
			store.renameProfile(source, target);
		} catch (FileAlreadyExistsException exception) {
			return;
		}
		throw new AssertionError("Rename should reject existing target: " + target);
	}

	private static void expectInvalidImport(ProfileStore store, String name, String json, int speedLevelCount)
			throws Exception {
		try {
			store.importProfile(name, json, speedLevelCount);
		} catch (IOException exception) {
			return;
		}
		throw new AssertionError("Import should reject invalid profile JSON");
	}

	private static void expectInvalidExport(ProfileStore store, String name, int speedLevelCount) throws Exception {
		try {
			store.exportProfile(name, speedLevelCount);
		} catch (IOException exception) {
			return;
		}
		throw new AssertionError("Export should reject invalid profile JSON");
	}

	private static void expectInvalid(String name, String message) {
		boolean rejected = false;
		try {
			ProfileStore.normalizeName(name);
		} catch (IllegalArgumentException exception) {
			rejected = true;
		}
		require(rejected, "Reject invalid name: " + message);
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
