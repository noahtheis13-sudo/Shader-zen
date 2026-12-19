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
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;

public final class CheatConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final float[] REACH_LEVELS = {1.25F, 1.5F, 1.75F, 2.0F};
	private static final float[] FAST_BREAK_LEVELS = {2.0F, 3.0F, 5.0F};
	private static final float[] HIGH_JUMP_LEVELS = {1.25F, 1.5F, 2.0F};
	private static final float[] STEP_HEIGHT_LEVELS = {1.0F, 2.0F, 3.0F, 4.0F};
	private static final int[] AUTO_CLICK_CPS_LEVELS = {4, 8, 12, 16, 20};
	private static final int[] FAKE_LAG_TICK_LEVELS = {5, 10, 20, 40};
	private static final float[] ENTITY_ESP_RANGE_LEVELS = {16.0F, 32.0F, 64.0F};
	private static final int[] BLOCK_ESP_RANGE_LEVELS = {8, 12, 16, 24};

	private final Path path;
	private final int speedLevelCount;
	private int speedLevelIndex;
	private int reachLevelIndex;
	private int fastBreakLevelIndex;
	private int highJumpLevelIndex;
	private int stepHeightLevelIndex;
	private int autoClickCpsIndex;
	private int fakeLagTickLevelIndex;
	private int entityEspRangeLevelIndex;
	private int blockEspRangeLevelIndex;
	private boolean hudEnabled;
	private List<String> xrayBlockIds;
	private long revision;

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
		resetDefaults();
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

	public float reachMultiplier() {
		return REACH_LEVELS[reachLevelIndex];
	}

	public int cycleReachLevel() {
		reachLevelIndex = (reachLevelIndex + 1) % REACH_LEVELS.length;
		save();
		return reachLevelIndex;
	}

	public float fastBreakMultiplier() {
		return FAST_BREAK_LEVELS[fastBreakLevelIndex];
	}

	public int cycleFastBreakLevel() {
		fastBreakLevelIndex = (fastBreakLevelIndex + 1) % FAST_BREAK_LEVELS.length;
		save();
		return fastBreakLevelIndex;
	}

	public float highJumpMultiplier() {
		return HIGH_JUMP_LEVELS[highJumpLevelIndex];
	}

	public int cycleHighJumpLevel() {
		highJumpLevelIndex = (highJumpLevelIndex + 1) % HIGH_JUMP_LEVELS.length;
		save();
		return highJumpLevelIndex;
	}

	public float stepHeightBlocks() {
		return STEP_HEIGHT_LEVELS[stepHeightLevelIndex];
	}

	public int cycleStepHeight() {
		stepHeightLevelIndex = (stepHeightLevelIndex + 1) % STEP_HEIGHT_LEVELS.length;
		save();
		return stepHeightLevelIndex;
	}

	public int autoClickCps() {
		return AUTO_CLICK_CPS_LEVELS[autoClickCpsIndex];
	}

	public int cycleAutoClickCps() {
		autoClickCpsIndex = (autoClickCpsIndex + 1) % AUTO_CLICK_CPS_LEVELS.length;
		save();
		return autoClickCpsIndex;
	}

	public int fakeLagTicks() {
		return FAKE_LAG_TICK_LEVELS[fakeLagTickLevelIndex];
	}

	public int cycleFakeLagDelay() {
		fakeLagTickLevelIndex = (fakeLagTickLevelIndex + 1) % FAKE_LAG_TICK_LEVELS.length;
		save();
		return fakeLagTickLevelIndex;
	}

	public float entityEspRange() {
		return ENTITY_ESP_RANGE_LEVELS[entityEspRangeLevelIndex];
	}

	public int cycleEntityEspRange() {
		entityEspRangeLevelIndex = (entityEspRangeLevelIndex + 1) % ENTITY_ESP_RANGE_LEVELS.length;
		save();
		return entityEspRangeLevelIndex;
	}

	public int blockEspRange() {
		return BLOCK_ESP_RANGE_LEVELS[blockEspRangeLevelIndex];
	}

	public int cycleBlockEspRange() {
		blockEspRangeLevelIndex = (blockEspRangeLevelIndex + 1) % BLOCK_ESP_RANGE_LEVELS.length;
		save();
		return blockEspRangeLevelIndex;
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

	public void setXrayBlockIds(Collection<String> blockIds) {
		xrayBlockIds = normalizeBlockIds(blockIds);
		save();
	}

	public void resetXrayBlockIds() {
		xrayBlockIds = defaultXrayBlockIds();
		save();
	}

	public long revision() {
		return revision;
	}

	private void load() {
		if (Files.notExists(path)) {
			return;
		}
		try {
			JsonObject json = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
			speedLevelIndex = loadedIndex(json, "speedLevelIndex", defaultSpeedLevelIndex(), speedLevelCount);
			reachLevelIndex = loadedIndex(json, "reachLevelIndex", 1, REACH_LEVELS.length);
			fastBreakLevelIndex = loadedIndex(json, "fastBreakLevelIndex", 1, FAST_BREAK_LEVELS.length);
			highJumpLevelIndex = loadedIndex(json, "highJumpLevelIndex", 1, HIGH_JUMP_LEVELS.length);
			stepHeightLevelIndex = loadedIndex(json, "stepHeightLevelIndex", 1, STEP_HEIGHT_LEVELS.length);
			autoClickCpsIndex = loadedIndex(json, "autoClickCpsIndex", 1, AUTO_CLICK_CPS_LEVELS.length);
			fakeLagTickLevelIndex = loadedIndex(json, "fakeLagTickLevelIndex", 1, FAKE_LAG_TICK_LEVELS.length);
			entityEspRangeLevelIndex = loadedIndex(json, "entityEspRangeLevelIndex", 1, ENTITY_ESP_RANGE_LEVELS.length);
			blockEspRangeLevelIndex = loadedIndex(json, "blockEspRangeLevelIndex", 1, BLOCK_ESP_RANGE_LEVELS.length);
			hudEnabled = !json.has("hudEnabled") || json.get("hudEnabled").getAsBoolean();
			if (json.has("xrayBlocks")) {
				List<String> identifiers = new ArrayList<>();
				for (JsonElement element : json.getAsJsonArray("xrayBlocks")) {
					identifiers.add(element.getAsString());
				}
				if (!identifiers.isEmpty()) {
					xrayBlockIds = normalizeBlockIds(identifiers);
				}
			}
		} catch (IOException | RuntimeException exception) {
			resetDefaults();
			ShaderZen.LOGGER.warn("Konfiguration {} konnte nicht gelesen werden; Standardwerte werden verwendet.", path, exception);
		}
	}

	private void save() {
		revision++;
		JsonObject json = new JsonObject();
		json.addProperty("speedLevelIndex", speedLevelIndex);
		json.addProperty("reachLevelIndex", reachLevelIndex);
		json.addProperty("fastBreakLevelIndex", fastBreakLevelIndex);
		json.addProperty("highJumpLevelIndex", highJumpLevelIndex);
		json.addProperty("stepHeightLevelIndex", stepHeightLevelIndex);
		json.addProperty("autoClickCpsIndex", autoClickCpsIndex);
		json.addProperty("fakeLagTickLevelIndex", fakeLagTickLevelIndex);
		json.addProperty("entityEspRangeLevelIndex", entityEspRangeLevelIndex);
		json.addProperty("blockEspRangeLevelIndex", blockEspRangeLevelIndex);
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

	private void resetDefaults() {
		speedLevelIndex = defaultSpeedLevelIndex();
		reachLevelIndex = 1;
		fastBreakLevelIndex = 1;
		highJumpLevelIndex = 1;
		stepHeightLevelIndex = 1;
		autoClickCpsIndex = 1;
		fakeLagTickLevelIndex = 1;
		entityEspRangeLevelIndex = 1;
		blockEspRangeLevelIndex = 1;
		hudEnabled = true;
		xrayBlockIds = defaultXrayBlockIds();
	}

	private int defaultSpeedLevelIndex() {
		return Math.min(1, speedLevelCount - 1);
	}

	private static int loadedIndex(JsonObject json, String key, int defaultIndex, int length) {
		return json.has(key) ? clampIndex(json.get(key).getAsInt(), length) : defaultIndex;
	}

	private static int clampIndex(int index, int length) {
		return Math.max(0, Math.min(index, length - 1));
	}

	private static List<String> normalizeBlockIds(Collection<String> blockIds) {
		List<String> identifiers = new ArrayList<>();
		for (String blockId : blockIds) {
			if (blockId != null && !blockId.isBlank()) {
				try {
					identifiers.add(Identifier.parse(blockId.trim()).toString());
				} catch (RuntimeException exception) {
					throw new IllegalArgumentException("Invalid block ID", exception);
				}
			}
		}
		if (identifiers.isEmpty()) {
			throw new IllegalArgumentException("At least one block ID is required");
		}
		return List.copyOf(new LinkedHashSet<>(identifiers));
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
