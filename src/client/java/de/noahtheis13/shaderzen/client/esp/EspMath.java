package de.noahtheis13.shaderzen.client.esp;

import net.minecraft.world.phys.Vec3;

public final class EspMath {
	private EspMath() {
	}

	public static boolean isWithinRange(double distanceSq, double range) {
		return Double.isFinite(distanceSq)
				&& Double.isFinite(range)
				&& distanceSq >= 0.0
				&& range >= 0.0
				&& distanceSq <= range * range;
	}

	public static ScreenPoint project(Vec3 projected, int width, int height) {
		if (width <= 0 || height <= 0
				|| !Double.isFinite(projected.x)
				|| !Double.isFinite(projected.y)
				|| !Double.isFinite(projected.z)
				|| projected.z < -1.0
				|| projected.z > 1.0
				|| Math.abs(projected.x) > 1.0
				|| Math.abs(projected.y) > 1.0) {
			return null;
		}
		int x = (int) Math.round((projected.x + 1.0) * 0.5 * (width - 1));
		int y = (int) Math.round((1.0 - projected.y) * 0.5 * (height - 1));
		return new ScreenPoint(x, y);
	}

	public record ScreenPoint(int x, int y) {
	}
}
