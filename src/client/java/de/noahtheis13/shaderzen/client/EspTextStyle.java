package de.noahtheis13.shaderzen.client;

import java.util.Locale;

public enum EspTextStyle {
	TARGET,
	WHITE,
	PLAIN;

	public String translationKey() {
		return "menu.shaderzen.esp_text_style." + name().toLowerCase(Locale.ROOT);
	}

	public EspTextStyle next() {
		EspTextStyle[] styles = values();
		return styles[(ordinal() + 1) % styles.length];
	}

	public static EspTextStyle fromString(String value) {
		if (value != null) {
			for (EspTextStyle style : values()) {
				if (style.name().equalsIgnoreCase(value.trim())) {
					return style;
				}
			}
		}
		return TARGET;
	}
}
