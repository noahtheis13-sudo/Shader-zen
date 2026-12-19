package de.noahtheis13.shaderzen.client;

import java.util.function.IntConsumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

final class IntRangeSlider extends AbstractSliderButton {
	private final Font font;
	private final String setting;
	private final int min;
	private final int max;
	private final IntConsumer onChange;
	private int currentValue;

	IntRangeSlider(
			Font font,
			int x,
			int y,
			int width,
			int height,
			String setting,
			int min,
			int max,
			int value,
			IntConsumer onChange
	) {
		super(x, y, width, height, Component.empty(), normalize(value, min, max));
		this.font = font;
		this.setting = setting;
		this.min = min;
		this.max = max;
		this.currentValue = clamp(value, min, max);
		this.onChange = onChange;
		updateMessage();
	}

	@Override
	protected void updateMessage() {
		setMessage(Component.translatable(
				"menu.shaderzen.range_value",
				Component.translatable("value.shaderzen." + setting),
				currentValue,
				min,
				max
		));
	}

	@Override
	protected void applyValue() {
		int newValue = min + (int) Math.round(value * (max - min));
		if (newValue != currentValue) {
			currentValue = newValue;
			onChange.accept(newValue);
		}
	}

	@Override
	public void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		int x = getX();
		int y = getY();
		int width = getWidth();
		int height = getHeight();
		graphics.fill(x, y, x + width, y + height, isHoveredOrFocused() ? UiTheme.BUTTON_HOVER : UiTheme.BUTTON);
		graphics.outline(x, y, x + width, y + height, isHoveredOrFocused() ? UiTheme.ACCENT_BRIGHT : UiTheme.BORDER);
		String label = font.plainSubstrByWidth(getMessage().getString(), Math.max(1, width - 16));
		graphics.centeredText(font, label, x + width / 2, y + 2, UiTheme.TEXT);
		int trackLeft = x + 8;
		int trackRight = x + width - 8;
		int trackY = y + height - 7;
		graphics.fill(trackLeft, trackY, trackRight, trackY + 3, UiTheme.SLIDER_TRACK);
		int fillX = trackLeft + (int) (value * (trackRight - trackLeft));
		graphics.fill(trackLeft, trackY, fillX, trackY + 3, UiTheme.ACCENT);
		int handleX = x + (int) (value * (width - 8));
		graphics.fill(handleX, y + height - 11, handleX + 8, y + height - 1, UiTheme.ACCENT_BRIGHT);
		handleCursor(graphics);
	}

	private static double normalize(int value, int min, int max) {
		if (max <= min) {
			throw new IllegalArgumentException("Slider max must be greater than min");
		}
		return (double) (clamp(value, min, max) - min) / (max - min);
	}

	private static int clamp(int value, int min, int max) {
		return Math.max(min, Math.min(value, max));
	}
}
