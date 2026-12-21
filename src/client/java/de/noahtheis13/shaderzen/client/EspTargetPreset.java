package de.noahtheis13.shaderzen.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public record EspTargetPreset(String name, List<String> entityIds, List<String> blockIds) {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	public EspTargetPreset {
		name = ProfileStore.normalizeName(name);
		entityIds = normalizeIds(entityIds);
		blockIds = normalizeIds(blockIds);
	}

	public static EspTargetPreset fromJson(String json) {
		try {
			JsonElement root = JsonParser.parseString(json);
			if (!root.isJsonObject()) {
				throw new IllegalArgumentException("Preset must be a JSON object");
			}
			JsonObject object = root.getAsJsonObject();
			return new EspTargetPreset(
					readName(object),
					readIds(object, "entityEspEntities"),
					readIds(object, "blockEspBlocks")
			);
		} catch (RuntimeException exception) {
			if (exception instanceof IllegalArgumentException illegalArgument) {
				throw illegalArgument;
			}
			throw new IllegalArgumentException("Invalid ESP target preset", exception);
		}
	}

	public String toJson() {
		JsonObject object = new JsonObject();
		object.addProperty("name", name);
		object.add("entityEspEntities", writeIds(entityIds));
		object.add("blockEspBlocks", writeIds(blockIds));
		return GSON.toJson(object);
	}

	private static String readName(JsonObject object) {
		JsonElement element = object.get("name");
		if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
			throw new IllegalArgumentException("Missing preset name");
		}
		return element.getAsString();
	}

	private static List<String> readIds(JsonObject object, String key) {
		JsonElement element = object.get(key);
		if (element == null || !element.isJsonArray()) {
			throw new IllegalArgumentException("Missing preset identifier list: " + key);
		}
		Set<String> identifiers = new LinkedHashSet<>();
		for (JsonElement identifier : element.getAsJsonArray()) {
			if (!identifier.isJsonPrimitive() || !identifier.getAsJsonPrimitive().isString()) {
				throw new IllegalArgumentException("Preset identifiers must be strings: " + key);
			}
			identifiers.add(identifier.getAsString());
		}
		return List.copyOf(identifiers);
	}

	private static JsonArray writeIds(Collection<String> identifiers) {
		JsonArray array = new JsonArray();
		for (String identifier : identifiers) {
			array.add(identifier);
		}
		return array;
	}

	private static List<String> normalizeIds(Collection<String> identifiers) {
		if (identifiers == null) {
			throw new IllegalArgumentException("Preset identifier list must not be null");
		}
		Set<String> normalized = new LinkedHashSet<>();
		for (String identifier : identifiers) {
			normalized.add(CheatConfig.normalizeIdentifier(identifier));
		}
		return List.copyOf(normalized);
	}
}
