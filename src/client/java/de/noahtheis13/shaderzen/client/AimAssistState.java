package de.noahtheis13.shaderzen.client;

import de.noahtheis13.shaderzen.client.rust.NativeCheatState;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class AimAssistState {
	private static final float TURN_SCALE = 0.15F;
	private static UUID previousTargetId;

	private AimAssistState() {
	}

	public static void tick(Minecraft minecraft, CheatConfig config, long flags) {
		if ((flags & NativeCheatState.AIM_ASSIST_ENABLED) == 0 || minecraft.gui.screen() != null) {
			previousTargetId = null;
			return;
		}
		LocalPlayer player = minecraft.player;
		ClientLevel level = minecraft.level;
		if (player == null || level == null || !player.isAlive() || player.isSpectator()) {
			previousTargetId = null;
			return;
		}
		LivingEntity target = findTarget(
				player,
				level,
				config.aimAssistRange(),
				config.aimAssistFov(),
				config.aimAssistTargetMargin()
		);
		if (target == null) {
			previousTargetId = null;
			return;
		}
		previousTargetId = target.getUUID();
		AimAssistMath.Rotation rotation = AimAssistMath.rotationTo(player.getEyePosition(), target.getEyePosition());
		float yawStep = AimAssistMath.stepTowards(
				player.getYRot(), rotation.yaw(), config.aimAssistStrength(), config.aimAssistMaxStep());
		float pitchStep = AimAssistMath.stepTowards(
				player.getXRot(), rotation.pitch(), config.aimAssistStrength(), config.aimAssistMaxStep());
		if (yawStep != 0.0F || pitchStep != 0.0F) {
			player.turn(yawStep / TURN_SCALE, pitchStep / TURN_SCALE);
			player.setYHeadRot(player.getYRot());
		}
	}

	private static LivingEntity findTarget(
			LocalPlayer player,
			ClientLevel level,
			float range,
			float fov,
			float targetMargin
	) {
		Vec3 look = player.getLookAngle();
		Vec3 eyePosition = player.getEyePosition();
		LivingEntity best = null;
		LivingEntity previous = null;
		double bestAlignment = -1.0;
		double previousAlignment = -1.0;
		double bestDistance = Double.MAX_VALUE;
		for (Entity entity : level.entitiesForRendering()) {
			if (!(entity instanceof LivingEntity target)
					|| target == player
					|| !target.isAlive()
					|| target.isSpectator()
					|| !target.isAttackable()
					|| player.isAlliedTo(target)) {
				continue;
			}
			double distanceSq = player.distanceToSqr(target);
			if (distanceSq > range * range) {
				continue;
			}
			Vec3 direction = target.getEyePosition().subtract(eyePosition);
			if (!AimAssistMath.inFieldOfView(look, direction, fov)
					|| !player.hasLineOfSight(target)) {
				continue;
			}
			double alignment = AimAssistMath.alignment(look, direction);
			if (target.getUUID().equals(previousTargetId)) {
				previous = target;
				previousAlignment = alignment;
			}
			if (alignment > bestAlignment || (alignment == bestAlignment && distanceSq < bestDistance)) {
				best = target;
				bestAlignment = alignment;
				bestDistance = distanceSq;
			}
		}
		if (previous != null && previous != best
				&& AimAssistMath.shouldKeepTarget(previousAlignment, bestAlignment, targetMargin)) {
			return previous;
		}
		return best;
	}
}
