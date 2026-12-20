package de.noahtheis13.shaderzen.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.Locale;

public record EspTargetOverride(Integer color, Integer range) {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	public EspTargetOverride {
		if (color != null && (color < 0 || color > 0xFFFFFF)) {
			throw new IllegalArgumentException("RGB color must be between 0x000000 and 0xFFFFFF");
		}
		if (range != null && (range < CheatConfig.ESP_RANGE_MIN || range > CheatConfig.ESP_RANGE_MAX)) {
			throw new IllegalArgumentException("ESP range is outside the allowed bounds");
		}
	}

	public static EspTargetOverride fromJson(String json) {
		try {
			JsonElement root = JsonParser.parseString(json);
			if (!root.isJsonObject()) {
				throw new IllegalArgumentException("ESP target override must be a JSON object");
			}
			JsonObject object = root.getAsJsonObject();
			for (String key : object.keySet()) {
				if (!key.equals("color") && !key.equals("range")) {
					throw new IllegalArgumentException("Unknown ESP target override field: " + key);
				}
			}
			return new EspTargetOverride(readColor(object), readRange(object));
		} catch (RuntimeException exception) {
			if (exception instanceof IllegalArgumentException illegalArgument) {
				throw illegalArgument;
			}
			throw new IllegalArgumentException("Invalid ESP target override", exception);
		}
	}

	public String toJson() {
		JsonObject object = new JsonObject();
		if (color != null) {
			object.addProperty("color", String.format(Locale.ROOT, "#%06X", color));
		}
		if (range != null) {
			object.addProperty("range", range);
		}
		return GSON.toJson(object);
	}

	private static Integer readColor(JsonObject object) {
		JsonElement element = object.get("color");
		if (element == null || element.isJsonNull()) {
			return null;
		}
		if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
			throw new IllegalArgumentException("Override color must be a string");
		}
		String value = element.getAsString().trim();
		if (value.startsWith("#")) {
			value = value.substring(1);
		}
		if (!value.matches("[0-9a-fA-F]{6}")) {
			throw new IllegalArgumentException("Override color must use RRGGBB");
		}
		return Integer.parseInt(value, 16);
	}

	private static Integer readRange(JsonObject object) {
		JsonElement element = object.get("range");
		if (element == null || element.isJsonNull()) {
			return null;
		}
		if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
			throw new IllegalArgumentException("Override range must be an integer");
		}
		return Integer.valueOf(element.getAsString());
	}

	boolean isEmpty() {
		return color == null && range == null;
	}
}
