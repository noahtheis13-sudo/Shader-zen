package de.noahtheis13.shaderzen.client;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;

public final class CritState {
	private static final ThreadLocal<Integer> ACTIVE_ATTACKS = ThreadLocal.withInitial(() -> 0);

	private CritState() {
	}

	public static Snapshot begin(Player player) {
		Snapshot snapshot = new Snapshot(player.fallDistance, player.onGround(), player.isSprinting());
		player.fallDistance = critFallDistance(snapshot.fallDistance());
		player.setOnGround(false);
		player.setSprinting(false);
		enterVisualSuppression();
		return snapshot;
	}

	public static void restore(Player player, Snapshot snapshot) {
		try {
			player.fallDistance = snapshot.fallDistance();
			player.setOnGround(snapshot.onGround());
			player.setSprinting(snapshot.sprinting());
		} finally {
			exitVisualSuppression();
		}
	}

	public static boolean isApplying() {
		return ACTIVE_ATTACKS.get() > 0;
	}

	public static boolean shouldSuppressSound(SoundEvent sound) {
		return isApplying() && sound == SoundEvents.PLAYER_ATTACK_CRIT;
	}

	public static boolean shouldSuppressParticles() {
		return isApplying();
	}

	static void enterVisualSuppression() {
		ACTIVE_ATTACKS.set(ACTIVE_ATTACKS.get() + 1);
	}

	static void exitVisualSuppression() {
		int depth = ACTIVE_ATTACKS.get();
		if (depth <= 1) {
			ACTIVE_ATTACKS.remove();
		} else {
			ACTIVE_ATTACKS.set(depth - 1);
		}
	}

	static double critFallDistance(double previousFallDistance) {
		return Double.isFinite(previousFallDistance) ? Math.max(1.0, previousFallDistance) : 1.0;
	}

	public record Snapshot(double fallDistance, boolean onGround, boolean sprinting) {
	}
}
