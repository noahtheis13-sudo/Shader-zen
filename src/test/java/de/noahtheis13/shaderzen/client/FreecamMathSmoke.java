package de.noahtheis13.shaderzen.client;

import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.world.phys.Vec3;

public final class FreecamMathSmoke {
	private FreecamMathSmoke() {
	}

	public static void main(String[] args) throws Exception {
		requireVec(FreecamMath.move(Vec3.ZERO, 0.0F, 0.0F, 1.0, 0.0, 0.0, 2.0),
				new Vec3(0.0, 0.0, 2.0), "Forward at zero yaw");
		requireVec(FreecamMath.move(Vec3.ZERO, -90.0F, 0.0F, 1.0, 0.0, 0.0, 1.0),
				new Vec3(1.0, 0.0, 0.0), "Forward at east yaw");
		requireVec(FreecamMath.move(Vec3.ZERO, 0.0F, 90.0F, 1.0, 0.0, 0.0, 1.0),
				new Vec3(0.0, -1.0, 0.0), "Forward at maximum pitch");
		requireVec(FreecamMath.move(Vec3.ZERO, 0.0F, 0.0F, 0.0, 1.0, 0.0, 1.0),
				new Vec3(1.0, 0.0, 0.0), "Left strafe");
		Vec3 diagonal = FreecamMath.move(Vec3.ZERO, 0.0F, 0.0F, 1.0, 1.0, 1.0, 3.0);
		requireNear(diagonal.length(), 3.0, "Normalize diagonal movement");
		requireVec(FreecamMath.move(Vec3.ZERO, 0.0F, 0.0F, 0.0, 0.0, 0.0, 10.0),
				Vec3.ZERO, "Zero input preserves position");
		requireVec(FreecamMath.move(Vec3.ZERO, 0.0F, 0.0F, 1.0, 0.0, 0.0, Double.NaN),
				Vec3.ZERO, "Reject non-finite speed");

		Vec3 center = new Vec3(1.0, 2.0, 3.0);
		Vec3 outside = center.add(3.0, 4.0, 0.0);
		requireVec(FreecamMath.clampToRange(outside, center, 5.0), outside, "Preserve position inside range");
		requireVec(FreecamMath.clampToRange(outside, center, 2.5), center.add(1.5, 2.0, 0.0),
				"Clamp position to maximum distance");
		requireVec(FreecamMath.clampToRange(outside, center, 0.0), center, "Clamp non-positive range");
		requireVec(FreecamMath.clampToRange(new Vec3(Double.NaN, 0.0, 0.0), center, 10.0),
				center, "Recover non-finite camera position");
		requireNear(FreecamMath.clampPitch(120.0F), 90.0F, "Clamp positive pitch");
		requireNear(FreecamMath.clampPitch(-120.0F), -90.0F, "Clamp negative pitch");
		requireNear(FreecamMath.clampPitch(Float.NaN), 0.0F, "Reject non-finite pitch");
		requireNear(FreecamMath.wrapYaw(270.0F), -90.0F, "Wrap yaw");
		requireNear(FreecamMath.wrapYaw(Float.NaN), 0.0F, "Reject non-finite yaw");
		requireNear(FreecamMath.lerpAngle(350.0F, 10.0F, 0.5F), 0.0F,
				"Interpolate forward across yaw boundary");
		requireNear(FreecamMath.lerpAngle(10.0F, 350.0F, 0.5F), 0.0F,
				"Interpolate backward across yaw boundary");
		requireNear(FreecamMath.lerpAngle(10.0F, 20.0F, -1.0F), 10.0F,
				"Clamp interpolation minimum");
		requireNear(FreecamMath.lerpAngle(10.0F, 20.0F, 2.0F), 20.0F,
				"Clamp interpolation maximum");
		requireNear(FreecamMath.lerpAngle(Float.NaN, 20.0F, 0.5F), 20.0F,
				"Recover non-finite interpolation start");
		testSettingsReset();
		System.out.println("Freecam math smoke test passed.");
	}

	private static void testSettingsReset() throws Exception {
		Path directory = Files.createTempDirectory("shaderzen-freecam-settings-test-");
		try {
			Path file = directory.resolve("shaderzen.json");
			CheatConfig config = new CheatConfig(file, 4);
			require(config.freecamSpeed() == 10 && config.freecamDistance() == 128 && config.freecamShowPlayer()
					&& config.freecamSprintMultiplier() == 2.0F && config.freecamTurnSensitivity() == 0.15F,
					"Default Freecam settings");
			FreecamState.configure(config);
			require(FreecamState.turnScale() == 0.15F, "Apply default Freecam turn sensitivity");
			long revision = config.revision();
			require(!config.resetFreecamSettings(), "Default Freecam reset is a no-op");
			require(config.revision() == revision, "No-op Freecam reset does not save");
			config.setFreecamSpeed(22);
			config.setFreecamDistance(256);
			config.toggleFreecamShowPlayer();
			require(config.cycleFreecamSprintMultiplier() == 2, "Cycle Freecam sprint multiplier");
			require(config.freecamSprintMultiplier() == 3.0F, "Apply changed Freecam sprint multiplier");
			require(config.cycleFreecamTurnSensitivity() == 3, "Cycle Freecam turn sensitivity");
			FreecamState.configure(config);
			require(config.freecamTurnSensitivity() == 0.20F && FreecamState.turnScale() == 0.20F,
					"Apply changed Freecam turn sensitivity");
			CheatConfig changedReload = new CheatConfig(file, 4);
			require(changedReload.freecamSprintMultiplier() == 3.0F, "Persist Freecam sprint multiplier");
			require(changedReload.freecamTurnSensitivity() == 0.20F, "Persist Freecam turn sensitivity");
			require(changedReload.exportJson().contains("freecamSprintLevelIndex"), "Export Freecam sprint multiplier");
			require(changedReload.exportJson().contains("freecamTurnSensitivityLevelIndex"),
					"Export Freecam turn sensitivity");
			require(!config.freecamShowPlayer(), "Disable Freecam player before reset");
			long beforeReset = config.revision();
			require(config.resetFreecamSettings(), "Reset changed Freecam settings");
			require(config.freecamSpeed() == 10 && config.freecamDistance() == 128 && config.freecamShowPlayer()
					&& config.freecamSprintMultiplier() == 2.0F && config.freecamTurnSensitivity() == 0.15F,
					"Restore all Freecam defaults");
			FreecamState.configure(config);
			require(FreecamState.turnScale() == 0.15F, "Reset active Freecam turn sensitivity");
			require(config.revision() == beforeReset + 1, "Freecam reset saves exactly once");
			CheatConfig reloaded = new CheatConfig(file, 4);
			require(reloaded.freecamSpeed() == 10 && reloaded.freecamDistance() == 128
					&& reloaded.freecamShowPlayer() && reloaded.freecamSprintMultiplier() == 2.0F
					&& reloaded.freecamTurnSensitivity() == 0.15F, "Persist reset Freecam settings");
			Files.writeString(file, "{\"freecamSprintLevelIndex\":99}");
			require(new CheatConfig(file, 4).freecamSprintMultiplier() == 4.0F,
					"Clamp persisted Freecam sprint maximum");
			Files.writeString(file, "{\"freecamSprintLevelIndex\":-1}");
			require(new CheatConfig(file, 4).freecamSprintMultiplier() == 1.5F,
					"Clamp persisted Freecam sprint minimum");
			Files.writeString(file, "{\"freecamTurnSensitivityLevelIndex\":99}");
			require(new CheatConfig(file, 4).freecamTurnSensitivity() == 0.30F,
					"Clamp persisted Freecam turn sensitivity maximum");
			Files.writeString(file, "{\"freecamTurnSensitivityLevelIndex\":-1}");
			require(new CheatConfig(file, 4).freecamTurnSensitivity() == 0.05F,
					"Clamp persisted Freecam turn sensitivity minimum");
		} finally {
			try (var paths = Files.list(directory)) {
				for (Path path : paths.toList()) {
					Files.deleteIfExists(path);
				}
			}
			Files.deleteIfExists(directory);
		}
	}

	private static void requireVec(Vec3 actual, Vec3 expected, String message) {
		requireNear(actual.x, expected.x, message + " X");
		requireNear(actual.y, expected.y, message + " Y");
		requireNear(actual.z, expected.z, message + " Z");
	}

	private static void requireNear(double actual, double expected, String message) {
		require(Math.abs(actual - expected) < 0.0001, message + ": expected " + expected + ", got " + actual);
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
