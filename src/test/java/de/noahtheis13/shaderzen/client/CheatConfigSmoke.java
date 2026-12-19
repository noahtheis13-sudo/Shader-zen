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
			require(config.hudEnabled(), "Default HUD state");
			require(config.xrayBlockIds().contains("minecraft:diamond_ore"), "Default XRay blocks");
			require(config.cycleSpeedLevel() == 2, "Cycle speed level");
			config.toggleHud();

			CheatConfig loaded = new CheatConfig(file, 4);
			require(loaded.speedLevelIndex() == 2, "Load speed level");
			require(!loaded.hudEnabled(), "Load HUD state");
			require(loaded.cycleSpeedLevel() == 3, "Cycle to maximum");
			require(loaded.cycleSpeedLevel() == 0, "Wrap to minimum");

			Files.writeString(file, "{\"speedLevelIndex\":2,\"hudEnabled\":false,\"xrayBlocks\":[\"diamond_ore\",\"minecraft:ancient_debris\",\"diamond_ore\"]}");
			CheatConfig custom = new CheatConfig(file, 4);
			List<String> expectedBlocks = List.of("minecraft:diamond_ore", "minecraft:ancient_debris");
			require(custom.xrayBlockIds().equals(expectedBlocks), "Normalize XRay blocks");
			custom.cycleSpeedLevel();
			CheatConfig reloaded = new CheatConfig(file, 4);
			require(reloaded.xrayBlockIds().equals(expectedBlocks), "Persist XRay blocks");

			Files.writeString(file, "{\"speedLevelIndex\":99,\"hudEnabled\":false}");
			CheatConfig clamped = new CheatConfig(file, 4);
			require(clamped.speedLevelIndex() == 3, "Clamp persisted speed level");
			require(!clamped.hudEnabled(), "Keep persisted HUD state");
			require(clamped.xrayBlockIds().contains("minecraft:diamond_ore"), "Default XRay blocks after missing list");

			Files.writeString(file, "not json");
			CheatConfig fallback = new CheatConfig(file, 4);
			require(fallback.speedLevelIndex() == 1, "Fallback speed level");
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
