package de.noahtheis13.shaderzen.client;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

final class EspTargetFilter {
	private EspTargetFilter() {
	}

	static List<Entry> filter(Collection<Entry> entries, String query) {
		Objects.requireNonNull(entries, "entries");
		String normalizedQuery = normalize(query);
		List<Entry> matches = new ArrayList<>();
		for (Entry entry : entries) {
			if (normalize(entry.name()).contains(normalizedQuery)
					|| normalize(entry.id()).contains(normalizedQuery)) {
				matches.add(entry);
			}
		}
		matches.sort(Comparator.comparing(Entry::name, String.CASE_INSENSITIVE_ORDER).thenComparing(Entry::id));
		return List.copyOf(matches);
	}

	static String normalize(String value) {
		return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
	}

	record Entry(String id, String name) {
		Entry {
			Objects.requireNonNull(id, "id");
			Objects.requireNonNull(name, "name");
		}
	}
}
