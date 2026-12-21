package de.noahtheis13.shaderzen.client;

import java.util.Locale;

public enum EspEntityGroup {
	ALL,
	PLAYERS,
	LIVING,
	HOSTILE,
	OTHER_LIVING,
	NON_LIVING;

	public String translationKey() {
		return "menu.shaderzen.esp_group." + name().toLowerCase(Locale.ROOT);
	}

	public EspEntityGroup next() {
		EspEntityGroup[] groups = values();
		return groups[(ordinal() + 1) % groups.length];
	}

	public boolean matches(boolean player, boolean living, boolean hostile) {
		return switch (this) {
			case ALL -> true;
			case PLAYERS -> player;
			case LIVING -> living;
			case HOSTILE -> living && hostile && !player;
			case OTHER_LIVING -> living && !player && !hostile;
			case NON_LIVING -> !living;
		};
	}

	public static EspEntityGroup fromString(String value) {
		if (value != null) {
			for (EspEntityGroup group : values()) {
				if (group.name().equalsIgnoreCase(value.trim())) {
					return group;
				}
			}
		}
		return ALL;
	}
}
