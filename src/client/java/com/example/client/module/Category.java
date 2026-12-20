package com.example.client.module;

public enum Category {
	ALL("Alle Module", 0xFF9D8CFF),
	COMBAT("Kampf", 0xFFFF6B8A),
	MOVEMENT("Bewegung", 0xFF55D6FF),
	RENDER("Darstellung", 0xFF9D8CFF),
	PLAYER("Spieler", 0xFF5EE6A8),
	WORLD("Welt", 0xFFFFC857),
	SYSTEM("System", 0xFF8B9BB4);

	private final String label;
	private final int color;

	Category(String label, int color) {
		this.label = label;
		this.color = color;
	}

	public String label() {
		return label;
	}

	public int color() {
		return color;
	}
}
