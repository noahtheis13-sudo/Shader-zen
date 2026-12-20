package de.noahtheis13.shaderzen.client;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

final class EspTargetBulk {
	private EspTargetBulk() {
	}

	static List<String> parse(String value) {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException("At least one identifier is required");
		}
		Set<String> identifiers = new LinkedHashSet<>();
		for (String token : value.trim().split("[,\\s]+")) {
			identifiers.add(CheatConfig.normalizeIdentifier(token));
		}
		if (identifiers.isEmpty()) {
			throw new IllegalArgumentException("At least one identifier is required");
		}
		return List.copyOf(identifiers);
	}

	static Update update(Collection<String> currentIds, String value, boolean add) {
		List<String> requested = parse(value);
		Set<String> updated = new LinkedHashSet<>(currentIds);
		int changed = 0;
		for (String identifier : requested) {
			if (add) {
				if (updated.add(identifier)) {
					changed++;
				}
			} else if (updated.remove(identifier)) {
				changed++;
			}
		}
		return new Update(List.copyOf(updated), requested.size(), changed);
	}

	static String export(Collection<String> identifiers) {
		return String.join("\n", identifiers);
	}

	record Update(List<String> identifiers, int requested, int changed) {
		Update {
			identifiers = List.copyOf(identifiers);
		}
	}
}
