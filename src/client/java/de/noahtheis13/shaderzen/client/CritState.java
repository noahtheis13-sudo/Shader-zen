package de.noahtheis13.shaderzen.client;

import net.minecraft.world.entity.player.Player;

public final class CritState {
	private CritState() {
	}

	public static Snapshot begin(Player player) {
		Snapshot snapshot = new Snapshot(player.fallDistance, player.onGround(), player.isSprinting());
		player.fallDistance = critFallDistance(snapshot.fallDistance());
		player.setOnGround(false);
		player.setSprinting(false);
		return snapshot;
	}

	public static void restore(Player player, Snapshot snapshot) {
		player.fallDistance = snapshot.fallDistance();
		player.setOnGround(snapshot.onGround());
		player.setSprinting(snapshot.sprinting());
	}

	static double critFallDistance(double previousFallDistance) {
		return Double.isFinite(previousFallDistance) ? Math.max(1.0, previousFallDistance) : 1.0;
	}

	public record Snapshot(double fallDistance, boolean onGround, boolean sprinting) {
	}
}
