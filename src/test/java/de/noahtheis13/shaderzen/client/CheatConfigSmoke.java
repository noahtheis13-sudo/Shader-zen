package de.noahtheis13.shaderzen.client;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class CheatConfigSmoke {
	private CheatConfigSmoke() {
	}

	public static void main(String[] args) throws Exception {
		Path directory = Files.createTempDirectory("shaderzen-config-test-");
		Path file = directory.resolve("shaderzen.json");
		try {
			CheatConfig config = new CheatConfig(file, 4);
			require(config.speedLevelIndex() == 1, "Default speed level");
			require(Float.compare(config.reachMultiplier(), 1.5F) == 0, "Default reach level");
			require(config.autoClickCps() == 8, "Default AutoClick CPS");
			require(config.hudEnabled(), "Default HUD state");
			require(config.xrayBlockIds().contains("minecraft:diamond_ore"), "Default XRay blocks");
			require(config.cycleSpeedLevel() == 2, "Cycle speed level");
			require(config.cycleReachLevel() == 2, "Cycle reach level");
			require(Float.compare(config.reachMultiplier(), 1.75F) == 0, "Updated reach multiplier");
			require(config.cycleAutoClickCps() == 2, "Cycle AutoClick CPS");
			require(config.autoClickCps() == 12, "Updated AutoClick CPS");
			config.toggleHud();

			CheatConfig loaded = new CheatConfig(file, 4);
			require(loaded.speedLevelIndex() == 2, "Load speed level");
			require(Float.compare(loaded.reachMultiplier(), 1.75F) == 0, "Load reach level");
			require(loaded.autoClickCps() == 12, "Load AutoClick CPS");
			require(!loaded.hudEnabled(), "Load HUD state");
			require(loaded.cycleSpeedLevel() == 3, "Cycle to maximum speed");
			require(loaded.cycleSpeedLevel() == 0, "Wrap to minimum speed");
			require(loaded.cycleReachLevel() == 3, "Cycle to maximum reach");
			require(Float.compare(loaded.reachMultiplier(), 2.0F) == 0, "Maximum reach multiplier");
			require(loaded.cycleReachLevel() == 0, "Wrap to minimum reach");
			require(Float.compare(loaded.reachMultiplier(), 1.25F) == 0, "Minimum reach multiplier");
			require(loaded.cycleAutoClickCps() == 3, "Cycle AutoClick CPS to 16");
			require(loaded.cycleAutoClickCps() == 4, "Cycle AutoClick CPS to maximum");
			require(loaded.autoClickCps() == 20, "Maximum AutoClick CPS");
			require(loaded.cycleAutoClickCps() == 0, "Wrap AutoClick CPS");
			require(loaded.autoClickCps() == 4, "Minimum AutoClick CPS");

			Files.writeString(file, "{\"speedLevelIndex\":2,\"reachLevelIndex\":3,\"autoClickCpsIndex\":4,\"hudEnabled\":false,\"xrayBlocks\":[\"diamond_ore\",\"minecraft:ancient_debris\",\"diamond_ore\"]}");
			CheatConfig custom = new CheatConfig(file, 4);
			List<String> expectedBlocks = List.of("minecraft:diamond_ore", "minecraft:ancient_debris");
			require(custom.xrayBlockIds().equals(expectedBlocks), "Normalize XRay blocks");
			require(Float.compare(custom.reachMultiplier(), 2.0F) == 0, "Load custom reach level");
			require(custom.autoClickCps() == 20, "Load custom AutoClick CPS");
			custom.cycleSpeedLevel();
			custom.cycleReachLevel();
			custom.cycleAutoClickCps();
			CheatConfig reloaded = new CheatConfig(file, 4);
			require(reloaded.xrayBlockIds().equals(expectedBlocks), "Persist XRay blocks");
			require(Float.compare(reloaded.reachMultiplier(), 1.25F) == 0, "Persist reach level");
			require(reloaded.autoClickCps() == 4, "Persist AutoClick CPS");

			Files.writeString(file, "{\"speedLevelIndex\":99,\"reachLevelIndex\":-99,\"autoClickCpsIndex\":99,\"hudEnabled\":false}");
			CheatConfig clamped = new CheatConfig(file, 4);
			require(clamped.speedLevelIndex() == 3, "Clamp persisted speed level");
			require(Float.compare(clamped.reachMultiplier(), 1.25F) == 0, "Clamp persisted reach level");
			require(clamped.autoClickCps() == 20, "Clamp persisted AutoClick CPS");
			require(!clamped.hudEnabled(), "Keep persisted HUD state");
			require(clamped.xrayBlockIds().contains("minecraft:diamond_ore"), "Default XRay blocks after missing list");

			Files.writeString(file, "not json");
			CheatConfig fallback = new CheatConfig(file, 4);
			require(fallback.speedLevelIndex() == 1, "Fallback speed level");
			require(Float.compare(fallback.reachMultiplier(), 1.5F) == 0, "Fallback reach level");
			require(fallback.autoClickCps() == 8, "Fallback AutoClick CPS");
			require(fallback.hudEnabled(), "Fallback HUD state");
			require(fallback.xrayBlockIds().contains("minecraft:diamond_ore"), "Fallback XRay blocks");
		} finally {
			Files.deleteIfExists(file);
			Files.deleteIfExists(directory);
		}
		System.out.println("Config smoke test passed.");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
