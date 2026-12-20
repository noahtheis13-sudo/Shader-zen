package de.noahtheis13.shaderzen.client;

public record EspTargetOverride(Integer color, Integer range) {
	public EspTargetOverride {
		if (color != null && (color < 0 || color > 0xFFFFFF)) {
			throw new IllegalArgumentException("RGB color must be between 0x000000 and 0xFFFFFF");
		}
		if (range != null && (range < CheatConfig.ESP_RANGE_MIN || range > CheatConfig.ESP_RANGE_MAX)) {
			throw new IllegalArgumentException("ESP range is outside the allowed bounds");
		}
	}

	boolean isEmpty() {
		return color == null && range == null;
	}
}
