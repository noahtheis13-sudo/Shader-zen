package de.noahtheis13.shaderzen.client;

import java.util.Arrays;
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
		require(names(CheatSearch.filterByPage(entries, "all")).equals(names(entries)),
				"All categories preserve catalog order");
		require(names(CheatSearch.filterByPage(entries, "")).equals(names(entries)),
				"Blank category preserves catalog order");
		require(names(CheatSearch.filterByPage(entries, "extras"))
						.equals(List.of("auto_eat", "auto_attack", "anti_hunger")),
				"Category filter selects only its page");
		require(CheatSearch.filterByPage(entries, "missing").isEmpty(), "Unknown category is empty");
		require(CheatSearch.filterByPage(null, "all").isEmpty(), "Null catalog is safe");
		List<CheatSearch.Entry> withNull = Arrays.asList(entries.get(0), null, entries.get(3));
		require(names(CheatSearch.filterByPage(withNull, "all")).equals(List.of("auto_eat", "entity_esp")),
				"Null entries are ignored");
		require(names(CheatSearch.filterByFavorites(entries, List.of("freecam", "xray")))
						.equals(List.of("freecam", "xray")),
				"Favorite filter preserves catalog order");
		require(names(CheatSearch.filterByFavorites(withNull, Arrays.asList("auto eat", null, "ENTITY_ESP")))
						.equals(List.of("auto_eat", "entity_esp")),
				"Favorite filter normalizes IDs and ignores null values");
		require(CheatSearch.filterByFavorites(entries, null).isEmpty(), "Null favorites are empty");
		require(CheatSearch.filterByFavorites(null, List.of("fly")).isEmpty(), "Null favorite catalog is safe");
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
