package de.noahtheis13.shaderzen.client;

import java.util.Locale;

public enum EspTargetPriority {
	NEAREST,
	LOOK_CENTER;

	public String translationKey() {
		return "menu.shaderzen.esp_priority." + name().toLowerCase(Locale.ROOT);
	}

	public EspTargetPriority next() {
		EspTargetPriority[] priorities = values();
		return priorities[(ordinal() + 1) % priorities.length];
	}

	public static EspTargetPriority fromString(String value) {
		if (value != null) {
			for (EspTargetPriority priority : values()) {
				if (priority.name().equalsIgnoreCase(value.trim())) {
					return priority;
				}
			}
		}
		return NEAREST;
	}
}
