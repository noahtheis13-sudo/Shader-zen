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
		boolean hovered = isHoveredOrFocused();
		UiDraw.roundedVerticalGradient(
				graphics,
				x,
				y,
				width,
				height,
				8,
				hovered ? UiTheme.BUTTON_HOVER_TOP : UiTheme.BUTTON_TOP,
				hovered ? UiTheme.BUTTON_HOVER_BOTTOM : UiTheme.BUTTON_BOTTOM
		);
		UiDraw.roundedOutline(graphics, x, y, width, height, 8, 1,
				hovered ? UiTheme.ACCENT_BRIGHT : UiTheme.BORDER);
		String label = font.plainSubstrByWidth(getMessage().getString(), Math.max(1, width - 20));
		graphics.centeredText(font, label, x + width / 2, y + 3, UiTheme.TEXT);
		int trackLeft = x + 10;
		int trackRight = x + width - 10;
		int trackY = y + height - 8;
		UiDraw.roundedRect(graphics, trackLeft, trackY, Math.max(0, trackRight - trackLeft), 4, 2, UiTheme.SLIDER_TRACK);
		int fillX = trackLeft + (int) (value * (trackRight - trackLeft));
		UiDraw.roundedRect(graphics, trackLeft, trackY, Math.max(0, fillX - trackLeft), 4, 2, UiTheme.ACCENT);
		int handleX = fillX - 5;
		handleX = Math.max(x + 3, Math.min(handleX, x + width - 13));
		UiDraw.roundedRect(graphics, handleX, y + height - 13, 10, 10, 4, UiTheme.ACCENT_BRIGHT);
		UiDraw.roundedOutline(graphics, handleX, y + height - 13, 10, 10, 4, 1, UiTheme.HIGHLIGHT);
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
