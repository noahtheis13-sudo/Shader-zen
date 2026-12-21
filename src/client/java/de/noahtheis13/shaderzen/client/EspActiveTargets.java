package de.noahtheis13.shaderzen.client;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

final class EspActiveTargets {
	private EspActiveTargets() {
	}

	static List<EspTargetFilter.Entry> entries(
			Collection<String> selectedIds,
			Collection<EspTargetFilter.Entry> registeredEntries
	) {
		Objects.requireNonNull(selectedIds, "selectedIds");
		Objects.requireNonNull(registeredEntries, "registeredEntries");
		Map<String, EspTargetFilter.Entry> registered = new HashMap<>();
		for (EspTargetFilter.Entry entry : registeredEntries) {
			registered.put(entry.id(), entry);
		}
		List<EspTargetFilter.Entry> entries = new ArrayList<>();
		for (String identifier : selectedIds) {
			entries.add(registered.getOrDefault(identifier, new EspTargetFilter.Entry(identifier, identifier)));
		}
		return List.copyOf(entries);
	}

	static Removal removeFiltered(
			Collection<String> currentIds,
			Collection<EspTargetFilter.Entry> activeEntries,
			String query
	) {
		Objects.requireNonNull(currentIds, "currentIds");
		Objects.requireNonNull(activeEntries, "activeEntries");
		Set<String> removedIds = new HashSet<>();
		for (EspTargetFilter.Entry entry : EspTargetFilter.filter(activeEntries, query)) {
			removedIds.add(entry.id());
		}
		List<String> updated = new ArrayList<>();
		for (String identifier : currentIds) {
			if (!removedIds.contains(identifier)) {
				updated.add(identifier);
			}
		}
		return new Removal(updated, currentIds.size() - updated.size());
	}

	record Removal(List<String> identifiers, int removed) {
		Removal {
			identifiers = List.copyOf(identifiers);
			if (removed < 0) {
				throw new IllegalArgumentException("Removed count cannot be negative");
			}
		}
	}
}
