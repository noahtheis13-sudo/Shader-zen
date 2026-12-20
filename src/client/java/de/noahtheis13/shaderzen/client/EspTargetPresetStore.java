package de.noahtheis13.shaderzen.client;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class EspTargetPresetStore {
	private static final String EXTENSION = ".json";

	private final Path directory;

	public EspTargetPresetStore(Path directory) {
		this.directory = directory;
	}

	public List<String> listPresets() {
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
			names.sort(Comparator.naturalOrder());
			return List.copyOf(names);
		} catch (IOException exception) {
			return List.of();
		}
	}

	public List<String> filterPresets(String query) {
		String normalizedQuery = EspTargetFilter.normalize(query);
		List<String> presets = listPresets();
		if (normalizedQuery.isEmpty()) {
			return presets;
		}
		return presets.stream()
				.filter(name -> EspTargetFilter.normalize(name).contains(normalizedQuery))
				.toList();
	}

	public void savePreset(EspTargetPreset preset) throws IOException {
		Files.createDirectories(directory);
		Files.writeString(presetPath(preset.name()), preset.toJson());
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

	public EspTargetPreset importPreset(String json) throws IOException {
		EspTargetPreset preset;
		try {
			preset = EspTargetPreset.fromJson(json);
		} catch (RuntimeException exception) {
			throw new IOException("Invalid ESP target preset import", exception);
		}
		savePreset(preset);
		return preset;
	}

	public EspTargetPreset duplicatePreset(String sourceName, String newName) throws IOException {
		String sourceNormalized = ProfileStore.normalizeName(sourceName);
		String newNormalized = ProfileStore.normalizeName(newName);
		EspTargetPreset source = loadPreset(sourceNormalized);
		if (Files.exists(presetPath(newNormalized))) {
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
		if (Files.exists(presetPath(newNormalized))) {
			throw new FileAlreadyExistsException(newNormalized);
		}
		savePreset(new EspTargetPreset(newNormalized, preset.entityIds(), preset.blockIds()));
		Files.deleteIfExists(presetPath(oldNormalized));
	}

	public boolean deletePreset(String name) {
		try {
			return Files.deleteIfExists(presetPath(name));
		} catch (IOException exception) {
			return false;
		}
	}

	private Path presetPath(String name) {
		return directory.resolve(ProfileStore.normalizeName(name) + EXTENSION);
	}
}
