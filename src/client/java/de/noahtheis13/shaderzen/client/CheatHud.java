package de.noahtheis13.shaderzen.client;

import de.noahtheis13.shaderzen.client.esp.EspHud;
import de.noahtheis13.shaderzen.client.fakelag.FakeLagState;
import de.noahtheis13.shaderzen.client.rust.NativeCheatState;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public final class CheatHud implements HudElement {
	private final CheatController controller;
	private final CheatConfig config;

	public CheatHud(CheatController controller, CheatConfig config) {
		this.controller = controller;
		this.config = config;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		if (!config.hudEnabled()) {
			return;
		}
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null || minecraft.gui.screen() != null) {
			return;
		}
		long flags = controller.flags();
		if ((flags & CheatController.ENABLED_FEATURES) == 0) {
			return;
		}

		List<HudLine> lines = new ArrayList<>();
		lines.add(new HudLine(Component.translatable("hud.shaderzen.title"), 0xFF55FFFF));
		if ((flags & NativeCheatState.FLY_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable("hud.shaderzen.fly"), 0xFF55FF55));
		}
		if ((flags & NativeCheatState.SPEED_ENABLED) != 0) {
			String multiplier = String.format(Locale.ROOT, "%.1f", controller.speedMultiplier());
			lines.add(new HudLine(Component.translatable("hud.shaderzen.speed", multiplier), 0xFFFFFF55));
		}
		if ((flags & NativeCheatState.FULLBRIGHT_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable("hud.shaderzen.fullbright"), 0xFFFFFFFF));
		}
		if ((flags & NativeCheatState.NOCLIP_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable("hud.shaderzen.noclip"), 0xFF55FFFF));
		}
		if ((flags & NativeCheatState.XRAY_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable("hud.shaderzen.xray"), 0xFFFF55FF));
		}
		if ((flags & NativeCheatState.REACH_ENABLED) != 0) {
			String multiplier = String.format(Locale.ROOT, "%.2f", config.reachMultiplier());
			lines.add(new HudLine(Component.translatable("hud.shaderzen.reach", multiplier), 0xFFFFAA55));
		}
		if ((flags & NativeCheatState.NO_FALL_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable("hud.shaderzen.no_fall"), 0xFF55AAFF));
		}
		if ((flags & NativeCheatState.FAST_BREAK_ENABLED) != 0) {
			String multiplier = String.format(Locale.ROOT, "%.1f", CheatController.FAST_BREAK_MULTIPLIER);
			lines.add(new HudLine(Component.translatable("hud.shaderzen.fast_break", multiplier), 0xFFFFAA00));
		}
		if ((flags & NativeCheatState.AUTO_SPRINT_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable("hud.shaderzen.auto_sprint"), 0xFF55FF55));
		}
		if ((flags & NativeCheatState.HIGH_JUMP_ENABLED) != 0) {
			String multiplier = String.format(Locale.ROOT, "%.1f", CheatController.HIGH_JUMP_MULTIPLIER);
			lines.add(new HudLine(Component.translatable("hud.shaderzen.high_jump", multiplier), 0xFFFFFF55));
		}
		if ((flags & NativeCheatState.STEP_ENABLED) != 0) {
			String height = String.format(Locale.ROOT, "%.1f", CheatController.STEP_HEIGHT_BLOCKS);
			lines.add(new HudLine(Component.translatable("hud.shaderzen.step", height), 0xFFFFAA55));
		}
		if ((flags & NativeCheatState.FAKE_LAG_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable(
					"hud.shaderzen.fake_lag",
					Long.toString(FakeLagState.DELAY_TICKS)
			), 0xFFFFAA55));
		}
		if ((flags & NativeCheatState.ENTITY_ESP_ENABLED) != 0) {
			String range = String.format(Locale.ROOT, "%.0f", EspHud.ENTITY_RANGE);
			lines.add(new HudLine(Component.translatable("hud.shaderzen.entity_esp", range), 0xFF55FFFF));
		}
		if ((flags & NativeCheatState.BLOCK_ESP_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable(
					"hud.shaderzen.block_esp",
					Integer.toString(EspHud.BLOCK_RANGE)
			), 0xFFFFFF55));
		}
		if ((flags & NativeCheatState.AUTO_CLICK_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable(
					"hud.shaderzen.auto_click",
					Integer.toString(config.autoClickCps())
			), 0xFFFF5555));
		}
		lines.add(new HudLine(Component.translatable("hud.shaderzen.panic"), 0xFFAAAAAA));

		int width = lines.stream().mapToInt(line -> minecraft.font.width(line.text())).max().orElse(0);
		int height = lines.size() * minecraft.font.lineHeight;
		graphics.fill(2, 2, width + 8, height + 8, 0x80000000);
		int y = 5;
		for (HudLine line : lines) {
			graphics.text(minecraft.font, line.text(), 5, y, line.color(), true);
			y += minecraft.font.lineHeight;
		}
	}

	private record HudLine(Component text, int color) {
	}
}
