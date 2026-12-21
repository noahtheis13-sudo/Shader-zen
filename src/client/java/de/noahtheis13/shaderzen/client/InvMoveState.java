package de.noahtheis13.shaderzen.client;

public final class InvMoveState {
	private static boolean enabled;

	private InvMoveState() {
	}

	public static boolean enabled() {
		return enabled;
	}

	public static void setEnabled(boolean newEnabled) {
		enabled = newEnabled;
	}
}
