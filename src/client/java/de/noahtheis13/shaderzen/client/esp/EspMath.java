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

	public static ScreenBox projectBox(Vec3[] projectedCorners, int width, int height) {
		if (width <= 0 || height <= 0 || projectedCorners == null || projectedCorners.length == 0) {
			return null;
		}
		double minimumX = Double.POSITIVE_INFINITY;
		double minimumY = Double.POSITIVE_INFINITY;
		double maximumX = Double.NEGATIVE_INFINITY;
		double maximumY = Double.NEGATIVE_INFINITY;
		for (Vec3 projected : projectedCorners) {
			if (projected == null
					|| !Double.isFinite(projected.x)
					|| !Double.isFinite(projected.y)
					|| !Double.isFinite(projected.z)
					|| projected.z < -1.0
					|| projected.z > 1.0) {
				return null;
			}
			double x = (projected.x + 1.0) * 0.5 * (width - 1);
			double y = (1.0 - projected.y) * 0.5 * (height - 1);
			if (!Double.isFinite(x) || !Double.isFinite(y)) {
				return null;
			}
			minimumX = Math.min(minimumX, x);
			minimumY = Math.min(minimumY, y);
			maximumX = Math.max(maximumX, x);
			maximumY = Math.max(maximumY, y);
		}
		if (maximumX < 0.0
				|| minimumX > width - 1
				|| maximumY < 0.0
				|| minimumY > height - 1) {
			return null;
		}
		int left = (int) Math.floor(clamp(minimumX, 0.0, width - 1));
		int top = (int) Math.floor(clamp(minimumY, 0.0, height - 1));
		int right = (int) Math.ceil(clamp(maximumX, 0.0, width - 1));
		int bottom = (int) Math.ceil(clamp(maximumY, 0.0, height - 1));
		return new ScreenBox(left, top, right, bottom);
	}

	private static double clamp(double value, double minimum, double maximum) {
		return Math.max(minimum, Math.min(value, maximum));
	}

	public record ScreenPoint(int x, int y) {
	}

	public record ScreenBox(int left, int top, int right, int bottom) {
	}
}
