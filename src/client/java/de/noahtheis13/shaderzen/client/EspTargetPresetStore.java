package de.noahtheis13.shaderzen.client;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class EspTargetPresetStore {
	private static final String EXTENSION = ".json";
	private static final String BACKUP_EXTENSION = ".bak";

	private final Path directory;

	public EspTargetPresetStore(Path directory) {
		this.directory = directory;
	}

	public List<String> listPresets() {
		return listPresets(false);
	}

	public List<String> listPresets(boolean recentFirst) {
		if (Files.notExists(directory)) {
			return List.of();
		}
		try (var paths = Files.list(directory)) {
			List<String> names = new ArrayList<>();
			for (Path path : paths.toList()) {
				String fileName = path.getFileName().toString();
				if (Files.isRegularFile(path) && fileName.endsWith(EXTENSION)) {
					names.add(fileName.substring(0, fileName.length() - EXTENSION.length()));
				}
			}
			if (recentFirst) {
				names.sort(Comparator.comparingLong((String name) -> lastModified(name))
						.reversed()
						.thenComparing(Comparator.naturalOrder()));
			} else {
				names.sort(Comparator.naturalOrder());
			}
			return List.copyOf(names);
		} catch (IOException exception) {
			return List.of();
		}
	}

	public List<String> filterPresets(String query) {
		return filterPresets(query, false);
	}

	public List<String> filterPresets(String query, boolean recentFirst) {
		String normalizedQuery = EspTargetFilter.normalize(query);
		List<String> presets = listPresets(recentFirst);
		if (normalizedQuery.isEmpty()) {
			return presets;
		}
		return presets.stream()
				.filter(name -> EspTargetFilter.normalize(name).contains(normalizedQuery))
				.toList();
	}

	public void savePreset(EspTargetPreset preset) throws IOException {
		Path target = presetPath(preset.name());
		Files.createDirectories(directory);
		if (Files.exists(target)) {
			Files.copy(target, backupPath(preset.name()), StandardCopyOption.REPLACE_EXISTING);
		}
		Files.writeString(target, preset.toJson());
	}

	public EspTargetPreset loadPreset(String name) throws IOException {
		String normalized = ProfileStore.normalizeName(name);
		EspTargetPreset preset;
		try {
			preset = EspTargetPreset.fromJson(Files.readString(presetPath(normalized)));
		} catch (RuntimeException exception) {
			throw new IOException("Invalid ESP target preset: " + normalized, exception);
		}
		if (!preset.name().equals(normalized)) {
			throw new IOException("Preset name does not match filename");
		}
		return preset;
	}

	public String exportPreset(String name) throws IOException {
		return loadPreset(name).toJson();
	}

	public boolean hasPresetBackup(String name) {
		return Files.isRegularFile(backupPath(name));
	}

	public EspTargetPreset loadPresetBackup(String name) throws IOException {
		String normalized = ProfileStore.normalizeName(name);
		try {
			return EspTargetPreset.fromJson(Files.readString(backupPath(normalized)));
		} catch (RuntimeException exception) {
			throw new IOException("Invalid ESP target preset backup: " + normalized, exception);
		}
	}

	public String exportPresetBackup(String name) throws IOException {
		return loadPresetBackup(name).toJson();
	}

	public void restorePresetBackup(String name) throws IOException {
		String normalized = ProfileStore.normalizeName(name);
		EspTargetPreset backup = loadPresetBackup(normalized);
		savePreset(new EspTargetPreset(normalized, backup.entityIds(), backup.blockIds()));
	}

	public boolean deletePresetBackup(String name) {
		try {
			return Files.deleteIfExists(backupPath(name));
		} catch (IOException exception) {
			return false;
		}
	}

	public EspTargetPreset importPreset(String json) throws IOException {
		return importPreset(json, false);
	}

	public EspTargetPreset importPreset(String json, boolean append) throws IOException {
		EspTargetPreset imported;
		try {
			imported = EspTargetPreset.fromJson(json);
		} catch (RuntimeException exception) {
			throw new IOException("Invalid ESP target preset import", exception);
		}
		EspTargetPreset preset = imported;
		if (append && Files.exists(presetPath(imported.name()))) {
			EspTargetPreset existing = loadPreset(imported.name());
			Set<String> entityIds = new LinkedHashSet<>(existing.entityIds());
			entityIds.addAll(imported.entityIds());
			Set<String> blockIds = new LinkedHashSet<>(existing.blockIds());
			blockIds.addAll(imported.blockIds());
			preset = new EspTargetPreset(imported.name(), List.copyOf(entityIds), List.copyOf(blockIds));
		}
		savePreset(preset);
		return preset;
	}

	public EspTargetPreset duplicatePreset(String sourceName, String newName) throws IOException {
		String sourceNormalized = ProfileStore.normalizeName(sourceName);
		String newNormalized = ProfileStore.normalizeName(newName);
		EspTargetPreset source = loadPreset(sourceNormalized);
		if (Files.exists(presetPath(newNormalized)) || Files.exists(backupPath(newNormalized))) {
			throw new FileAlreadyExistsException(newNormalized);
		}
		EspTargetPreset duplicate = new EspTargetPreset(
				newNormalized,
				source.entityIds(),
				source.blockIds()
		);
		savePreset(duplicate);
		return duplicate;
	}

	public void renamePreset(String oldName, String newName) throws IOException {
		String oldNormalized = ProfileStore.normalizeName(oldName);
		String newNormalized = ProfileStore.normalizeName(newName);
		EspTargetPreset preset = loadPreset(oldNormalized);
		if (oldNormalized.equals(newNormalized)) {
			return;
		}
		Path oldPreset = presetPath(oldNormalized);
		Path newPreset = presetPath(newNormalized);
		Path oldBackup = backupPath(oldNormalized);
		Path newBackup = backupPath(newNormalized);
		if (Files.exists(newPreset) || Files.exists(newBackup)) {
			throw new FileAlreadyExistsException(newNormalized);
		}
		savePreset(new EspTargetPreset(newNormalized, preset.entityIds(), preset.blockIds()));
		boolean backupMoved = false;
		try {
			if (Files.exists(oldBackup)) {
				Files.move(oldBackup, newBackup);
				backupMoved = true;
			}
			Files.deleteIfExists(oldPreset);
		} catch (IOException exception) {
			try {
				if (backupMoved) {
					Files.move(newBackup, oldBackup);
				}
				Files.deleteIfExists(newPreset);
			} catch (IOException rollbackException) {
				exception.addSuppressed(rollbackException);
			}
			throw exception;
		}
	}

	public boolean deletePreset(String name) {
		try {
			boolean deleted = Files.deleteIfExists(presetPath(name));
			Files.deleteIfExists(backupPath(name));
			return deleted;
		} catch (IOException exception) {
			return false;
		}
	}

	private long lastModified(String name) {
		try {
			return Files.getLastModifiedTime(presetPath(name)).toMillis();
		} catch (IOException exception) {
			return 0L;
		}
	}

	private Path presetPath(String name) {
		return directory.resolve(ProfileStore.normalizeName(name) + EXTENSION);
	}

	private Path backupPath(String name) {
		Path preset = presetPath(name);
		return preset.resolveSibling(preset.getFileName() + BACKUP_EXTENSION);
	}
}
