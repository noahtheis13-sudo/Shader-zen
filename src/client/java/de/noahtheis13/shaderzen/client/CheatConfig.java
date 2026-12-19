package de.noahtheis13.shaderzen.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.noahtheis13.shaderzen.ShaderZen;
import de.noahtheis13.shaderzen.client.rust.NativeCheatState;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public final class CheatConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private final Path path;
	private final int speedLevelCount;
	private int speedLevelIndex;
	private boolean hudEnabled;

	public CheatConfig() {
		this(
				FabricLoader.getInstance().getConfigDir().resolve("shaderzen.json"),
				NativeCheatState.SPEED_LEVEL_COUNT
		);
	}

	CheatConfig(Path path, int speedLevelCount) {
		if (speedLevelCount <= 0) {
			throw new IllegalArgumentException("speedLevelCount must be positive");
		}
		this.path = path;
		this.speedLevelCount = speedLevelCount;
		speedLevelIndex = defaultSpeedLevelIndex();
		hudEnabled = true;
		load();
	}

	public int speedLevelIndex() {
		return speedLevelIndex;
	}

	public int cycleSpeedLevel() {
		speedLevelIndex = (speedLevelIndex + 1) % speedLevelCount;
		save();
		return speedLevelIndex;
	}

	public boolean hudEnabled() {
		return hudEnabled;
	}

	public void toggleHud() {
		hudEnabled = !hudEnabled;
		save();
	}

	private void load() {
		if (Files.notExists(path)) {
			return;
		}
		try {
			JsonObject json = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
			int loadedSpeedLevel = defaultSpeedLevelIndex();
			boolean loadedHudEnabled = true;
			if (json.has("speedLevelIndex")) {
				loadedSpeedLevel = json.get("speedLevelIndex").getAsInt();
			}
			if (json.has("hudEnabled")) {
				loadedHudEnabled = json.get("hudEnabled").getAsBoolean();
			}
			speedLevelIndex = clampSpeedLevel(loadedSpeedLevel);
			hudEnabled = loadedHudEnabled;
		} catch (IOException | RuntimeException exception) {
			speedLevelIndex = defaultSpeedLevelIndex();
			hudEnabled = true;
			ShaderZen.LOGGER.warn("Konfiguration {} konnte nicht gelesen werden; Standardwerte werden verwendet.", path, exception);
		}
	}

	private void save() {
		JsonObject json = new JsonObject();
		json.addProperty("speedLevelIndex", speedLevelIndex);
		json.addProperty("hudEnabled", hudEnabled);
		try {
			Path parent = path.getParent();
			if (parent != null) {
				Files.createDirectories(parent);
			}
			Files.writeString(path, GSON.toJson(json) + System.lineSeparator());
		} catch (IOException exception) {
			ShaderZen.LOGGER.warn("Konfiguration {} konnte nicht gespeichert werden.", path, exception);
		}
	}

	private int clampSpeedLevel(int index) {
		return Math.max(0, Math.min(index, speedLevelCount - 1));
	}

	private int defaultSpeedLevelIndex() {
		return Math.min(1, speedLevelCount - 1);
	}
}
