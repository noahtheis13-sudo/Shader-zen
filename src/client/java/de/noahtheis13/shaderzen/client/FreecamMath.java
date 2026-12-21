package de.noahtheis13.shaderzen.client;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class FreecamMath {
	private static final double MIN_LENGTH_SQR = 1.0E-12;

	private FreecamMath() {
	}

	public static Vec3 move(
			Vec3 position,
			float yaw,
			float pitch,
			double forward,
			double left,
			double vertical,
			double speed
	) {
		if (position == null
				|| !position.isFinite()
				|| !Float.isFinite(yaw)
				|| !Float.isFinite(pitch)
				|| !Double.isFinite(forward)
				|| !Double.isFinite(left)
				|| !Double.isFinite(vertical)
				|| !Double.isFinite(speed)
				|| speed <= 0.0) {
			return position;
		}
		double yawRadians = Math.toRadians(yaw);
		double pitchRadians = Math.toRadians(pitch);
		double sinYaw = Math.sin(yawRadians);
		double cosYaw = Math.cos(yawRadians);
		double sinPitch = Math.sin(pitchRadians);
		double cosPitch = Math.cos(pitchRadians);
		double x = -sinYaw * cosPitch * forward + cosYaw * left;
		double y = -sinPitch * forward + vertical;
		double z = cosYaw * cosPitch * forward + sinYaw * left;
		double lengthSqr = x * x + y * y + z * z;
		if (!Double.isFinite(lengthSqr) || lengthSqr <= MIN_LENGTH_SQR) {
			return position;
		}
		double scale = speed / Math.sqrt(lengthSqr);
		return position.add(x * scale, y * scale, z * scale);
	}

	public static Vec3 clampToRange(Vec3 position, Vec3 center, double maxDistance) {
		if (center == null || !center.isFinite()) {
			return position;
		}
		if (position == null || !position.isFinite()) {
			return center;
		}
		if (!Double.isFinite(maxDistance) || maxDistance <= 0.0) {
			return center;
		}
		Vec3 delta = position.subtract(center);
		double distanceSqr = delta.lengthSqr();
		if (!Double.isFinite(distanceSqr)) {
			return center;
		}
		if (distanceSqr <= maxDistance * maxDistance) {
			return position;
		}
		double distance = Math.sqrt(distanceSqr);
		return distance <= 0.0 ? center : center.add(delta.scale(maxDistance / distance));
	}

	public static float lerpAngle(float start, float end, float delta) {
		if (!Float.isFinite(start) || !Float.isFinite(end)) {
			return Float.isFinite(end) ? end : 0.0F;
		}
		float amount = Float.isFinite(delta) ? Mth.clamp(delta, 0.0F, 1.0F) : 1.0F;
		return wrapYaw(start + Mth.wrapDegrees(end - start) * amount);
	}

	public static float clampPitch(float pitch) {
		return Float.isFinite(pitch) ? Mth.clamp(pitch, -90.0F, 90.0F) : 0.0F;
	}

	public static float wrapYaw(float yaw) {
		return Float.isFinite(yaw) ? Mth.wrapDegrees(yaw) : 0.0F;
	}
}
