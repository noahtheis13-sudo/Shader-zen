package de.noahtheis13.shaderzen.client;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class CheatSearch {
	private CheatSearch() {
	}

	public static List<Entry> filter(List<Entry> entries, String query) {
		String normalizedQuery = normalize(query);
		if (entries == null || normalizedQuery.isEmpty()) {
			return List.of();
		}
		List<RankedEntry> matches = new ArrayList<>();
		for (Entry entry : entries) {
			if (entry == null) {
				continue;
			}
			int rank = rank(entry, normalizedQuery);
			if (rank >= 0) {
				matches.add(new RankedEntry(entry, rank));
			}
		}
		matches.sort(Comparator
				.comparingInt(RankedEntry::rank)
				.thenComparing(match -> normalize(match.entry().displayName()))
				.thenComparing(match -> normalize(match.entry().feature())));
		return matches.stream().map(RankedEntry::entry).toList();
	}

	public static List<Entry> filterByPage(List<Entry> entries, String page) {
		String normalizedPage = normalize(page);
		if (entries == null) {
			return List.of();
		}
		if (normalizedPage.isEmpty() || normalizedPage.equals("all")) {
			return entries.stream().filter(entry -> entry != null).toList();
		}
		return entries.stream()
				.filter(entry -> entry != null && normalize(entry.page()).equals(normalizedPage))
				.toList();
	}

	public static String normalize(String value) {
		if (value == null) {
			return "";
		}
		String normalized = Normalizer.normalize(value, Normalizer.Form.NFD)
				.replaceAll("\\p{M}+", "")
				.toLowerCase(Locale.ROOT)
				.trim()
				.replaceAll("[_\\s]+", " ");
		return normalized;
	}

	private static int rank(Entry entry, String query) {
		String displayName = normalize(entry.displayName());
		String feature = normalize(entry.feature());
		String page = normalize(entry.page());
		if (displayName.startsWith(query)) {
			return 0;
		}
		if (feature.startsWith(query)) {
			return 1;
		}
		if (displayName.contains(query)) {
			return 2;
		}
		if (feature.contains(query)) {
			return 3;
		}
		if (page.contains(query) || (page.equals("features") && "cheats".contains(query))) {
			return 4;
		}
		return -1;
	}

	public record Entry(String feature, String page, String displayName) {
	}

	private record RankedEntry(Entry entry, int rank) {
	}
}
