package de.noahtheis13.shaderzen.client;

import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.world.phys.Vec3;

public final class AimAssistMathSmoke {
	private AimAssistMathSmoke() {
	}

	public static void main(String[] args) throws Exception {
		AimAssistMath.Rotation rotation = AimAssistMath.rotationTo(
				new Vec3(0.0, 0.0, 0.0), new Vec3(0.0, 2.0, 5.0));
		requireNear(rotation.yaw(), 0.0F, "Rotation yaw");
		requireNear(rotation.pitch(), (float) (-Math.atan2(2.0, 5.0) * 180.0 / Math.PI), "Rotation pitch");
		AimAssistMath.Rotation east = AimAssistMath.rotationTo(
				new Vec3(0.0, 0.0, 0.0), new Vec3(5.0, 0.0, 0.0));
		requireNear(east.yaw(), -90.0F, "East yaw");
		requireNear(east.pitch(), 0.0F, "Level pitch");

		requireNear(AimAssistMath.stepTowards(179.0F, -179.0F, 1.0F, 12.0F), 2.0F,
				"Positive yaw wrap");
		requireNear(AimAssistMath.stepTowards(-179.0F, 179.0F, 1.0F, 12.0F), -2.0F,
				"Negative yaw wrap");
		requireNear(AimAssistMath.stepTowards(0.0F, 90.0F, 1.0F, 12.0F), 12.0F,
				"Maximum step");
		requireNear(AimAssistMath.stepTowards(0.0F, 30.0F, 0.20F, 12.0F), 6.0F,
				"Scaled step");
		requireNear(AimAssistMath.stepTowards(0.0F, 90.0F, 0.20F, 12.0F), 12.0F,
				"Scaled step clamp");
		requireNear(AimAssistMath.MAX_STEP_DEGREES, 4.0F, "Subtle maximum step");
		requireNear(AimAssistMath.stepTowards(0.0F, 90.0F, 1.0F, AimAssistMath.MAX_STEP_DEGREES), 4.0F,
				"Subtle step clamp");
		requireNear(AimAssistMath.stepTowards(0.0F, 0.1F, 0.20F, AimAssistMath.MAX_STEP_DEGREES), 0.0F,
				"Ignore tiny camera corrections");
		requireNear(AimAssistMath.stepTowards(0.0F, 1.0F, 0.20F, AimAssistMath.MAX_STEP_DEGREES), 0.20F,
				"Preserve visible camera corrections");
		require(AimAssistMath.shouldKeepTarget(0.90, 0.95), "Keep similar previous target");
		require(!AimAssistMath.shouldKeepTarget(0.80, 0.95), "Switch to clearly better target");
		require(!AimAssistMath.shouldKeepTarget(Double.NaN, 0.95), "Reject invalid target alignment");
		require(AimAssistMath.shouldKeepTarget(0.92, 0.95, 0.04), "Keep target within custom margin");
		require(!AimAssistMath.shouldKeepTarget(0.92, 0.95, 0.02), "Switch target outside custom margin");
		require(AimAssistMath.shouldKeepTarget(0.95, 0.95, 0.0), "Zero margin keeps equally aligned target");
		require(!AimAssistMath.shouldKeepTarget(0.90, 0.95, 0.0), "Zero margin requires best alignment");
		require(!AimAssistMath.shouldKeepTarget(0.90, 0.95, -0.01), "Reject negative target margin");
		require(!AimAssistMath.shouldKeepTarget(0.90, 0.95, Double.NaN), "Reject non-finite target margin");
		requireNear(AimAssistMath.stepTowards(Float.NaN, 10.0F, 1.0F, 12.0F), 0.0F,
				"Reject non-finite current rotation");
		requireNear(AimAssistMath.stepTowards(0.0F, Float.POSITIVE_INFINITY, 1.0F, 12.0F), 0.0F,
				"Reject non-finite target rotation");
		requireNear(AimAssistMath.stepTowards(0.0F, 10.0F, Float.NaN, 12.0F), 0.0F,
				"Reject non-finite strength");
		requireNear(AimAssistMath.stepTowards(0.0F, 10.0F, 1.0F, Float.NaN), 0.0F,
				"Reject non-finite maximum step");
		requireNear(AimAssistMath.stepTowards(0.0F, 10.0F, 0.0F, 12.0F), 0.0F,
				"Reject zero strength");

		Vec3 look = new Vec3(0.0, 0.0, -1.0);
		requireNear(AimAssistMath.alignment(look, look), 1.0, "Direct look alignment");
		requireNear(AimAssistMath.alignment(look, new Vec3(0.0, 0.0, 0.0)), -1.0,
				"Zero direction alignment");
		requireNear(AimAssistMath.alignment(new Vec3(0.0, 0.0, 0.0), look), -1.0,
				"Zero look alignment");
		requireNear(AimAssistMath.alignment(new Vec3(Double.NaN, 0.0, 0.0), look), -1.0,
				"Non-finite alignment");
		require(AimAssistMath.inFieldOfView(look, direction(44.0), 90.0), "44 degrees inside FOV");
		require(!AimAssistMath.inFieldOfView(look, direction(46.0), 90.0), "46 degrees outside FOV");
		require(!AimAssistMath.inFieldOfView(look, new Vec3(0.0, 0.0, 1.0), 90.0),
				"Target behind player outside FOV");
		require(!AimAssistMath.inFieldOfView(look, new Vec3(0.0, 0.0, 0.0), 90.0),
				"Zero direction outside FOV");
		require(!AimAssistMath.inFieldOfView(look, look, Double.NaN), "Reject non-finite FOV");
		require(!AimAssistMath.inFieldOfView(look, look, -1.0), "Reject negative FOV");
		require(!AimAssistMath.inFieldOfView(look, look, 181.0), "Reject excessive FOV");
		testSettings();
		System.out.println("Aim Assist math smoke test passed.");
	}

	private static void testSettings() throws Exception {
		Path directory = Files.createTempDirectory("shaderzen-aim-settings-test-");
		try {
			Path file = directory.resolve("shaderzen.json");
			CheatConfig config = new CheatConfig(file, 4);
			require(config.aimAssistFov() == 90.0F && config.aimAssistMaxStep() == 4.0F
					&& config.aimAssistTargetMargin() == 0.08F,
					"Default Aim Assist FOV, maximum step and target margin");
			require(config.cycleAimAssistFov() == 3, "Cycle Aim Assist FOV");
			require(config.cycleAimAssistMaxStep() == 3, "Cycle Aim Assist maximum step");
			require(config.cycleAimAssistTargetMargin() == 3, "Cycle Aim Assist target margin");
			require(config.aimAssistFov() == 120.0F && config.aimAssistMaxStep() == 6.0F
					&& config.aimAssistTargetMargin() == 0.12F,
					"Apply changed Aim Assist FOV, maximum step and target margin");
			String exported = config.exportJson();
			require(exported.contains("aimAssistFovLevelIndex"), "Export Aim Assist FOV");
			require(exported.contains("aimAssistMaxStepLevelIndex"), "Export Aim Assist maximum step");
			require(exported.contains("aimAssistTargetMarginLevelIndex"), "Export Aim Assist target margin");
			CheatConfig reloaded = new CheatConfig(file, 4);
			require(reloaded.aimAssistFov() == 120.0F && reloaded.aimAssistMaxStep() == 6.0F
					&& reloaded.aimAssistTargetMargin() == 0.12F,
					"Persist Aim Assist FOV, maximum step and target margin");
			Files.writeString(file, "{}");
			CheatConfig imported = new CheatConfig(file, 4);
			require(imported.importJson(exported), "Import Aim Assist settings");
			require(imported.aimAssistFov() == 120.0F && imported.aimAssistMaxStep() == 6.0F
					&& imported.aimAssistTargetMargin() == 0.12F,
					"Profile restores Aim Assist FOV, maximum step and target margin");
			Files.writeString(file,
					"{\"aimAssistFovLevelIndex\":99,\"aimAssistMaxStepLevelIndex\":-1,"
							+ "\"aimAssistTargetMarginLevelIndex\":99}");
			CheatConfig clamped = new CheatConfig(file, 4);
			require(clamped.aimAssistFov() == 180.0F && clamped.aimAssistMaxStep() == 1.0F
					&& clamped.aimAssistTargetMargin() == 0.20F,
					"Clamp persisted Aim Assist FOV, maximum step and target margin");
		} finally {
			try (var paths = Files.list(directory)) {
				for (Path path : paths.toList()) {
					Files.deleteIfExists(path);
				}
			}
			Files.deleteIfExists(directory);
		}
	}

	private static Vec3 direction(double yawDegrees) {
		double radians = Math.toRadians(yawDegrees);
		return new Vec3(Math.sin(radians), 0.0, -Math.cos(radians));
	}

	private static void requireNear(float actual, float expected, String message) {
		require(Math.abs(actual - expected) < 0.0001F, message + ": expected " + expected + ", got " + actual);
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
