package de.noahtheis13.shaderzen.client;

import java.util.Locale;

public enum EspOutlineMode {
	FULL,
	CORNERS,
	OFF;

	public String translationKey() {
		return "menu.shaderzen.esp_outline." + name().toLowerCase(Locale.ROOT);
	}

	public EspOutlineMode next() {
		EspOutlineMode[] modes = values();
		return modes[(ordinal() + 1) % modes.length];
	}

	public static EspOutlineMode fromString(String value) {
		if (value != null) {
			for (EspOutlineMode mode : values()) {
				if (mode.name().equalsIgnoreCase(value.trim())) {
					return mode;
				}
			}
		}
		return FULL;
	}
}
