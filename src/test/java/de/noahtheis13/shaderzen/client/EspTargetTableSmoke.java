package de.noahtheis13.shaderzen.client;

import java.util.List;

public final class EspTargetTableSmoke {
	private EspTargetTableSmoke() {
	}

	public static void main(String[] args) {
		List<EspTargetFilter.Entry> entries = List.of(
				new EspTargetFilter.Entry("minecraft:stone", "Stone"),
				new EspTargetFilter.Entry("minecraft:diamond_ore", "Diamond Ore"),
				new EspTargetFilter.Entry("minecraft:zombie", "Zombie"),
				new EspTargetFilter.Entry("minecraft:deepslate_diamond_ore", "Deepslate Diamond Ore")
		);
		List<EspTargetFilter.Entry> all = EspTargetFilter.filter(entries, " ");
		require(all.size() == 4, "Blank search returns every target");
		require(all.get(0).id().equals("minecraft:deepslate_diamond_ore"), "Sort targets by display name");
		require(EspTargetFilter.filter(entries, null).size() == 4, "Null search returns every target");
		List<EspTargetFilter.Entry> diamonds = EspTargetFilter.filter(entries, "DIAMOND ORE");
		require(diamonds.size() == 2, "Search localized names without case sensitivity");
		require(diamonds.get(0).id().equals("minecraft:deepslate_diamond_ore"), "Keep name sorting for filtered targets");
		require(EspTargetFilter.filter(entries, "MINECRAFT:ZOMBIE").size() == 1, "Search identifiers");
		require(EspTargetFilter.filter(entries, "  stone  ").size() == 1, "Trim search queries");
		require(EspTargetFilter.filter(entries, "not present").isEmpty(), "Return no targets for unmatched query");
		require(EspTargetFilter.normalize(null).isEmpty(), "Normalize null query");

		int height = EspTargetTable.HEADER_HEIGHT + 3 * EspTargetTable.ROW_HEIGHT;
		require(EspTargetTable.visibleRows(height) == 3, "Calculate visible table rows");
		require(EspTargetTable.visibleRows(0) == 0, "Reject empty table viewport");
		require(EspTargetTable.maxScroll(10, height) == 7, "Calculate table scroll maximum");
		require(EspTargetTable.maxScroll(2, height) == 0, "Short tables do not scroll");
		require(EspTargetTable.clampScroll(-5, 10, height) == 0, "Clamp negative table scroll");
		require(EspTargetTable.clampScroll(99, 10, height) == 7, "Clamp maximum table scroll");
		int tableY = 100;
		require(EspTargetTable.rowIndex(tableY + EspTargetTable.HEADER_HEIGHT + 1,
				tableY, height, 2, 10) == 2, "Hit first visible row after scrolling");
		require(EspTargetTable.rowIndex(tableY + EspTargetTable.HEADER_HEIGHT + EspTargetTable.ROW_HEIGHT + 1,
				tableY, height, 2, 10) == 3, "Hit second visible row after scrolling");
		require(EspTargetTable.rowIndex(tableY + 2, tableY, height, 0, 10) == -1, "Ignore table header clicks");
		require(EspTargetTable.rowIndex(tableY + height + 1, tableY, height, 0, 10) == -1,
				"Ignore clicks below visible rows");
		require(EspTargetTable.rowIndex(tableY + EspTargetTable.HEADER_HEIGHT + 2 * EspTargetTable.ROW_HEIGHT + 1,
				tableY, height, 0, 2) == -1, "Ignore rows beyond filtered results");
		int tableX = 40;
		int tableWidth = 400;
		require(EspTargetTable.actionWidth(tableWidth) == 100, "Calculate expanded action column");
		require(EspTargetTable.actionWidth(2000) == 180, "Cap action column width");
		int editX = EspTargetTable.editButtonX(tableX, tableWidth);
		require(EspTargetTable.isEditClick(editX + 1, tableX, tableWidth), "Hit override edit action");
		require(!EspTargetTable.isEditClick(editX - 1, tableX, tableWidth), "Ignore click before edit action");
		int removeX = EspTargetTable.removeButtonX(tableX, tableWidth);
		require(!EspTargetTable.isEditClick(removeX, tableX, tableWidth), "Separate remove from edit action");
		require(removeX + EspTargetTable.removeButtonWidth(tableWidth) <= tableX + tableWidth - 4,
				"Keep row actions inside table");
		System.out.println("ESP target table smoke test passed.");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
