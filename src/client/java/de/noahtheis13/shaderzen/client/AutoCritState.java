package de.noahtheis13.shaderzen.client;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class AutoCritState {
	private static final ThreadLocal<CritState.Snapshot> SERVER_SNAPSHOT = new ThreadLocal<>();
	private static volatile boolean enabled;

	private AutoCritState() {
	}

	public static void setEnabled(boolean newEnabled) {
		enabled = newEnabled;
	}

	public static void beginServerAttack(ServerPlayer player) {
		if (!enabled || SERVER_SNAPSHOT.get() != null || !canApply(player)) {
			return;
		}
		SERVER_SNAPSHOT.set(CritState.begin(player));
	}

	public static void finishServerAttack(ServerPlayer player) {
		CritState.Snapshot snapshot = SERVER_SNAPSHOT.get();
		if (snapshot == null) {
			return;
		}
		SERVER_SNAPSHOT.remove();
		CritState.restore(player, snapshot);
	}

	private static boolean canApply(ServerPlayer player) {
		if (!player.isAlive() || player.isSpectator()) {
			return false;
		}
		MinecraftServer server = player.level().getServer();
		return server != null
				&& server.isSingleplayer()
				&& server.isSingleplayerOwner(player.nameAndId());
	}
}
