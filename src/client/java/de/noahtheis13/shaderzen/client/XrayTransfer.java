package de.noahtheis13.shaderzen.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

final class XrayTransfer {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private XrayTransfer() {
	}

	static String export(Collection<String> identifiers, boolean jsonArray) {
		if (!jsonArray) {
			return EspTargetBulk.export(identifiers);
		}
		JsonArray array = new JsonArray();
		for (String identifier : identifiers) {
			array.add(identifier);
		}
		return GSON.toJson(array);
	}

	static List<String> parse(String value, boolean jsonArray) {
		if (!jsonArray) {
			return EspTargetBulk.parse(value);
		}
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException("At least one identifier is required");
		}
		final JsonElement root;
		try {
			root = JsonParser.parseString(value);
		} catch (RuntimeException exception) {
			throw new IllegalArgumentException("Invalid XRay JSON array", exception);
		}
		if (!root.isJsonArray()) {
			throw new IllegalArgumentException("XRay clipboard must contain a JSON array");
		}
		JsonArray array = root.getAsJsonArray();
		if (array.isEmpty()) {
			throw new IllegalArgumentException("At least one identifier is required");
		}
		Set<String> identifiers = new LinkedHashSet<>();
		for (JsonElement element : array) {
			if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
				throw new IllegalArgumentException("XRay JSON identifiers must be strings");
			}
			List<String> parsed = EspTargetBulk.parse(element.getAsString());
			if (parsed.size() != 1) {
				throw new IllegalArgumentException("Each XRay JSON element must contain one identifier");
			}
			identifiers.add(parsed.getFirst());
		}
		return List.copyOf(identifiers);
	}

	static EspTargetBulk.Update update(
		Collection<String> currentIds,
		String value,
		boolean add,
		boolean jsonArray
	) {
		return EspTargetBulk.update(currentIds, parse(value, jsonArray), add);
	}
}
