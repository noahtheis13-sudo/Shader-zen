package de.noahtheis13.shaderzen.client;

import java.util.Locale;

public final class CoordsHudSmoke {
	private CoordsHudSmoke() {
	}

	public static void main(String[] args) {
		require(CoordsHud.formatCoordinate(1.0).equals("1.0"), "Format whole coordinate");
		require(CoordsHud.formatCoordinate(-45.67).equals("-45.7"), "Format negative coordinate");
		require(CoordsHud.formatCoordinate(0.04).equals("0.0"), "Round down coordinate");
		require(CoordsHud.formatCoordinate(123.456).equals("123.5"), "Round coordinate");
		require(CoordsHud.formatCoordinate(-0.05).equals("-0.1") || CoordsHud.formatCoordinate(-0.05).equals("-0.0"),
				"Format negative zero boundary");

		Locale previous = Locale.getDefault();
		try {
			Locale.setDefault(Locale.GERMANY);
			require(CoordsHud.formatCoordinate(1.5).equals("1.5"), "Coordinate format ignores default locale");
		} finally {
			Locale.setDefault(previous);
		}
		System.out.println("Coords HUD smoke test passed.");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
