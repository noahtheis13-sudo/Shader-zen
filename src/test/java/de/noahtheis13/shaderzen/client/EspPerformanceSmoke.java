package de.noahtheis13.shaderzen.client;

import java.nio.file.Files;
import java.nio.file.Path;

public final class EspPerformanceSmoke {
	private EspPerformanceSmoke() {
	}

	public static void main(String[] args) throws Exception {
		require(EspTargetPriority.NEAREST.next() == EspTargetPriority.LOOK_CENTER, "Cycle to look center");
		require(EspTargetPriority.LOOK_CENTER.next() == EspTargetPriority.NEAREST, "Cycle priority wrap");
		require(EspTargetPriority.fromString(" look_center ") == EspTargetPriority.LOOK_CENTER,
				"Parse look-center priority");
		require(EspTargetPriority.fromString("invalid") == EspTargetPriority.NEAREST,
				"Invalid priority falls back to nearest");
		require(EspTargetPriority.fromString(null) == EspTargetPriority.NEAREST,
				"Missing priority falls back to nearest");
		require(EspTargetPriority.LOOK_CENTER.translationKey().equals("menu.shaderzen.esp_priority.look_center"),
				"Priority translation key");

		Path directory = Files.createTempDirectory("shaderzen-performance-test-");
		try {
			Path file = directory.resolve("shaderzen.json");
			CheatConfig config = new CheatConfig(file, 4);
			require(config.entityEspScanInterval() == 0, "Default entity scan is every frame");
			require(config.blockEspScanInterval() == 10, "Default block scan interval");
			require(config.entityEspMaxTargets() == 0, "Default entity target limit is unlimited");
			require(config.blockEspMaxTargets() == 128, "Default block target limit");
			require(config.entityEspPriority() == EspTargetPriority.NEAREST, "Default entity priority");
			require(config.blockEspPriority() == EspTargetPriority.NEAREST, "Default block priority");

			require(config.cycleEntityEspScanInterval() == 1, "Cycle entity scan from every frame");
			config.setEntityEspScanInterval(7);
			require(config.cycleEntityEspScanInterval() == 10, "Cycle arbitrary entity scan to next level");
			config.setEntityEspScanInterval(100);
			require(config.cycleEntityEspScanInterval() == 0, "Wrap entity scan interval");
			require(config.cycleBlockEspScanInterval() == 20, "Cycle block scan interval");
			config.setBlockEspScanInterval(100);
			require(config.cycleBlockEspScanInterval() == 1, "Wrap block scan interval");
			require(config.cycleEntityEspMaxTargets() == 16, "Cycle entity limit from unlimited");
			config.setEntityEspMaxTargets(20);
			require(config.cycleEntityEspMaxTargets() == 32, "Cycle arbitrary entity limit");
			config.setEntityEspMaxTargets(512);
			require(config.cycleEntityEspMaxTargets() == 0, "Wrap entity limit to unlimited");
			require(config.cycleBlockEspMaxTargets() == 256, "Cycle block target limit");
			config.setBlockEspMaxTargets(512);
			require(config.cycleBlockEspMaxTargets() == 16, "Wrap block target limit");
			require(config.cycleEntityEspPriority() == EspTargetPriority.LOOK_CENTER, "Cycle entity priority");
			require(config.cycleBlockEspPriority() == EspTargetPriority.LOOK_CENTER, "Cycle block priority");

			config.setEntityEspScanInterval(20);
			config.setBlockEspScanInterval(30);
			config.setEntityEspMaxTargets(64);
			config.setBlockEspMaxTargets(256);
			long revision = config.revision();
			config.setEntityEspScanInterval(20);
			config.setBlockEspScanInterval(30);
			config.setEntityEspMaxTargets(64);
			config.setBlockEspMaxTargets(256);
			config.setEntityEspPriority(EspTargetPriority.LOOK_CENTER);
			config.setBlockEspPriority(EspTargetPriority.LOOK_CENTER);
			require(config.revision() == revision, "Unchanged performance settings do not save");

			CheatConfig loaded = new CheatConfig(file, 4);
			require(loaded.entityEspScanInterval() == 20, "Persist entity scan interval");
			require(loaded.blockEspScanInterval() == 30, "Persist block scan interval");
			require(loaded.entityEspMaxTargets() == 64, "Persist entity target limit");
			require(loaded.blockEspMaxTargets() == 256, "Persist block target limit");
			require(loaded.entityEspPriority() == EspTargetPriority.LOOK_CENTER, "Persist entity priority");
			require(loaded.blockEspPriority() == EspTargetPriority.LOOK_CENTER, "Persist block priority");
			String exported = loaded.exportJson();
			for (String key : new String[] {
				"entityEspScanInterval", "blockEspScanInterval", "entityEspMaxTargets",
				"blockEspMaxTargets", "entityEspPriority", "blockEspPriority"
			}) {
				require(exported.contains(key), "Export performance key " + key);
			}
			Files.writeString(file, "{}");
			CheatConfig imported = new CheatConfig(file, 4);
			require(imported.importJson(exported), "Import performance profile");
			require(imported.entityEspScanInterval() == 20 && imported.blockEspScanInterval() == 30,
					"Profile restores scan intervals");
			require(imported.entityEspMaxTargets() == 64 && imported.blockEspMaxTargets() == 256,
					"Profile restores target limits");
			require(imported.entityEspPriority() == EspTargetPriority.LOOK_CENTER
					&& imported.blockEspPriority() == EspTargetPriority.LOOK_CENTER,
					"Profile restores priorities");

			require(imported.setEntityEspScanInterval(-1) == 0, "Clamp entity scan minimum");
			require(imported.setEntityEspScanInterval(101) == 100, "Clamp entity scan maximum");
			require(imported.setBlockEspScanInterval(0) == 1, "Clamp block scan minimum");
			require(imported.setBlockEspScanInterval(101) == 100, "Clamp block scan maximum");
			require(imported.setEntityEspMaxTargets(-1) == 0, "Clamp entity limit minimum");
			require(imported.setEntityEspMaxTargets(999) == 512, "Clamp entity limit maximum");
			require(imported.setBlockEspMaxTargets(0) == 1, "Clamp block limit minimum");
			require(imported.setBlockEspMaxTargets(999) == 512, "Clamp block limit maximum");
			require(imported.setEntityEspPriority(null) == EspTargetPriority.NEAREST,
					"Null entity priority resets to nearest");
			require(imported.setBlockEspPriority(null) == EspTargetPriority.NEAREST,
					"Null block priority resets to nearest");

			Files.writeString(file, "{\"entityEspScanInterval\":-5,\"blockEspScanInterval\":0,"
					+ "\"entityEspMaxTargets\":999,\"blockEspMaxTargets\":0,"
					+ "\"entityEspPriority\":\"invalid\",\"blockEspPriority\":\"look_center\"}");
			CheatConfig clamped = new CheatConfig(file, 4);
			require(clamped.entityEspScanInterval() == 0 && clamped.blockEspScanInterval() == 1,
					"Clamp persisted scan intervals");
			require(clamped.entityEspMaxTargets() == 512 && clamped.blockEspMaxTargets() == 1,
					"Clamp persisted target limits");
			require(clamped.entityEspPriority() == EspTargetPriority.NEAREST,
					"Invalid persisted entity priority falls back");
			require(clamped.blockEspPriority() == EspTargetPriority.LOOK_CENTER,
					"Read persisted block priority");
		} finally {
			try (var paths = Files.list(directory)) {
				for (Path path : paths.toList()) {
					Files.deleteIfExists(path);
				}
			}
			Files.deleteIfExists(directory);
		}
		System.out.println("ESP performance smoke test passed.");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
