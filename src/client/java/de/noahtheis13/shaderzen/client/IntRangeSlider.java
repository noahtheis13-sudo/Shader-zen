package de.noahtheis13.shaderzen.client;

import java.util.function.IntConsumer;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

final class IntRangeSlider extends AbstractSliderButton {
	private final String setting;
	private final int min;
	private final int max;
	private final IntConsumer onChange;
	private int currentValue;

	IntRangeSlider(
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
