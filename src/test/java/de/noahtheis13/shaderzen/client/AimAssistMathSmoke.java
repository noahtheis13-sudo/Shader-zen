package de.noahtheis13.shaderzen.client;

import net.minecraft.world.phys.Vec3;

public final class AimAssistMathSmoke {
	private AimAssistMathSmoke() {
	}

	public static void main(String[] args) {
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
		System.out.println("Aim Assist math smoke test passed.");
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
