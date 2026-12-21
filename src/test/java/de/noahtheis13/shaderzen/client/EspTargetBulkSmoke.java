package de.noahtheis13.shaderzen.client;

import java.util.ArrayList;
import java.util.List;

public final class EspTargetBulkSmoke {
	private EspTargetBulkSmoke() {
	}

	public static void main(String[] args) {
		List<String> parsed = EspTargetBulk.parse(
				" chest, minecraft:iron_ore\r\n example:custom_block\tchest "
		);
		require(parsed.equals(List.of("minecraft:chest", "minecraft:iron_ore", "example:custom_block")),
				"Parse and normalize multiline identifiers");
		require(EspTargetBulk.parse("chest,chest\nminecraft:chest").equals(List.of("minecraft:chest")),
				"Deduplicate bulk identifiers");

		EspTargetBulk.Update added = EspTargetBulk.update(
				List.of("minecraft:stone"),
				"chest\nstone, example:custom_block",
				true
		);
		require(added.requested() == 3, "Count unique requested additions");
		require(added.changed() == 2, "Count only new additions");
		require(added.identifiers().equals(
					List.of("minecraft:stone", "minecraft:chest", "example:custom_block")),
				"Preserve existing order and append new identifiers");
		EspTargetBulk.Update duplicate = EspTargetBulk.update(added.identifiers(), "chest\nstone", true);
		require(duplicate.requested() == 2, "Count duplicate request");
		require(duplicate.changed() == 0, "Ignore duplicate additions");
		require(duplicate.identifiers().equals(added.identifiers()), "Preserve list after duplicate additions");

		EspTargetBulk.Update removed = EspTargetBulk.update(
				added.identifiers(),
				"chest, example:missing\nstone",
				false
		);
		require(removed.requested() == 3, "Count unique requested removals");
		require(removed.changed() == 2, "Count only existing removals");
		require(removed.identifiers().equals(List.of("example:custom_block")),
				"Remove multiple existing identifiers");
		require(EspTargetBulk.sorted(List.of(
						"stone", "chest", "minecraft:diamond_ore", "chest", "example:custom_block"))
				.equals(List.of(
						"example:custom_block",
						"minecraft:chest",
						"minecraft:diamond_ore",
						"minecraft:stone")),
				"Sort normalized unique identifiers alphabetically");
		require(EspTargetBulk.sorted(List.of()).isEmpty(), "Sort empty target list");
		require(EspTargetBulk.export(added.identifiers()).equals(
					"minecraft:stone\nminecraft:chest\nexample:custom_block"),
				"Export one identifier per line");
		require(EspTargetBulk.export(List.of()).isEmpty(), "Export empty list");

		List<String> current = new ArrayList<>(List.of("minecraft:stone"));
		boolean rejected = false;
		try {
			EspTargetBulk.update(current, "minecraft:chest\ninvalid@id", true);
		} catch (IllegalArgumentException exception) {
			rejected = true;
		}
		require(rejected, "Reject invalid bulk identifier");
		require(current.equals(List.of("minecraft:stone")), "Invalid bulk update is atomic");
		rejectParse(null);
		rejectParse(" ");
		rejectParse(",");
		rejectParse(" , \n");
		rejectParse("minecraft:chest\ninvalid@id");
		System.out.println("ESP target bulk smoke test passed.");
	}

	private static void rejectParse(String value) {
		boolean rejected = false;
		try {
			EspTargetBulk.parse(value);
		} catch (IllegalArgumentException exception) {
			rejected = true;
		}
		require(rejected, "Reject invalid bulk input: " + value);
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
