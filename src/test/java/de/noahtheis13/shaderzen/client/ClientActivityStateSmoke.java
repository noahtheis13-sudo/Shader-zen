package de.noahtheis13.shaderzen.client;

public final class ClientActivityStateSmoke {
	private ClientActivityStateSmoke() {
	}

	public static void main(String[] args) {
		ClientActivityState state = new ClientActivityState();
		require(state.shouldSendAntiAfk(true), "AntiAFK sends immediately when enabled");
		for (int tick = 0; tick < ClientActivityState.ANTI_AFK_INTERVAL_TICKS - 1; tick++) {
			require(!state.shouldSendAntiAfk(true), "AntiAFK waits between activity packets");
		}
		require(state.shouldSendAntiAfk(true), "AntiAFK sends after the configured interval");
		require(!state.shouldSendAntiAfk(false), "Disabled AntiAFK does not send");
		require(state.shouldSendAntiAfk(true), "Re-enabled AntiAFK sends immediately");

		require(state.shouldRespawn(true), "AutoRespawn reacts to a new death screen");
		for (int tick = 0; tick < 19; tick++) {
			require(!state.shouldRespawn(true), "AutoRespawn respects its retry delay");
		}
		require(state.shouldRespawn(true), "AutoRespawn retries after twenty ticks");
		require(!state.shouldRespawn(false), "Closing the death screen resets AutoRespawn");
		require(state.shouldRespawn(true), "A later death screen triggers AutoRespawn again");

		state.reset();
		require(state.shouldSendAntiAfk(true), "Reset clears AntiAFK cooldown");
		require(state.shouldRespawn(true), "Reset clears AutoRespawn state");
		System.out.println("Client activity smoke test passed.");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
