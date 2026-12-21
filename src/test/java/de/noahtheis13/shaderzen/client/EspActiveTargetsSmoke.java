package de.noahtheis13.shaderzen.client;

import java.util.List;

public final class EspActiveTargetsSmoke {
	private EspActiveTargetsSmoke() {
	}

	public static void main(String[] args) {
		List<EspTargetFilter.Entry> registered = List.of(
				new EspTargetFilter.Entry("minecraft:zombie", "Zombie"),
				new EspTargetFilter.Entry("minecraft:chest", "Chest"),
				new EspTargetFilter.Entry("minecraft:stone", "Stone")
		);
		List<String> selected = List.of("minecraft:chest", "example:custom", "minecraft:zombie");
		List<EspTargetFilter.Entry> active = EspActiveTargets.entries(selected, registered);
		require(active.size() == 3, "Only selected targets are listed");
		require(active.get(0).equals(registered.get(1)), "Registered name is retained");
		require(active.get(1).equals(new EspTargetFilter.Entry("example:custom", "example:custom")),
				"Custom ID is visible without a registry entry");
		require(active.get(2).equals(registered.get(0)), "Selected order is retained");
		require(EspTargetFilter.filter(active, "CUSTOM").equals(List.of(active.get(1))),
				"Custom IDs are searchable case-insensitively");
		require(EspTargetFilter.filter(active, "missing").isEmpty(), "No-match search");

		EspActiveTargets.Removal one = EspActiveTargets.removeFiltered(selected, active, "chest");
		require(one.removed() == 1, "Filtered removal count");
		require(one.identifiers().equals(List.of("example:custom", "minecraft:zombie")),
				"Filtered removal preserves other targets and their order");

		EspActiveTargets.Removal none = EspActiveTargets.removeFiltered(selected, active, "missing");
		require(none.removed() == 0 && none.identifiers().equals(selected),
				"No-match removal leaves the list unchanged");

		EspActiveTargets.Removal custom = EspActiveTargets.removeFiltered(selected, active, "example:");
		require(custom.removed() == 1
				&& custom.identifiers().equals(List.of("minecraft:chest", "minecraft:zombie")),
				"Custom targets can be removed by ID filter");

		EspActiveTargets.Removal all = EspActiveTargets.removeFiltered(selected, active, " ");
		require(all.removed() == selected.size() && all.identifiers().isEmpty(),
				"Blank filter removes the complete active list");
		require(EspActiveTargets.entries(List.of(), registered).isEmpty(), "Empty active catalog");
		require(EspActiveTargets.removeFiltered(List.of(), List.of(), "").removed() == 0,
				"Empty active removal");
		System.out.println("ESP active targets smoke test passed.");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
