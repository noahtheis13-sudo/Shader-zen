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
			requireDefaults(config);
			require(config.revision() == 0, "Initial config revision");
			require(config.cycleSpeedLevel() == 2, "Cycle speed level");
			require(config.cycleReachLevel() == 2, "Cycle reach level");
			require(config.cycleFastBreakLevel() == 2, "Cycle FastBreak level");
			require(config.cycleHighJumpLevel() == 2, "Cycle HighJump level");
			require(config.cycleStepHeight() == 2, "Cycle Step height");
			require(config.cycleAutoClickCps() == 2, "Cycle AutoClick CPS");
			require(config.cycleFakeLagDelay() == 2, "Cycle FakeLag delay");
			require(config.cycleEntityEspRange() == 2, "Cycle Entity ESP range");
			require(config.cycleBlockEspRange() == 2, "Cycle Block ESP range");
			config.toggleHud();
			require(Float.compare(config.reachMultiplier(), 1.75F) == 0, "Updated reach multiplier");
			require(Float.compare(config.fastBreakMultiplier(), 5.0F) == 0, "Updated FastBreak multiplier");
			require(Float.compare(config.highJumpMultiplier(), 2.0F) == 0, "Updated HighJump multiplier");
			require(Float.compare(config.stepHeightBlocks(), 3.0F) == 0, "Updated Step height");
			require(config.autoClickCps() == 12, "Updated AutoClick CPS");
			require(config.fakeLagTicks() == 20, "Updated FakeLag delay");
			require(Float.compare(config.entityEspRange(), 64.0F) == 0, "Updated Entity ESP range");
			require(config.blockEspRange() == 16, "Updated Block ESP range");
			require(config.revision() == 10, "Revision tracks every setting change");

			CheatConfig loaded = new CheatConfig(file, 4);
			require(loaded.speedLevelIndex() == 2, "Load speed level");
			require(Float.compare(loaded.reachMultiplier(), 1.75F) == 0, "Load reach level");
			require(Float.compare(loaded.fastBreakMultiplier(), 5.0F) == 0, "Load FastBreak level");
			require(Float.compare(loaded.highJumpMultiplier(), 2.0F) == 0, "Load HighJump level");
			require(Float.compare(loaded.stepHeightBlocks(), 3.0F) == 0, "Load Step height");
			require(loaded.autoClickCps() == 12, "Load AutoClick CPS");
			require(loaded.fakeLagTicks() == 20, "Load FakeLag delay");
			require(Float.compare(loaded.entityEspRange(), 64.0F) == 0, "Load Entity ESP range");
			require(loaded.blockEspRange() == 16, "Load Block ESP range");
			require(!loaded.hudEnabled(), "Load HUD state");
			require(loaded.cycleFastBreakLevel() == 0, "Wrap FastBreak level");
			require(Float.compare(loaded.fastBreakMultiplier(), 2.0F) == 0, "Minimum FastBreak multiplier");
			require(loaded.cycleHighJumpLevel() == 0, "Wrap HighJump level");
			require(Float.compare(loaded.highJumpMultiplier(), 1.25F) == 0, "Minimum HighJump multiplier");
			require(loaded.cycleStepHeight() == 3, "Cycle Step height to maximum");
			require(loaded.cycleStepHeight() == 0, "Wrap Step height");
			require(Float.compare(loaded.stepHeightBlocks(), 1.0F) == 0, "Minimum Step height");
			require(loaded.cycleFakeLagDelay() == 3, "Cycle FakeLag delay to maximum");
			require(loaded.fakeLagTicks() == 40, "Maximum FakeLag delay");
			require(loaded.cycleFakeLagDelay() == 0, "Wrap FakeLag delay");
			require(loaded.fakeLagTicks() == 5, "Minimum FakeLag delay");
			require(loaded.cycleEntityEspRange() == 0, "Wrap Entity ESP range");
			require(Float.compare(loaded.entityEspRange(), 16.0F) == 0, "Minimum Entity ESP range");
			require(loaded.cycleBlockEspRange() == 3, "Cycle Block ESP range to maximum");
			require(loaded.blockEspRange() == 24, "Maximum Block ESP range");
			require(loaded.cycleBlockEspRange() == 0, "Wrap Block ESP range");
			require(loaded.blockEspRange() == 8, "Minimum Block ESP range");

			Files.writeString(file, "{\"speedLevelIndex\":2,\"reachLevelIndex\":3,\"fastBreakLevelIndex\":2,\"highJumpLevelIndex\":2,\"stepHeightLevelIndex\":3,\"autoClickCpsIndex\":4,\"fakeLagTickLevelIndex\":3,\"entityEspRangeLevelIndex\":2,\"blockEspRangeLevelIndex\":3,\"hudEnabled\":false,\"xrayBlocks\":[\"diamond_ore\",\"minecraft:ancient_debris\",\"diamond_ore\"]}");
			CheatConfig custom = new CheatConfig(file, 4);
			List<String> expectedBlocks = List.of("minecraft:diamond_ore", "minecraft:ancient_debris");
			require(custom.xrayBlockIds().equals(expectedBlocks), "Normalize XRay blocks");
			long revision = custom.revision();
			custom.setXrayBlockIds(List.of(" diamond_ore ", "minecraft:ancient_debris", "diamond_ore"));
			require(custom.xrayBlockIds().equals(expectedBlocks), "Normalize menu XRay blocks");
			require(custom.revision() > revision, "Block list edit increments revision");
			boolean rejected = false;
			try {
				custom.setXrayBlockIds(List.of());
			} catch (IllegalArgumentException exception) {
				rejected = true;
			}
			require(rejected, "Reject empty block list");
			require(custom.xrayBlockIds().equals(expectedBlocks), "Rejected edit preserves block list");
			rejected = false;
			try {
				custom.setXrayBlockIds(List.of("not a valid id"));
			} catch (IllegalArgumentException exception) {
				rejected = true;
			}
			require(rejected, "Reject invalid block ID");
			require(custom.xrayBlockIds().equals(expectedBlocks), "Invalid edit preserves block list");
			custom.resetXrayBlockIds();
			require(custom.xrayBlockIds().contains("minecraft:coal_ore"), "Reset default block list");
			custom.setXrayBlockIds(expectedBlocks);
			CheatConfig reloaded = new CheatConfig(file, 4);
			require(reloaded.xrayBlockIds().equals(expectedBlocks), "Persist menu XRay blocks");
			require(Float.compare(reloaded.fastBreakMultiplier(), 5.0F) == 0, "Persist FastBreak level");
			require(Float.compare(reloaded.highJumpMultiplier(), 2.0F) == 0, "Persist HighJump level");
			require(Float.compare(reloaded.stepHeightBlocks(), 4.0F) == 0, "Persist Step height");
			require(reloaded.fakeLagTicks() == 40, "Persist FakeLag delay");
			require(Float.compare(reloaded.entityEspRange(), 64.0F) == 0, "Persist Entity ESP range");
			require(reloaded.blockEspRange() == 24, "Persist Block ESP range");

			Files.writeString(file, "{\"speedLevelIndex\":99,\"reachLevelIndex\":-99,\"fastBreakLevelIndex\":99,\"highJumpLevelIndex\":-99,\"stepHeightLevelIndex\":99,\"autoClickCpsIndex\":99,\"fakeLagTickLevelIndex\":-99,\"entityEspRangeLevelIndex\":99,\"blockEspRangeLevelIndex\":-99,\"hudEnabled\":false}");
			CheatConfig clamped = new CheatConfig(file, 4);
			require(clamped.speedLevelIndex() == 3, "Clamp persisted speed level");
			require(Float.compare(clamped.reachMultiplier(), 1.25F) == 0, "Clamp persisted reach level");
			require(Float.compare(clamped.fastBreakMultiplier(), 5.0F) == 0, "Clamp persisted FastBreak level");
			require(Float.compare(clamped.highJumpMultiplier(), 1.25F) == 0, "Clamp persisted HighJump level");
			require(Float.compare(clamped.stepHeightBlocks(), 4.0F) == 0, "Clamp persisted Step height");
			require(clamped.autoClickCps() == 20, "Clamp persisted AutoClick CPS");
			require(clamped.fakeLagTicks() == 5, "Clamp persisted FakeLag delay");
			require(Float.compare(clamped.entityEspRange(), 64.0F) == 0, "Clamp persisted Entity ESP range");
			require(clamped.blockEspRange() == 8, "Clamp persisted Block ESP range");
			require(!clamped.hudEnabled(), "Keep persisted HUD state");
			require(clamped.xrayBlockIds().contains("minecraft:diamond_ore"), "Default blocks after missing list");

			Files.writeString(file, "not json");
			requireDefaults(new CheatConfig(file, 4));
		} finally {
			Files.deleteIfExists(file);
			Files.deleteIfExists(directory);
		}
		System.out.println("Config smoke test passed.");
	}

	private static void requireDefaults(CheatConfig config) {
		require(config.speedLevelIndex() == 1, "Default speed level");
		require(Float.compare(config.reachMultiplier(), 1.5F) == 0, "Default reach level");
		require(Float.compare(config.fastBreakMultiplier(), 3.0F) == 0, "Default FastBreak level");
		require(Float.compare(config.highJumpMultiplier(), 1.5F) == 0, "Default HighJump level");
		require(Float.compare(config.stepHeightBlocks(), 2.0F) == 0, "Default Step height");
		require(config.autoClickCps() == 8, "Default AutoClick CPS");
		require(config.fakeLagTicks() == 10, "Default FakeLag delay");
		require(Float.compare(config.entityEspRange(), 32.0F) == 0, "Default Entity ESP range");
		require(config.blockEspRange() == 12, "Default Block ESP range");
		require(config.hudEnabled(), "Default HUD state");
		require(config.xrayBlockIds().contains("minecraft:diamond_ore"), "Default XRay blocks");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
