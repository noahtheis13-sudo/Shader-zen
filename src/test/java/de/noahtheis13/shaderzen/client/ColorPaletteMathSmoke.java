package de.noahtheis13.shaderzen.client;

public final class ColorPaletteMathSmoke {
	private ColorPaletteMathSmoke() {
	}

	public static void main(String[] args) {
		require(ColorPaletteMath.swatchWidth(100, 7) == 10, "Swatch width shares area");
		require(ColorPaletteMath.swatchWidth(10, 7) == 6, "Swatch width has minimum");
		require(ColorPaletteMath.swatchX(50, 0, 10) == 50, "First swatch at area start");
		require(ColorPaletteMath.swatchX(50, 2, 10) == 78, "Swatch offset includes gaps");
		require(ColorPaletteMath.indexAt(55, 50, 7, 10) == 0, "Hit first swatch");
		require(ColorPaletteMath.indexAt(69, 50, 7, 10) == 1, "Hit second swatch");
		require(ColorPaletteMath.indexAt(62, 50, 7, 10) == -1, "Gap between swatches misses");
		require(ColorPaletteMath.indexAt(49, 50, 7, 10) == -1, "Left of area misses");
		require(ColorPaletteMath.indexAt(151, 50, 7, 10) == -1, "Right of last swatch misses");
		require(ColorPaletteMath.indexAt(55, 50, 0, 10) == -1, "Empty palette misses");
		System.out.println("Color palette math smoke test passed.");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
