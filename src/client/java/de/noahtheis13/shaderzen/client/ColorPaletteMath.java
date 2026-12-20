package de.noahtheis13.shaderzen.client;

public final class ColorPaletteMath {
	public static final int GAP = 4;
	public static final int MIN_SWATCH_WIDTH = 6;

	private ColorPaletteMath() {
	}

	public static int swatchWidth(int areaWidth, int count) {
		if (count <= 0) {
			throw new IllegalArgumentException("count must be positive");
		}
		return Math.max(MIN_SWATCH_WIDTH, (areaWidth - GAP * (count - 1)) / count);
	}

	public static int swatchX(int areaX, int index, int swatchWidth) {
		return areaX + index * (swatchWidth + GAP);
	}

	public static int indexAt(double mouseX, int areaX, int count, int swatchWidth) {
		if (count <= 0 || mouseX < areaX) {
			return -1;
		}
		int slotWidth = swatchWidth + GAP;
		int relative = (int) (mouseX - areaX);
		int index = relative / slotWidth;
		if (index >= count || relative % slotWidth >= swatchWidth) {
			return -1;
		}
		return index;
	}
}
