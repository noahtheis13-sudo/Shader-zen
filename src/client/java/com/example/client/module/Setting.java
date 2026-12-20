package com.example.client.module;

import java.util.Locale;

public final class Setting {
	public enum Type {
		BOOLEAN,
		SLIDER,
		MODE
	}

	private final String id;
	private final String label;
	private final Type type;
	private final boolean defaultBoolean;
	private final double defaultValue;
	private final double min;
	private final double max;
	private final double step;
	private final String suffix;
	private final String[] options;
	private final int defaultMode;
	private boolean booleanValue;
	private double value;
	private int mode;

	private Setting(String id, String label, Type type, boolean defaultBoolean, double defaultValue, double min,
			double max, double step, String suffix, String[] options, int defaultMode) {
		this.id = id;
		this.label = label;
		this.type = type;
		this.defaultBoolean = defaultBoolean;
		this.defaultValue = defaultValue;
		this.min = min;
		this.max = max;
		this.step = step;
		this.suffix = suffix;
		this.options = options;
		this.defaultMode = defaultMode;
		this.booleanValue = defaultBoolean;
		this.value = defaultValue;
		this.mode = defaultMode;
	}

	public static Setting bool(String id, String label, boolean defaultValue) {
		return new Setting(id, label, Type.BOOLEAN, defaultValue, 0, 0, 0, 0, "", new String[0], 0);
	}

	public static Setting slider(String id, String label, double defaultValue, double min, double max, double step,
			String suffix) {
		return new Setting(id, label, Type.SLIDER, false, defaultValue, min, max, step, suffix, new String[0], 0);
	}

	public static Setting mode(String id, String label, String[] options, int defaultMode) {
		return new Setting(id, label, Type.MODE, false, 0, 0, 0, 0, "", options, defaultMode);
	}

	public String id() {
		return id;
	}

	public String label() {
		return label;
	}

	public Type type() {
		return type;
	}

	public boolean booleanValue() {
		return booleanValue;
	}

	public void setBooleanValue(boolean booleanValue) {
		this.booleanValue = booleanValue;
	}

	public double value() {
		return value;
	}

	public void setValue(double value) {
		double snapped = min + Math.round((value - min) / step) * step;
		this.value = Math.max(min, Math.min(max, snapped));
	}

	public void setRatio(double ratio) {
		setValue(min + Math.max(0, Math.min(1, ratio)) * (max - min));
	}

	public double ratio() {
		return (value - min) / (max - min);
	}

	public int mode() {
		return mode;
	}

	public void setMode(int mode) {
		this.mode = Math.max(0, Math.min(options.length - 1, mode));
	}

	public void cycleMode() {
		mode = (mode + 1) % options.length;
	}

	public String modeLabel() {
		return options[mode];
	}

	public int optionCount() {
		return options.length;
	}

	public String option(int index) {
		return options[index];
	}

	public String displayValue() {
		if (type == Type.MODE) {
			return modeLabel();
		}
		if (type == Type.BOOLEAN) {
			return booleanValue ? "An" : "Aus";
		}
		if (step >= 1) {
			return String.format(Locale.GERMANY, "%.0f%s", value, suffix);
		}
		return String.format(Locale.GERMANY, "%.1f%s", value, suffix);
	}

	public void reset() {
		booleanValue = defaultBoolean;
		value = defaultValue;
		mode = defaultMode;
	}
}
