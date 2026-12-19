package de.noahtheis13.shaderzen.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.noahtheis13.shaderzen.ShaderZen;
import de.noahtheis13.shaderzen.client.rust.NativeCheatState;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;

public final class CheatConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private final Path path;
	private final int speedLevelCount;
	private int speedLevelIndex;
	private boolean hudEnabled;
	private List<String> xrayBlockIds;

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
		xrayBlockIds = defaultXrayBlockIds();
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

	public List<String> xrayBlockIds() {
		return xrayBlockIds;
	}

	private void load() {
		if (Files.notExists(path)) {
			return;
		}
		try {
			JsonObject json = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
			int loadedSpeedLevel = defaultSpeedLevelIndex();
			boolean loadedHudEnabled = true;
			List<String> loadedXrayBlockIds = defaultXrayBlockIds();
			if (json.has("speedLevelIndex")) {
				loadedSpeedLevel = json.get("speedLevelIndex").getAsInt();
			}
			if (json.has("hudEnabled")) {
				loadedHudEnabled = json.get("hudEnabled").getAsBoolean();
			}
			if (json.has("xrayBlocks")) {
				List<String> identifiers = new ArrayList<>();
				for (JsonElement element : json.getAsJsonArray("xrayBlocks")) {
					identifiers.add(Identifier.parse(element.getAsString()).toString());
				}
				if (!identifiers.isEmpty()) {
					loadedXrayBlockIds = List.copyOf(new LinkedHashSet<>(identifiers));
				}
			}
			speedLevelIndex = clampSpeedLevel(loadedSpeedLevel);
			hudEnabled = loadedHudEnabled;
			xrayBlockIds = loadedXrayBlockIds;
		} catch (IOException | RuntimeException exception) {
			speedLevelIndex = defaultSpeedLevelIndex();
			hudEnabled = true;
			xrayBlockIds = defaultXrayBlockIds();
			ShaderZen.LOGGER.warn("Konfiguration {} konnte nicht gelesen werden; Standardwerte werden verwendet.", path, exception);
		}
	}

	private void save() {
		JsonObject json = new JsonObject();
		json.addProperty("speedLevelIndex", speedLevelIndex);
		json.addProperty("hudEnabled", hudEnabled);
		JsonArray xrayBlocks = new JsonArray();
		for (String blockId : xrayBlockIds) {
			xrayBlocks.add(blockId);
		}
		json.add("xrayBlocks", xrayBlocks);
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

	private static List<String> defaultXrayBlockIds() {
		return List.of(
				"minecraft:coal_ore",
				"minecraft:deepslate_coal_ore",
				"minecraft:iron_ore",
				"minecraft:deepslate_iron_ore",
				"minecraft:copper_ore",
				"minecraft:deepslate_copper_ore",
				"minecraft:gold_ore",
				"minecraft:deepslate_gold_ore",
				"minecraft:redstone_ore",
				"minecraft:deepslate_redstone_ore",
				"minecraft:lapis_ore",
				"minecraft:deepslate_lapis_ore",
				"minecraft:diamond_ore",
				"minecraft:deepslate_diamond_ore",
				"minecraft:emerald_ore",
				"minecraft:deepslate_emerald_ore",
				"minecraft:nether_quartz_ore",
				"minecraft:nether_gold_ore",
				"minecraft:ancient_debris"
		);
	}
}
