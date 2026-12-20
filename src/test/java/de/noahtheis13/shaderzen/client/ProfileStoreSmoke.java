package de.noahtheis13.shaderzen.client;

import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class ProfileStoreSmoke {
	private ProfileStoreSmoke() {
	}

	public static void main(String[] args) throws Exception {
		Path directory = Files.createTempDirectory("shaderzen-profiles-test-");
		try {
			ProfileStore store = new ProfileStore(directory);
			require(store.listProfiles().isEmpty(), "Empty store lists no profiles");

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
