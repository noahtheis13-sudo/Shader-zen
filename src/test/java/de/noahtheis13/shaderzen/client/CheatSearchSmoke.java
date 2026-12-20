package de.noahtheis13.shaderzen.client;

import java.util.List;

public final class CheatSearchSmoke {
	private CheatSearchSmoke() {
	}

	public static void main(String[] args) {
		List<CheatSearch.Entry> entries = List.of(
				new CheatSearch.Entry("auto_eat", "extras", "AutoEat"),
				new CheatSearch.Entry("auto_attack", "extras", "Kill Aura"),
				new CheatSearch.Entry("freecam", "features", "Freecam"),
				new CheatSearch.Entry("entity_esp", "esp", "Entity ESP"),
				new CheatSearch.Entry("xray", "blocks", "XRay"),
				new CheatSearch.Entry("aim_assist", "combat", "Aim Assist"),
				new CheatSearch.Entry("anti_hunger", "extras", "Anti Hunger")
		);
		require(CheatSearch.filter(entries, "").isEmpty(), "Blank query preserves normal page");
		require(CheatSearch.filter(entries, null).isEmpty(), "Null query preserves normal page");
		require(CheatSearch.filter(null, "auto").isEmpty(), "Null catalog is safe");
		require(names(CheatSearch.filter(entries, "FREE")).equals(List.of("freecam")),
				"Case-insensitive display-name search");
		require(names(CheatSearch.filter(entries, "auto_eat")).equals(List.of("auto_eat")),
				"Feature ID search");
		require(names(CheatSearch.filter(entries, "auto eat")).equals(List.of("auto_eat")),
				"Spaces and underscores are equivalent");
		require(names(CheatSearch.filter(entries, "combat")).equals(List.of("aim_assist")),
				"Category search");
		require(names(CheatSearch.filter(entries, "cheats")).equals(List.of("freecam")),
				"Visible Cheats tab searches the features category");
		require(names(CheatSearch.filter(entries, "esp")).equals(List.of("entity_esp")),
				"ESP category search");
		require(names(CheatSearch.filter(entries, "blocks")).equals(List.of("xray")),
				"XRay block category search");
		require(names(CheatSearch.filter(entries, "auto")).equals(List.of("auto_eat", "auto_attack")),
				"Prefix matches rank before other matches");
		require(names(CheatSearch.filter(entries, "extras")).equals(List.of("anti_hunger", "auto_eat", "auto_attack")),
				"Category matches are sorted by display name");
		require(CheatSearch.filter(entries, "not present").isEmpty(), "Unknown query returns no results");
		require(CheatSearch.normalize("  Anti_Hunger  ").equals("anti hunger"), "Normalize feature IDs");
		require(CheatSearch.normalize("Für").equals("fur"), "Ignore accents");
		System.out.println("Cheat search smoke test passed.");
	}

	private static List<String> names(List<CheatSearch.Entry> entries) {
		return entries.stream().map(CheatSearch.Entry::feature).toList();
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
