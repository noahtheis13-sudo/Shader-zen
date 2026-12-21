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
			require(config.setEntityEspRange(512) == 512, "Set Entity ESP range");
			require(config.setBlockEspRange(256) == 256, "Set Block ESP range");
			config.toggleHud();
			require(Float.compare(config.reachMultiplier(), 1.75F) == 0, "Updated reach multiplier");
			require(Float.compare(config.fastBreakMultiplier(), 5.0F) == 0, "Updated FastBreak multiplier");
			require(Float.compare(config.highJumpMultiplier(), 2.0F) == 0, "Updated HighJump multiplier");
			require(Float.compare(config.stepHeightBlocks(), 3.0F) == 0, "Updated Step height");
			require(config.autoClickCps() == 12, "Updated AutoClick CPS");
			require(config.fakeLagTicks() == 20, "Updated FakeLag delay");
			require(Float.compare(config.entityEspRange(), 512.0F) == 0, "Updated Entity ESP range");
			require(config.blockEspRange() == 256, "Updated Block ESP range");
			require(config.revision() == 10, "Revision tracks every setting change");
			config.setEntityEspRange(512);
			config.setBlockEspRange(256);
			require(config.revision() == 10, "Unchanged ESP ranges do not save again");
			require(config.cycleAutoAttackRange() == 2, "Cycle AutoAttack range");
			require(config.cycleAutoAttackCps() == 4, "Cycle AutoAttack CPS");
			require(config.cycleAutoEatFoodLevel() == 3, "Cycle AutoEat threshold");
			require(config.cycleAutoTotemHealth() == 2, "Cycle AutoTotem threshold");
			require(config.cycleHitboxHeightScale() == 4, "Cycle hitbox height scale");
			require(config.cycleHitboxWidthScale() == 4, "Cycle hitbox width scale");
			require(config.cycleHitboxWidthScale() == 5, "Cycle hitbox width scale independently");
			require(config.cycleAutoCraftInterval() == 3, "Cycle AutoCraft interval");
			require(config.cycleAimAssistRange() == 3, "Cycle Aim Assist range");
			require(Float.compare(config.aimAssistRange(), 8.0F) == 0, "Updated Aim Assist range");
			require(config.cycleAimAssistStrength() == 3, "Cycle Aim Assist strength");
			require(Float.compare(config.aimAssistStrength(), 0.12F) == 0, "Updated Aim Assist strength");
			config.setAutoCraftRecipe(" stone_bricks ");
			require(config.revision() == 21, "Revision tracks automation settings");

			CheatConfig loaded = new CheatConfig(file, 4);
			require(loaded.speedLevelIndex() == 2, "Load speed level");
			require(Float.compare(loaded.reachMultiplier(), 1.75F) == 0, "Load reach level");
			require(Float.compare(loaded.fastBreakMultiplier(), 5.0F) == 0, "Load FastBreak level");
			require(Float.compare(loaded.highJumpMultiplier(), 2.0F) == 0, "Load HighJump level");
			require(Float.compare(loaded.stepHeightBlocks(), 3.0F) == 0, "Load Step height");
			require(loaded.autoClickCps() == 12, "Load AutoClick CPS");
			require(loaded.fakeLagTicks() == 20, "Load FakeLag delay");
			require(Float.compare(loaded.entityEspRange(), 512.0F) == 0, "Load Entity ESP range");
			require(loaded.blockEspRange() == 256, "Load Block ESP range");
			require(Float.compare(loaded.autoAttackRange(), 5.0F) == 0, "Load AutoAttack range");
			require(loaded.autoAttackCps() == 12, "Load AutoAttack CPS");
			require(loaded.autoEatFoodLevel() == 18, "Load AutoEat threshold");
			require(Float.compare(loaded.autoTotemHealth(), 12.0F) == 0, "Load AutoTotem threshold");
			require(Float.compare(loaded.hitboxHeightScale(), 1.5F) == 0, "Load hitbox height scale");
			require(Float.compare(loaded.hitboxWidthScale(), 2.0F) == 0, "Load independent hitbox width scale");
			require(loaded.autoCraftIntervalTicks() == 40, "Load AutoCraft interval");
			require(Float.compare(loaded.aimAssistRange(), 8.0F) == 0, "Load Aim Assist range");
			require(Float.compare(loaded.aimAssistStrength(), 0.12F) == 0, "Load Aim Assist strength");
			require(loaded.autoCraftRecipe().equals("minecraft:stone_bricks"), "Normalize AutoCraft recipe");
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
			require(loaded.setEntityEspRange(0) == 1, "Clamp Entity ESP range minimum");
			require(Float.compare(loaded.entityEspRange(), 1.0F) == 0, "Minimum Entity ESP range");
			require(loaded.setEntityEspRange(1001) == 1000, "Clamp Entity ESP range maximum");
			require(Float.compare(loaded.entityEspRange(), 1000.0F) == 0, "Maximum Entity ESP range");
			require(loaded.setBlockEspRange(1001) == 1000, "Clamp Block ESP range maximum");
			require(loaded.blockEspRange() == 1000, "Maximum Block ESP range");
			require(loaded.setBlockEspRange(0) == 1, "Clamp Block ESP range minimum");
			require(loaded.blockEspRange() == 1, "Minimum Block ESP range");
			require(loaded.cycleAimAssistRange() == 4, "Cycle Aim Assist range to maximum");
			require(Float.compare(loaded.aimAssistRange(), 12.0F) == 0, "Maximum Aim Assist range");
			require(loaded.cycleAimAssistRange() == 0, "Wrap Aim Assist range");
			require(Float.compare(loaded.aimAssistRange(), 3.0F) == 0, "Minimum Aim Assist range");
			require(loaded.cycleAimAssistStrength() == 4, "Cycle Aim Assist strength to maximum");
			require(Float.compare(loaded.aimAssistStrength(), 0.18F) == 0, "Maximum Aim Assist strength");
			require(loaded.cycleAimAssistStrength() == 0, "Wrap Aim Assist strength");
			require(Float.compare(loaded.aimAssistStrength(), 0.02F) == 0, "Minimum Aim Assist strength");

			Files.writeString(file, "{\"speedLevelIndex\":2,\"reachLevelIndex\":3,\"fastBreakLevelIndex\":2,\"highJumpLevelIndex\":2,\"stepHeightLevelIndex\":3,\"autoClickCpsIndex\":4,\"fakeLagTickLevelIndex\":3,\"entityEspRangeLevelIndex\":2,\"blockEspRangeLevelIndex\":3,\"autoAttackRangeLevelIndex\":4,\"autoAttackCpsIndex\":6,\"autoEatFoodLevelIndex\":4,\"autoTotemHealthLevelIndex\":3,\"hitboxScaleLevelIndex\":5,\"autoCraftIntervalLevelIndex\":4,\"aimAssistRangeLevelIndex\":4,\"aimAssistStrengthLevelIndex\":1,\"autoCraftRecipe\":\"stone_bricks\",\"hudEnabled\":false,\"xrayBlocks\":[\"diamond_ore\",\"minecraft:ancient_debris\",\"diamond_ore\"]}");
			CheatConfig custom = new CheatConfig(file, 4);
			List<String> expectedBlocks = List.of("minecraft:diamond_ore", "minecraft:ancient_debris");
			require(custom.xrayBlockIds().equals(expectedBlocks), "Normalize XRay blocks");
			require(Float.compare(custom.autoAttackRange(), 8.0F) == 0, "Custom AutoAttack range");
			require(custom.autoAttackCps() == 20, "Custom AutoAttack CPS");
			require(custom.autoEatFoodLevel() == 20, "Custom AutoEat threshold");
			require(Float.compare(custom.autoTotemHealth(), 16.0F) == 0, "Custom AutoTotem threshold");
			require(Float.compare(custom.hitboxHeightScale(), 2.0F) == 0, "Custom legacy hitbox height scale");
			require(Float.compare(custom.hitboxWidthScale(), 2.0F) == 0, "Legacy width follows legacy uniform scale");
			require(custom.autoCraftIntervalTicks() == 60, "Custom AutoCraft interval");
			require(Float.compare(custom.aimAssistRange(), 12.0F) == 0, "Custom Aim Assist range");
			require(Float.compare(custom.aimAssistStrength(), 0.04F) == 0, "Custom Aim Assist strength");
			require(custom.autoCraftRecipe().equals("minecraft:stone_bricks"), "Custom AutoCraft recipe");
			require(Float.compare(custom.entityEspRange(), 1000.0F) == 0, "Legacy Entity ESP config migrates to 1000");
			require(custom.blockEspRange() == 1000, "Legacy Block ESP config migrates to 1000");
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
			rejected = false;
			try {
				custom.setAutoCraftRecipe("not a valid recipe");
			} catch (IllegalArgumentException exception) {
				rejected = true;
			}
			require(rejected, "Reject invalid AutoCraft recipe");
			require(custom.autoCraftRecipe().equals("minecraft:stone_bricks"), "Invalid recipe preserves previous value");
			custom.resetXrayBlockIds();
			require(custom.xrayBlockIds().contains("minecraft:coal_ore"), "Reset default block list");
			custom.setXrayBlockIds(expectedBlocks);
			CheatConfig reloaded = new CheatConfig(file, 4);
			require(reloaded.xrayBlockIds().equals(expectedBlocks), "Persist menu XRay blocks");
			require(Float.compare(reloaded.fastBreakMultiplier(), 5.0F) == 0, "Persist FastBreak level");
			require(Float.compare(reloaded.highJumpMultiplier(), 2.0F) == 0, "Persist HighJump level");
			require(Float.compare(reloaded.stepHeightBlocks(), 4.0F) == 0, "Persist Step height");
			require(reloaded.fakeLagTicks() == 40, "Persist FakeLag delay");
			require(Float.compare(reloaded.entityEspRange(), 1000.0F) == 0, "Persist Entity ESP range");
			require(reloaded.blockEspRange() == 1000, "Persist Block ESP range");
			require(Float.compare(reloaded.autoAttackRange(), 8.0F) == 0, "Persist AutoAttack range");
			require(reloaded.autoAttackCps() == 20, "Persist AutoAttack CPS");
			require(reloaded.autoEatFoodLevel() == 20, "Persist AutoEat threshold");
			require(Float.compare(reloaded.autoTotemHealth(), 16.0F) == 0, "Persist AutoTotem threshold");
			require(Float.compare(reloaded.hitboxHeightScale(), 2.0F) == 0, "Persist hitbox height scale");
			require(Float.compare(reloaded.hitboxWidthScale(), 2.0F) == 0, "Persist hitbox width scale");
			require(reloaded.autoCraftIntervalTicks() == 60, "Persist AutoCraft interval");
			require(Float.compare(reloaded.aimAssistRange(), 12.0F) == 0, "Persist Aim Assist range");
			require(Float.compare(reloaded.aimAssistStrength(), 0.04F) == 0, "Persist Aim Assist strength");
			require(reloaded.autoCraftRecipe().equals("minecraft:stone_bricks"), "Persist AutoCraft recipe");

			Files.writeString(file, "{\"speedLevelIndex\":99,\"reachLevelIndex\":-99,\"fastBreakLevelIndex\":99,\"highJumpLevelIndex\":-99,\"stepHeightLevelIndex\":99,\"autoClickCpsIndex\":99,\"fakeLagTickLevelIndex\":-99,\"entityEspRange\":9999,\"entityEspRangeLevelIndex\":99,\"blockEspRange\":-99,\"blockEspRangeLevelIndex\":-99,\"autoAttackRangeLevelIndex\":99,\"autoAttackCpsIndex\":-99,\"autoEatFoodLevelIndex\":99,\"autoTotemHealthLevelIndex\":-99,\"hitboxScaleLevelIndex\":99,\"autoCraftIntervalLevelIndex\":-99,\"aimAssistRangeLevelIndex\":99,\"aimAssistStrengthLevelIndex\":-99,\"autoCraftRecipe\":\"crafting_table\",\"hudEnabled\":false}");
			CheatConfig clamped = new CheatConfig(file, 4);
			require(clamped.speedLevelIndex() == 3, "Clamp persisted speed level");
			require(Float.compare(clamped.reachMultiplier(), 1.25F) == 0, "Clamp persisted reach level");
			require(Float.compare(clamped.fastBreakMultiplier(), 5.0F) == 0, "Clamp persisted FastBreak level");
			require(Float.compare(clamped.highJumpMultiplier(), 1.25F) == 0, "Clamp persisted HighJump level");
			require(Float.compare(clamped.stepHeightBlocks(), 4.0F) == 0, "Clamp persisted Step height");
			require(clamped.autoClickCps() == 20, "Clamp persisted AutoClick CPS");
			require(clamped.fakeLagTicks() == 5, "Clamp persisted FakeLag delay");
			require(Float.compare(clamped.entityEspRange(), 1000.0F) == 0, "Clamp persisted Entity ESP range");
			require(clamped.blockEspRange() == 1, "Clamp persisted Block ESP range");
			require(Float.compare(clamped.autoAttackRange(), 8.0F) == 0, "Clamp AutoAttack range");
			require(clamped.autoAttackCps() == 2, "Clamp AutoAttack CPS");
			require(clamped.autoEatFoodLevel() == 20, "Clamp AutoEat threshold");
			require(Float.compare(clamped.autoTotemHealth(), 4.0F) == 0, "Clamp AutoTotem threshold");
			require(Float.compare(clamped.hitboxHeightScale(), 2.0F) == 0, "Clamp hitbox height scale");
			require(Float.compare(clamped.hitboxWidthScale(), 2.0F) == 0, "Clamp legacy hitbox width scale");
			require(clamped.autoCraftIntervalTicks() == 5, "Clamp AutoCraft interval");
			require(Float.compare(clamped.aimAssistRange(), 12.0F) == 0, "Clamp Aim Assist range");
			require(Float.compare(clamped.aimAssistStrength(), 0.02F) == 0, "Clamp Aim Assist strength");
			require(clamped.autoCraftRecipe().equals("minecraft:crafting_table"), "Normalize clamped recipe");
			require(!clamped.hudEnabled(), "Keep persisted HUD state");
			require(clamped.xrayBlockIds().contains("minecraft:diamond_ore"), "Default blocks after missing list");

			Files.writeString(file, "{\"autoClickCps\":7,\"autoClickCpsIndex\":4,\"fakeLagTicks\":37,\"fakeLagTickLevelIndex\":3}");
			CheatConfig ranged = new CheatConfig(file, 4);
			require(ranged.autoClickCps() == 7, "Direct AutoClick CPS overrides legacy index");
			require(ranged.fakeLagTicks() == 37, "Direct FakeLag ticks override legacy index");
			require(ranged.setAutoClickCps(0) == 1, "Clamp AutoClick slider minimum");
			require(ranged.setAutoClickCps(99) == 20, "Clamp AutoClick slider maximum");
			require(ranged.setFakeLagTicks(0) == 1, "Clamp FakeLag slider minimum");
			require(ranged.setFakeLagTicks(101) == 100, "Clamp FakeLag slider maximum");
			ranged.setAutoClickCps(7);
			ranged.setFakeLagTicks(37);
			long unchangedRevision = ranged.revision();
			ranged.setAutoClickCps(7);
			ranged.setFakeLagTicks(37);
			require(ranged.revision() == unchangedRevision, "Unchanged slider values do not save again");
			CheatConfig rangedReloaded = new CheatConfig(file, 4);
			require(rangedReloaded.autoClickCps() == 7, "Persist arbitrary AutoClick CPS");
			require(rangedReloaded.fakeLagTicks() == 37, "Persist arbitrary FakeLag ticks");

			Files.writeString(file, "{\"autoAttackCps\":7,\"autoAttackCpsIndex\":6,\"autoEatFoodLevel\":13,\"autoEatFoodLevelIndex\":4,\"autoTotemHealth\":11,\"autoTotemHealthLevelIndex\":4,\"autoCraftIntervalTicks\":37,\"autoCraftIntervalLevelIndex\":4}");
			CheatConfig extendedRanges = new CheatConfig(file, 4);
			require(extendedRanges.autoAttackCps() == 7, "Direct Kill Aura CPS overrides legacy index");
			require(extendedRanges.autoEatFoodLevel() == 13, "Direct AutoEat threshold overrides legacy index");
			require(Float.compare(extendedRanges.autoTotemHealth(), 11.0F) == 0, "Direct AutoTotem HP overrides legacy index");
			require(extendedRanges.autoCraftIntervalTicks() == 37, "Direct AutoCraft interval overrides legacy index");
			require(extendedRanges.setAutoAttackCps(0) == 1, "Clamp Kill Aura slider minimum");
			require(extendedRanges.setAutoAttackCps(99) == 20, "Clamp Kill Aura slider maximum");
			require(extendedRanges.setAutoEatFoodLevel(0) == 1, "Clamp AutoEat slider minimum");
			require(extendedRanges.setAutoEatFoodLevel(99) == 20, "Clamp AutoEat slider maximum");
			require(extendedRanges.setAutoTotemHealth(0) == 1, "Clamp AutoTotem slider minimum");
			require(extendedRanges.setAutoTotemHealth(99) == 20, "Clamp AutoTotem slider maximum");
			require(extendedRanges.setAutoCraftIntervalTicks(0) == 1, "Clamp AutoCraft slider minimum");
			require(extendedRanges.setAutoCraftIntervalTicks(101) == 100, "Clamp AutoCraft slider maximum");
			extendedRanges.setAutoAttackCps(7);
			extendedRanges.setAutoEatFoodLevel(13);
			extendedRanges.setAutoTotemHealth(11);
			extendedRanges.setAutoCraftIntervalTicks(37);
			long extendedRevision = extendedRanges.revision();
			extendedRanges.setAutoAttackCps(7);
			extendedRanges.setAutoEatFoodLevel(13);
			extendedRanges.setAutoTotemHealth(11);
			extendedRanges.setAutoCraftIntervalTicks(37);
			require(extendedRanges.revision() == extendedRevision, "Unchanged automation sliders do not save again");
			CheatConfig extendedReloaded = new CheatConfig(file, 4);
			require(extendedReloaded.autoAttackCps() == 7, "Persist arbitrary Kill Aura CPS");
			require(extendedReloaded.autoEatFoodLevel() == 13, "Persist arbitrary AutoEat threshold");
			require(Float.compare(extendedReloaded.autoTotemHealth(), 11.0F) == 0, "Persist arbitrary AutoTotem HP");
			require(extendedReloaded.autoCraftIntervalTicks() == 37, "Persist arbitrary AutoCraft interval");

			Files.writeString(file, "{\"autoGapHealth\":13}");
			CheatConfig gapConfig = new CheatConfig(file, 4);
			require(gapConfig.autoGapHealth() == 13, "Load direct AutoGap health");
			require(gapConfig.setAutoGapHealth(0) == 1, "Clamp AutoGap slider minimum");
			require(gapConfig.setAutoGapHealth(99) == 20, "Clamp AutoGap slider maximum");
			gapConfig.setAutoGapHealth(13);
			long gapRevision = gapConfig.revision();
			gapConfig.setAutoGapHealth(13);
			require(gapConfig.revision() == gapRevision, "Unchanged AutoGap health does not save again");
			require(new CheatConfig(file, 4).autoGapHealth() == 13, "Persist arbitrary AutoGap health");

			Files.writeString(file, "{}");
			CheatConfig esp = new CheatConfig(file, 4);
			require(esp.entityEspEntityIds().isEmpty(), "Default Entity ESP list is empty");
			require(esp.blockEspBlockIds().isEmpty(), "Default Block ESP list is empty");
			int originalEntityColor = esp.entityEspColor();
			int originalBlockColor = esp.blockEspColor();
			esp.cycleEntityEspColor();
			esp.cycleBlockEspColor();
			require(esp.entityEspColor() != originalEntityColor, "Cycle Entity ESP color");
			require(esp.blockEspColor() != originalBlockColor, "Cycle Block ESP color");
			require(esp.addEntityEspEntity(" zombie "), "Add looked-at entity");
			require(esp.addBlockEspBlock(" diamond_ore "), "Add looked-at block");
			CheatConfig espReloaded = new CheatConfig(file, 4);
			require(espReloaded.entityEspEntityIds().equals(List.of("minecraft:zombie")),
					"Persist normalized Entity ESP list");
			require(espReloaded.blockEspBlockIds().equals(List.of("minecraft:diamond_ore")),
					"Persist normalized Block ESP list");
			require(espReloaded.entityEspColor() == esp.entityEspColor(), "Persist Entity ESP color");
			require(espReloaded.blockEspColor() == esp.blockEspColor(), "Persist Block ESP color");
			espReloaded.setEntityEspColor(0x123ABC);
			espReloaded.setBlockEspColor(0xFF0000);
			require(espReloaded.entityEspColor() == 0xFF123ABC, "Set custom Entity ESP color");
			require(espReloaded.blockEspColor() == 0xFFFF0000, "Set custom Block ESP color");
			CheatConfig customColors = new CheatConfig(file, 4);
			require(customColors.entityEspColor() == 0xFF123ABC, "Persist custom Entity ESP color");
			require(customColors.blockEspColor() == 0xFFFF0000, "Persist custom Block ESP color");
			customColors.cycleEntityEspColor();
			require(customColors.entityEspColor() != 0xFF123ABC, "Palette clears custom Entity ESP color");
			long espRevision = espReloaded.revision();
			require(!espReloaded.addEntityEspEntity("minecraft:zombie"), "Reject duplicate Entity ESP ID");
			require(!espReloaded.removeBlockEspBlock("minecraft:stone"), "Reject missing Block ESP ID");
			require(espReloaded.revision() == espRevision, "Duplicate ESP edits do not save");
			require(espReloaded.removeEntityEspEntity("zombie"), "Remove Entity ESP ID");
			require(espReloaded.removeBlockEspBlock("diamond_ore"), "Remove Block ESP ID");
			require(espReloaded.entityEspEntityIds().isEmpty(), "Empty Entity ESP list after removal");
			require(espReloaded.blockEspBlockIds().isEmpty(), "Empty Block ESP list after removal");
			CheatConfig emptyEsp = new CheatConfig(file, 4);
			require(emptyEsp.entityEspEntityIds().isEmpty(), "Persist empty Entity ESP list");
			require(emptyEsp.blockEspBlockIds().isEmpty(), "Persist empty Block ESP list");
			emptyEsp.setEntityEspEntityIds(List.of(" player ", "minecraft:player", "player"));
			require(emptyEsp.entityEspEntityIds().equals(List.of("minecraft:player")),
					"Normalize manual Entity ESP list");
			boolean invalidEsp = false;
			try {
				emptyEsp.setBlockEspBlockIds(List.of("not a valid id"));
			} catch (IllegalArgumentException exception) {
				invalidEsp = true;
			}
			require(invalidEsp, "Reject invalid Block ESP ID");
			require(emptyEsp.blockEspBlockIds().isEmpty(), "Invalid ESP edit preserves previous list");
			int previousColor = emptyEsp.entityEspColor();
			boolean invalidColor = false;
			try {
				emptyEsp.setEntityEspColor(0x1000000);
			} catch (IllegalArgumentException exception) {
				invalidColor = true;
			}
			require(invalidColor, "Reject out-of-range custom color");
			require(emptyEsp.entityEspColor() == previousColor, "Invalid color preserves previous value");

			Files.writeString(file, "{}");
			CheatConfig manualEsp = new CheatConfig(file, 4);
			require(manualEsp.addBlockEspBlock(" minecraft:chest "), "Add chest through generic Block ESP");
			require(manualEsp.addBlockEspBlock("example:custom_block"), "Add custom block identifier");
			require(manualEsp.addEntityEspEntity("example:custom_entity"), "Add custom entity identifier");
			CheatConfig manualEspReloaded = new CheatConfig(file, 4);
			require(manualEspReloaded.blockEspBlockIds().equals(
						List.of("minecraft:chest", "example:custom_block")), "Persist multiple manual block IDs");
			require(manualEspReloaded.entityEspEntityIds().equals(List.of("example:custom_entity")),
					"Persist manual entity ID");
			require(manualEspReloaded.removeBlockEspBlock("minecraft:chest"), "Remove manual block ID");
			require(manualEspReloaded.removeEntityEspEntity("example:custom_entity"), "Remove manual entity ID");
			require(manualEspReloaded.blockEspBlockIds().equals(List.of("example:custom_block")),
					"Independent manual block removal");
			require(manualEspReloaded.entityEspEntityIds().isEmpty(), "Independent manual entity removal");

			Files.writeString(file, "{}");
			CheatConfig freecam = new CheatConfig(file, 4);
			requireDefaults(freecam);
			freecam.setFreecamSpeed(24);
			freecam.setFreecamDistance(256);
			freecam.toggleFreecamShowPlayer();
			long freecamRevision = freecam.revision();
			freecam.setFreecamSpeed(24);
			freecam.setFreecamDistance(256);
			require(freecam.revision() == freecamRevision, "Unchanged Freecam settings do not save again");
			CheatConfig freecamReloaded = new CheatConfig(file, 4);
			require(freecamReloaded.freecamSpeed() == 24, "Persist Freecam speed");
			require(freecamReloaded.freecamDistance() == 256, "Persist Freecam distance");
			require(!freecamReloaded.freecamShowPlayer(), "Persist Freecam player visibility");
			require(freecamReloaded.setFreecamSpeed(0) == 1, "Clamp Freecam speed minimum");
			require(freecamReloaded.setFreecamSpeed(99) == 40, "Clamp Freecam speed maximum");
			require(freecamReloaded.setFreecamDistance(0) == 16, "Clamp Freecam distance minimum");
			require(freecamReloaded.setFreecamDistance(999) == 512, "Clamp Freecam distance maximum");

			Files.writeString(file, "{}");
			CheatConfig coords = new CheatConfig(file, 4);
			requireDefaults(coords);
			coords.toggleCoordsHud();
			require(coords.coordsHudEnabled(), "Enable coords HUD");
			CheatConfig coordsReloaded = new CheatConfig(file, 4);
			require(coordsReloaded.coordsHudEnabled(), "Persist coords HUD state");
			coordsReloaded.toggleCoordsHud();
			require(!coordsReloaded.coordsHudEnabled(), "Disable coords HUD");
			require(!new CheatConfig(file, 4).coordsHudEnabled(), "Persist disabled coords HUD state");

			Files.writeString(file, "{}");
			CheatConfig positions = new CheatConfig(file, 4);
			requireDefaults(positions);
			require(positions.cycleHudPosition() == 1, "Cycle HUD position");
			require(positions.hudPosition() == HudLayout.Corner.TOP_RIGHT, "Updated HUD position");
			require(positions.cycleCoordsHudPosition() == 2, "Cycle coords HUD position");
			require(positions.coordsHudPosition() == HudLayout.Corner.BOTTOM_LEFT, "Updated coords HUD position");
			CheatConfig positionsReloaded = new CheatConfig(file, 4);
			require(positionsReloaded.hudPosition() == HudLayout.Corner.TOP_RIGHT, "Persist HUD position");
			require(positionsReloaded.coordsHudPosition() == HudLayout.Corner.BOTTOM_LEFT,
					"Persist coords HUD position");
			positionsReloaded.cycleHudPosition();
			positionsReloaded.cycleHudPosition();
			positionsReloaded.cycleHudPosition();
			require(positionsReloaded.hudPosition() == HudLayout.Corner.TOP_LEFT, "Wrap HUD position");
			Files.writeString(file,
					"{\"hudPosition\":99,\"coordsHudPosition\":-99,\"coordsHudColorIndex\":99}");
			CheatConfig clampedPositions = new CheatConfig(file, 4);
			require(clampedPositions.hudPosition() == HudLayout.Corner.BOTTOM_RIGHT, "Clamp persisted HUD position");
			require(clampedPositions.coordsHudPosition() == HudLayout.Corner.TOP_LEFT,
					"Clamp persisted coords HUD position");
			require(clampedPositions.coordsHudPaletteIndex() == CheatConfig.espPaletteColors().length - 1,
					"Clamp persisted coords HUD palette index");

			Files.writeString(file, "{}");
			CheatConfig palette = new CheatConfig(file, 4);
			requireDefaults(palette);
			palette.setEntityEspPaletteIndex(3);
			require(palette.entityEspPaletteIndex() == 3, "Set Entity ESP palette index");
			require(palette.entityEspColor() == CheatConfig.espPaletteColors()[3], "Palette color applied");
			palette.setEntityEspColor(0x123ABC);
			require(palette.entityEspPaletteIndex() == -1, "Custom color clears palette selection");
			palette.setEntityEspPaletteIndex(2);
			require(palette.entityEspPaletteIndex() == 2, "Palette selection clears custom color");
			require(palette.entityEspColor() == CheatConfig.espPaletteColors()[2], "Palette color restored");
			palette.setBlockEspPaletteIndex(99);
			require(palette.blockEspPaletteIndex() == CheatConfig.espPaletteColors().length - 1,
					"Clamp palette index");
			CheatConfig paletteReloaded = new CheatConfig(file, 4);
			require(paletteReloaded.entityEspPaletteIndex() == 2, "Persist Entity ESP palette index");
			require(paletteReloaded.blockEspPaletteIndex() == CheatConfig.espPaletteColors().length - 1,
					"Persist Block ESP palette index");
			require(palette.cycleCoordsHudColor() == 1, "Cycle coords HUD palette");
			require(palette.coordsHudColor() == CheatConfig.espPaletteColors()[1], "Coords HUD palette color applied");
			palette.setCoordsHudPaletteIndex(3);
			require(palette.coordsHudPaletteIndex() == 3, "Set coords HUD palette index");
			palette.setCoordsHudPaletteIndex(99);
			require(palette.coordsHudPaletteIndex() == CheatConfig.espPaletteColors().length - 1,
					"Clamp coords HUD palette index");
			require(palette.cycleCoordsHudColor() == 0, "Wrap coords HUD palette");
			palette.setCoordsHudPaletteIndex(3);
			CheatConfig coordsPaletteReloaded = new CheatConfig(file, 4);
			require(coordsPaletteReloaded.coordsHudPaletteIndex() == 3, "Persist coords HUD palette index");
			require(coordsPaletteReloaded.coordsHudColor() == CheatConfig.espPaletteColors()[3],
					"Persist coords HUD palette color");

			Files.writeString(file, "{}");
			CheatConfig hudOptions = new CheatConfig(file, 4);
			requireDefaults(hudOptions);
			require(hudOptions.cycleCoordsHudDecimalPlaces() == 2, "Cycle coords decimal places");
			require(hudOptions.cycleCoordsHudDecimalPlaces() == 3, "Maximum coords decimal places");
			require(hudOptions.cycleCoordsHudDecimalPlaces() == 0, "Wrap coords decimal places");
			require(hudOptions.cycleCoordsHudDecimalPlaces() == 1, "Cycle coords decimal places to one");
			require(hudOptions.cycleCoordsHudDecimalPlaces() == 2, "Set persisted coords decimal places");
			hudOptions.toggleCoordsHudTextShadow();
			hudOptions.toggleHudTextShadow();
			hudOptions.toggleHudShowTitle();
			CheatConfig hudOptionsReloaded = new CheatConfig(file, 4);
			require(hudOptionsReloaded.coordsHudDecimalPlaces() == 2, "Persist coords decimal places");
			require(!hudOptionsReloaded.coordsHudTextShadow(), "Persist coords text shadow");
			require(!hudOptionsReloaded.hudTextShadow(), "Persist HUD text shadow");
			require(!hudOptionsReloaded.hudShowTitle(), "Persist HUD title visibility");
			Files.writeString(file, "{\"coordsHudDecimalPlaces\":99}");
			require(new CheatConfig(file, 4).coordsHudDecimalPlaces() == 3,
					"Clamp coords decimal places maximum");
			Files.writeString(file, "{\"coordsHudDecimalPlaces\":-99}");
			require(new CheatConfig(file, 4).coordsHudDecimalPlaces() == 0,
					"Clamp coords decimal places minimum");

			Files.writeString(file, "{}");
			CheatConfig exportConfig = new CheatConfig(file, 4);
			exportConfig.setFreecamSpeed(24);
			exportConfig.toggleCoordsHud();
			exportConfig.cycleCoordsHudColor();
			exportConfig.cycleCoordsHudDecimalPlaces();
			exportConfig.toggleCoordsHudTextShadow();
			exportConfig.toggleHudTextShadow();
			exportConfig.toggleHudShowTitle();
			String exported = exportConfig.exportJson();
			require(exported.contains("\"freecamSpeed\": 24"), "Export contains freecam speed");
			require(exported.contains("\"coordsHudEnabled\": true"), "Export contains coords HUD state");
			require(exported.contains("\"coordsHudColorIndex\": 1"), "Export contains coords HUD palette");
			require(exported.contains("\"coordsHudDecimalPlaces\": 2"), "Export contains coords decimal places");
			require(exported.contains("\"hudShowTitle\": false"), "Export contains HUD title visibility");
			Files.writeString(file, "{}");
			CheatConfig importConfig = new CheatConfig(file, 4);
			require(importConfig.importJson(exported), "Import valid profile");
			require(importConfig.freecamSpeed() == 24, "Imported freecam speed");
			require(importConfig.coordsHudEnabled(), "Imported coords HUD state");
			require(importConfig.coordsHudPaletteIndex() == 1, "Imported coords HUD palette");
			require(importConfig.coordsHudDecimalPlaces() == 2, "Imported coords decimal places");
			require(!importConfig.coordsHudTextShadow(), "Imported coords text shadow");
			require(!importConfig.hudTextShadow(), "Imported HUD text shadow");
			require(!importConfig.hudShowTitle(), "Imported HUD title visibility");
			require(!importConfig.importJson("not json"), "Reject invalid profile json");
			require(importConfig.freecamSpeed() == 24, "Failed import preserves previous config");
			require(!importConfig.importJson("{\"xrayBlocks\": [\"not a valid id\"]}"),
					"Reject invalid profile values");
			require(importConfig.freecamSpeed() == 24, "Invalid values preserve previous config");
			require(importConfig.coordsHudEnabled(), "Invalid values preserve coords HUD state");
			String beforeValidation = importConfig.exportJson();
			long validationRevision = importConfig.revision();
			require(CheatConfig.isValidProfileJson(exported, 4), "Validate profile JSON without importing");
			require(!CheatConfig.isValidProfileJson("{\"xrayBlocks\":[\"not a valid id\"]}", 4),
					"Validation rejects invalid profile values");
			require(importConfig.exportJson().equals(beforeValidation), "Validation preserves active config");
			require(importConfig.revision() == validationRevision, "Validation does not save active config");

			Files.writeString(file, "{}");
			CheatConfig menuPage = new CheatConfig(file, 4);
			requireDefaults(menuPage);
			menuPage.setLastMenuPage("esp");
			require(menuPage.lastMenuPage().equals("esp"), "Set last menu page");
			CheatConfig menuPageReloaded = new CheatConfig(file, 4);
			require(menuPageReloaded.lastMenuPage().equals("esp"), "Persist last menu page");
			long menuPageRevision = menuPageReloaded.revision();
			menuPageReloaded.setLastMenuPage("esp");
			require(menuPageReloaded.revision() == menuPageRevision, "Unchanged menu page does not save");
			menuPageReloaded.setLastMenuPage("");
			require(menuPageReloaded.lastMenuPage().equals("esp"), "Blank menu page ignored");

			Files.writeString(file, "{}");
			CheatConfig favorites = new CheatConfig(file, 4);
			requireDefaults(favorites);
			require(favorites.toggleFavoriteFeature("fly"), "Add favorite feature");
			require(favorites.toggleFavoriteFeature("entity_esp"), "Add second favorite feature");
			require(favorites.favoriteFeatures().equals(List.of("fly", "entity_esp")),
					"Favorite insertion order");
			require(favorites.isFavoriteFeature(" FLY "), "Favorite lookup normalizes feature ID");
			require(!favorites.isFavoriteFeature("not valid"), "Invalid favorite lookup is false");
			CheatConfig favoritesReloaded = new CheatConfig(file, 4);
			require(favoritesReloaded.favoriteFeatures().equals(List.of("fly", "entity_esp")),
					"Persist favorite features");
			require(!favoritesReloaded.toggleFavoriteFeature("fly"), "Remove favorite feature");
			require(favoritesReloaded.favoriteFeatures().equals(List.of("entity_esp")),
					"Favorite removal preserves other entries");
			require(favoritesReloaded.exportJson().contains("\"favoriteFeatures\""),
					"Export contains favorite features");
			Files.writeString(file, "{\"favoriteFeatures\":[\"Fly\",\"fly\",\"entity_esp\"]}");
			CheatConfig deduplicatedFavorites = new CheatConfig(file, 4);
			require(deduplicatedFavorites.favoriteFeatures().equals(List.of("fly", "entity_esp")),
					"Loaded favorites are normalized and deduplicated");
			require(CheatConfig.normalizeFeatureId(" Auto_Attack ").equals("auto_attack"),
					"Normalize feature ID");
			boolean invalidFavorite = false;
			try {
				favorites.toggleFavoriteFeature("../fly");
			} catch (IllegalArgumentException exception) {
				invalidFavorite = true;
			}
			require(invalidFavorite, "Reject invalid favorite feature ID");

			Path protectedFile = directory.resolve("protected.json");
			Path protectedBackup = backupPath(protectedFile);
			CheatConfig protectedConfig = new CheatConfig(protectedFile, 4);
			protectedConfig.setFreecamSpeed(22);
			protectedConfig.setFreecamSpeed(24);
			require(Files.exists(protectedBackup), "Create backup after replacing valid config");
			Files.writeString(protectedFile, "not json");
			CheatConfig recovered = new CheatConfig(protectedFile, 4);
			require(recovered.freecamSpeed() == 22, "Recover previous valid config from backup");
			Files.writeString(protectedBackup, "also not json");
			requireDefaults(new CheatConfig(protectedFile, 4));
			try (var paths = Files.list(directory)) {
				require(paths.noneMatch(path -> path.getFileName().toString().endsWith(".tmp")),
						"Atomic saves leave no temporary files");
			}

			Files.deleteIfExists(backupPath(file));
			Files.writeString(file, "not json");
			requireDefaults(new CheatConfig(file, 4));
		} finally {
			try (var paths = Files.list(directory)) {
				for (Path path : paths.toList()) {
					Files.deleteIfExists(path);
				}
			}
			Files.deleteIfExists(directory);
		}
		System.out.println("Config smoke test passed.");
	}

	private static Path backupPath(Path file) {
		return file.resolveSibling(file.getFileName() + ".bak");
	}

	private static void requireDefaults(CheatConfig config) {
		require(config.speedLevelIndex() == 1, "Default speed level");
		require(Float.compare(config.reachMultiplier(), 1.5F) == 0, "Default reach level");
		require(Float.compare(config.fastBreakMultiplier(), 3.0F) == 0, "Default FastBreak level");
		require(Float.compare(config.highJumpMultiplier(), 1.5F) == 0, "Default HighJump level");
		require(Float.compare(config.stepHeightBlocks(), 2.0F) == 0, "Default Step height");
		require(config.autoClickCps() == 8, "Default AutoClick CPS");
		require(config.fakeLagTicks() == 10, "Default FakeLag delay");
		require(Float.compare(config.entityEspRange(), 1000.0F) == 0, "Default Entity ESP range");
		require(config.blockEspRange() == 1000, "Default Block ESP range");
		require(config.entityEspColor() == 0xFF55FFFF, "Default Entity ESP color");
		require(config.blockEspColor() == 0xFFFFFF55, "Default Block ESP color");
		require(config.entityEspPaletteIndex() == 0, "Default Entity ESP palette index");
		require(config.blockEspPaletteIndex() == 1, "Default Block ESP palette index");
		require(config.entityEspEntityIds().isEmpty(), "Default Entity ESP targets");
		require(config.blockEspBlockIds().isEmpty(), "Default Block ESP targets");
		require(Float.compare(config.autoAttackRange(), 4.0F) == 0, "Default AutoAttack range");
		require(config.autoAttackCps() == 8, "Default AutoAttack CPS");
		require(config.autoEatFoodLevel() == 16, "Default AutoEat threshold");
		require(Float.compare(config.autoTotemHealth(), 8.0F) == 0, "Default AutoTotem threshold");
		require(Float.compare(config.hitboxHeightScale(), 1.25F) == 0, "Default hitbox height scale");
		require(Float.compare(config.hitboxWidthScale(), 1.25F) == 0, "Default hitbox width scale");
		require(config.autoCraftIntervalTicks() == 20, "Default AutoCraft interval");
		require(config.autoGapHealth() == 8, "Default AutoGap health");
		require(Float.compare(config.aimAssistRange(), 6.0F) == 0, "Default Aim Assist range");
		require(Float.compare(config.aimAssistStrength(), 0.07F) == 0, "Default Aim Assist strength");
		require(config.freecamSpeed() == 10, "Default Freecam speed");
		require(config.freecamDistance() == 128, "Default Freecam distance");
		require(config.freecamShowPlayer(), "Default Freecam player visibility");
		require(config.autoCraftRecipe().equals("minecraft:crafting_table"), "Default AutoCraft recipe");
		require(config.autoCraftRecipeHistory().equals(List.of(CheatConfig.AUTO_CRAFT_RECIPE_DEFAULT)),
				"Default AutoCraft recipe history");
		require(config.hudEnabled(), "Default HUD state");
		require(config.hudShowTitle(), "Default HUD title visibility");
		require(config.hudTextShadow(), "Default HUD text shadow");
		require(!config.coordsHudEnabled(), "Default coords HUD state");
		require(config.coordsHudShowDirection(), "Default coords HUD direction");
		require(config.coordsHudShowFps(), "Default coords HUD FPS");
		require(config.coordsHudShowDimension(), "Default coords HUD dimension");
		require(config.coordsHudDecimalPlaces() == 1, "Default coords HUD decimal places");
		require(config.coordsHudTextShadow(), "Default coords HUD text shadow");
		require(config.hudBackgroundEnabled(), "Default HUD background state");
		require(config.hudBackgroundOpacity() == 50, "Default HUD background opacity");
		require(config.hudPosition() == HudLayout.Corner.TOP_LEFT, "Default HUD position");
		require(config.coordsHudPosition() == HudLayout.Corner.TOP_RIGHT, "Default coords HUD position");
		require(config.coordsHudPaletteIndex() == 0, "Default coords HUD palette index");
		require(config.coordsHudColor() == 0xFF55FFFF, "Default coords HUD color");
		require(config.lastMenuPage().equals("features"), "Default last menu page");
		require(config.favoriteFeatures().isEmpty(), "Default favorite features");
		require(config.xrayBlockIds().contains("minecraft:diamond_ore"), "Default XRay blocks");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
