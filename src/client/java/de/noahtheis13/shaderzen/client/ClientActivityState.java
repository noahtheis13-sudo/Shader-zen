package de.noahtheis13.shaderzen.client;

public final class ClientActivityState {
	public static final int ANTI_AFK_INTERVAL_TICKS = 200;
	private static final int RESPAWN_RETRY_TICKS = 20;

	private boolean deathScreenSeen;
	private int respawnCooldown;
	private int antiAfkCooldown;

	public boolean shouldRespawn(boolean deathScreen) {
		return shouldRespawn(deathScreen, RESPAWN_RETRY_TICKS);
	}

	public boolean shouldRespawn(boolean deathScreen, int intervalTicks) {
		int interval = Math.max(1, intervalTicks);
		if (!deathScreen) {
			deathScreenSeen = false;
			respawnCooldown = 0;
			return false;
		}
		if (!deathScreenSeen) {
			deathScreenSeen = true;
			respawnCooldown = interval - 1;
			return true;
		}
		if (respawnCooldown > 0) {
			respawnCooldown--;
			return false;
		}
		respawnCooldown = interval - 1;
		return true;
	}

	public boolean shouldSendAntiAfk(boolean enabled) {
		return shouldSendAntiAfk(enabled, ANTI_AFK_INTERVAL_TICKS);
	}

	public boolean shouldSendAntiAfk(boolean enabled, int intervalTicks) {
		int interval = Math.max(1, intervalTicks);
		if (!enabled) {
			antiAfkCooldown = 0;
			return false;
		}
		if (antiAfkCooldown > 0) {
			antiAfkCooldown--;
			return false;
		}
		antiAfkCooldown = interval - 1;
		return true;
	}

	public void reset() {
		deathScreenSeen = false;
		respawnCooldown = 0;
		antiAfkCooldown = 0;
	}
}
