package com.example.client.config;

import com.example.ExampleMod;
import com.example.client.module.Module;
import com.example.client.module.ModuleRegistry;
import com.example.client.module.Setting;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public final class ModuleConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private final ModuleRegistry registry;
	private final Path path = FabricLoader.getInstance().getConfigDir().resolve("shaderzen-modules.json");

	public ModuleConfig(ModuleRegistry registry) {
		this.registry = registry;
	}

	public void load() {
		if (!Files.isRegularFile(path)) {
			return;
		}
		try (Reader reader = Files.newBufferedReader(path)) {
			JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
			JsonObject savedModules = root.getAsJsonObject("modules");
			if (savedModules == null) {
				return;
			}
			for (Module module : registry.modules()) {
				JsonObject saved = savedModules.getAsJsonObject(module.id());
				if (saved == null) {
					continue;
				}
				if (saved.has("enabled")) {
					module.setEnabled(saved.get("enabled").getAsBoolean());
				}
				if (saved.has("key")) {
					module.setKeyCode(saved.get("key").getAsInt());
				}
				JsonObject savedSettings = saved.getAsJsonObject("settings");
				if (savedSettings == null) {
					continue;
				}
				for (Setting setting : module.settings()) {
					if (!savedSettings.has(setting.id())) {
						continue;
					}
					switch (setting.type()) {
						case BOOLEAN -> setting.setBooleanValue(savedSettings.get(setting.id()).getAsBoolean());
						case SLIDER -> setting.setValue(savedSettings.get(setting.id()).getAsDouble());
						case MODE -> setting.setMode(savedSettings.get(setting.id()).getAsInt());
					}
				}
			}
		} catch (IOException | RuntimeException exception) {
			ExampleMod.LOGGER.warn("ShaderZen-Konfiguration konnte nicht geladen werden", exception);
		}
	}

	public void save() {
		JsonObject root = new JsonObject();
		JsonObject savedModules = new JsonObject();
		for (Module module : registry.modules()) {
			JsonObject saved = new JsonObject();
			saved.addProperty("enabled", module.enabled());
			saved.addProperty("key", module.keyCode());
			JsonObject settings = new JsonObject();
			for (Setting setting : module.settings()) {
				switch (setting.type()) {
					case BOOLEAN -> settings.addProperty(setting.id(), setting.booleanValue());
					case SLIDER -> settings.addProperty(setting.id(), setting.value());
					case MODE -> settings.addProperty(setting.id(), setting.mode());
				}
			}
			saved.add("settings", settings);
			savedModules.add(module.id(), saved);
		}
		root.add("modules", savedModules);
		try {
			Files.createDirectories(path.getParent());
			try (Writer writer = Files.newBufferedWriter(path)) {
				GSON.toJson(root, writer);
			}
		} catch (IOException exception) {
			ExampleMod.LOGGER.warn("ShaderZen-Konfiguration konnte nicht gespeichert werden", exception);
		}
	}
}
