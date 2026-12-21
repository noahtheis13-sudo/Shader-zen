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
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;

public final class CheatConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Pattern FEATURE_ID_PATTERN = Pattern.compile("[a-z0-9_]{1,64}");
	private static final float[] REACH_LEVELS = {1.25F, 1.5F, 1.75F, 2.0F};
	private static final float[] FAST_BREAK_LEVELS = {2.0F, 3.0F, 5.0F};
	private static final float[] HIGH_JUMP_LEVELS = {1.25F, 1.5F, 2.0F};
	private static final float[] STEP_HEIGHT_LEVELS = {1.0F, 2.0F, 3.0F, 4.0F};
	public static final int AUTO_CLICK_CPS_MIN = 1;
	public static final int AUTO_CLICK_CPS_MAX = 20;
	public static final int FAKE_LAG_TICKS_MIN = 1;
	public static final int FAKE_LAG_TICKS_MAX = 100;
	public static final int AUTO_ATTACK_CPS_MIN = 1;
	public static final int AUTO_ATTACK_CPS_MAX = 20;
	public static final int AUTO_EAT_FOOD_MIN = 1;
	public static final int AUTO_EAT_FOOD_MAX = 20;
	public static final int AUTO_TOTEM_HEALTH_MIN = 1;
	public static final int AUTO_TOTEM_HEALTH_MAX = 20;
	public static final int AUTO_CRAFT_INTERVAL_MIN = 1;
	public static final int AUTO_CRAFT_INTERVAL_MAX = 100;
	public static final int ANTI_AFK_INTERVAL_MIN = 20;
	public static final int ANTI_AFK_INTERVAL_MAX = 1000;
	public static final int AUTO_RESPAWN_INTERVAL_MIN = 1;
	public static final int AUTO_RESPAWN_INTERVAL_MAX = 100;
	public static final String AUTO_CRAFT_RECIPE_DEFAULT = "minecraft:crafting_table";
	private static final int AUTO_CRAFT_RECIPE_HISTORY_LIMIT = 5;
	public static final int AUTO_GAP_HEALTH_MIN = 1;
	public static final int AUTO_GAP_HEALTH_MAX = 20;
	public static final int AUTO_GAP_COOLDOWN_MIN = 20;
	public static final int AUTO_GAP_COOLDOWN_MAX = 200;
	public static final int AUTO_GAP_COOLDOWN_DEFAULT = 100;
	private static final int[] AUTO_CLICK_CPS_LEVELS = {4, 8, 12, 16, 20};
	private static final int[] FAKE_LAG_TICK_LEVELS = {5, 10, 20, 40};
	public static final int ESP_RANGE_MIN = 1;
	public static final int ESP_RANGE_MAX = 1000;
	public static final int ESP_SCAN_INTERVAL_MIN = 1;
	public static final int ESP_SCAN_INTERVAL_MAX = 100;
	public static final int ESP_MAX_TARGETS_MIN = 1;
	public static final int ESP_MAX_TARGETS_MAX = 512;
	public static final int ESP_OUTLINE_THICKNESS_MIN = 1;
	public static final int ESP_OUTLINE_THICKNESS_MAX = 4;
	public static final int ESP_OUTLINE_THICKNESS_DEFAULT = 2;
	public static final int ESP_OUTLINE_OPACITY_MIN = 0;
	public static final int ESP_OUTLINE_OPACITY_MAX = 100;
	public static final int ESP_OUTLINE_OPACITY_DEFAULT = 100;
	public static final int ESP_TRACER_OPACITY_MIN = 0;
	public static final int ESP_TRACER_OPACITY_MAX = 100;
	public static final int ESP_TRACER_OPACITY_DEFAULT = 100;
	public static final int ESP_DISTANCE_DECIMALS_MIN = 0;
	public static final int ESP_DISTANCE_DECIMALS_MAX = 3;
	public static final int ESP_DISTANCE_DECIMALS_DEFAULT = 1;
	public static final int ESP_FILL_OPACITY_MIN = 0;
	public static final int ESP_FILL_OPACITY_MAX = 100;
	public static final int ESP_FILL_OPACITY_DEFAULT = 19;
	public static final int ESP_TEXT_BACKGROUND_OPACITY_MIN = 0;
	public static final int ESP_TEXT_BACKGROUND_OPACITY_MAX = 100;
	public static final int ESP_TEXT_BACKGROUND_OPACITY_DEFAULT = 50;
	public static final int ESP_TEXT_OPACITY_MIN = 0;
	public static final int ESP_TEXT_OPACITY_MAX = 100;
	public static final int ESP_TEXT_OPACITY_DEFAULT = 100;
	public static final int ESP_TEXT_BACKGROUND_PADDING_MIN = 0;
	public static final int ESP_TEXT_BACKGROUND_PADDING_MAX = 10;
	public static final int ESP_TEXT_BACKGROUND_PADDING_DEFAULT = 2;
	public static final int ESP_CORNER_LENGTH_MIN = 1;
	public static final int ESP_CORNER_LENGTH_MAX = 32;
	public static final int ESP_CORNER_LENGTH_DEFAULT = 8;
	private static final int[] ESP_CORNER_LENGTH_LEVELS = {1, 2, 4, 6, 8, 12, 16, 24, 32};
	private static final int ENTITY_ESP_SCAN_INTERVAL_DEFAULT = 0;
	private static final int BLOCK_ESP_SCAN_INTERVAL_DEFAULT = 10;
	private static final int ENTITY_ESP_MAX_TARGETS_DEFAULT = 0;
	private static final int BLOCK_ESP_MAX_TARGETS_DEFAULT = 128;
	private static final int[] ENTITY_ESP_SCAN_INTERVAL_LEVELS = {0, 1, 5, 10, 20, 40, 100};
	private static final int[] BLOCK_ESP_SCAN_INTERVAL_LEVELS = {1, 5, 10, 20, 40, 100};
	private static final int[] ENTITY_ESP_MAX_TARGET_LEVELS = {0, 16, 32, 64, 128, 256, 512};
	private static final int[] BLOCK_ESP_MAX_TARGET_LEVELS = {16, 32, 64, 128, 256, 512};
	private static final int[] ENTITY_ESP_RANGE_LEVELS = {16, 32, 64};
	private static final int[] BLOCK_ESP_RANGE_LEVELS = {8, 12, 16, 24};
	private static final int[] ESP_COLORS = {
		0xFF55FFFF, 0xFFFFFF55, 0xFF55FF55, 0xFFFF5555, 0xFFFF55FF, 0xFFFFFFFF, 0xFFFFA500
	};
	private static final float[] AUTO_ATTACK_RANGE_LEVELS = {3.0F, 4.0F, 5.0F, 6.0F, 8.0F};
	private static final int[] AUTO_ATTACK_CPS_LEVELS = {2, 4, 6, 8, 12, 16, 20};
	private static final int[] AUTO_EAT_FOOD_LEVELS = {8, 12, 16, 18, 20};
	private static final int[] AUTO_TOTEM_HEALTH_LEVELS = {4, 8, 12, 16, 20};
	private static final float[] HITBOX_SCALE_LEVELS = {0.5F, 0.75F, 1.0F, 1.25F, 1.5F, 2.0F};
	private static final int[] AUTO_CRAFT_INTERVAL_LEVELS = {5, 10, 20, 40, 60};
	private static final int[] ANTI_AFK_INTERVAL_LEVELS = {20, 100, 200, 400, 1000};
	private static final int[] AUTO_RESPAWN_INTERVAL_LEVELS = {1, 5, 10, 20, 40, 100};
	private static final float[] AIM_ASSIST_RANGE_LEVELS = {3.0F, 4.0F, 6.0F, 8.0F, 12.0F};
	private static final float[] AIM_ASSIST_STRENGTH_LEVELS = {0.02F, 0.04F, 0.07F, 0.12F, 0.18F};
	private static final float[] AIM_ASSIST_FOV_LEVELS = {30.0F, 60.0F, 90.0F, 120.0F, 150.0F, 180.0F};
	private static final float[] AIM_ASSIST_MAX_STEP_LEVELS = {1.0F, 2.0F, 4.0F, 6.0F, 8.0F};
	private static final float[] AIM_ASSIST_TARGET_MARGIN_LEVELS = {0.0F, 0.04F, 0.08F, 0.12F, 0.20F};
	private static final float[] FREECAM_SPRINT_LEVELS = {1.5F, 2.0F, 3.0F, 4.0F};
	private static final float[] FREECAM_TURN_SENSITIVITY_LEVELS = {0.05F, 0.10F, 0.15F, 0.20F, 0.30F};
	public static final int FREECAM_SPRINT_DEFAULT_INDEX = 1;
	public static final int FREECAM_TURN_SENSITIVITY_DEFAULT_INDEX = 2;
	public static final int FREECAM_SPEED_MIN = 1;
	public static final int FREECAM_SPEED_MAX = 40;
	public static final int FREECAM_SPEED_DEFAULT = 10;
	public static final int FREECAM_DISTANCE_MIN = 16;
	public static final int FREECAM_DISTANCE_MAX = 512;
	public static final int FREECAM_DISTANCE_DEFAULT = 128;
	public static final int HUD_BACKGROUND_OPACITY_MIN = 0;
	public static final int HUD_BACKGROUND_OPACITY_MAX = 100;
	public static final int HUD_BACKGROUND_OPACITY_DEFAULT = 50;
	public static final int HUD_MAX_LINES_MIN = 0;
	public static final int HUD_MAX_LINES_MAX = 64;
	public static final int COORDS_HUD_PADDING_MIN = 0;
	public static final int COORDS_HUD_PADDING_MAX = 20;
	public static final int COORDS_HUD_PADDING_DEFAULT = HudLayout.PADDING;
	public static final int HUD_LINE_SPACING_MIN = 0;
	public static final int HUD_LINE_SPACING_MAX = 10;
	public static final int HUD_LINE_SPACING_DEFAULT = 0;
	public static final int HUD_PADDING_MIN = 0;
	public static final int HUD_PADDING_MAX = 20;
	public static final int HUD_PADDING_DEFAULT = HudLayout.PADDING;
	private static final int[] HUD_MAX_LINE_LEVELS = {0, 5, 10, 15, 20, 30, 40, 64};
	private static final int[] HUD_PADDING_LEVELS = {0, 3, 6, 10, 16, 20};
	private static final int[] COORDS_HUD_PADDING_LEVELS = {0, 3, 6, 10, 16, 20};
	private static final int[] HUD_LINE_SPACING_LEVELS = {0, 1, 2, 3, 4, 6, 8, 10};

	private final Path path;
	private final int speedLevelCount;
	private int speedLevelIndex;
	private int reachLevelIndex;
	private int fastBreakLevelIndex;
	private int highJumpLevelIndex;
	private int stepHeightLevelIndex;
	private int autoClickCpsIndex;
	private int autoClickCpsValue;
	private int fakeLagTickLevelIndex;
	private int fakeLagTicksValue;
	private int entityEspRangeLevelIndex;
	private int entityEspRangeValue;
	private int blockEspRangeLevelIndex;
	private int blockEspRangeValue;
	private boolean entityEspThroughWalls;
	private boolean blockEspThroughWalls;
	private EspEntityGroup entityEspGroup;
	private EspBlockGroup blockEspGroup;
	private boolean entityEspShowNames;
	private boolean blockEspShowNames;
	private boolean entityEspShowDistance;
	private boolean blockEspShowDistance;
	private EspOutlineMode entityEspOutlineMode;
	private EspOutlineMode blockEspOutlineMode;
	private int entityEspOutlineThickness;
	private int blockEspOutlineThickness;
	private int entityEspOutlineOpacity;
	private int blockEspOutlineOpacity;
	private boolean entityEspTracers;
	private boolean blockEspTracers;
	private int entityEspTracerOpacity;
	private int blockEspTracerOpacity;
	private int entityEspDistanceDecimals;
	private int blockEspDistanceDecimals;
	private boolean entityEspFill;
	private boolean blockEspFill;
	private int entityEspFillOpacity;
	private int blockEspFillOpacity;
	private EspTextStyle entityEspTextStyle;
	private EspTextStyle blockEspTextStyle;
	private boolean entityEspTextShadow;
	private boolean blockEspTextShadow;
	private int entityEspTextOpacity;
	private int blockEspTextOpacity;
	private int entityEspTextBackgroundOpacity;
	private int blockEspTextBackgroundOpacity;
	private int entityEspTextBackgroundPadding;
	private int blockEspTextBackgroundPadding;
	private int entityEspCornerLength;
	private int blockEspCornerLength;
	private int entityEspScanInterval;
	private int blockEspScanInterval;
	private int entityEspMaxTargets;
	private int blockEspMaxTargets;
	private EspTargetPriority entityEspPriority;
	private EspTargetPriority blockEspPriority;
	private int entityEspColorIndex;
	private int blockEspColorIndex;
	private int entityEspCustomColor;
	private int blockEspCustomColor;
	private int autoAttackRangeLevelIndex;
	private int autoAttackCpsIndex;
	private int autoAttackCpsValue;
	private int autoEatFoodLevelIndex;
	private int autoEatFoodValue;
	private int autoTotemHealthLevelIndex;
	private int autoTotemHealthValue;
	private int hitboxHeightScaleLevelIndex;
	private int hitboxWidthScaleLevelIndex;
	private int autoCraftIntervalLevelIndex;
	private int autoCraftIntervalValue;
	private int antiAfkIntervalLevelIndex;
	private int antiAfkIntervalValue;
	private int autoRespawnIntervalLevelIndex;
	private int autoRespawnIntervalValue;
	private int autoGapHealthValue;
	private int autoGapCooldownValue;
	private int aimAssistRangeLevelIndex;
	private int aimAssistStrengthLevelIndex;
	private int aimAssistFovLevelIndex;
	private int aimAssistMaxStepLevelIndex;
	private int aimAssistTargetMarginLevelIndex;
	private int freecamSprintLevelIndex;
	private int freecamTurnSensitivityLevelIndex;
	private int freecamSpeedValue;
	private int freecamDistanceValue;
	private boolean freecamShowPlayer;
	private String autoCraftRecipe;
	private List<String> autoCraftRecipeHistory;
	private boolean hudEnabled;
	private boolean hudShowTitle;
	private boolean hudShowTitleCount;
	private boolean hudShowPanic;
	private boolean hudSortAlphabetically;
	private boolean hudSortDescending;
	private boolean hudTextShadow;
	private int hudMaxLines;
	private int hudPadding;
	private int hudLineSpacing;
	private boolean coordsHudEnabled;
	private boolean coordsHudShowDirection;
	private boolean coordsHudShowFps;
	private boolean coordsHudShowDimension;
	private boolean coordsHudShowBiome;
	private boolean coordsHudShowTime;
	private boolean coordsHudShowDay;
	private boolean coordsHudShowChunk;
	private boolean coordsHudShowBlockLight;
	private boolean coordsHudShowSkyLight;
	private int coordsHudDecimalPlaces;
	private boolean coordsHudTextShadow;
	private boolean coordsHudBackgroundEnabled;
	private int coordsHudBackgroundOpacity;
	private int coordsHudPadding;
	private int coordsHudLineSpacing;
	private boolean hudBackgroundEnabled;
	private int hudBackgroundOpacity;
	private int hudPositionIndex;
	private int coordsHudPositionIndex;
	private int coordsHudColorIndex;
	private String lastMenuPage;
	private List<String> favoriteFeatures;
	private List<String> xrayBlockIds;
	private boolean xrayClipboardJson;
	private List<String> entityEspEntityIds;
	private List<String> blockEspBlockIds;
	private Map<String, EspTargetOverride> entityEspTargetOverrides;
	private Map<String, EspTargetOverride> blockEspTargetOverrides;
	private long revision;

	public CheatConfig() {
		this(
				FabricLoader.getInstance().getConfigDir().resolve("shaderzen.json"),
				NativeCheatState.SPEED_LEVEL_COUNT
		);
	}

	CheatConfig(Path path, int speedLevelCount) {
		this(path, speedLevelCount, true);
	}

	private CheatConfig(Path path, int speedLevelCount, boolean loadConfig) {
		if (speedLevelCount <= 0) {
			throw new IllegalArgumentException("speedLevelCount must be positive");
		}
		this.path = path;
		this.speedLevelCount = speedLevelCount;
		resetDefaults();
		if (loadConfig) {
			load();
		}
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
		return autoClickCpsValue;
	}

	public int setAutoClickCps(int cps) {
		int newValue = clampValue(cps, AUTO_CLICK_CPS_MIN, AUTO_CLICK_CPS_MAX);
		if (newValue == autoClickCpsValue) {
			return autoClickCpsValue;
		}
		autoClickCpsValue = newValue;
		autoClickCpsIndex = closestLevelIndex(AUTO_CLICK_CPS_LEVELS, autoClickCpsValue);
		save();
		return autoClickCpsValue;
	}

	public int cycleAutoClickCps() {
		autoClickCpsIndex = (autoClickCpsIndex + 1) % AUTO_CLICK_CPS_LEVELS.length;
		autoClickCpsValue = AUTO_CLICK_CPS_LEVELS[autoClickCpsIndex];
		save();
		return autoClickCpsIndex;
	}

	public int fakeLagTicks() {
		return fakeLagTicksValue;
	}

	public int setFakeLagTicks(int ticks) {
		int newValue = clampValue(ticks, FAKE_LAG_TICKS_MIN, FAKE_LAG_TICKS_MAX);
		if (newValue == fakeLagTicksValue) {
			return fakeLagTicksValue;
		}
		fakeLagTicksValue = newValue;
		fakeLagTickLevelIndex = closestLevelIndex(FAKE_LAG_TICK_LEVELS, fakeLagTicksValue);
		save();
		return fakeLagTicksValue;
	}

	public int cycleFakeLagDelay() {
		fakeLagTickLevelIndex = (fakeLagTickLevelIndex + 1) % FAKE_LAG_TICK_LEVELS.length;
		fakeLagTicksValue = FAKE_LAG_TICK_LEVELS[fakeLagTickLevelIndex];
		save();
		return fakeLagTickLevelIndex;
	}

	public float entityEspRange() {
		return entityEspRangeValue;
	}

	public int setEntityEspRange(int range) {
		int newValue = clampValue(range, ESP_RANGE_MIN, ESP_RANGE_MAX);
		if (newValue == entityEspRangeValue) {
			return entityEspRangeValue;
		}
		entityEspRangeValue = newValue;
		entityEspRangeLevelIndex = closestLevelIndex(ENTITY_ESP_RANGE_LEVELS, entityEspRangeValue);
		save();
		return entityEspRangeValue;
	}

	public int blockEspRange() {
		return blockEspRangeValue;
	}

	public int setBlockEspRange(int range) {
		int newValue = clampValue(range, ESP_RANGE_MIN, ESP_RANGE_MAX);
		if (newValue == blockEspRangeValue) {
			return blockEspRangeValue;
		}
		blockEspRangeValue = newValue;
		blockEspRangeLevelIndex = closestLevelIndex(BLOCK_ESP_RANGE_LEVELS, blockEspRangeValue);
		save();
		return blockEspRangeValue;
	}

	public int entityEspScanInterval() {
		return entityEspScanInterval;
	}

	public int setEntityEspScanInterval(int ticks) {
		int newValue = clampValue(ticks, 0, ESP_SCAN_INTERVAL_MAX);
		if (newValue == entityEspScanInterval) {
			return entityEspScanInterval;
		}
		entityEspScanInterval = newValue;
		save();
		return entityEspScanInterval;
	}

	public int cycleEntityEspScanInterval() {
		return setEntityEspScanInterval(nextLevel(entityEspScanInterval, ENTITY_ESP_SCAN_INTERVAL_LEVELS));
	}

	public int blockEspScanInterval() {
		return blockEspScanInterval;
	}

	public int setBlockEspScanInterval(int ticks) {
		int newValue = clampValue(ticks, ESP_SCAN_INTERVAL_MIN, ESP_SCAN_INTERVAL_MAX);
		if (newValue == blockEspScanInterval) {
			return blockEspScanInterval;
		}
		blockEspScanInterval = newValue;
		save();
		return blockEspScanInterval;
	}

	public int cycleBlockEspScanInterval() {
		return setBlockEspScanInterval(nextLevel(blockEspScanInterval, BLOCK_ESP_SCAN_INTERVAL_LEVELS));
	}

	public int entityEspMaxTargets() {
		return entityEspMaxTargets;
	}

	public int setEntityEspMaxTargets(int maximum) {
		int newValue = clampValue(maximum, 0, ESP_MAX_TARGETS_MAX);
		if (newValue == entityEspMaxTargets) {
			return entityEspMaxTargets;
		}
		entityEspMaxTargets = newValue;
		save();
		return entityEspMaxTargets;
	}

	public int cycleEntityEspMaxTargets() {
		return setEntityEspMaxTargets(nextLevel(entityEspMaxTargets, ENTITY_ESP_MAX_TARGET_LEVELS));
	}

	public int blockEspMaxTargets() {
		return blockEspMaxTargets;
	}

	public int setBlockEspMaxTargets(int maximum) {
		int newValue = clampValue(maximum, ESP_MAX_TARGETS_MIN, ESP_MAX_TARGETS_MAX);
		if (newValue == blockEspMaxTargets) {
			return blockEspMaxTargets;
		}
		blockEspMaxTargets = newValue;
		save();
		return blockEspMaxTargets;
	}

	public int cycleBlockEspMaxTargets() {
		return setBlockEspMaxTargets(nextLevel(blockEspMaxTargets, BLOCK_ESP_MAX_TARGET_LEVELS));
	}

	public EspTargetPriority entityEspPriority() {
		return entityEspPriority;
	}

	public EspTargetPriority setEntityEspPriority(EspTargetPriority priority) {
		EspTargetPriority normalized = priority == null ? EspTargetPriority.NEAREST : priority;
		if (normalized == entityEspPriority) {
			return entityEspPriority;
		}
		entityEspPriority = normalized;
		save();
		return entityEspPriority;
	}

	public EspTargetPriority cycleEntityEspPriority() {
		return setEntityEspPriority(entityEspPriority.next());
	}

	public EspTargetPriority blockEspPriority() {
		return blockEspPriority;
	}

	public EspTargetPriority setBlockEspPriority(EspTargetPriority priority) {
		EspTargetPriority normalized = priority == null ? EspTargetPriority.NEAREST : priority;
		if (normalized == blockEspPriority) {
			return blockEspPriority;
		}
		blockEspPriority = normalized;
		save();
		return blockEspPriority;
	}

	public EspTargetPriority cycleBlockEspPriority() {
		return setBlockEspPriority(blockEspPriority.next());
	}

	public boolean entityEspThroughWalls() {
		return entityEspThroughWalls;
	}

	public void toggleEntityEspThroughWalls() {
		entityEspThroughWalls = !entityEspThroughWalls;
		save();
	}

	public boolean blockEspThroughWalls() {
		return blockEspThroughWalls;
	}

	public void toggleBlockEspThroughWalls() {
		blockEspThroughWalls = !blockEspThroughWalls;
		save();
	}

	public EspEntityGroup entityEspGroup() {
		return entityEspGroup;
	}

	public EspEntityGroup cycleEntityEspGroup() {
		entityEspGroup = entityEspGroup.next();
		save();
		return entityEspGroup;
	}

	public void setEntityEspGroup(EspEntityGroup group) {
		EspEntityGroup normalized = group == null ? EspEntityGroup.ALL : group;
		if (entityEspGroup == normalized) {
			return;
		}
		entityEspGroup = normalized;
		save();
	}

	public EspBlockGroup blockEspGroup() {
		return blockEspGroup;
	}

	public EspBlockGroup cycleBlockEspGroup() {
		blockEspGroup = blockEspGroup.next();
		save();
		return blockEspGroup;
	}

	public void setBlockEspGroup(EspBlockGroup group) {
		EspBlockGroup normalized = group == null ? EspBlockGroup.ALL : group;
		if (blockEspGroup == normalized) {
			return;
		}
		blockEspGroup = normalized;
		save();
	}

	public boolean entityEspShowNames() {
		return entityEspShowNames;
	}

	public void toggleEntityEspShowNames() {
		entityEspShowNames = !entityEspShowNames;
		save();
	}

	public boolean blockEspShowNames() {
		return blockEspShowNames;
	}

	public void toggleBlockEspShowNames() {
		blockEspShowNames = !blockEspShowNames;
		save();
	}

	public boolean entityEspShowDistance() {
		return entityEspShowDistance;
	}

	public void toggleEntityEspShowDistance() {
		entityEspShowDistance = !entityEspShowDistance;
		save();
	}

	public boolean blockEspShowDistance() {
		return blockEspShowDistance;
	}

	public void toggleBlockEspShowDistance() {
		blockEspShowDistance = !blockEspShowDistance;
		save();
	}

	public EspOutlineMode entityEspOutlineMode() {
		return entityEspOutlineMode;
	}

	public EspOutlineMode cycleEntityEspOutlineMode() {
		entityEspOutlineMode = entityEspOutlineMode.next();
		save();
		return entityEspOutlineMode;
	}

	public void setEntityEspOutlineMode(EspOutlineMode mode) {
		EspOutlineMode normalized = mode == null ? EspOutlineMode.FULL : mode;
		if (entityEspOutlineMode == normalized) {
			return;
		}
		entityEspOutlineMode = normalized;
		save();
	}

	public EspOutlineMode blockEspOutlineMode() {
		return blockEspOutlineMode;
	}

	public EspOutlineMode cycleBlockEspOutlineMode() {
		blockEspOutlineMode = blockEspOutlineMode.next();
		save();
		return blockEspOutlineMode;
	}

	public void setBlockEspOutlineMode(EspOutlineMode mode) {
		EspOutlineMode normalized = mode == null ? EspOutlineMode.FULL : mode;
		if (blockEspOutlineMode == normalized) {
			return;
		}
		blockEspOutlineMode = normalized;
		save();
	}

	public boolean entityEspFill() {
		return entityEspFill;
	}

	public void toggleEntityEspFill() {
		entityEspFill = !entityEspFill;
		save();
	}

	public boolean blockEspFill() {
		return blockEspFill;
	}

	public void toggleBlockEspFill() {
		blockEspFill = !blockEspFill;
		save();
	}

	public EspTextStyle entityEspTextStyle() {
		return entityEspTextStyle;
	}

	public EspTextStyle cycleEntityEspTextStyle() {
		entityEspTextStyle = entityEspTextStyle.next();
		save();
		return entityEspTextStyle;
	}

	public void setEntityEspTextStyle(EspTextStyle style) {
		EspTextStyle normalized = style == null ? EspTextStyle.TARGET : style;
		if (entityEspTextStyle == normalized) {
			return;
		}
		entityEspTextStyle = normalized;
		save();
	}

	public EspTextStyle blockEspTextStyle() {
		return blockEspTextStyle;
	}

	public EspTextStyle cycleBlockEspTextStyle() {
		blockEspTextStyle = blockEspTextStyle.next();
		save();
		return blockEspTextStyle;
	}

	public void setBlockEspTextStyle(EspTextStyle style) {
		EspTextStyle normalized = style == null ? EspTextStyle.TARGET : style;
		if (blockEspTextStyle == normalized) {
			return;
		}
		blockEspTextStyle = normalized;
		save();
	}

	public boolean entityEspTextShadow() {
		return entityEspTextShadow;
	}

	public void toggleEntityEspTextShadow() {
		entityEspTextShadow = !entityEspTextShadow;
		save();
	}

	public boolean blockEspTextShadow() {
		return blockEspTextShadow;
	}

	public void toggleBlockEspTextShadow() {
		blockEspTextShadow = !blockEspTextShadow;
		save();
	}

	public int entityEspTextBackgroundOpacity() {
		return entityEspTextBackgroundOpacity;
	}

	public int setEntityEspTextBackgroundOpacity(int opacity) {
		int newValue = clampValue(
				opacity,
				ESP_TEXT_BACKGROUND_OPACITY_MIN,
				ESP_TEXT_BACKGROUND_OPACITY_MAX
		);
		if (newValue == entityEspTextBackgroundOpacity) {
			return entityEspTextBackgroundOpacity;
		}
		entityEspTextBackgroundOpacity = newValue;
		save();
		return entityEspTextBackgroundOpacity;
	}

	public int blockEspTextBackgroundOpacity() {
		return blockEspTextBackgroundOpacity;
	}

	public int setBlockEspTextBackgroundOpacity(int opacity) {
		int newValue = clampValue(
				opacity,
				ESP_TEXT_BACKGROUND_OPACITY_MIN,
				ESP_TEXT_BACKGROUND_OPACITY_MAX
		);
		if (newValue == blockEspTextBackgroundOpacity) {
			return blockEspTextBackgroundOpacity;
		}
		blockEspTextBackgroundOpacity = newValue;
		save();
		return blockEspTextBackgroundOpacity;
	}

	public int entityEspTextOpacity() {
		return entityEspTextOpacity;
	}

	public int setEntityEspTextOpacity(int opacity) {
		int newValue = clampValue(opacity, ESP_TEXT_OPACITY_MIN, ESP_TEXT_OPACITY_MAX);
		if (newValue == entityEspTextOpacity) {
			return entityEspTextOpacity;
		}
		entityEspTextOpacity = newValue;
		save();
		return entityEspTextOpacity;
	}

	public int blockEspTextOpacity() {
		return blockEspTextOpacity;
	}

	public int setBlockEspTextOpacity(int opacity) {
		int newValue = clampValue(opacity, ESP_TEXT_OPACITY_MIN, ESP_TEXT_OPACITY_MAX);
		if (newValue == blockEspTextOpacity) {
			return blockEspTextOpacity;
		}
		blockEspTextOpacity = newValue;
		save();
		return blockEspTextOpacity;
	}

	public int entityEspTextBackgroundPadding() {
		return entityEspTextBackgroundPadding;
	}

	public int setEntityEspTextBackgroundPadding(int padding) {
		int newValue = clampValue(
				padding,
				ESP_TEXT_BACKGROUND_PADDING_MIN,
				ESP_TEXT_BACKGROUND_PADDING_MAX
		);
		if (newValue == entityEspTextBackgroundPadding) {
			return entityEspTextBackgroundPadding;
		}
		entityEspTextBackgroundPadding = newValue;
		save();
		return entityEspTextBackgroundPadding;
	}

	public int blockEspTextBackgroundPadding() {
		return blockEspTextBackgroundPadding;
	}

	public int setBlockEspTextBackgroundPadding(int padding) {
		int newValue = clampValue(
				padding,
				ESP_TEXT_BACKGROUND_PADDING_MIN,
				ESP_TEXT_BACKGROUND_PADDING_MAX
		);
		if (newValue == blockEspTextBackgroundPadding) {
			return blockEspTextBackgroundPadding;
		}
		blockEspTextBackgroundPadding = newValue;
		save();
		return blockEspTextBackgroundPadding;
	}

	public int entityEspCornerLength() {
		return entityEspCornerLength;
	}

	public int setEntityEspCornerLength(int length) {
		int newValue = clampValue(length, ESP_CORNER_LENGTH_MIN, ESP_CORNER_LENGTH_MAX);
		if (newValue == entityEspCornerLength) {
			return entityEspCornerLength;
		}
		entityEspCornerLength = newValue;
		save();
		return entityEspCornerLength;
	}

	public int cycleEntityEspCornerLength() {
		return setEntityEspCornerLength(nextLevel(entityEspCornerLength, ESP_CORNER_LENGTH_LEVELS));
	}

	public int blockEspCornerLength() {
		return blockEspCornerLength;
	}

	public int setBlockEspCornerLength(int length) {
		int newValue = clampValue(length, ESP_CORNER_LENGTH_MIN, ESP_CORNER_LENGTH_MAX);
		if (newValue == blockEspCornerLength) {
			return blockEspCornerLength;
		}
		blockEspCornerLength = newValue;
		save();
		return blockEspCornerLength;
	}

	public int cycleBlockEspCornerLength() {
		return setBlockEspCornerLength(nextLevel(blockEspCornerLength, ESP_CORNER_LENGTH_LEVELS));
	}

	public boolean entityEspTracers() {
		return entityEspTracers;
	}

	public void toggleEntityEspTracers() {
		entityEspTracers = !entityEspTracers;
		save();
	}

	public boolean blockEspTracers() {
		return blockEspTracers;
	}

	public void toggleBlockEspTracers() {
		blockEspTracers = !blockEspTracers;
		save();
	}

	public int entityEspTracerOpacity() {
		return entityEspTracerOpacity;
	}

	public int setEntityEspTracerOpacity(int opacity) {
		int newValue = clampValue(opacity, ESP_TRACER_OPACITY_MIN, ESP_TRACER_OPACITY_MAX);
		if (newValue == entityEspTracerOpacity) {
			return entityEspTracerOpacity;
		}
		entityEspTracerOpacity = newValue;
		save();
		return entityEspTracerOpacity;
	}

	public int blockEspTracerOpacity() {
		return blockEspTracerOpacity;
	}

	public int setBlockEspTracerOpacity(int opacity) {
		int newValue = clampValue(opacity, ESP_TRACER_OPACITY_MIN, ESP_TRACER_OPACITY_MAX);
		if (newValue == blockEspTracerOpacity) {
			return blockEspTracerOpacity;
		}
		blockEspTracerOpacity = newValue;
		save();
		return blockEspTracerOpacity;
	}

	public int entityEspOutlineThickness() {
		return entityEspOutlineThickness;
	}

	public int cycleEntityEspOutlineThickness() {
		entityEspOutlineThickness = entityEspOutlineThickness >= ESP_OUTLINE_THICKNESS_MAX
				? ESP_OUTLINE_THICKNESS_MIN
				: entityEspOutlineThickness + 1;
		save();
		return entityEspOutlineThickness;
	}

	public int blockEspOutlineThickness() {
		return blockEspOutlineThickness;
	}

	public int cycleBlockEspOutlineThickness() {
		blockEspOutlineThickness = blockEspOutlineThickness >= ESP_OUTLINE_THICKNESS_MAX
				? ESP_OUTLINE_THICKNESS_MIN
				: blockEspOutlineThickness + 1;
		save();
		return blockEspOutlineThickness;
	}

	public int entityEspOutlineOpacity() {
		return entityEspOutlineOpacity;
	}

	public int setEntityEspOutlineOpacity(int opacity) {
		int newValue = clampValue(opacity, ESP_OUTLINE_OPACITY_MIN, ESP_OUTLINE_OPACITY_MAX);
		if (newValue == entityEspOutlineOpacity) {
			return entityEspOutlineOpacity;
		}
		entityEspOutlineOpacity = newValue;
		save();
		return entityEspOutlineOpacity;
	}

	public int blockEspOutlineOpacity() {
		return blockEspOutlineOpacity;
	}

	public int setBlockEspOutlineOpacity(int opacity) {
		int newValue = clampValue(opacity, ESP_OUTLINE_OPACITY_MIN, ESP_OUTLINE_OPACITY_MAX);
		if (newValue == blockEspOutlineOpacity) {
			return blockEspOutlineOpacity;
		}
		blockEspOutlineOpacity = newValue;
		save();
		return blockEspOutlineOpacity;
	}

	public int entityEspDistanceDecimals() {
		return entityEspDistanceDecimals;
	}

	public int cycleEntityEspDistanceDecimals() {
		entityEspDistanceDecimals = (entityEspDistanceDecimals + 1) % (ESP_DISTANCE_DECIMALS_MAX + 1);
		save();
		return entityEspDistanceDecimals;
	}

	public int blockEspDistanceDecimals() {
		return blockEspDistanceDecimals;
	}

	public int cycleBlockEspDistanceDecimals() {
		blockEspDistanceDecimals = (blockEspDistanceDecimals + 1) % (ESP_DISTANCE_DECIMALS_MAX + 1);
		save();
		return blockEspDistanceDecimals;
	}

	public int entityEspFillOpacity() {
		return entityEspFillOpacity;
	}

	public int setEntityEspFillOpacity(int opacity) {
		int newValue = clampValue(opacity, ESP_FILL_OPACITY_MIN, ESP_FILL_OPACITY_MAX);
		if (newValue == entityEspFillOpacity) {
			return entityEspFillOpacity;
		}
		entityEspFillOpacity = newValue;
		save();
		return entityEspFillOpacity;
	}

	public int blockEspFillOpacity() {
		return blockEspFillOpacity;
	}

	public int setBlockEspFillOpacity(int opacity) {
		int newValue = clampValue(opacity, ESP_FILL_OPACITY_MIN, ESP_FILL_OPACITY_MAX);
		if (newValue == blockEspFillOpacity) {
			return blockEspFillOpacity;
		}
		blockEspFillOpacity = newValue;
		save();
		return blockEspFillOpacity;
	}

	public int entityEspColor() {
		return entityEspCustomColor < 0 ? ESP_COLORS[entityEspColorIndex] : 0xFF000000 | entityEspCustomColor;
	}

	public int cycleEntityEspColor() {
		entityEspCustomColor = -1;
		entityEspColorIndex = (entityEspColorIndex + 1) % ESP_COLORS.length;
		save();
		return entityEspColorIndex;
	}

	public void setEntityEspColor(int rgb) {
		entityEspCustomColor = validateRgb(rgb);
		save();
	}

	public int blockEspColor() {
		return blockEspCustomColor < 0 ? ESP_COLORS[blockEspColorIndex] : 0xFF000000 | blockEspCustomColor;
	}

	public int cycleBlockEspColor() {
		blockEspCustomColor = -1;
		blockEspColorIndex = (blockEspColorIndex + 1) % ESP_COLORS.length;
		save();
		return blockEspColorIndex;
	}

	public void setBlockEspColor(int rgb) {
		blockEspCustomColor = validateRgb(rgb);
		save();
	}

	public static int[] espPaletteColors() {
		return ESP_COLORS.clone();
	}

	public int entityEspPaletteIndex() {
		return entityEspCustomColor < 0 ? entityEspColorIndex : -1;
	}

	public int blockEspPaletteIndex() {
		return blockEspCustomColor < 0 ? blockEspColorIndex : -1;
	}

	public void setEntityEspPaletteIndex(int index) {
		entityEspColorIndex = clampIndex(index, ESP_COLORS.length);
		entityEspCustomColor = -1;
		save();
	}

	public void setBlockEspPaletteIndex(int index) {
		blockEspColorIndex = clampIndex(index, ESP_COLORS.length);
		blockEspCustomColor = -1;
		save();
	}

	public String lastMenuPage() {
		return lastMenuPage;
	}

	public void setLastMenuPage(String page) {
		if (page == null || page.isBlank() || page.length() > 32 || page.equals(lastMenuPage)) {
			return;
		}
		lastMenuPage = page;
		save();
	}

	public List<String> favoriteFeatures() {
		return List.copyOf(favoriteFeatures);
	}

	public boolean isFavoriteFeature(String feature) {
		try {
			return favoriteFeatures.contains(normalizeFeatureId(feature));
		} catch (IllegalArgumentException exception) {
			return false;
		}
	}

	public boolean toggleFavoriteFeature(String feature) {
		String normalized = normalizeFeatureId(feature);
		boolean favorite = !favoriteFeatures.contains(normalized);
		if (favorite) {
			favoriteFeatures.add(normalized);
		} else {
			favoriteFeatures.remove(normalized);
		}
		save();
		return favorite;
	}

	public static String normalizeFeatureId(String raw) {
		String feature = raw == null ? "" : raw.trim().toLowerCase(Locale.ROOT);
		if (!FEATURE_ID_PATTERN.matcher(feature).matches()) {
			throw new IllegalArgumentException("Invalid feature ID");
		}
		return feature;
	}

	public float autoAttackRange() {
		return AUTO_ATTACK_RANGE_LEVELS[autoAttackRangeLevelIndex];
	}

	public int cycleAutoAttackRange() {
		autoAttackRangeLevelIndex = (autoAttackRangeLevelIndex + 1) % AUTO_ATTACK_RANGE_LEVELS.length;
		save();
		return autoAttackRangeLevelIndex;
	}

	public int autoAttackCps() {
		return autoAttackCpsValue;
	}

	public int setAutoAttackCps(int cps) {
		int newValue = clampValue(cps, AUTO_ATTACK_CPS_MIN, AUTO_ATTACK_CPS_MAX);
		if (newValue == autoAttackCpsValue) {
			return autoAttackCpsValue;
		}
		autoAttackCpsValue = newValue;
		autoAttackCpsIndex = closestLevelIndex(AUTO_ATTACK_CPS_LEVELS, autoAttackCpsValue);
		save();
		return autoAttackCpsValue;
	}

	public int cycleAutoAttackCps() {
		autoAttackCpsIndex = (autoAttackCpsIndex + 1) % AUTO_ATTACK_CPS_LEVELS.length;
		autoAttackCpsValue = AUTO_ATTACK_CPS_LEVELS[autoAttackCpsIndex];
		save();
		return autoAttackCpsIndex;
	}

	public int autoEatFoodLevel() {
		return autoEatFoodValue;
	}

	public int setAutoEatFoodLevel(int foodLevel) {
		int newValue = clampValue(foodLevel, AUTO_EAT_FOOD_MIN, AUTO_EAT_FOOD_MAX);
		if (newValue == autoEatFoodValue) {
			return autoEatFoodValue;
		}
		autoEatFoodValue = newValue;
		autoEatFoodLevelIndex = closestLevelIndex(AUTO_EAT_FOOD_LEVELS, autoEatFoodValue);
		save();
		return autoEatFoodValue;
	}

	public int cycleAutoEatFoodLevel() {
		autoEatFoodLevelIndex = (autoEatFoodLevelIndex + 1) % AUTO_EAT_FOOD_LEVELS.length;
		autoEatFoodValue = AUTO_EAT_FOOD_LEVELS[autoEatFoodLevelIndex];
		save();
		return autoEatFoodLevelIndex;
	}

	public float autoTotemHealth() {
		return autoTotemHealthValue;
	}

	public int setAutoTotemHealth(int health) {
		int newValue = clampValue(health, AUTO_TOTEM_HEALTH_MIN, AUTO_TOTEM_HEALTH_MAX);
		if (newValue == autoTotemHealthValue) {
			return autoTotemHealthValue;
		}
		autoTotemHealthValue = newValue;
		autoTotemHealthLevelIndex = closestLevelIndex(AUTO_TOTEM_HEALTH_LEVELS, autoTotemHealthValue);
		save();
		return autoTotemHealthValue;
	}

	public int cycleAutoTotemHealth() {
		autoTotemHealthLevelIndex = (autoTotemHealthLevelIndex + 1) % AUTO_TOTEM_HEALTH_LEVELS.length;
		autoTotemHealthValue = AUTO_TOTEM_HEALTH_LEVELS[autoTotemHealthLevelIndex];
		save();
		return autoTotemHealthLevelIndex;
	}

	public float hitboxHeightScale() {
		return HITBOX_SCALE_LEVELS[hitboxHeightScaleLevelIndex];
	}

	public int cycleHitboxHeightScale() {
		hitboxHeightScaleLevelIndex = (hitboxHeightScaleLevelIndex + 1) % HITBOX_SCALE_LEVELS.length;
		save();
		return hitboxHeightScaleLevelIndex;
	}

	public float hitboxWidthScale() {
		return HITBOX_SCALE_LEVELS[hitboxWidthScaleLevelIndex];
	}

	public int cycleHitboxWidthScale() {
		hitboxWidthScaleLevelIndex = (hitboxWidthScaleLevelIndex + 1) % HITBOX_SCALE_LEVELS.length;
		save();
		return hitboxWidthScaleLevelIndex;
	}

	public int autoCraftIntervalTicks() {
		return autoCraftIntervalValue;
	}

	public int setAutoCraftIntervalTicks(int ticks) {
		int newValue = clampValue(ticks, AUTO_CRAFT_INTERVAL_MIN, AUTO_CRAFT_INTERVAL_MAX);
		if (newValue == autoCraftIntervalValue) {
			return autoCraftIntervalValue;
		}
		autoCraftIntervalValue = newValue;
		autoCraftIntervalLevelIndex = closestLevelIndex(AUTO_CRAFT_INTERVAL_LEVELS, autoCraftIntervalValue);
		save();
		return autoCraftIntervalValue;
	}

	public int cycleAutoCraftInterval() {
		autoCraftIntervalLevelIndex = (autoCraftIntervalLevelIndex + 1) % AUTO_CRAFT_INTERVAL_LEVELS.length;
		autoCraftIntervalValue = AUTO_CRAFT_INTERVAL_LEVELS[autoCraftIntervalLevelIndex];
		save();
		return autoCraftIntervalLevelIndex;
	}

	public int antiAfkIntervalTicks() {
		return antiAfkIntervalValue;
	}

	public int setAntiAfkIntervalTicks(int ticks) {
		int newValue = clampValue(ticks, ANTI_AFK_INTERVAL_MIN, ANTI_AFK_INTERVAL_MAX);
		if (newValue == antiAfkIntervalValue) {
			return antiAfkIntervalValue;
		}
		antiAfkIntervalValue = newValue;
		antiAfkIntervalLevelIndex = closestLevelIndex(ANTI_AFK_INTERVAL_LEVELS, antiAfkIntervalValue);
		save();
		return antiAfkIntervalValue;
	}

	public int cycleAntiAfkInterval() {
		antiAfkIntervalLevelIndex = (antiAfkIntervalLevelIndex + 1) % ANTI_AFK_INTERVAL_LEVELS.length;
		antiAfkIntervalValue = ANTI_AFK_INTERVAL_LEVELS[antiAfkIntervalLevelIndex];
		save();
		return antiAfkIntervalLevelIndex;
	}

	public int autoRespawnIntervalTicks() {
		return autoRespawnIntervalValue;
	}

	public int setAutoRespawnIntervalTicks(int ticks) {
		int newValue = clampValue(ticks, AUTO_RESPAWN_INTERVAL_MIN, AUTO_RESPAWN_INTERVAL_MAX);
		if (newValue == autoRespawnIntervalValue) {
			return autoRespawnIntervalValue;
		}
		autoRespawnIntervalValue = newValue;
		autoRespawnIntervalLevelIndex = closestLevelIndex(AUTO_RESPAWN_INTERVAL_LEVELS, autoRespawnIntervalValue);
		save();
		return autoRespawnIntervalValue;
	}

	public int cycleAutoRespawnInterval() {
		autoRespawnIntervalLevelIndex = (autoRespawnIntervalLevelIndex + 1) % AUTO_RESPAWN_INTERVAL_LEVELS.length;
		autoRespawnIntervalValue = AUTO_RESPAWN_INTERVAL_LEVELS[autoRespawnIntervalLevelIndex];
		save();
		return autoRespawnIntervalLevelIndex;
	}

	public int autoGapHealth() {
		return autoGapHealthValue;
	}

	public int setAutoGapHealth(int health) {
		int newValue = clampValue(health, AUTO_GAP_HEALTH_MIN, AUTO_GAP_HEALTH_MAX);
		if (newValue == autoGapHealthValue) {
			return autoGapHealthValue;
		}
		autoGapHealthValue = newValue;
		save();
		return autoGapHealthValue;
	}

	public int autoGapCooldownTicks() {
		return autoGapCooldownValue;
	}

	public int setAutoGapCooldownTicks(int ticks) {
		int newValue = clampValue(ticks, AUTO_GAP_COOLDOWN_MIN, AUTO_GAP_COOLDOWN_MAX);
		if (newValue == autoGapCooldownValue) {
			return autoGapCooldownValue;
		}
		autoGapCooldownValue = newValue;
		save();
		return autoGapCooldownValue;
	}

	public float aimAssistRange() {
		return AIM_ASSIST_RANGE_LEVELS[aimAssistRangeLevelIndex];
	}

	public int cycleAimAssistRange() {
		aimAssistRangeLevelIndex = (aimAssistRangeLevelIndex + 1) % AIM_ASSIST_RANGE_LEVELS.length;
		save();
		return aimAssistRangeLevelIndex;
	}

	public float aimAssistStrength() {
		return AIM_ASSIST_STRENGTH_LEVELS[aimAssistStrengthLevelIndex];
	}

	public int cycleAimAssistStrength() {
		aimAssistStrengthLevelIndex = (aimAssistStrengthLevelIndex + 1) % AIM_ASSIST_STRENGTH_LEVELS.length;
		save();
		return aimAssistStrengthLevelIndex;
	}

	public float aimAssistFov() {
		return AIM_ASSIST_FOV_LEVELS[aimAssistFovLevelIndex];
	}

	public int cycleAimAssistFov() {
		aimAssistFovLevelIndex = (aimAssistFovLevelIndex + 1) % AIM_ASSIST_FOV_LEVELS.length;
		save();
		return aimAssistFovLevelIndex;
	}

	public float aimAssistMaxStep() {
		return AIM_ASSIST_MAX_STEP_LEVELS[aimAssistMaxStepLevelIndex];
	}

	public int cycleAimAssistMaxStep() {
		aimAssistMaxStepLevelIndex = (aimAssistMaxStepLevelIndex + 1) % AIM_ASSIST_MAX_STEP_LEVELS.length;
		save();
		return aimAssistMaxStepLevelIndex;
	}

	public float aimAssistTargetMargin() {
		return AIM_ASSIST_TARGET_MARGIN_LEVELS[aimAssistTargetMarginLevelIndex];
	}

	public int cycleAimAssistTargetMargin() {
		aimAssistTargetMarginLevelIndex = (aimAssistTargetMarginLevelIndex + 1) % AIM_ASSIST_TARGET_MARGIN_LEVELS.length;
		save();
		return aimAssistTargetMarginLevelIndex;
	}

	public float freecamSprintMultiplier() {
		return FREECAM_SPRINT_LEVELS[freecamSprintLevelIndex];
	}

	public int cycleFreecamSprintMultiplier() {
		freecamSprintLevelIndex = (freecamSprintLevelIndex + 1) % FREECAM_SPRINT_LEVELS.length;
		save();
		return freecamSprintLevelIndex;
	}

	public float freecamTurnSensitivity() {
		return FREECAM_TURN_SENSITIVITY_LEVELS[freecamTurnSensitivityLevelIndex];
	}

	public int cycleFreecamTurnSensitivity() {
		freecamTurnSensitivityLevelIndex = (freecamTurnSensitivityLevelIndex + 1)
				% FREECAM_TURN_SENSITIVITY_LEVELS.length;
		save();
		return freecamTurnSensitivityLevelIndex;
	}

	public int freecamSpeed() {
		return freecamSpeedValue;
	}

	public int setFreecamSpeed(int speed) {
		int newValue = clampValue(speed, FREECAM_SPEED_MIN, FREECAM_SPEED_MAX);
		if (newValue == freecamSpeedValue) {
			return freecamSpeedValue;
		}
		freecamSpeedValue = newValue;
		save();
		return freecamSpeedValue;
	}

	public int freecamDistance() {
		return freecamDistanceValue;
	}

	public int setFreecamDistance(int distance) {
		int newValue = clampValue(distance, FREECAM_DISTANCE_MIN, FREECAM_DISTANCE_MAX);
		if (newValue == freecamDistanceValue) {
			return freecamDistanceValue;
		}
		freecamDistanceValue = newValue;
		save();
		return freecamDistanceValue;
	}

	public boolean freecamShowPlayer() {
		return freecamShowPlayer;
	}

	public boolean toggleFreecamShowPlayer() {
		freecamShowPlayer = !freecamShowPlayer;
		save();
		return freecamShowPlayer;
	}

	public boolean resetFreecamSettings() {
		if (freecamSprintLevelIndex == FREECAM_SPRINT_DEFAULT_INDEX
				&& freecamTurnSensitivityLevelIndex == FREECAM_TURN_SENSITIVITY_DEFAULT_INDEX
				&& freecamSpeedValue == FREECAM_SPEED_DEFAULT
				&& freecamDistanceValue == FREECAM_DISTANCE_DEFAULT
				&& freecamShowPlayer) {
			return false;
		}
		freecamSprintLevelIndex = FREECAM_SPRINT_DEFAULT_INDEX;
		freecamTurnSensitivityLevelIndex = FREECAM_TURN_SENSITIVITY_DEFAULT_INDEX;
		freecamSpeedValue = FREECAM_SPEED_DEFAULT;
		freecamDistanceValue = FREECAM_DISTANCE_DEFAULT;
		freecamShowPlayer = true;
		save();
		return true;
	}

	public String autoCraftRecipe() {
		return autoCraftRecipe;
	}

	public List<String> autoCraftRecipeHistory() {
		return List.copyOf(autoCraftRecipeHistory);
	}

	public void setAutoCraftRecipe(String recipe) {
		String normalized = normalizeIdentifier(recipe);
		autoCraftRecipe = normalized;
		rememberAutoCraftRecipe(normalized);
		save();
	}

	public boolean resetAutoCraftRecipe() {
		if (AUTO_CRAFT_RECIPE_DEFAULT.equals(autoCraftRecipe)) {
			return false;
		}
		autoCraftRecipe = AUTO_CRAFT_RECIPE_DEFAULT;
		rememberAutoCraftRecipe(autoCraftRecipe);
		save();
		return true;
	}

	public int clearAutoCraftRecipeHistory() {
		int removed = Math.max(0, autoCraftRecipeHistory.size() - 1);
		if (removed == 0) {
			return 0;
		}
		autoCraftRecipeHistory.clear();
		autoCraftRecipeHistory.add(autoCraftRecipe);
		save();
		return removed;
	}

	private void rememberAutoCraftRecipe(String recipe) {
		autoCraftRecipeHistory.remove(recipe);
		autoCraftRecipeHistory.addFirst(recipe);
		while (autoCraftRecipeHistory.size() > AUTO_CRAFT_RECIPE_HISTORY_LIMIT) {
			autoCraftRecipeHistory.removeLast();
		}
	}

	public boolean hudEnabled() {
		return hudEnabled;
	}

	public void toggleHud() {
		hudEnabled = !hudEnabled;
		save();
	}

	public boolean hudShowTitle() {
		return hudShowTitle;
	}

	public void toggleHudShowTitle() {
		hudShowTitle = !hudShowTitle;
		save();
	}

	public boolean hudShowTitleCount() {
		return hudShowTitleCount;
	}

	public void toggleHudShowTitleCount() {
		hudShowTitleCount = !hudShowTitleCount;
		save();
	}

	public boolean hudShowPanic() {
		return hudShowPanic;
	}

	public void toggleHudShowPanic() {
		hudShowPanic = !hudShowPanic;
		save();
	}

	public boolean hudSortAlphabetically() {
		return hudSortAlphabetically;
	}

	public void toggleHudSortAlphabetically() {
		hudSortAlphabetically = !hudSortAlphabetically;
		save();
	}

	public boolean hudSortDescending() {
		return hudSortDescending;
	}

	public void toggleHudSortDescending() {
		hudSortDescending = !hudSortDescending;
		save();
	}

	public boolean hudTextShadow() {
		return hudTextShadow;
	}

	public void toggleHudTextShadow() {
		hudTextShadow = !hudTextShadow;
		save();
	}

	public int hudMaxLines() {
		return hudMaxLines;
	}

	public int setHudMaxLines(int maxLines) {
		int newValue = clampValue(maxLines, HUD_MAX_LINES_MIN, HUD_MAX_LINES_MAX);
		if (newValue == hudMaxLines) {
			return hudMaxLines;
		}
		hudMaxLines = newValue;
		save();
		return hudMaxLines;
	}

	public int cycleHudMaxLines() {
		return setHudMaxLines(nextLevel(hudMaxLines, HUD_MAX_LINE_LEVELS));
	}

	public int hudPadding() {
		return hudPadding;
	}

	public int setHudPadding(int padding) {
		int newValue = clampValue(padding, HUD_PADDING_MIN, HUD_PADDING_MAX);
		if (newValue == hudPadding) {
			return hudPadding;
		}
		hudPadding = newValue;
		save();
		return hudPadding;
	}

	public int cycleHudPadding() {
		return setHudPadding(nextLevel(hudPadding, HUD_PADDING_LEVELS));
	}

	public int hudLineSpacing() {
		return hudLineSpacing;
	}

	public int setHudLineSpacing(int spacing) {
		int newValue = clampValue(spacing, HUD_LINE_SPACING_MIN, HUD_LINE_SPACING_MAX);
		if (newValue == hudLineSpacing) {
			return hudLineSpacing;
		}
		hudLineSpacing = newValue;
		save();
		return hudLineSpacing;
	}

	public int cycleHudLineSpacing() {
		return setHudLineSpacing(nextLevel(hudLineSpacing, HUD_LINE_SPACING_LEVELS));
	}

	public boolean coordsHudEnabled() {
		return coordsHudEnabled;
	}

	public void toggleCoordsHud() {
		coordsHudEnabled = !coordsHudEnabled;
		save();
	}

	public boolean coordsHudShowDirection() {
		return coordsHudShowDirection;
	}

	public void toggleCoordsHudShowDirection() {
		coordsHudShowDirection = !coordsHudShowDirection;
		save();
	}

	public boolean coordsHudShowFps() {
		return coordsHudShowFps;
	}

	public void toggleCoordsHudShowFps() {
		coordsHudShowFps = !coordsHudShowFps;
		save();
	}

	public boolean coordsHudShowDimension() {
		return coordsHudShowDimension;
	}

	public void toggleCoordsHudShowDimension() {
		coordsHudShowDimension = !coordsHudShowDimension;
		save();
	}

	public boolean coordsHudShowBiome() {
		return coordsHudShowBiome;
	}

	public void toggleCoordsHudShowBiome() {
		coordsHudShowBiome = !coordsHudShowBiome;
		save();
	}

	public boolean coordsHudShowTime() {
		return coordsHudShowTime;
	}

	public void toggleCoordsHudShowTime() {
		coordsHudShowTime = !coordsHudShowTime;
		save();
	}

	public boolean coordsHudShowDay() {
		return coordsHudShowDay;
	}

	public void toggleCoordsHudShowDay() {
		coordsHudShowDay = !coordsHudShowDay;
		save();
	}

	public boolean coordsHudShowChunk() {
		return coordsHudShowChunk;
	}

	public void toggleCoordsHudShowChunk() {
		coordsHudShowChunk = !coordsHudShowChunk;
		save();
	}

	public boolean coordsHudShowBlockLight() {
		return coordsHudShowBlockLight;
	}

	public void toggleCoordsHudShowBlockLight() {
		coordsHudShowBlockLight = !coordsHudShowBlockLight;
		save();
	}

	public boolean coordsHudShowSkyLight() {
		return coordsHudShowSkyLight;
	}

	public void toggleCoordsHudShowSkyLight() {
		coordsHudShowSkyLight = !coordsHudShowSkyLight;
		save();
	}

	public int coordsHudDecimalPlaces() {
		return coordsHudDecimalPlaces;
	}

	public int cycleCoordsHudDecimalPlaces() {
		coordsHudDecimalPlaces = (coordsHudDecimalPlaces + 1) % 4;
		save();
		return coordsHudDecimalPlaces;
	}

	public boolean coordsHudTextShadow() {
		return coordsHudTextShadow;
	}

	public void toggleCoordsHudTextShadow() {
		coordsHudTextShadow = !coordsHudTextShadow;
		save();
	}

	public boolean coordsHudBackgroundEnabled() {
		return coordsHudBackgroundEnabled;
	}

	public void toggleCoordsHudBackground() {
		coordsHudBackgroundEnabled = !coordsHudBackgroundEnabled;
		save();
	}

	public int coordsHudBackgroundOpacity() {
		return coordsHudBackgroundOpacity;
	}

	public int setCoordsHudBackgroundOpacity(int opacity) {
		int newValue = clampValue(opacity, HUD_BACKGROUND_OPACITY_MIN, HUD_BACKGROUND_OPACITY_MAX);
		if (newValue == coordsHudBackgroundOpacity) {
			return coordsHudBackgroundOpacity;
		}
		coordsHudBackgroundOpacity = newValue;
		save();
		return coordsHudBackgroundOpacity;
	}

	public int coordsHudPadding() {
		return coordsHudPadding;
	}

	public int setCoordsHudPadding(int padding) {
		int newValue = clampValue(padding, COORDS_HUD_PADDING_MIN, COORDS_HUD_PADDING_MAX);
		if (newValue == coordsHudPadding) {
			return coordsHudPadding;
		}
		coordsHudPadding = newValue;
		save();
		return coordsHudPadding;
	}

	public int cycleCoordsHudPadding() {
		return setCoordsHudPadding(nextLevel(coordsHudPadding, COORDS_HUD_PADDING_LEVELS));
	}

	public int coordsHudLineSpacing() {
		return coordsHudLineSpacing;
	}

	public int setCoordsHudLineSpacing(int spacing) {
		int newValue = clampValue(spacing, HUD_LINE_SPACING_MIN, HUD_LINE_SPACING_MAX);
		if (newValue == coordsHudLineSpacing) {
			return coordsHudLineSpacing;
		}
		coordsHudLineSpacing = newValue;
		save();
		return coordsHudLineSpacing;
	}

	public int cycleCoordsHudLineSpacing() {
		return setCoordsHudLineSpacing(nextLevel(coordsHudLineSpacing, HUD_LINE_SPACING_LEVELS));
	}

	public boolean hudBackgroundEnabled() {
		return hudBackgroundEnabled;
	}

	public void toggleHudBackground() {
		hudBackgroundEnabled = !hudBackgroundEnabled;
		save();
	}

	public int hudBackgroundOpacity() {
		return hudBackgroundOpacity;
	}

	public int setHudBackgroundOpacity(int opacity) {
		int newValue = clampValue(opacity, HUD_BACKGROUND_OPACITY_MIN, HUD_BACKGROUND_OPACITY_MAX);
		if (newValue == hudBackgroundOpacity) {
			return hudBackgroundOpacity;
		}
		hudBackgroundOpacity = newValue;
		save();
		return hudBackgroundOpacity;
	}

	public HudLayout.Corner hudPosition() {
		return HudLayout.Corner.values()[hudPositionIndex];
	}

	public int cycleHudPosition() {
		hudPositionIndex = (hudPositionIndex + 1) % HudLayout.Corner.values().length;
		save();
		return hudPositionIndex;
	}

	public HudLayout.Corner coordsHudPosition() {
		return HudLayout.Corner.values()[coordsHudPositionIndex];
	}

	public int cycleCoordsHudPosition() {
		coordsHudPositionIndex = (coordsHudPositionIndex + 1) % HudLayout.Corner.values().length;
		save();
		return coordsHudPositionIndex;
	}

	public int coordsHudColor() {
		return ESP_COLORS[coordsHudColorIndex];
	}

	public int coordsHudPaletteIndex() {
		return coordsHudColorIndex;
	}

	public void setCoordsHudPaletteIndex(int index) {
		coordsHudColorIndex = clampIndex(index, ESP_COLORS.length);
		save();
	}

	public int cycleCoordsHudColor() {
		coordsHudColorIndex = (coordsHudColorIndex + 1) % ESP_COLORS.length;
		save();
		return coordsHudColorIndex;
	}

	public boolean xrayClipboardJson() {
		return xrayClipboardJson;
	}

	public void toggleXrayClipboardJson() {
		xrayClipboardJson = !xrayClipboardJson;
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

	public List<String> entityEspEntityIds() {
		return entityEspEntityIds;
	}

	public void setEntityEspEntityIds(Collection<String> entityIds) {
		entityEspEntityIds = normalizeEspIds(entityIds);
		entityEspTargetOverrides = retainTargetOverrides(entityEspTargetOverrides, entityEspEntityIds);
		save();
	}

	public boolean addEntityEspEntity(String entityId) {
		String normalized = normalizeIdentifier(entityId);
		if (entityEspEntityIds.contains(normalized)) {
			return false;
		}
		List<String> updated = new ArrayList<>(entityEspEntityIds);
		updated.add(normalized);
		setEntityEspEntityIds(updated);
		return true;
	}

	public boolean removeEntityEspEntity(String entityId) {
		String normalized = normalizeIdentifier(entityId);
		if (!entityEspEntityIds.contains(normalized)) {
			return false;
		}
		List<String> updated = new ArrayList<>(entityEspEntityIds);
		updated.remove(normalized);
		setEntityEspEntityIds(updated);
		return true;
	}

	public List<String> blockEspBlockIds() {
		return blockEspBlockIds;
	}

	public void setBlockEspBlockIds(Collection<String> blockIds) {
		blockEspBlockIds = normalizeEspIds(blockIds);
		blockEspTargetOverrides = retainTargetOverrides(blockEspTargetOverrides, blockEspBlockIds);
		save();
	}

	public void setEspTargetLists(Collection<String> entityIds, Collection<String> blockIds) {
		List<String> normalizedEntities = normalizeEspIds(entityIds);
		List<String> normalizedBlocks = normalizeEspIds(blockIds);
		if (entityEspEntityIds.equals(normalizedEntities) && blockEspBlockIds.equals(normalizedBlocks)) {
			return;
		}
		entityEspEntityIds = normalizedEntities;
		blockEspBlockIds = normalizedBlocks;
		entityEspTargetOverrides = retainTargetOverrides(entityEspTargetOverrides, entityEspEntityIds);
		blockEspTargetOverrides = retainTargetOverrides(blockEspTargetOverrides, blockEspBlockIds);
		save();
	}

	public boolean addBlockEspBlock(String blockId) {
		String normalized = normalizeIdentifier(blockId);
		if (blockEspBlockIds.contains(normalized)) {
			return false;
		}
		List<String> updated = new ArrayList<>(blockEspBlockIds);
		updated.add(normalized);
		setBlockEspBlockIds(updated);
		return true;
	}

	public boolean removeBlockEspBlock(String blockId) {
		String normalized = normalizeIdentifier(blockId);
		if (!blockEspBlockIds.contains(normalized)) {
			return false;
		}
		List<String> updated = new ArrayList<>(blockEspBlockIds);
		updated.remove(normalized);
		setBlockEspBlockIds(updated);
		return true;
	}

	public EspTargetOverride entityEspTargetOverride(String entityId) {
		return entityEspTargetOverrides.get(normalizeIdentifier(entityId));
	}

	public EspTargetOverride blockEspTargetOverride(String blockId) {
		return blockEspTargetOverrides.get(normalizeIdentifier(blockId));
	}

	public void setEntityEspTargetOverride(String entityId, EspTargetOverride override) {
		String normalized = normalizeIdentifier(entityId);
		requireTargetSelected(entityEspEntityIds, normalized);
		Map<String, EspTargetOverride> updated = updatedTargetOverrides(
				entityEspTargetOverrides,
				normalized,
				override
		);
		if (updated != entityEspTargetOverrides) {
			entityEspTargetOverrides = updated;
			save();
		}
	}

	public void setBlockEspTargetOverride(String blockId, EspTargetOverride override) {
		String normalized = normalizeIdentifier(blockId);
		requireTargetSelected(blockEspBlockIds, normalized);
		Map<String, EspTargetOverride> updated = updatedTargetOverrides(
				blockEspTargetOverrides,
				normalized,
				override
		);
		if (updated != blockEspTargetOverrides) {
			blockEspTargetOverrides = updated;
			save();
		}
	}

	public int clearEntityEspTargetOverrides() {
		if (entityEspTargetOverrides.isEmpty()) {
			return 0;
		}
		int cleared = entityEspTargetOverrides.size();
		entityEspTargetOverrides = Map.of();
		save();
		return cleared;
	}

	public int clearBlockEspTargetOverrides() {
		if (blockEspTargetOverrides.isEmpty()) {
			return 0;
		}
		int cleared = blockEspTargetOverrides.size();
		blockEspTargetOverrides = Map.of();
		save();
		return cleared;
	}

	public int entityEspColorFor(Identifier entityId) {
		return targetColor(entityEspTargetOverrides, entityId, entityEspColor());
	}

	public int blockEspColorFor(Identifier blockId) {
		return targetColor(blockEspTargetOverrides, blockId, blockEspColor());
	}

	public float entityEspRangeFor(Identifier entityId) {
		return targetRange(entityEspTargetOverrides, entityId, entityEspRange());
	}

	public int blockEspRangeFor(Identifier blockId) {
		return (int) targetRange(blockEspTargetOverrides, blockId, blockEspRange());
	}

	public int blockEspScanRange() {
		int range = blockEspRangeValue;
		for (EspTargetOverride override : blockEspTargetOverrides.values()) {
			if (override.range() != null) {
				range = Math.max(range, override.range());
			}
		}
		return range;
	}

	public long revision() {
		return revision;
	}

	private void load() {
		Path backup = backupPath();
		if (Files.notExists(path) && Files.notExists(backup)) {
			return;
		}
		try {
			resetDefaults();
			apply(readJson(path));
		} catch (IOException | RuntimeException exception) {
			if (Files.exists(backup)) {
				try {
					resetDefaults();
					apply(readJson(backup));
					ShaderZen.LOGGER.warn("Konfiguration {} wurde aus Backup {} wiederhergestellt.", path, backup);
					return;
				} catch (IOException | RuntimeException backupException) {
					exception.addSuppressed(backupException);
				}
			}
			resetDefaults();
			ShaderZen.LOGGER.warn("Konfiguration {} konnte nicht gelesen werden; Standardwerte werden verwendet.", path, exception);
		}
	}

	private static JsonObject readJson(Path source) throws IOException {
		return JsonParser.parseString(Files.readString(source)).getAsJsonObject();
	}

	private void apply(JsonObject json) {
		speedLevelIndex = loadedIndex(json, "speedLevelIndex", defaultSpeedLevelIndex(), speedLevelCount);
		reachLevelIndex = loadedIndex(json, "reachLevelIndex", 1, REACH_LEVELS.length);
		fastBreakLevelIndex = loadedIndex(json, "fastBreakLevelIndex", 1, FAST_BREAK_LEVELS.length);
		highJumpLevelIndex = loadedIndex(json, "highJumpLevelIndex", 1, HIGH_JUMP_LEVELS.length);
		stepHeightLevelIndex = loadedIndex(json, "stepHeightLevelIndex", 1, STEP_HEIGHT_LEVELS.length);
		autoClickCpsIndex = loadedIndex(json, "autoClickCpsIndex", 1, AUTO_CLICK_CPS_LEVELS.length);
		fakeLagTickLevelIndex = loadedIndex(json, "fakeLagTickLevelIndex", 1, FAKE_LAG_TICK_LEVELS.length);
		autoClickCpsValue = loadedValue(
				json,
				"autoClickCps",
				AUTO_CLICK_CPS_LEVELS[autoClickCpsIndex],
				AUTO_CLICK_CPS_MIN,
				AUTO_CLICK_CPS_MAX
		);
		fakeLagTicksValue = loadedValue(
				json,
				"fakeLagTicks",
				FAKE_LAG_TICK_LEVELS[fakeLagTickLevelIndex],
				FAKE_LAG_TICKS_MIN,
				FAKE_LAG_TICKS_MAX
		);
		autoClickCpsIndex = closestLevelIndex(AUTO_CLICK_CPS_LEVELS, autoClickCpsValue);
		fakeLagTickLevelIndex = closestLevelIndex(FAKE_LAG_TICK_LEVELS, fakeLagTicksValue);
		entityEspRangeValue = loadedValue(json, "entityEspRange", ESP_RANGE_MAX, ESP_RANGE_MIN, ESP_RANGE_MAX);
		blockEspRangeValue = loadedValue(json, "blockEspRange", ESP_RANGE_MAX, ESP_RANGE_MIN, ESP_RANGE_MAX);
		entityEspRangeLevelIndex = closestLevelIndex(ENTITY_ESP_RANGE_LEVELS, entityEspRangeValue);
		blockEspRangeLevelIndex = closestLevelIndex(BLOCK_ESP_RANGE_LEVELS, blockEspRangeValue);
		entityEspThroughWalls = !json.has("entityEspThroughWalls")
				|| json.get("entityEspThroughWalls").getAsBoolean();
		blockEspThroughWalls = !json.has("blockEspThroughWalls")
				|| json.get("blockEspThroughWalls").getAsBoolean();
		if (json.has("entityEspGroup")) {
			entityEspGroup = EspEntityGroup.fromString(json.get("entityEspGroup").getAsString());
		}
		if (json.has("blockEspGroup")) {
			blockEspGroup = EspBlockGroup.fromString(json.get("blockEspGroup").getAsString());
		}
		entityEspShowNames = !json.has("entityEspShowNames") || json.get("entityEspShowNames").getAsBoolean();
		blockEspShowNames = !json.has("blockEspShowNames") || json.get("blockEspShowNames").getAsBoolean();
		entityEspShowDistance = !json.has("entityEspShowDistance")
				|| json.get("entityEspShowDistance").getAsBoolean();
		blockEspShowDistance = !json.has("blockEspShowDistance")
				|| json.get("blockEspShowDistance").getAsBoolean();
		if (json.has("entityEspOutlineMode")) {
			entityEspOutlineMode = EspOutlineMode.fromString(json.get("entityEspOutlineMode").getAsString());
		}
		if (json.has("blockEspOutlineMode")) {
			blockEspOutlineMode = EspOutlineMode.fromString(json.get("blockEspOutlineMode").getAsString());
		}
		entityEspFill = json.has("entityEspFill") && json.get("entityEspFill").getAsBoolean();
		blockEspFill = json.has("blockEspFill") && json.get("blockEspFill").getAsBoolean();
		entityEspTracers = json.has("entityEspTracers") && json.get("entityEspTracers").getAsBoolean();
		blockEspTracers = json.has("blockEspTracers") && json.get("blockEspTracers").getAsBoolean();
		entityEspTracerOpacity = loadedValue(
				json,
				"entityEspTracerOpacity",
				ESP_TRACER_OPACITY_DEFAULT,
				ESP_TRACER_OPACITY_MIN,
				ESP_TRACER_OPACITY_MAX
		);
		blockEspTracerOpacity = loadedValue(
				json,
				"blockEspTracerOpacity",
				ESP_TRACER_OPACITY_DEFAULT,
				ESP_TRACER_OPACITY_MIN,
				ESP_TRACER_OPACITY_MAX
		);
		entityEspOutlineThickness = loadedValue(
				json, "entityEspOutlineThickness", ESP_OUTLINE_THICKNESS_DEFAULT,
				ESP_OUTLINE_THICKNESS_MIN, ESP_OUTLINE_THICKNESS_MAX);
		blockEspOutlineThickness = loadedValue(
				json, "blockEspOutlineThickness", ESP_OUTLINE_THICKNESS_DEFAULT,
				ESP_OUTLINE_THICKNESS_MIN, ESP_OUTLINE_THICKNESS_MAX);
		entityEspOutlineOpacity = loadedValue(
				json,
				"entityEspOutlineOpacity",
				ESP_OUTLINE_OPACITY_DEFAULT,
				ESP_OUTLINE_OPACITY_MIN,
				ESP_OUTLINE_OPACITY_MAX
		);
		blockEspOutlineOpacity = loadedValue(
				json,
				"blockEspOutlineOpacity",
				ESP_OUTLINE_OPACITY_DEFAULT,
				ESP_OUTLINE_OPACITY_MIN,
				ESP_OUTLINE_OPACITY_MAX
		);
		entityEspDistanceDecimals = loadedValue(
				json, "entityEspDistanceDecimals", ESP_DISTANCE_DECIMALS_DEFAULT,
				ESP_DISTANCE_DECIMALS_MIN, ESP_DISTANCE_DECIMALS_MAX);
		blockEspDistanceDecimals = loadedValue(
				json, "blockEspDistanceDecimals", ESP_DISTANCE_DECIMALS_DEFAULT,
				ESP_DISTANCE_DECIMALS_MIN, ESP_DISTANCE_DECIMALS_MAX);
		entityEspFillOpacity = loadedValue(
				json, "entityEspFillOpacity", ESP_FILL_OPACITY_DEFAULT,
				ESP_FILL_OPACITY_MIN, ESP_FILL_OPACITY_MAX);
		blockEspFillOpacity = loadedValue(
				json, "blockEspFillOpacity", ESP_FILL_OPACITY_DEFAULT,
				ESP_FILL_OPACITY_MIN, ESP_FILL_OPACITY_MAX);
		if (json.has("entityEspTextStyle")) {
			entityEspTextStyle = EspTextStyle.fromString(json.get("entityEspTextStyle").getAsString());
		}
		if (json.has("blockEspTextStyle")) {
			blockEspTextStyle = EspTextStyle.fromString(json.get("blockEspTextStyle").getAsString());
		}
		entityEspTextShadow = !json.has("entityEspTextShadow") || json.get("entityEspTextShadow").getAsBoolean();
		blockEspTextShadow = !json.has("blockEspTextShadow") || json.get("blockEspTextShadow").getAsBoolean();
		entityEspTextOpacity = loadedValue(
				json,
				"entityEspTextOpacity",
				ESP_TEXT_OPACITY_DEFAULT,
				ESP_TEXT_OPACITY_MIN,
				ESP_TEXT_OPACITY_MAX
		);
		blockEspTextOpacity = loadedValue(
				json,
				"blockEspTextOpacity",
				ESP_TEXT_OPACITY_DEFAULT,
				ESP_TEXT_OPACITY_MIN,
				ESP_TEXT_OPACITY_MAX
		);
		entityEspTextBackgroundOpacity = loadedValue(
				json,
				"entityEspTextBackgroundOpacity",
				ESP_TEXT_BACKGROUND_OPACITY_DEFAULT,
				ESP_TEXT_BACKGROUND_OPACITY_MIN,
				ESP_TEXT_BACKGROUND_OPACITY_MAX
		);
		blockEspTextBackgroundOpacity = loadedValue(
				json,
				"blockEspTextBackgroundOpacity",
				ESP_TEXT_BACKGROUND_OPACITY_DEFAULT,
				ESP_TEXT_BACKGROUND_OPACITY_MIN,
				ESP_TEXT_BACKGROUND_OPACITY_MAX
		);
		entityEspTextBackgroundPadding = loadedValue(
				json,
				"entityEspTextBackgroundPadding",
				ESP_TEXT_BACKGROUND_PADDING_DEFAULT,
				ESP_TEXT_BACKGROUND_PADDING_MIN,
				ESP_TEXT_BACKGROUND_PADDING_MAX
		);
		blockEspTextBackgroundPadding = loadedValue(
				json,
				"blockEspTextBackgroundPadding",
				ESP_TEXT_BACKGROUND_PADDING_DEFAULT,
				ESP_TEXT_BACKGROUND_PADDING_MIN,
				ESP_TEXT_BACKGROUND_PADDING_MAX
		);
		entityEspCornerLength = loadedValue(
				json,
				"entityEspCornerLength",
				ESP_CORNER_LENGTH_DEFAULT,
				ESP_CORNER_LENGTH_MIN,
				ESP_CORNER_LENGTH_MAX
		);
		blockEspCornerLength = loadedValue(
				json,
				"blockEspCornerLength",
				ESP_CORNER_LENGTH_DEFAULT,
				ESP_CORNER_LENGTH_MIN,
				ESP_CORNER_LENGTH_MAX
		);
		entityEspScanInterval = loadedValue(
				json, "entityEspScanInterval", ENTITY_ESP_SCAN_INTERVAL_DEFAULT, 0, ESP_SCAN_INTERVAL_MAX);
		blockEspScanInterval = loadedValue(
				json, "blockEspScanInterval", BLOCK_ESP_SCAN_INTERVAL_DEFAULT,
				ESP_SCAN_INTERVAL_MIN, ESP_SCAN_INTERVAL_MAX);
		entityEspMaxTargets = loadedValue(
				json, "entityEspMaxTargets", ENTITY_ESP_MAX_TARGETS_DEFAULT, 0, ESP_MAX_TARGETS_MAX);
		blockEspMaxTargets = loadedValue(
				json, "blockEspMaxTargets", BLOCK_ESP_MAX_TARGETS_DEFAULT,
				ESP_MAX_TARGETS_MIN, ESP_MAX_TARGETS_MAX);
		if (json.has("entityEspPriority")) {
			entityEspPriority = EspTargetPriority.fromString(json.get("entityEspPriority").getAsString());
		}
		if (json.has("blockEspPriority")) {
			blockEspPriority = EspTargetPriority.fromString(json.get("blockEspPriority").getAsString());
		}
		entityEspColorIndex = loadedIndex(json, "entityEspColorIndex", 0, ESP_COLORS.length);
		blockEspColorIndex = loadedIndex(json, "blockEspColorIndex", 1, ESP_COLORS.length);
		entityEspCustomColor = loadedValue(json, "entityEspCustomColor", -1, -1, 0xFFFFFF);
		blockEspCustomColor = loadedValue(json, "blockEspCustomColor", -1, -1, 0xFFFFFF);
		autoAttackRangeLevelIndex = loadedIndex(json, "autoAttackRangeLevelIndex", 1, AUTO_ATTACK_RANGE_LEVELS.length);
		autoAttackCpsIndex = loadedIndex(json, "autoAttackCpsIndex", 3, AUTO_ATTACK_CPS_LEVELS.length);
		autoEatFoodLevelIndex = loadedIndex(json, "autoEatFoodLevelIndex", 2, AUTO_EAT_FOOD_LEVELS.length);
		autoTotemHealthLevelIndex = loadedIndex(json, "autoTotemHealthLevelIndex", 1, AUTO_TOTEM_HEALTH_LEVELS.length);
		int legacyHitboxScaleLevelIndex = loadedIndex(json, "hitboxScaleLevelIndex", 3, HITBOX_SCALE_LEVELS.length);
		hitboxHeightScaleLevelIndex = loadedIndex(
				json, "hitboxHeightScaleLevelIndex", legacyHitboxScaleLevelIndex, HITBOX_SCALE_LEVELS.length);
		hitboxWidthScaleLevelIndex = loadedIndex(
				json, "hitboxWidthScaleLevelIndex", hitboxHeightScaleLevelIndex, HITBOX_SCALE_LEVELS.length);
		autoCraftIntervalLevelIndex = loadedIndex(json, "autoCraftIntervalLevelIndex", 2, AUTO_CRAFT_INTERVAL_LEVELS.length);
		antiAfkIntervalLevelIndex = loadedIndex(json, "antiAfkIntervalLevelIndex", 2, ANTI_AFK_INTERVAL_LEVELS.length);
		autoRespawnIntervalLevelIndex = loadedIndex(
				json, "autoRespawnIntervalLevelIndex", 3, AUTO_RESPAWN_INTERVAL_LEVELS.length);
		aimAssistRangeLevelIndex = loadedIndex(json, "aimAssistRangeLevelIndex", 2, AIM_ASSIST_RANGE_LEVELS.length);
		aimAssistStrengthLevelIndex = loadedIndex(json, "aimAssistStrengthLevelIndex", 2, AIM_ASSIST_STRENGTH_LEVELS.length);
		aimAssistFovLevelIndex = loadedIndex(json, "aimAssistFovLevelIndex", 2, AIM_ASSIST_FOV_LEVELS.length);
		aimAssistMaxStepLevelIndex = loadedIndex(
				json, "aimAssistMaxStepLevelIndex", 2, AIM_ASSIST_MAX_STEP_LEVELS.length);
		aimAssistTargetMarginLevelIndex = loadedIndex(
				json, "aimAssistTargetMarginLevelIndex", 2, AIM_ASSIST_TARGET_MARGIN_LEVELS.length);
		freecamSprintLevelIndex = loadedIndex(
				json, "freecamSprintLevelIndex", FREECAM_SPRINT_DEFAULT_INDEX, FREECAM_SPRINT_LEVELS.length);
		freecamTurnSensitivityLevelIndex = loadedIndex(
				json,
				"freecamTurnSensitivityLevelIndex",
				FREECAM_TURN_SENSITIVITY_DEFAULT_INDEX,
				FREECAM_TURN_SENSITIVITY_LEVELS.length
		);
		freecamSpeedValue = loadedValue(
				json,
				"freecamSpeed",
				FREECAM_SPEED_DEFAULT,
				FREECAM_SPEED_MIN,
				FREECAM_SPEED_MAX
		);
		freecamDistanceValue = loadedValue(
				json,
				"freecamDistance",
				FREECAM_DISTANCE_DEFAULT,
				FREECAM_DISTANCE_MIN,
				FREECAM_DISTANCE_MAX
		);
		freecamShowPlayer = !json.has("freecamShowPlayer") || json.get("freecamShowPlayer").getAsBoolean();
		autoAttackCpsValue = loadedValue(
				json,
				"autoAttackCps",
				AUTO_ATTACK_CPS_LEVELS[autoAttackCpsIndex],
				AUTO_ATTACK_CPS_MIN,
				AUTO_ATTACK_CPS_MAX
		);
		autoEatFoodValue = loadedValue(
				json,
				"autoEatFoodLevel",
				AUTO_EAT_FOOD_LEVELS[autoEatFoodLevelIndex],
				AUTO_EAT_FOOD_MIN,
				AUTO_EAT_FOOD_MAX
		);
		autoTotemHealthValue = loadedValue(
				json,
				"autoTotemHealth",
				AUTO_TOTEM_HEALTH_LEVELS[autoTotemHealthLevelIndex],
				AUTO_TOTEM_HEALTH_MIN,
				AUTO_TOTEM_HEALTH_MAX
		);
		autoCraftIntervalValue = loadedValue(
				json,
				"autoCraftIntervalTicks",
				AUTO_CRAFT_INTERVAL_LEVELS[autoCraftIntervalLevelIndex],
				AUTO_CRAFT_INTERVAL_MIN,
				AUTO_CRAFT_INTERVAL_MAX
		);
		antiAfkIntervalValue = loadedValue(
				json,
				"antiAfkIntervalTicks",
				ANTI_AFK_INTERVAL_LEVELS[antiAfkIntervalLevelIndex],
				ANTI_AFK_INTERVAL_MIN,
				ANTI_AFK_INTERVAL_MAX
		);
		autoRespawnIntervalValue = loadedValue(
				json,
				"autoRespawnIntervalTicks",
				AUTO_RESPAWN_INTERVAL_LEVELS[autoRespawnIntervalLevelIndex],
				AUTO_RESPAWN_INTERVAL_MIN,
				AUTO_RESPAWN_INTERVAL_MAX
		);
		autoGapHealthValue = loadedValue(
				json,
				"autoGapHealth",
				8,
				AUTO_GAP_HEALTH_MIN,
				AUTO_GAP_HEALTH_MAX
		);
		autoGapCooldownValue = loadedValue(
				json,
				"autoGapCooldownTicks",
				AUTO_GAP_COOLDOWN_DEFAULT,
				AUTO_GAP_COOLDOWN_MIN,
				AUTO_GAP_COOLDOWN_MAX
		);
		autoAttackCpsIndex = closestLevelIndex(AUTO_ATTACK_CPS_LEVELS, autoAttackCpsValue);
		autoEatFoodLevelIndex = closestLevelIndex(AUTO_EAT_FOOD_LEVELS, autoEatFoodValue);
		autoTotemHealthLevelIndex = closestLevelIndex(AUTO_TOTEM_HEALTH_LEVELS, autoTotemHealthValue);
		autoCraftIntervalLevelIndex = closestLevelIndex(AUTO_CRAFT_INTERVAL_LEVELS, autoCraftIntervalValue);
		if (json.has("autoCraftRecipe")) {
			autoCraftRecipe = normalizeIdentifier(json.get("autoCraftRecipe").getAsString());
		}
		if (json.has("autoCraftRecipeHistory")) {
			autoCraftRecipeHistory = new ArrayList<>();
			for (String recipe : readIdentifiers(json, "autoCraftRecipeHistory")) {
				String normalized = normalizeIdentifier(recipe);
				if (!autoCraftRecipeHistory.contains(normalized)) {
					autoCraftRecipeHistory.add(normalized);
				}
			}
		}
		rememberAutoCraftRecipe(autoCraftRecipe);
		hudEnabled = !json.has("hudEnabled") || json.get("hudEnabled").getAsBoolean();
		hudShowTitle = !json.has("hudShowTitle") || json.get("hudShowTitle").getAsBoolean();
		hudShowTitleCount = json.has("hudShowTitleCount") && json.get("hudShowTitleCount").getAsBoolean();
		hudShowPanic = !json.has("hudShowPanic") || json.get("hudShowPanic").getAsBoolean();
		hudSortAlphabetically = json.has("hudSortAlphabetically")
				&& json.get("hudSortAlphabetically").getAsBoolean();
		hudSortDescending = json.has("hudSortDescending") && json.get("hudSortDescending").getAsBoolean();
		hudTextShadow = !json.has("hudTextShadow") || json.get("hudTextShadow").getAsBoolean();
		hudMaxLines = loadedValue(json, "hudMaxLines", 0, HUD_MAX_LINES_MIN, HUD_MAX_LINES_MAX);
		hudPadding = loadedValue(json, "hudPadding", HUD_PADDING_DEFAULT, HUD_PADDING_MIN, HUD_PADDING_MAX);
		hudLineSpacing = loadedValue(
				json,
				"hudLineSpacing",
				HUD_LINE_SPACING_DEFAULT,
				HUD_LINE_SPACING_MIN,
				HUD_LINE_SPACING_MAX
		);
		hudBackgroundEnabled = !json.has("hudBackgroundEnabled")
				|| json.get("hudBackgroundEnabled").getAsBoolean();
		hudBackgroundOpacity = loadedValue(
				json,
				"hudBackgroundOpacity",
				HUD_BACKGROUND_OPACITY_DEFAULT,
				HUD_BACKGROUND_OPACITY_MIN,
				HUD_BACKGROUND_OPACITY_MAX
		);
		coordsHudEnabled = json.has("coordsHudEnabled") && json.get("coordsHudEnabled").getAsBoolean();
		coordsHudShowDirection = !json.has("coordsHudShowDirection")
				|| json.get("coordsHudShowDirection").getAsBoolean();
		coordsHudShowFps = !json.has("coordsHudShowFps") || json.get("coordsHudShowFps").getAsBoolean();
		coordsHudShowDimension = !json.has("coordsHudShowDimension")
				|| json.get("coordsHudShowDimension").getAsBoolean();
		coordsHudShowBiome = json.has("coordsHudShowBiome") && json.get("coordsHudShowBiome").getAsBoolean();
		coordsHudShowTime = json.has("coordsHudShowTime") && json.get("coordsHudShowTime").getAsBoolean();
		coordsHudShowDay = json.has("coordsHudShowDay") && json.get("coordsHudShowDay").getAsBoolean();
		coordsHudShowChunk = json.has("coordsHudShowChunk") && json.get("coordsHudShowChunk").getAsBoolean();
		coordsHudShowBlockLight = json.has("coordsHudShowBlockLight")
				&& json.get("coordsHudShowBlockLight").getAsBoolean();
		coordsHudShowSkyLight = json.has("coordsHudShowSkyLight")
				&& json.get("coordsHudShowSkyLight").getAsBoolean();
		coordsHudDecimalPlaces = loadedValue(json, "coordsHudDecimalPlaces", 1, 0, 3);
		coordsHudTextShadow = !json.has("coordsHudTextShadow")
				|| json.get("coordsHudTextShadow").getAsBoolean();
		coordsHudBackgroundEnabled = json.has("coordsHudBackgroundEnabled")
				? json.get("coordsHudBackgroundEnabled").getAsBoolean()
				: hudBackgroundEnabled;
		coordsHudBackgroundOpacity = loadedValue(
				json,
				"coordsHudBackgroundOpacity",
				hudBackgroundOpacity,
				HUD_BACKGROUND_OPACITY_MIN,
				HUD_BACKGROUND_OPACITY_MAX
		);
		coordsHudPadding = loadedValue(
				json,
				"coordsHudPadding",
				COORDS_HUD_PADDING_DEFAULT,
				COORDS_HUD_PADDING_MIN,
				COORDS_HUD_PADDING_MAX
		);
		coordsHudLineSpacing = loadedValue(
				json,
				"coordsHudLineSpacing",
				HUD_LINE_SPACING_DEFAULT,
				HUD_LINE_SPACING_MIN,
				HUD_LINE_SPACING_MAX
		);
		hudPositionIndex = loadedIndex(json, "hudPosition", 0, HudLayout.Corner.values().length);
		coordsHudPositionIndex = loadedIndex(json, "coordsHudPosition", 1, HudLayout.Corner.values().length);
		coordsHudColorIndex = loadedIndex(json, "coordsHudColorIndex", 0, ESP_COLORS.length);
		if (json.has("favoriteFeatures")) {
			favoriteFeatures = new ArrayList<>();
			for (String feature : readIdentifiers(json, "favoriteFeatures")) {
				String normalized = normalizeFeatureId(feature);
				if (!favoriteFeatures.contains(normalized)) {
					favoriteFeatures.add(normalized);
				}
			}
		}
		if (json.has("lastMenuPage")) {
			String loadedPage = json.get("lastMenuPage").getAsString();
			if (loadedPage != null && !loadedPage.isBlank() && loadedPage.length() <= 32) {
				lastMenuPage = loadedPage;
			}
		}
		xrayClipboardJson = json.has("xrayClipboardJson") && json.get("xrayClipboardJson").getAsBoolean();
		if (json.has("xrayBlocks")) {
			List<String> identifiers = readIdentifiers(json, "xrayBlocks");
			if (!identifiers.isEmpty()) {
				xrayBlockIds = normalizeBlockIds(identifiers);
			}
		}
		if (json.has("entityEspEntities")) {
			entityEspEntityIds = normalizeEspIds(readIdentifiers(json, "entityEspEntities"));
		}
		if (json.has("blockEspBlocks")) {
			blockEspBlockIds = normalizeEspIds(readIdentifiers(json, "blockEspBlocks"));
		}
		entityEspTargetOverrides = readTargetOverrides(json, "entityEspTargetOverrides", entityEspEntityIds);
		blockEspTargetOverrides = readTargetOverrides(json, "blockEspTargetOverrides", blockEspBlockIds);
	}

	private void save() {
		revision++;
		writeConfig(buildJson());
	}

	private JsonObject buildJson() {
		JsonObject json = new JsonObject();
		json.addProperty("speedLevelIndex", speedLevelIndex);
		json.addProperty("reachLevelIndex", reachLevelIndex);
		json.addProperty("fastBreakLevelIndex", fastBreakLevelIndex);
		json.addProperty("highJumpLevelIndex", highJumpLevelIndex);
		json.addProperty("stepHeightLevelIndex", stepHeightLevelIndex);
		json.addProperty("autoClickCps", autoClickCpsValue);
		json.addProperty("autoClickCpsIndex", autoClickCpsIndex);
		json.addProperty("fakeLagTicks", fakeLagTicksValue);
		json.addProperty("fakeLagTickLevelIndex", fakeLagTickLevelIndex);
		json.addProperty("entityEspRange", entityEspRangeValue);
		json.addProperty("entityEspRangeLevelIndex", entityEspRangeLevelIndex);
		json.addProperty("blockEspRange", blockEspRangeValue);
		json.addProperty("blockEspRangeLevelIndex", blockEspRangeLevelIndex);
		json.addProperty("entityEspThroughWalls", entityEspThroughWalls);
		json.addProperty("blockEspThroughWalls", blockEspThroughWalls);
		json.addProperty("entityEspGroup", entityEspGroup.name());
		json.addProperty("blockEspGroup", blockEspGroup.name());
		json.addProperty("entityEspShowNames", entityEspShowNames);
		json.addProperty("blockEspShowNames", blockEspShowNames);
		json.addProperty("entityEspShowDistance", entityEspShowDistance);
		json.addProperty("blockEspShowDistance", blockEspShowDistance);
		json.addProperty("entityEspOutlineMode", entityEspOutlineMode.name());
		json.addProperty("blockEspOutlineMode", blockEspOutlineMode.name());
		json.addProperty("entityEspFill", entityEspFill);
		json.addProperty("blockEspFill", blockEspFill);
		json.addProperty("entityEspTracers", entityEspTracers);
		json.addProperty("blockEspTracers", blockEspTracers);
		json.addProperty("entityEspTracerOpacity", entityEspTracerOpacity);
		json.addProperty("blockEspTracerOpacity", blockEspTracerOpacity);
		json.addProperty("entityEspOutlineThickness", entityEspOutlineThickness);
		json.addProperty("blockEspOutlineThickness", blockEspOutlineThickness);
		json.addProperty("entityEspOutlineOpacity", entityEspOutlineOpacity);
		json.addProperty("blockEspOutlineOpacity", blockEspOutlineOpacity);
		json.addProperty("entityEspDistanceDecimals", entityEspDistanceDecimals);
		json.addProperty("blockEspDistanceDecimals", blockEspDistanceDecimals);
		json.addProperty("entityEspFillOpacity", entityEspFillOpacity);
		json.addProperty("blockEspFillOpacity", blockEspFillOpacity);
		json.addProperty("entityEspTextStyle", entityEspTextStyle.name());
		json.addProperty("blockEspTextStyle", blockEspTextStyle.name());
		json.addProperty("entityEspTextShadow", entityEspTextShadow);
		json.addProperty("blockEspTextShadow", blockEspTextShadow);
		json.addProperty("entityEspTextOpacity", entityEspTextOpacity);
		json.addProperty("blockEspTextOpacity", blockEspTextOpacity);
		json.addProperty("entityEspTextBackgroundOpacity", entityEspTextBackgroundOpacity);
		json.addProperty("blockEspTextBackgroundOpacity", blockEspTextBackgroundOpacity);
		json.addProperty("entityEspTextBackgroundPadding", entityEspTextBackgroundPadding);
		json.addProperty("blockEspTextBackgroundPadding", blockEspTextBackgroundPadding);
		json.addProperty("entityEspCornerLength", entityEspCornerLength);
		json.addProperty("blockEspCornerLength", blockEspCornerLength);
		json.addProperty("entityEspScanInterval", entityEspScanInterval);
		json.addProperty("blockEspScanInterval", blockEspScanInterval);
		json.addProperty("entityEspMaxTargets", entityEspMaxTargets);
		json.addProperty("blockEspMaxTargets", blockEspMaxTargets);
		json.addProperty("entityEspPriority", entityEspPriority.name());
		json.addProperty("blockEspPriority", blockEspPriority.name());
		json.addProperty("entityEspColorIndex", entityEspColorIndex);
		json.addProperty("blockEspColorIndex", blockEspColorIndex);
		json.addProperty("entityEspCustomColor", entityEspCustomColor);
		json.addProperty("blockEspCustomColor", blockEspCustomColor);
		json.addProperty("autoAttackRangeLevelIndex", autoAttackRangeLevelIndex);
		json.addProperty("autoAttackCps", autoAttackCpsValue);
		json.addProperty("autoAttackCpsIndex", autoAttackCpsIndex);
		json.addProperty("autoEatFoodLevel", autoEatFoodValue);
		json.addProperty("autoEatFoodLevelIndex", autoEatFoodLevelIndex);
		json.addProperty("autoTotemHealth", autoTotemHealthValue);
		json.addProperty("autoTotemHealthLevelIndex", autoTotemHealthLevelIndex);
		json.addProperty("hitboxHeightScaleLevelIndex", hitboxHeightScaleLevelIndex);
		json.addProperty("hitboxWidthScaleLevelIndex", hitboxWidthScaleLevelIndex);
		json.addProperty("autoCraftIntervalTicks", autoCraftIntervalValue);
		json.addProperty("autoCraftIntervalLevelIndex", autoCraftIntervalLevelIndex);
		json.addProperty("antiAfkIntervalTicks", antiAfkIntervalValue);
		json.addProperty("antiAfkIntervalLevelIndex", antiAfkIntervalLevelIndex);
		json.addProperty("autoRespawnIntervalTicks", autoRespawnIntervalValue);
		json.addProperty("autoRespawnIntervalLevelIndex", autoRespawnIntervalLevelIndex);
		json.addProperty("autoGapHealth", autoGapHealthValue);
		json.addProperty("autoGapCooldownTicks", autoGapCooldownValue);
		json.addProperty("aimAssistRangeLevelIndex", aimAssistRangeLevelIndex);
		json.addProperty("aimAssistStrengthLevelIndex", aimAssistStrengthLevelIndex);
		json.addProperty("aimAssistFovLevelIndex", aimAssistFovLevelIndex);
		json.addProperty("aimAssistMaxStepLevelIndex", aimAssistMaxStepLevelIndex);
		json.addProperty("aimAssistTargetMarginLevelIndex", aimAssistTargetMarginLevelIndex);
		json.addProperty("freecamSprintLevelIndex", freecamSprintLevelIndex);
		json.addProperty("freecamTurnSensitivityLevelIndex", freecamTurnSensitivityLevelIndex);
		json.addProperty("freecamSpeed", freecamSpeedValue);
		json.addProperty("freecamDistance", freecamDistanceValue);
		json.addProperty("freecamShowPlayer", freecamShowPlayer);
		json.addProperty("autoCraftRecipe", autoCraftRecipe);
		writeIdentifiers(json, "autoCraftRecipeHistory", autoCraftRecipeHistory);
		json.addProperty("hudEnabled", hudEnabled);
		json.addProperty("hudShowTitle", hudShowTitle);
		json.addProperty("hudShowTitleCount", hudShowTitleCount);
		json.addProperty("hudShowPanic", hudShowPanic);
		json.addProperty("hudSortAlphabetically", hudSortAlphabetically);
		json.addProperty("hudSortDescending", hudSortDescending);
		json.addProperty("hudTextShadow", hudTextShadow);
		json.addProperty("hudMaxLines", hudMaxLines);
		json.addProperty("hudPadding", hudPadding);
		json.addProperty("hudLineSpacing", hudLineSpacing);
		json.addProperty("coordsHudEnabled", coordsHudEnabled);
		json.addProperty("coordsHudShowDirection", coordsHudShowDirection);
		json.addProperty("coordsHudShowFps", coordsHudShowFps);
		json.addProperty("coordsHudShowDimension", coordsHudShowDimension);
		json.addProperty("coordsHudShowBiome", coordsHudShowBiome);
		json.addProperty("coordsHudShowTime", coordsHudShowTime);
		json.addProperty("coordsHudShowDay", coordsHudShowDay);
		json.addProperty("coordsHudShowChunk", coordsHudShowChunk);
		json.addProperty("coordsHudShowBlockLight", coordsHudShowBlockLight);
		json.addProperty("coordsHudShowSkyLight", coordsHudShowSkyLight);
		json.addProperty("coordsHudDecimalPlaces", coordsHudDecimalPlaces);
		json.addProperty("coordsHudTextShadow", coordsHudTextShadow);
		json.addProperty("coordsHudBackgroundEnabled", coordsHudBackgroundEnabled);
		json.addProperty("coordsHudBackgroundOpacity", coordsHudBackgroundOpacity);
		json.addProperty("coordsHudPadding", coordsHudPadding);
		json.addProperty("coordsHudLineSpacing", coordsHudLineSpacing);
		json.addProperty("hudBackgroundEnabled", hudBackgroundEnabled);
		json.addProperty("hudBackgroundOpacity", hudBackgroundOpacity);
		json.addProperty("hudPosition", hudPositionIndex);
		json.addProperty("coordsHudPosition", coordsHudPositionIndex);
		json.addProperty("coordsHudColorIndex", coordsHudColorIndex);
		json.addProperty("lastMenuPage", lastMenuPage);
		writeIdentifiers(json, "favoriteFeatures", favoriteFeatures);
		json.addProperty("xrayClipboardJson", xrayClipboardJson);
		writeIdentifiers(json, "xrayBlocks", xrayBlockIds);
		writeIdentifiers(json, "entityEspEntities", entityEspEntityIds);
		writeIdentifiers(json, "blockEspBlocks", blockEspBlockIds);
		json.add("entityEspTargetOverrides", writeTargetOverrides(entityEspTargetOverrides));
		json.add("blockEspTargetOverrides", writeTargetOverrides(blockEspTargetOverrides));
		return json;
	}

	public String exportJson() {
		return GSON.toJson(buildJson());
	}

	static boolean isValidProfileJson(String json, int speedLevelCount) {
		try {
			CheatConfig validator = new CheatConfig(null, speedLevelCount, false);
			validator.apply(JsonParser.parseString(json).getAsJsonObject());
			return true;
		} catch (RuntimeException exception) {
			return false;
		}
	}

	public boolean importJson(String json) {
		try {
			JsonObject parsed = JsonParser.parseString(json).getAsJsonObject();
			resetDefaults();
			apply(parsed);
			save();
			return true;
		} catch (RuntimeException exception) {
			load();
			return false;
		}
	}

	private void writeConfig(JsonObject json) {
		Path target = path.toAbsolutePath();
		Path temporary = null;
		try {
			Path parent = target.getParent();
			if (parent == null) {
				throw new IOException("Konfigurationspfad hat kein übergeordnetes Verzeichnis");
			}
			Files.createDirectories(parent);
			temporary = Files.createTempFile(parent, "shaderzen-", ".tmp");
			Files.writeString(temporary, GSON.toJson(json) + System.lineSeparator());
			backupValidConfig(target);
			moveIntoPlace(temporary, target);
			temporary = null;
		} catch (IOException | RuntimeException exception) {
			ShaderZen.LOGGER.warn("Konfiguration {} konnte nicht gespeichert werden.", path, exception);
		} finally {
			if (temporary != null) {
				try {
					Files.deleteIfExists(temporary);
				} catch (IOException exception) {
					ShaderZen.LOGGER.warn("Temporäre Konfiguration {} konnte nicht gelöscht werden.", temporary, exception);
				}
			}
		}
	}

	private Path backupPath() {
		return path.resolveSibling(path.getFileName() + ".bak");
	}

	private void backupValidConfig(Path target) {
		if (Files.notExists(target)) {
			return;
		}
		try {
			readJson(target);
			Files.copy(target, backupPath(), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException | RuntimeException exception) {
			ShaderZen.LOGGER.warn("Backup für ungültige Konfiguration {} wurde nicht aktualisiert.", target, exception);
		}
	}

	private static void moveIntoPlace(Path source, Path target) throws IOException {
		try {
			Files.move(
					source,
					target,
					StandardCopyOption.ATOMIC_MOVE,
					StandardCopyOption.REPLACE_EXISTING
			);
		} catch (AtomicMoveNotSupportedException exception) {
			Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
		}
	}

	private void resetDefaults() {
		speedLevelIndex = defaultSpeedLevelIndex();
		reachLevelIndex = 1;
		fastBreakLevelIndex = 1;
		highJumpLevelIndex = 1;
		stepHeightLevelIndex = 1;
		autoClickCpsIndex = 1;
		autoClickCpsValue = AUTO_CLICK_CPS_LEVELS[autoClickCpsIndex];
		fakeLagTickLevelIndex = 1;
		fakeLagTicksValue = FAKE_LAG_TICK_LEVELS[fakeLagTickLevelIndex];
		entityEspRangeValue = ESP_RANGE_MAX;
		entityEspRangeLevelIndex = closestLevelIndex(ENTITY_ESP_RANGE_LEVELS, entityEspRangeValue);
		blockEspRangeValue = ESP_RANGE_MAX;
		blockEspRangeLevelIndex = closestLevelIndex(BLOCK_ESP_RANGE_LEVELS, blockEspRangeValue);
		entityEspThroughWalls = true;
		blockEspThroughWalls = true;
		entityEspGroup = EspEntityGroup.ALL;
		blockEspGroup = EspBlockGroup.ALL;
		entityEspShowNames = true;
		blockEspShowNames = true;
		entityEspShowDistance = true;
		blockEspShowDistance = true;
		entityEspOutlineMode = EspOutlineMode.FULL;
		blockEspOutlineMode = EspOutlineMode.FULL;
		entityEspFill = false;
		blockEspFill = false;
		entityEspTracers = false;
		blockEspTracers = false;
		entityEspTracerOpacity = ESP_TRACER_OPACITY_DEFAULT;
		blockEspTracerOpacity = ESP_TRACER_OPACITY_DEFAULT;
		entityEspOutlineThickness = ESP_OUTLINE_THICKNESS_DEFAULT;
		blockEspOutlineThickness = ESP_OUTLINE_THICKNESS_DEFAULT;
		entityEspOutlineOpacity = ESP_OUTLINE_OPACITY_DEFAULT;
		blockEspOutlineOpacity = ESP_OUTLINE_OPACITY_DEFAULT;
		entityEspDistanceDecimals = ESP_DISTANCE_DECIMALS_DEFAULT;
		blockEspDistanceDecimals = ESP_DISTANCE_DECIMALS_DEFAULT;
		entityEspFillOpacity = ESP_FILL_OPACITY_DEFAULT;
		blockEspFillOpacity = ESP_FILL_OPACITY_DEFAULT;
		entityEspTextStyle = EspTextStyle.TARGET;
		blockEspTextStyle = EspTextStyle.TARGET;
		entityEspTextShadow = true;
		blockEspTextShadow = true;
		entityEspTextOpacity = ESP_TEXT_OPACITY_DEFAULT;
		blockEspTextOpacity = ESP_TEXT_OPACITY_DEFAULT;
		entityEspTextBackgroundOpacity = ESP_TEXT_BACKGROUND_OPACITY_DEFAULT;
		blockEspTextBackgroundOpacity = ESP_TEXT_BACKGROUND_OPACITY_DEFAULT;
		entityEspTextBackgroundPadding = ESP_TEXT_BACKGROUND_PADDING_DEFAULT;
		blockEspTextBackgroundPadding = ESP_TEXT_BACKGROUND_PADDING_DEFAULT;
		entityEspCornerLength = ESP_CORNER_LENGTH_DEFAULT;
		blockEspCornerLength = ESP_CORNER_LENGTH_DEFAULT;
		entityEspScanInterval = ENTITY_ESP_SCAN_INTERVAL_DEFAULT;
		blockEspScanInterval = BLOCK_ESP_SCAN_INTERVAL_DEFAULT;
		entityEspMaxTargets = ENTITY_ESP_MAX_TARGETS_DEFAULT;
		blockEspMaxTargets = BLOCK_ESP_MAX_TARGETS_DEFAULT;
		entityEspPriority = EspTargetPriority.NEAREST;
		blockEspPriority = EspTargetPriority.NEAREST;
		entityEspColorIndex = 0;
		blockEspColorIndex = 1;
		entityEspCustomColor = -1;
		blockEspCustomColor = -1;
		autoAttackRangeLevelIndex = 1;
		autoAttackCpsIndex = 3;
		autoAttackCpsValue = AUTO_ATTACK_CPS_LEVELS[autoAttackCpsIndex];
		autoEatFoodLevelIndex = 2;
		autoEatFoodValue = AUTO_EAT_FOOD_LEVELS[autoEatFoodLevelIndex];
		autoTotemHealthLevelIndex = 1;
		autoTotemHealthValue = AUTO_TOTEM_HEALTH_LEVELS[autoTotemHealthLevelIndex];
		hitboxHeightScaleLevelIndex = 3;
		hitboxWidthScaleLevelIndex = 3;
		autoCraftIntervalLevelIndex = 2;
		autoCraftIntervalValue = AUTO_CRAFT_INTERVAL_LEVELS[autoCraftIntervalLevelIndex];
		antiAfkIntervalLevelIndex = 2;
		antiAfkIntervalValue = ANTI_AFK_INTERVAL_LEVELS[antiAfkIntervalLevelIndex];
		autoRespawnIntervalLevelIndex = 3;
		autoRespawnIntervalValue = AUTO_RESPAWN_INTERVAL_LEVELS[autoRespawnIntervalLevelIndex];
		autoGapHealthValue = 8;
		autoGapCooldownValue = AUTO_GAP_COOLDOWN_DEFAULT;
		aimAssistRangeLevelIndex = 2;
		aimAssistStrengthLevelIndex = 2;
		aimAssistFovLevelIndex = 2;
		aimAssistMaxStepLevelIndex = 2;
		aimAssistTargetMarginLevelIndex = 2;
		freecamSprintLevelIndex = FREECAM_SPRINT_DEFAULT_INDEX;
		freecamTurnSensitivityLevelIndex = FREECAM_TURN_SENSITIVITY_DEFAULT_INDEX;
		freecamSpeedValue = FREECAM_SPEED_DEFAULT;
		freecamDistanceValue = FREECAM_DISTANCE_DEFAULT;
		freecamShowPlayer = true;
		autoCraftRecipe = AUTO_CRAFT_RECIPE_DEFAULT;
		autoCraftRecipeHistory = new ArrayList<>();
		autoCraftRecipeHistory.add(AUTO_CRAFT_RECIPE_DEFAULT);
		hudEnabled = true;
		hudShowTitle = true;
		hudShowTitleCount = false;
		hudShowPanic = true;
		hudSortAlphabetically = false;
		hudSortDescending = false;
		hudTextShadow = true;
		hudMaxLines = 0;
		hudPadding = HUD_PADDING_DEFAULT;
		hudLineSpacing = HUD_LINE_SPACING_DEFAULT;
		coordsHudEnabled = false;
		coordsHudShowDirection = true;
		coordsHudShowFps = true;
		coordsHudShowDimension = true;
		coordsHudShowBiome = false;
		coordsHudShowTime = false;
		coordsHudShowDay = false;
		coordsHudShowChunk = false;
		coordsHudShowBlockLight = false;
		coordsHudShowSkyLight = false;
		coordsHudDecimalPlaces = 1;
		coordsHudTextShadow = true;
		hudBackgroundEnabled = true;
		hudBackgroundOpacity = HUD_BACKGROUND_OPACITY_DEFAULT;
		coordsHudBackgroundEnabled = hudBackgroundEnabled;
		coordsHudBackgroundOpacity = hudBackgroundOpacity;
		coordsHudPadding = COORDS_HUD_PADDING_DEFAULT;
		coordsHudLineSpacing = HUD_LINE_SPACING_DEFAULT;
		hudPositionIndex = 0;
		coordsHudPositionIndex = 1;
		coordsHudColorIndex = 0;
		lastMenuPage = "features";
		favoriteFeatures = new ArrayList<>();
		xrayBlockIds = defaultXrayBlockIds();
		xrayClipboardJson = false;
		entityEspEntityIds = List.of();
		blockEspBlockIds = List.of();
		entityEspTargetOverrides = Map.of();
		blockEspTargetOverrides = Map.of();
	}

	private int defaultSpeedLevelIndex() {
		return Math.min(1, speedLevelCount - 1);
	}

	private static int loadedIndex(JsonObject json, String key, int defaultIndex, int length) {
		return json.has(key) ? clampIndex(json.get(key).getAsInt(), length) : defaultIndex;
	}

	private static int loadedValue(JsonObject json, String key, int defaultValue, int min, int max) {
		return json.has(key) ? clampValue(json.get(key).getAsInt(), min, max) : defaultValue;
	}

	private static int clampIndex(int index, int length) {
		return Math.max(0, Math.min(index, length - 1));
	}

	private static int clampValue(int value, int min, int max) {
		return Math.max(min, Math.min(value, max));
	}

	private static int validateRgb(int rgb) {
		if (rgb < 0 || rgb > 0xFFFFFF) {
			throw new IllegalArgumentException("RGB color must be between 0x000000 and 0xFFFFFF");
		}
		return rgb;
	}

	private static int nextLevel(int current, int[] levels) {
		for (int level : levels) {
			if (level > current) {
				return level;
			}
		}
		return levels[0];
	}

	private static int closestLevelIndex(int[] levels, int value) {
		int closest = 0;
		for (int index = 1; index < levels.length; index++) {
			if (Math.abs(levels[index] - value) < Math.abs(levels[closest] - value)) {
				closest = index;
			}
		}
		return closest;
	}

	private static List<String> readIdentifiers(JsonObject json, String key) {
		List<String> identifiers = new ArrayList<>();
		for (JsonElement element : json.getAsJsonArray(key)) {
			identifiers.add(element.getAsString());
		}
		return identifiers;
	}

	private static void writeIdentifiers(JsonObject json, String key, List<String> identifiers) {
		JsonArray array = new JsonArray();
		for (String identifier : identifiers) {
			array.add(identifier);
		}
		json.add(key, array);
	}

	private static void requireTargetSelected(Collection<String> selectedIds, String identifier) {
		if (!selectedIds.contains(identifier)) {
			throw new IllegalArgumentException("ESP target is not selected: " + identifier);
		}
	}

	private static Map<String, EspTargetOverride> retainTargetOverrides(
			Map<String, EspTargetOverride> overrides,
			Collection<String> selectedIds
	) {
		Map<String, EspTargetOverride> retained = new LinkedHashMap<>();
		for (Map.Entry<String, EspTargetOverride> entry : overrides.entrySet()) {
			if (selectedIds.contains(entry.getKey())) {
				retained.put(entry.getKey(), entry.getValue());
			}
		}
		return Map.copyOf(retained);
	}

	private static Map<String, EspTargetOverride> updatedTargetOverrides(
			Map<String, EspTargetOverride> current,
			String identifier,
			EspTargetOverride override
	) {
		EspTargetOverride normalized = override == null || override.isEmpty() ? null : override;
		if (Objects.equals(current.get(identifier), normalized)) {
			return current;
		}
		Map<String, EspTargetOverride> updated = new LinkedHashMap<>(current);
		if (normalized == null) {
			updated.remove(identifier);
		} else {
			updated.put(identifier, normalized);
		}
		return Map.copyOf(updated);
	}

	private static int targetColor(
			Map<String, EspTargetOverride> overrides,
			Identifier identifier,
			int fallback
	) {
		EspTargetOverride override = identifier == null ? null : overrides.get(identifier.toString());
		return override != null && override.color() != null
				? 0xFF000000 | override.color()
				: fallback;
	}

	private static float targetRange(
			Map<String, EspTargetOverride> overrides,
			Identifier identifier,
			float fallback
	) {
		EspTargetOverride override = identifier == null ? null : overrides.get(identifier.toString());
		return override != null && override.range() != null ? override.range() : fallback;
	}

	private static Map<String, EspTargetOverride> readTargetOverrides(
			JsonObject json,
			String key,
			Collection<String> selectedIds
	) {
		if (!json.has(key)) {
			return Map.of();
		}
		Map<String, EspTargetOverride> overrides = new LinkedHashMap<>();
		for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject(key).entrySet()) {
			String identifier = normalizeIdentifier(entry.getKey());
			if (!selectedIds.contains(identifier)) {
				continue;
			}
			JsonObject value = entry.getValue().getAsJsonObject();
			EspTargetOverride override = new EspTargetOverride(
					readNullableInt(value, "color"),
					readNullableInt(value, "range")
			);
			if (!override.isEmpty()) {
				overrides.put(identifier, override);
			}
		}
		return Map.copyOf(overrides);
	}

	private static Integer readNullableInt(JsonObject json, String key) {
		JsonElement value = json.get(key);
		return value == null || value.isJsonNull() ? null : value.getAsInt();
	}

	private static JsonObject writeTargetOverrides(Map<String, EspTargetOverride> overrides) {
		JsonObject json = new JsonObject();
		for (Map.Entry<String, EspTargetOverride> entry : overrides.entrySet()) {
			JsonObject value = new JsonObject();
			if (entry.getValue().color() != null) {
				value.addProperty("color", entry.getValue().color());
			}
			if (entry.getValue().range() != null) {
				value.addProperty("range", entry.getValue().range());
			}
			json.add(entry.getKey(), value);
		}
		return json;
	}

	private static List<String> normalizeEspIds(Collection<String> identifiers) {
		List<String> normalized = new ArrayList<>();
		for (String identifier : identifiers) {
			if (identifier != null && !identifier.isBlank()) {
				normalized.add(normalizeIdentifier(identifier));
			}
		}
		return List.copyOf(new LinkedHashSet<>(normalized));
	}

	private static List<String> normalizeBlockIds(Collection<String> blockIds) {
		List<String> identifiers = new ArrayList<>();
		for (String blockId : blockIds) {
			if (blockId != null && !blockId.isBlank()) {
				identifiers.add(normalizeIdentifier(blockId));
			}
		}
		if (identifiers.isEmpty()) {
			throw new IllegalArgumentException("At least one block ID is required");
		}
		return List.copyOf(new LinkedHashSet<>(identifiers));
	}

	static String normalizeIdentifier(String value) {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException("Identifier must not be empty");
		}
		try {
			return Identifier.parse(value.trim()).toString();
		} catch (RuntimeException exception) {
			throw new IllegalArgumentException("Invalid identifier", exception);
		}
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
