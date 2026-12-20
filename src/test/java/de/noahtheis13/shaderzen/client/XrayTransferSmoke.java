package de.noahtheis13.shaderzen.client;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class XrayTransferSmoke {
	private XrayTransferSmoke() {
	}

	public static void main(String[] args) throws Exception {
		Path directory = Files.createTempDirectory("shaderzen-xray-transfer-test-");
		try {
			Path file = directory.resolve("shaderzen.json");
			CheatConfig config = new CheatConfig(file, 4);
			config.setXrayBlockIds(List.of(" diamond_ore ", "chest", "minecraft:diamond_ore"));
			require(config.xrayBlockIds().equals(List.of("minecraft:diamond_ore", "minecraft:chest")),
					"Normalize XRay transfer source");
			String clipboard = EspTargetBulk.export(config.xrayBlockIds());
			require(clipboard.equals("minecraft:diamond_ore\nminecraft:chest"),
					"Export XRay IDs one per line");

			config.setXrayBlockIds(List.of("stone"));
			List<String> imported = EspTargetBulk.parse(clipboard);
			config.setXrayBlockIds(imported);
			require(config.xrayBlockIds().equals(List.of("minecraft:diamond_ore", "minecraft:chest")),
					"Import XRay clipboard roundtrip");
			CheatConfig reloaded = new CheatConfig(file, 4);
			require(reloaded.xrayBlockIds().equals(config.xrayBlockIds()), "Persist imported XRay IDs");

			List<String> sorted = EspTargetBulk.sorted(reloaded.xrayBlockIds());
			require(sorted.equals(List.of("minecraft:chest", "minecraft:diamond_ore")),
					"Sort XRay IDs alphabetically");
			reloaded.setXrayBlockIds(sorted);
			require(reloaded.xrayBlockIds().equals(sorted), "Apply sorted XRay IDs");
			long sortedRevision = reloaded.revision();
			List<String> repeated = EspTargetBulk.sorted(reloaded.xrayBlockIds());
			if (!repeated.equals(reloaded.xrayBlockIds())) {
				reloaded.setXrayBlockIds(repeated);
			}
			require(reloaded.revision() == sortedRevision, "Repeated XRay sort does not save");
			require(new CheatConfig(file, 4).xrayBlockIds().equals(sorted), "Persist sorted XRay IDs");

			EspTargetBulk.Update appended = EspTargetBulk.update(
					reloaded.xrayBlockIds(), "diamond_ore\nemerald_ore", true);
			require(appended.requested() == 2, "Count requested XRay append IDs");
			require(appended.changed() == 1, "Count only new XRay append IDs");
			require(appended.identifiers().equals(List.of(
					"minecraft:chest", "minecraft:diamond_ore", "minecraft:emerald_ore")),
					"Append preserves existing XRay IDs and order");
			reloaded.setXrayBlockIds(appended.identifiers());
			long appendRevision = reloaded.revision();
			EspTargetBulk.Update duplicateAppend = EspTargetBulk.update(
					reloaded.xrayBlockIds(), "diamond_ore\nemerald_ore", true);
			require(duplicateAppend.changed() == 0, "Repeated XRay append is a no-op");
			if (duplicateAppend.changed() > 0) {
				reloaded.setXrayBlockIds(duplicateAppend.identifiers());
			}
			require(reloaded.revision() == appendRevision, "Repeated XRay append does not save");
			require(new CheatConfig(file, 4).xrayBlockIds().equals(appended.identifiers()),
					"Persist appended XRay IDs");

			long revision = reloaded.revision();
			List<String> beforeInvalid = reloaded.xrayBlockIds();
			boolean rejected = false;
			try {
				EspTargetBulk.parse("minecraft:diamond_ore\ninvalid@id");
			} catch (IllegalArgumentException exception) {
				rejected = true;
			}
			require(rejected, "Reject invalid XRay clipboard input");
			require(reloaded.xrayBlockIds().equals(beforeInvalid), "Invalid XRay import preserves targets");
			require(reloaded.revision() == revision, "Invalid XRay import does not save");
			rejected = false;
			try {
				EspTargetBulk.parse(" , \n");
			} catch (IllegalArgumentException exception) {
				rejected = true;
			}
			require(rejected, "Reject empty XRay clipboard input");
			require(reloaded.xrayBlockIds().equals(beforeInvalid), "Empty XRay import preserves targets");
		} finally {
			try (var paths = Files.list(directory)) {
				for (Path path : paths.toList()) {
					Files.deleteIfExists(path);
				}
			}
			Files.deleteIfExists(directory);
		}
		System.out.println("XRay transfer smoke test passed.");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
