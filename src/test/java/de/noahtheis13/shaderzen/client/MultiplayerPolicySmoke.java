package de.noahtheis13.shaderzen.client;

import de.noahtheis13.shaderzen.client.rust.NativeCheatState;

public final class MultiplayerPolicySmoke {
	private MultiplayerPolicySmoke() {
	}

	public static void main(String[] args) {
		long visualFlags = NativeCheatState.FULLBRIGHT_ENABLED
				| NativeCheatState.FREECAM_ENABLED
				| NativeCheatState.XRAY_ENABLED
				| NativeCheatState.ENTITY_ESP_ENABLED
				| NativeCheatState.BLOCK_ESP_ENABLED
				| NativeCheatState.NO_FOG_ENABLED;
		require(MultiplayerPolicy.VISUAL_FEATURES == visualFlags, "Exact multiplayer visual mask");
		long[] visualFeatures = {
			NativeCheatState.FULLBRIGHT_ENABLED,
			NativeCheatState.FREECAM_ENABLED,
			NativeCheatState.XRAY_ENABLED,
			NativeCheatState.ENTITY_ESP_ENABLED,
			NativeCheatState.BLOCK_ESP_ENABLED,
			NativeCheatState.NO_FOG_ENABLED
		};
		for (long feature : visualFeatures) {
			require(MultiplayerPolicy.isFeatureAllowed(feature, false), "Allow multiplayer visual");
			require(MultiplayerPolicy.isFeatureAllowed(feature, true), "Allow singleplayer visual");
		}
		require(!MultiplayerPolicy.isFeatureAllowed(0, false), "Reject empty feature");
		require(!MultiplayerPolicy.isFeatureAllowed(NativeCheatState.FLY_ENABLED, false), "Block multiplayer Fly");
		require(!MultiplayerPolicy.isFeatureAllowed(NativeCheatState.AUTO_ATTACK_ENABLED, false),
				"Block multiplayer Kill Aura");
		require(MultiplayerPolicy.isFeatureAllowed(NativeCheatState.FLY_ENABLED, true), "Allow singleplayer Fly");

		long mixed = visualFlags | NativeCheatState.FLY_ENABLED | NativeCheatState.SPEED_ENABLED;
		require(MultiplayerPolicy.allowedFeatures(mixed, false) == visualFlags, "Filter server features");
		require(MultiplayerPolicy.allowedFeatures(mixed, true) == mixed, "Preserve singleplayer features");
		require(MultiplayerPolicy.canRunClientOnly(visualFlags, false), "Keep visuals active in multiplayer");
		require(MultiplayerPolicy.canRunClientOnly(0, false), "Allow empty client tick");
		require(!MultiplayerPolicy.canRunClientOnly(mixed, false), "Reset server features in multiplayer");
		require(!MultiplayerPolicy.canRunClientOnly(visualFlags, true), "Reset persistent server automation");
		System.out.println("Multiplayer policy smoke test passed.");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
