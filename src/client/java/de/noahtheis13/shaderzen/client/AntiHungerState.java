package de.noahtheis13.shaderzen.client;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;

public final class AntiHungerState {
	private static volatile boolean enabled;

	private AntiHungerState() {
	}

	public static void setEnabled(boolean newEnabled) {
		enabled = newEnabled;
	}

	public static boolean shouldPreventHunger(Player player) {
		if (!enabled) {
			return false;
		}
		MinecraftServer server = player.level().getServer();
		return server != null
				&& server.isSingleplayer()
				&& server.isSingleplayerOwner(player.nameAndId());
	}
}
