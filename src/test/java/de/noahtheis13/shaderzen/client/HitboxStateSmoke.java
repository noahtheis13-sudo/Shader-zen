package de.noahtheis13.shaderzen.client;

import net.minecraft.world.phys.AABB;

public final class HitboxStateSmoke {
	private HitboxStateSmoke() {
	}

	public static void main(String[] args) {
		AABB original = new AABB(-0.3, 4.0, -0.3, 0.3, 5.8, 0.3);
		assertBox(HitboxState.scaleBox(original, 2.0), -0.6, 4.0, -0.6, 0.6, 7.6, 0.6,
				"Double hitbox");
		assertBox(HitboxState.scaleBox(original, 0.5), -0.15, 4.0, -0.15, 0.15, 4.9, 0.15,
				"Half hitbox");
		assertBox(HitboxState.scaleBox(original, 1.0, 2.0), -0.6, 4.0, -0.6, 0.6, 5.8, 0.6,
				"Double width without changing height");
		assertBox(HitboxState.scaleBox(original, 2.0, 1.0), -0.3, 4.0, -0.3, 0.3, 7.6, 0.3,
				"Double height without changing width");
		assertBox(HitboxState.scaleBox(original, 2.0, 3.0), -0.9, 4.0, -0.9, 0.9, 7.6, 0.9,
				"Independent height and width");
		require(HitboxState.scaleBox(original, 1.0) == original, "Identity must preserve the original box");
		require(HitboxState.scaleBox(original, 1.0, 1.0) == original,
				"Independent identity must preserve the original box");
		require(HitboxState.scaleBox(original, 1.0, 0.0) == original, "Reject zero width scale");
		require(HitboxState.scaleBox(original, 1.0, Double.NaN) == original, "Reject NaN width scale");
		require(HitboxState.scaleBox(original, 0.0) == original, "Reject zero scale");
		require(HitboxState.scaleBox(original, -1.0) == original, "Reject negative scale");
		require(HitboxState.scaleBox(original, Double.NaN) == original, "Reject NaN scale");
		require(HitboxState.scaleBox(original, Double.POSITIVE_INFINITY) == original,
				"Reject infinite scale");
		require(HitboxState.scaleBox(null, 2.0) == null, "Accept null box");
		AABB invalid = new AABB(Double.NaN, 0.0, 0.0, 1.0, 1.0, 1.0);
		require(HitboxState.scaleBox(invalid, 2.0) == invalid, "Reject non-finite box");
		AABB overflowing = new AABB(0.0, 0.0, 0.0, Double.MAX_VALUE, Double.MAX_VALUE, 1.0);
		require(HitboxState.scaleBox(overflowing, 2.0) == overflowing, "Reject overflowing result");

		AABB offset = new AABB(9.0, -3.0, 20.0, 11.0, -1.0, 24.0);
		assertBox(HitboxState.scaleBox(offset, 3.0), 7.0, -3.0, 16.0, 13.0, 3.0, 28.0,
				"Scale around horizontal center and feet");
		System.out.println("Hitbox state smoke test passed.");
	}

	private static void assertBox(AABB box, double minX, double minY, double minZ,
			double maxX, double maxY, double maxZ, String message) {
		requireNear(box.minX, minX, message + " minX");
		requireNear(box.minY, minY, message + " minY");
		requireNear(box.minZ, minZ, message + " minZ");
		requireNear(box.maxX, maxX, message + " maxX");
		requireNear(box.maxY, maxY, message + " maxY");
		requireNear(box.maxZ, maxZ, message + " maxZ");
	}

	private static void requireNear(double actual, double expected, String message) {
		require(Math.abs(actual - expected) < 0.000001,
				message + ": expected " + expected + ", got " + actual);
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
