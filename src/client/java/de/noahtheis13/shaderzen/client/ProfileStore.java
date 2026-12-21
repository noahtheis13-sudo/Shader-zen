package de.noahtheis13.shaderzen.client;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;

public final class ProfileStore {
	private static final Pattern NAME_PATTERN = Pattern.compile("[A-Za-z0-9 _\\-]{1,32}");
	private static final String EXTENSION = ".json";
	private static final String BACKUP_EXTENSION = ".bak";

	private final Path directory;

	public ProfileStore(Path directory) {
		this.directory = directory;
	}

	public List<String> listProfiles() {
		if (Files.notExists(directory)) {
			return List.of();
		}
		try (var paths = Files.list(directory)) {
			List<String> names = new ArrayList<>();
			for (Path path : paths.toList()) {
				if (isProfile(path)) {
					names.add(profileName(path));
				}
			}
			names.sort(Comparator.naturalOrder());
			return List.copyOf(names);
		} catch (IOException exception) {
			return List.of();
		}
	}

	public List<String> listProfilesRecent() {
		if (Files.notExists(directory)) {
			return List.of();
		}
		try (var paths = Files.list(directory)) {
			List<Path> profiles = new ArrayList<>(paths.filter(ProfileStore::isProfile).toList());
			profiles.sort(Comparator.comparingLong(ProfileStore::lastModified)
					.reversed()
					.thenComparing(ProfileStore::profileName));
			return profiles.stream().map(ProfileStore::profileName).toList();
		} catch (IOException exception) {
			return List.of();
		}
	}

	public List<String> filterProfiles(String query) {
		return filterProfiles(query, false);
	}

	public List<String> filterProfiles(String query, boolean recentFirst) {
		String normalizedQuery = EspTargetFilter.normalize(query);
		List<String> profiles = recentFirst ? listProfilesRecent() : listProfiles();
		if (normalizedQuery.isEmpty()) {
			return profiles;
		}
		return profiles.stream()
				.filter(name -> EspTargetFilter.normalize(name).contains(normalizedQuery))
				.toList();
	}

	public void saveProfile(String name, String json) throws IOException {
		String normalized = normalizeName(name);
		Path profile = profilePath(normalized);
		Files.createDirectories(directory);
		if (Files.exists(profile)) {
			Files.copy(profile, backupPath(normalized), StandardCopyOption.REPLACE_EXISTING);
		}
		Files.writeString(profile, json);
	}

	public String loadProfile(String name) throws IOException {
		return Files.readString(profilePath(name));
	}

	public boolean hasBackup(String name) {
		return Files.isRegularFile(backupPath(name));
	}

	public void restoreProfileBackup(String name, int speedLevelCount) throws IOException {
		String normalized = normalizeName(name);
		String json = exportProfileBackup(normalized, speedLevelCount);
		saveProfile(normalized, json);
	}

	public String exportProfileBackup(String name, int speedLevelCount) throws IOException {
		String json = Files.readString(backupPath(name));
		requireValidProfile(json, speedLevelCount);
		return json;
	}

	public boolean deleteProfileBackup(String name) {
		try {
			return Files.deleteIfExists(backupPath(name));
		} catch (IOException exception) {
			return false;
		}
	}

	public void duplicateProfile(String sourceName, String newName) throws IOException {
		String sourceNormalized = normalizeName(sourceName);
		String newNormalized = normalizeName(newName);
		String json = loadProfile(sourceNormalized);
		if (Files.exists(profilePath(newNormalized))) {
			throw new FileAlreadyExistsException(newNormalized);
		}
		saveProfile(newNormalized, json);
	}

	public void renameProfile(String oldName, String newName) throws IOException {
		String oldNormalized = normalizeName(oldName);
		String newNormalized = normalizeName(newName);
		Path oldProfile = profilePath(oldNormalized);
		Path newProfile = profilePath(newNormalized);
		Path oldBackup = backupPath(oldNormalized);
		Path newBackup = backupPath(newNormalized);
		if (Files.notExists(oldProfile)) {
			throw new IOException("Profile does not exist");
		}
		if (oldNormalized.equals(newNormalized)) {
			return;
		}
		if (Files.exists(newProfile) || Files.exists(newBackup)) {
			throw new FileAlreadyExistsException(newNormalized);
		}
		Files.createDirectories(directory);
		Files.move(oldProfile, newProfile);
		try {
			if (Files.exists(oldBackup)) {
				Files.move(oldBackup, newBackup);
			}
		} catch (IOException exception) {
			try {
				Files.move(newProfile, oldProfile);
			} catch (IOException rollbackException) {
				exception.addSuppressed(rollbackException);
			}
			throw exception;
		}
	}

	public String exportProfile(String name, int speedLevelCount) throws IOException {
		String json = loadProfile(name);
		requireValidProfile(json, speedLevelCount);
		return json;
	}

	public void importProfile(String name, String json, int speedLevelCount) throws IOException {
		String normalized = normalizeName(name);
		requireValidProfile(json, speedLevelCount);
		saveProfile(normalized, json);
	}

	private static void requireValidProfile(String json, int speedLevelCount) throws IOException {
		if (!CheatConfig.isValidProfileJson(json, speedLevelCount)) {
			throw new IOException("Invalid profile JSON");
		}
	}

	public boolean deleteProfile(String name) {
		try {
			boolean deleted = Files.deleteIfExists(profilePath(name));
			Files.deleteIfExists(backupPath(name));
			return deleted;
		} catch (IOException exception) {
			return false;
		}
	}

	public static String normalizeName(String raw) {
		String name = raw == null ? "" : raw.trim();
		if (!NAME_PATTERN.matcher(name).matches()) {
			throw new IllegalArgumentException("Invalid profile name");
		}
		return name;
	}

	private static boolean isProfile(Path path) {
		return Files.isRegularFile(path) && path.getFileName().toString().endsWith(EXTENSION);
	}

	private static String profileName(Path path) {
		String fileName = path.getFileName().toString();
		return fileName.substring(0, fileName.length() - EXTENSION.length());
	}

	private static long lastModified(Path path) {
		try {
			return Files.getLastModifiedTime(path).toMillis();
		} catch (IOException exception) {
			return 0;
		}
	}

	private Path profilePath(String name) {
		return directory.resolve(normalizeName(name) + EXTENSION);
	}

	private Path backupPath(String name) {
		Path profile = profilePath(name);
		return profile.resolveSibling(profile.getFileName() + BACKUP_EXTENSION);
	}
}
