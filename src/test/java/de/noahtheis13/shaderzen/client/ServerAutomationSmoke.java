package de.noahtheis13.shaderzen.client;

import de.noahtheis13.shaderzen.client.inventory.InventoryUtils;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.sounds.SoundEvents;

public final class ServerAutomationSmoke {
	private ServerAutomationSmoke() {
	}

	public static void main(String[] args) throws Exception {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		require(!ServerAutomation.hasFullAttackStrength(0.0F), "Reject fresh attack cooldown");
		require(!ServerAutomation.hasFullAttackStrength(0.9F), "Reject vanilla strength boundary");
		require(ServerAutomation.hasFullAttackStrength(0.9001F), "Accept full attack strength");
		require(ServerAutomation.hasFullAttackStrength(1.0F), "Accept maximum attack strength");
		require(!ServerAutomation.hasFullAttackStrength(Float.NaN), "Reject invalid attack strength");
		require(!ServerAutomation.hasFullAttackStrength(Float.POSITIVE_INFINITY), "Reject infinite attack strength");
		require(CritState.critFallDistance(0.0) == 1.0, "Create minimum crit fall distance");
		require(CritState.critFallDistance(1.5) == 1.5, "Preserve Mace smash fall distance");
		require(CritState.critFallDistance(-1.0) == 1.0, "Clamp negative crit fall distance");
		require(CritState.critFallDistance(Double.NaN) == 1.0, "Reject NaN crit fall distance");
		require(CritState.critFallDistance(Double.POSITIVE_INFINITY) == 1.0, "Reject infinite crit fall distance");
		require(!CritState.isApplying(), "Crit effects are visible outside AutoCrit");
		require(!CritState.shouldSuppressSound(SoundEvents.PLAYER_ATTACK_CRIT),
				"Preserve vanilla crit sound outside AutoCrit");
		require(!CritState.shouldSuppressParticles(), "Preserve vanilla crit particles outside AutoCrit");
		CritState.enterVisualSuppression();
		require(CritState.isApplying(), "Suppress effects during AutoCrit");
		require(CritState.shouldSuppressSound(SoundEvents.PLAYER_ATTACK_CRIT),
				"Suppress artificial crit sound");
		require(!CritState.shouldSuppressSound(SoundEvents.PLAYER_ATTACK_WEAK),
				"Preserve normal attack sounds");
		require(CritState.shouldSuppressParticles(), "Suppress artificial crit particles");
		CritState.enterVisualSuppression();
		CritState.exitVisualSuppression();
		require(CritState.isApplying(), "Keep outer AutoCrit scope active");
		CritState.exitVisualSuppression();
		require(!CritState.isApplying(), "Restore effects after AutoCrit");
		CritState.exitVisualSuppression();
		require(!CritState.isApplying(), "Balance empty AutoCrit scope cleanup");
		require(ServerAutomation.canAutomate(true, false), "Allow automation for living players");
		require(!ServerAutomation.canAutomate(false, false), "Block automation while dead");
		require(!ServerAutomation.canAutomate(true, true), "Block automation for spectators");
		require(!ServerAutomation.canAutomate(false, true), "Block automation for dead spectators");
		require(!ServerAutomation.hasRequiredAttackStrength(0.0F, true), "Normal attacks require full strength");
		require(ServerAutomation.hasRequiredAttackStrength(0.0F, false), "Stun-Slam follow-up ignores refreshed cooldown");
		require(ServerAutomation.hasRequiredAttackStrength(1.0F, true), "Full strength remains valid");
		require(ServerAutomation.completeAttackProgress(19, true) == 19, "Attack progress below threshold");
		require(ServerAutomation.completeAttackProgress(21, true) == 1, "Preserve fractional CPS progress");
		require(ServerAutomation.completeAttackProgress(27, false) == 20, "Cap progress while no target exists");
		for (int cps = 1; cps <= 20; cps++) {
			int progress = 0;
			int attacks = 0;
			for (int tick = 0; tick < 200; tick++) {
				int projected = progress + cps;
				if (projected < 20) {
					progress = projected;
					continue;
				}
				progress = ServerAutomation.completeAttackProgress(projected, true);
				attacks++;
			}
			require(attacks == cps * 10, "Exact attack count for " + cps + " CPS: " + attacks);
			require(progress >= 0 && progress < 20, "Bounded attack progress for " + cps + " CPS");
		}
		for (int interval = 1; interval <= 100; interval++) {
			int cooldown = 0;
			int crafts = 0;
			for (int tick = 0; tick < 200; tick++) {
				if (cooldown > 0) {
					cooldown--;
					continue;
				}
				cooldown = ServerAutomation.craftDelayAfterAttempt(interval);
				crafts++;
			}
			require(crafts == (200 + interval - 1) / interval,
					"Exact craft count for interval " + interval + ": " + crafts);
		}
		require(!ServerAutomation.hasFoodInteractionConflict(false, false), "Allow inventory action without food use");
		require(ServerAutomation.hasFoodInteractionConflict(true, false), "Block overlapping food swaps");
		require(ServerAutomation.hasFoodInteractionConflict(false, true), "Block inventory action during item use");
		require(ServerAutomation.hasFoodInteractionConflict(true, true), "Block combined food interaction conflict");
		testAutoGapCooldownConfig();
		persistentStateIncludesEveryAutomationField();
		System.out.println("Server automation smoke test passed.");
	}

	private static void testAutoGapCooldownConfig() throws Exception {
		Path directory = Files.createTempDirectory("shaderzen-gap-settings-test-");
		try {
			Path file = directory.resolve("shaderzen.json");
			CheatConfig config = new CheatConfig(file, 4);
			require(config.autoGapCooldownTicks() == 100, "Default AutoGap cooldown");
			config.setAutoGapCooldownTicks(40);
			require(config.autoGapCooldownTicks() == 40, "Set custom AutoGap cooldown");
			long revision = config.revision();
			config.setAutoGapCooldownTicks(40);
			require(config.revision() == revision, "Unchanged AutoGap cooldown does not save");
			require(config.setAutoGapCooldownTicks(0) == CheatConfig.AUTO_GAP_COOLDOWN_MIN,
					"Clamp AutoGap cooldown setter minimum");
			require(config.setAutoGapCooldownTicks(999) == CheatConfig.AUTO_GAP_COOLDOWN_MAX,
					"Clamp AutoGap cooldown setter maximum");
			config.setAutoGapCooldownTicks(40);
			String exported = config.exportJson();
			require(exported.contains("autoGapCooldownTicks"), "Export AutoGap cooldown");
			CheatConfig reloaded = new CheatConfig(file, 4);
			require(reloaded.autoGapCooldownTicks() == 40, "Persist AutoGap cooldown");
			Files.writeString(file, "{}");
			CheatConfig imported = new CheatConfig(file, 4);
			require(imported.importJson(exported), "Import AutoGap cooldown");
			require(imported.autoGapCooldownTicks() == 40, "Profile restores AutoGap cooldown");
			Files.writeString(file, "{\"autoGapCooldownTicks\":0}");
			require(new CheatConfig(file, 4).autoGapCooldownTicks() == CheatConfig.AUTO_GAP_COOLDOWN_MIN,
					"Clamp persisted AutoGap cooldown minimum");
			Files.writeString(file, "{\"autoGapCooldownTicks\":999}");
			require(new CheatConfig(file, 4).autoGapCooldownTicks() == CheatConfig.AUTO_GAP_COOLDOWN_MAX,
					"Clamp persisted AutoGap cooldown maximum");
		} finally {
			try (var paths = Files.list(directory)) {
				for (Path path : paths.toList()) {
					Files.deleteIfExists(path);
				}
			}
			Files.deleteIfExists(directory);
		}
	}

	private static void persistentStateIncludesEveryAutomationField() throws ReflectiveOperationException {
		require(!new ServerAutomation(null).hasPersistentState(), "Fresh automation has no persistent state");
		requirePersistentField("attackProgress", 1);
		requirePersistentField("craftCooldown", 1);
		requirePersistentField("eatCooldown", 1);
		requirePersistentField("gapCooldown", 1);
		requirePersistentField("totemIdleTicks", 1);
		requirePersistentField("eating", true);
		requirePersistentField("gapEating", true);
		requirePersistentField("totemActive", true);
		requirePersistentField("gapSwap", new InventoryUtils.Swap(0, 1));
		requirePersistentField("eatSwap", new InventoryUtils.Swap(0, 1));
		requirePersistentField("totemSwap", new InventoryUtils.Swap(0, 1));
	}

	private static void requirePersistentField(String name, Object value) throws ReflectiveOperationException {
		ServerAutomation automation = new ServerAutomation(null);
		Field field = ServerAutomation.class.getDeclaredField(name);
		field.setAccessible(true);
		field.set(automation, value);
		require(automation.hasPersistentState(), "Missing persistent state field: " + name);
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
