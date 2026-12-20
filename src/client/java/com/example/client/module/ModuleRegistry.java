package com.example.client.module;

import com.example.client.config.ModuleConfig;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class ModuleRegistry {
	private final List<Module> modules = new ArrayList<>();
	private final ModuleConfig config = new ModuleConfig(this);
	private boolean initialized;

	public void initialize() {
		if (initialized) {
			return;
		}
		initialized = true;

		add(new Module("kill_aura", "Kill Aura", "Automatisiert Angriffe in Reichweite.", Category.COMBAT)
			.add(Setting.slider("range", "Reichweite", 4.2, 3, 6, 0.1, " Blöcke"))
			.add(Setting.slider("cps", "Angriffe / Sek.", 8, 1, 20, 1, ""))
			.add(Setting.bool("players_only", "Nur Spieler", true))
			.add(Setting.mode("priority", "Zielpriorität", new String[]{"Distanz", "Leben", "Richtung"}, 0)));
		add(new Module("criticals", "Criticals", "Optimiert das Timing für kritische Treffer.", Category.COMBAT)
			.add(Setting.mode("mode", "Modus", new String[]{"Packet", "Jump", "Mini Jump"}, 0))
			.add(Setting.bool("players_only", "Nur bei Spielerangriff", true)));
		add(new Module("reach", "Reach", "Erweitert die Interaktionsreichweite.", Category.COMBAT)
			.add(Setting.slider("distance", "Distanz", 3.8, 3, 6, 0.1, " Blöcke")));

		add(new Module("fly", "Fly", "Ermöglicht freies Fliegen in der Welt.", Category.MOVEMENT)
			.add(Setting.slider("speed", "Geschwindigkeit", 1.0, 0.5, 3, 0.1, "×"))
			.add(Setting.mode("mode", "Modus", new String[]{"Vanilla", "Creative", "Packet"}, 0))
			.add(Setting.bool("anti_kick", "Anti-Kick", true)));
		add(new Module("speed", "Speed", "Erhöht die Bewegungsgeschwindigkeit.", Category.MOVEMENT)
			.add(Setting.slider("multiplier", "Multiplikator", 1.4, 1, 3, 0.1, "×"))
			.add(Setting.mode("mode", "Modus", new String[]{"Strafe", "YPort", "Packet"}, 0)));
		add(new Module("auto_sprint", "Auto Sprint", "Startet den Sprint automatisch bei Bewegung.", Category.MOVEMENT)
			.add(Setting.bool("forward_only", "Nur vorwärts", true))
			.add(Setting.bool("keep_direction", "Richtung beibehalten", false)));
		add(new Module("no_fall", "No Fall", "Reduziert eingehenden Fallschaden.", Category.MOVEMENT)
			.add(Setting.mode("mode", "Modus", new String[]{"Packet", "Bucket", "Mini Jump"}, 0)));

		add(new Module("esp", "ESP", "Hebt Spieler und Objekte visuell hervor.", Category.RENDER)
			.add(Setting.bool("outlines", "Umrisse", true))
			.add(Setting.bool("names", "Namen anzeigen", true))
			.add(Setting.bool("health", "Gesundheit anzeigen", false))
			.add(Setting.slider("distance", "Maximale Distanz", 32, 8, 64, 1, " m")));
		add(new Module("full_bright", "Full Bright", "Hellt dunkle Bereiche ohne Lichtquelle auf.", Category.RENDER)
			.add(Setting.slider("gamma", "Helligkeit", 8, 1, 15, 1, "")));
		add(new Module("tracers", "Tracers", "Zeigt Linien zu entfernten Spielern.", Category.RENDER)
			.add(Setting.bool("players", "Spieler", true))
			.add(Setting.bool("mobs", "Kreaturen", false))
			.add(Setting.slider("opacity", "Deckkraft", 0.6, 0.1, 1, 0.1, "")));
		Module hud = new Module("hud", "HUD", "Zeigt den aktiven Modulstatus im Spiel.", Category.RENDER)
			.add(Setting.bool("watermark", "Wasserzeichen", true))
			.add(Setting.bool("module_list", "Modulliste", true))
			.add(Setting.bool("coordinates", "Koordinaten", false))
			.add(Setting.mode("accent", "Akzentfarbe", new String[]{"Violett", "Cyan", "Grün"}, 0));
		hud.setEnabled(true);
		add(hud);

		add(new Module("auto_tool", "Auto Tool", "Wählt das passende Werkzeug für Blöcke.", Category.PLAYER)
			.add(Setting.bool("silk_touch", "Silk Touch bevorzugen", false))
			.add(Setting.bool("tools_only", "Nur Werkzeuge", true)));
		add(new Module("fast_use", "Fast Use", "Verkürzt die Dauer von Gegenstandsaktionen.", Category.PLAYER)
			.add(Setting.slider("speed", "Geschwindigkeit", 2, 1, 5, 1, "×"))
			.add(Setting.bool("food", "Essen", true))
			.add(Setting.bool("potions", "Tränke", true)));
		add(new Module("no_slow", "No Slow", "Reduziert Bewegungseinschränkungen bei Aktionen.", Category.PLAYER)
			.add(Setting.bool("food", "Essen", true))
			.add(Setting.bool("blocking", "Blockieren", true))
			.add(Setting.bool("swords", "Schwerter", false)));

		add(new Module("scaffold", "Scaffold", "Platziert Blöcke automatisch unter dir.", Category.WORLD)
			.add(Setting.bool("tower", "Turm-Modus", true))
			.add(Setting.bool("safe_sneak", "Sicheres Sneaken", true))
			.add(Setting.slider("delay", "Verzögerung", 0, 0, 200, 10, " ms")));
		add(new Module("chest_esp", "Chest ESP", "Markiert Truhen und Speicherblöcke.", Category.WORLD)
			.add(Setting.bool("chests", "Truhen", true))
			.add(Setting.bool("shulkers", "Shulker-Boxen", true))
			.add(Setting.bool("furnaces", "Öfen", false)));
		add(new Module("auto_fish", "Auto Fish", "Übernimmt das wiederholte Angeln.", Category.WORLD)
			.add(Setting.slider("delay", "Wurfverzögerung", 400, 100, 1000, 50, " ms"))
			.add(Setting.bool("anti_afk", "Anti-AFK", true)));

		Module notifications = new Module("notifications", "Notifications", "Zeigt Statuswechsel als dezente Hinweise.", Category.SYSTEM)
			.add(Setting.bool("sound", "Sound", true))
			.add(Setting.bool("chat", "Chat-Nachrichten", false))
			.add(Setting.slider("duration", "Anzeigedauer", 2.5, 1, 5, 0.5, " s"));
		notifications.setEnabled(true);
		add(notifications);
		Module autoConfig = new Module("auto_config", "Auto Config", "Speichert Modulstatus und Einstellungen lokal.", Category.SYSTEM)
			.add(Setting.bool("on_close", "Beim Schließen", true))
			.add(Setting.bool("on_change", "Bei Änderungen", true));
		autoConfig.setEnabled(true);
		add(autoConfig);
	}

	private void add(Module module) {
		modules.add(module);
	}

	public List<Module> modules() {
		return Collections.unmodifiableList(modules);
	}

	public Module byId(String id) {
		return modules.stream().filter(module -> module.id().equals(id)).findFirst().orElseThrow();
	}

	public long activeCount() {
		return modules.stream().filter(Module::enabled).count();
	}

	public void toggle(Module module, Minecraft minecraft, boolean notify) {
		setEnabled(module, !module.enabled(), minecraft, notify);
	}

	public void setEnabled(Module module, boolean enabled, Minecraft minecraft, boolean notify) {
		if (module.enabled() == enabled) {
			return;
		}
		module.setEnabled(enabled);
		if (enabled) {
			module.onEnable(minecraft);
		} else {
			module.onDisable(minecraft);
		}
		config.save();
		if (notify && minecraft.player != null) {
			minecraft.player.sendSystemMessage(Component.literal(
				"§dShaderZen §8› §f" + module.name() + (enabled ? " §aaktiviert" : " §7deaktiviert")));
		}
	}

	public void tick(Minecraft minecraft) {
		for (Module module : modules) {
			boolean down = module.keyCode() >= 0 && InputConstants.isKeyDown(module.keyCode());
			if (down && !module.keyDown() && minecraft.gui.screen() == null) {
				toggle(module, minecraft, true);
			}
			module.setKeyDown(down);
			if (module.enabled()) {
				module.tick(minecraft);
			}
		}
	}

	public void load() {
		config.load();
	}

	public void save() {
		config.save();
	}
}
