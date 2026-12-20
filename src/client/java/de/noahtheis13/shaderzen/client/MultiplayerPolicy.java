package de.noahtheis13.shaderzen.client;

import de.noahtheis13.shaderzen.client.rust.NativeCheatState;

final class MultiplayerPolicy {
	static final long VISUAL_FEATURES = NativeCheatState.FULLBRIGHT_ENABLED
			| NativeCheatState.FREECAM_ENABLED
			| NativeCheatState.XRAY_ENABLED
			| NativeCheatState.ENTITY_ESP_ENABLED
			| NativeCheatState.BLOCK_ESP_ENABLED
			| NativeCheatState.NO_FOG_ENABLED;

	private MultiplayerPolicy() {
	}

	static boolean isFeatureAllowed(long feature, boolean singleplayer) {
		return singleplayer || feature != 0 && (feature & ~VISUAL_FEATURES) == 0;
	}

	static long allowedFeatures(long flags, boolean singleplayer) {
		return singleplayer ? flags : flags & VISUAL_FEATURES;
	}

	static boolean canRunClientOnly(long enabledFlags, boolean persistentAutomation) {
		return !persistentAutomation && (enabledFlags & ~VISUAL_FEATURES) == 0;
	}
}
