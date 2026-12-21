package de.noahtheis13.shaderzen.client;

import java.util.Locale;
import net.minecraft.core.Direction;

public final class CoordsHudSmoke {
	private CoordsHudSmoke() {
	}

	public static void main(String[] args) {
		require(CoordsHud.formatCoordinate(1.0).equals("1.0"), "Format whole coordinate");
		require(CoordsHud.formatCoordinate(-45.67).equals("-45.7"), "Format negative coordinate");
		require(CoordsHud.formatCoordinate(0.04).equals("0.0"), "Round down coordinate");
		require(CoordsHud.formatCoordinate(123.456).equals("123.5"), "Round coordinate");
		require(CoordsHud.formatCoordinate(123.456, 0).equals("123"), "Format without decimals");
		require(CoordsHud.formatCoordinate(123.456, 2).equals("123.46"), "Format two decimals");
		require(CoordsHud.formatCoordinate(123.456, 3).equals("123.456"), "Format three decimals");
		require(CoordsHud.formatCoordinate(1.5, -4).equals("2"), "Clamp decimal places minimum");
		require(CoordsHud.formatCoordinate(1.5, 99).equals("1.500"), "Clamp decimal places maximum");
		require(CoordsHud.formatCoordinate(-0.05).equals("-0.1") || CoordsHud.formatCoordinate(-0.05).equals("-0.0"),
				"Format negative zero boundary");

		Locale previous = Locale.getDefault();
		try {
			Locale.setDefault(Locale.GERMANY);
			require(CoordsHud.formatCoordinate(1.5).equals("1.5"), "Coordinate format ignores default locale");
			require(CoordsHud.formatCoordinate(1.25, 2).equals("1.25"),
					"Custom precision ignores default locale");
		} finally {
			Locale.setDefault(previous);
		}

		require(CoordsHud.formatTime(0).equals("06:00"), "Format Minecraft morning");
		require(CoordsHud.formatTime(6000).equals("12:00"), "Format Minecraft noon");
		require(CoordsHud.formatTime(12000).equals("18:00"), "Format Minecraft evening");
		require(CoordsHud.formatTime(18000).equals("00:00"), "Format Minecraft midnight");
		require(CoordsHud.formatTime(23500).equals("05:30"), "Format minutes");
		require(CoordsHud.formatTime(24000).equals("06:00"), "Wrap full day");
		require(CoordsHud.formatTime(-1).equals("05:59"), "Wrap negative day time");
		require(CoordsHud.formatDay(0) == 1, "Start at Minecraft day one");
		require(CoordsHud.formatDay(23999) == 1, "Keep first day through its final tick");
		require(CoordsHud.formatDay(24000) == 2, "Advance day at the daily boundary");
		require(CoordsHud.formatDay(48000) == 3, "Count later Minecraft days");
		require(CoordsHud.formatDay(-1) == 0, "Handle negative day time consistently");

		require(CoordsHud.directionKey(Direction.NORTH).equals("menu.shaderzen.direction.north"), "Direction key north");
		require(CoordsHud.directionKey(Direction.SOUTH).equals("menu.shaderzen.direction.south"), "Direction key south");
		require(CoordsHud.directionKey(Direction.WEST).equals("menu.shaderzen.direction.west"), "Direction key west");
		require(CoordsHud.directionKey(Direction.EAST).equals("menu.shaderzen.direction.east"), "Direction key east");
		require(CoordsHud.directionKey(Direction.UP).equals("menu.shaderzen.direction.up"), "Direction key up");
		require(CoordsHud.directionKey(Direction.DOWN).equals("menu.shaderzen.direction.down"), "Direction key down");
		System.out.println("Coords HUD smoke test passed.");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
