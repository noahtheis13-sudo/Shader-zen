package com.example.client.module;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;

public class Module {
	private final String id;
	private final String name;
	private final String description;
	private final Category category;
	private final List<Setting> settings = new ArrayList<>();
	private final int defaultKey;
	private boolean enabled;
	private int keyCode;
	private boolean keyDown;

	public Module(String id, String name, String description, Category category) {
		this(id, name, description, category, -1);
	}

	public Module(String id, String name, String description, Category category, int defaultKey) {
		this.id = id;
		this.name = name;
		this.description = description;
		this.category = category;
		this.defaultKey = defaultKey;
		this.keyCode = defaultKey;
	}

	public Module add(Setting setting) {
		settings.add(setting);
		return this;
	}

	public String id() {
		return id;
	}

	public String name() {
		return name;
	}

	public String description() {
		return description;
	}

	public Category category() {
		return category;
	}

	public List<Setting> settings() {
		return Collections.unmodifiableList(settings);
	}

	public Setting setting(String id) {
		return settings.stream().filter(setting -> setting.id().equals(id)).findFirst().orElseThrow();
	}

	public boolean enabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public int keyCode() {
		return keyCode;
	}

	public void setKeyCode(int keyCode) {
		this.keyCode = keyCode;
	}

	public String keyLabel() {
		if (keyCode < 0) {
			return "Nicht belegt";
		}
		return InputConstants.Type.KEYBOARD.getOrCreate(keyCode).getDisplayName().getString();
	}

	public boolean keyDown() {
		return keyDown;
	}

	public void setKeyDown(boolean keyDown) {
		this.keyDown = keyDown;
	}

	public void resetSettings() {
		settings.forEach(Setting::reset);
		keyCode = defaultKey;
	}

	public void onEnable(Minecraft minecraft) {
	}

	public void onDisable(Minecraft minecraft) {
	}

	public void tick(Minecraft minecraft) {
	}
}
