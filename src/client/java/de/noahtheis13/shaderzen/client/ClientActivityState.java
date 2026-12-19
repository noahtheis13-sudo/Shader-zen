package de.noahtheis13.shaderzen.client;

public final class ClientActivityState {
	public static final int ANTI_AFK_INTERVAL_TICKS = 200;
	private static final int RESPAWN_RETRY_TICKS = 20;

	private boolean deathScreenSeen;
	private int respawnCooldown;
	private int antiAfkCooldown;

	public boolean shouldRespawn(boolean deathScreen) {
		if (!deathScreen) {
			deathScreenSeen = false;
			respawnCooldown = 0;
			return false;
		}
		if (!deathScreenSeen) {
			deathScreenSeen = true;
			respawnCooldown = RESPAWN_RETRY_TICKS - 1;
			return true;
		}
		if (respawnCooldown > 0) {
			respawnCooldown--;
			return false;
		}
		respawnCooldown = RESPAWN_RETRY_TICKS - 1;
		return true;
	}

	public boolean shouldSendAntiAfk(boolean enabled) {
		if (!enabled) {
			antiAfkCooldown = 0;
			return false;
		}
		if (antiAfkCooldown > 0) {
			antiAfkCooldown--;
			return false;
		}
		antiAfkCooldown = ANTI_AFK_INTERVAL_TICKS - 1;
		return true;
	}

	public void reset() {
		deathScreenSeen = false;
		respawnCooldown = 0;
		antiAfkCooldown = 0;
	}
}
