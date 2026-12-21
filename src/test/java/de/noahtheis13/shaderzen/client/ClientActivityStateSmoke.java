package de.noahtheis13.shaderzen.client;

import java.nio.file.Files;
import java.nio.file.Path;

public final class ClientActivityStateSmoke {
	private ClientActivityStateSmoke() {
	}

	public static void main(String[] args) throws Exception {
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

		ClientActivityState custom = new ClientActivityState();
		require(custom.shouldSendAntiAfk(true, 3), "Custom AntiAFK sends immediately");
		require(!custom.shouldSendAntiAfk(true, 3) && !custom.shouldSendAntiAfk(true, 3),
				"Custom AntiAFK waits two ticks");
		require(custom.shouldSendAntiAfk(true, 3), "Custom AntiAFK uses three-tick interval");
		ClientActivityState clampedActivity = new ClientActivityState();
		require(clampedActivity.shouldSendAntiAfk(true, 0), "AntiAFK clamps zero interval");
		require(clampedActivity.shouldSendAntiAfk(true, -5), "AntiAFK clamps negative interval to one");
		require(custom.shouldRespawn(true, 3), "Custom AutoRespawn reacts immediately");
		require(!custom.shouldRespawn(true, 3) && !custom.shouldRespawn(true, 3),
				"Custom AutoRespawn waits two ticks");
		require(custom.shouldRespawn(true, 3), "Custom AutoRespawn uses three-tick interval");
		require(clampedActivity.shouldRespawn(true, 0), "AutoRespawn clamps zero interval");
		require(clampedActivity.shouldRespawn(true, -5), "AutoRespawn clamps negative interval to one");
		testConfig();
		System.out.println("Client activity smoke test passed.");
	}

	private static void testConfig() throws Exception {
		Path directory = Files.createTempDirectory("shaderzen-activity-settings-test-");
		try {
			Path file = directory.resolve("shaderzen.json");
			CheatConfig config = new CheatConfig(file, 4);
			require(config.antiAfkIntervalTicks() == 200 && config.autoRespawnIntervalTicks() == 20,
					"Default activity intervals");
			config.setAntiAfkIntervalTicks(250);
			config.setAutoRespawnIntervalTicks(30);
			require(config.antiAfkIntervalTicks() == 250 && config.autoRespawnIntervalTicks() == 30,
					"Set direct activity intervals");
			String exported = config.exportJson();
			for (String key : new String[] {
				"antiAfkIntervalTicks", "antiAfkIntervalLevelIndex",
				"autoRespawnIntervalTicks", "autoRespawnIntervalLevelIndex"
			}) {
				require(exported.contains(key), "Export activity key " + key);
			}
			CheatConfig reloaded = new CheatConfig(file, 4);
			require(reloaded.antiAfkIntervalTicks() == 250 && reloaded.autoRespawnIntervalTicks() == 30,
					"Persist direct activity intervals");
			require(reloaded.cycleAntiAfkInterval() == 3 && reloaded.antiAfkIntervalTicks() == 400,
					"Cycle AntiAFK from closest level");
			require(reloaded.cycleAutoRespawnInterval() == 4 && reloaded.autoRespawnIntervalTicks() == 40,
					"Cycle AutoRespawn from closest level");
			long revision = reloaded.revision();
			reloaded.setAntiAfkIntervalTicks(400);
			reloaded.setAutoRespawnIntervalTicks(40);
			require(reloaded.revision() == revision, "Unchanged activity intervals do not save");
			require(reloaded.setAntiAfkIntervalTicks(0) == CheatConfig.ANTI_AFK_INTERVAL_MIN,
					"Clamp AntiAFK setter minimum");
			require(reloaded.setAutoRespawnIntervalTicks(1000) == CheatConfig.AUTO_RESPAWN_INTERVAL_MAX,
					"Clamp AutoRespawn setter maximum");
			Files.writeString(file, "{\"antiAfkIntervalTicks\":0,\"autoRespawnIntervalTicks\":1000}");
			CheatConfig clamped = new CheatConfig(file, 4);
			require(clamped.antiAfkIntervalTicks() == CheatConfig.ANTI_AFK_INTERVAL_MIN
					&& clamped.autoRespawnIntervalTicks() == CheatConfig.AUTO_RESPAWN_INTERVAL_MAX,
					"Clamp persisted activity intervals");
			Files.writeString(file, "{}");
			CheatConfig imported = new CheatConfig(file, 4);
			require(imported.importJson(exported), "Import activity intervals");
			require(imported.antiAfkIntervalTicks() == 250 && imported.autoRespawnIntervalTicks() == 30,
					"Profile restores activity intervals");
		} finally {
			try (var paths = Files.list(directory)) {
				for (Path path : paths.toList()) {
					Files.deleteIfExists(path);
				}
			}
			Files.deleteIfExists(directory);
		}
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
