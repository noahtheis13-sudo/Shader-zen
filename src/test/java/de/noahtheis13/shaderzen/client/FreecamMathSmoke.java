package de.noahtheis13.shaderzen.client;

import net.minecraft.world.phys.Vec3;

public final class FreecamMathSmoke {
	private FreecamMathSmoke() {
	}

	public static void main(String[] args) {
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
		System.out.println("Freecam math smoke test passed.");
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
