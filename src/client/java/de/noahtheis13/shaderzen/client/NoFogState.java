package de.noahtheis13.shaderzen.client;

public final class NoFogState {
	private static volatile boolean enabled;

	private NoFogState() {
	}

	public static boolean enabled() {
		return enabled;
	}

	public static void setEnabled(boolean newEnabled) {
		enabled = newEnabled;
	}
}
