package de.noahtheis13.shaderzen.client;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class AimAssistMath {
	static final float MAX_STEP_DEGREES = 4.0F;
	private static final float MIN_STEP_DEGREES = 0.05F;
	private static final double TARGET_SWITCH_MARGIN = 0.08;

	private AimAssistMath() {
	}

	public static Rotation rotationTo(Vec3 from, Vec3 target) {
		double x = target.x - from.x;
		double y = target.y - from.y;
		double z = target.z - from.z;
		double horizontal = Math.sqrt(x * x + z * z);
		float yaw = Mth.wrapDegrees((float) (Math.atan2(z, x) * 180.0 / Math.PI) - 90.0F);
		float pitch = Mth.wrapDegrees((float) (-Math.atan2(y, horizontal) * 180.0 / Math.PI));
		return new Rotation(yaw, pitch);
	}

	public static float stepTowards(float current, float target, float strength, float maxStep) {
		if (!Float.isFinite(current) || !Float.isFinite(target)
				|| !Float.isFinite(strength) || !Float.isFinite(maxStep)
				|| strength <= 0.0F || maxStep <= 0.0F) {
			return 0.0F;
		}
		float step = Mth.clamp(Mth.wrapDegrees(target - current) * strength, -maxStep, maxStep);
		return Math.abs(step) < MIN_STEP_DEGREES ? 0.0F : step;
	}

	public static boolean shouldKeepTarget(double currentAlignment, double bestAlignment) {
		return shouldKeepTarget(currentAlignment, bestAlignment, TARGET_SWITCH_MARGIN);
	}

	public static boolean shouldKeepTarget(double currentAlignment, double bestAlignment, double targetMargin) {
		return Double.isFinite(currentAlignment)
				&& Double.isFinite(bestAlignment)
				&& Double.isFinite(targetMargin)
				&& targetMargin >= 0.0
				&& currentAlignment >= bestAlignment - targetMargin;
	}

	public static double alignment(Vec3 look, Vec3 direction) {
		double length = look.length() * direction.length();
		if (!Double.isFinite(length) || length <= 1.0E-12) {
			return -1.0;
		}
		double alignment = look.dot(direction) / length;
		return Double.isFinite(alignment) ? alignment : -1.0;
	}

	public static boolean inFieldOfView(Vec3 look, Vec3 direction, double fovDegrees) {
		if (!Double.isFinite(fovDegrees) || fovDegrees < 0.0 || fovDegrees > 180.0) {
			return false;
		}
		return alignment(look, direction) >= Math.cos(Math.toRadians(fovDegrees) / 2.0);
	}

	public record Rotation(float yaw, float pitch) {
	}
}
