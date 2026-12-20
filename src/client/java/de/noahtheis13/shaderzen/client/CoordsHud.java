package de.noahtheis13.shaderzen.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

public final class CoordsHud implements HudElement {
	private final CheatConfig config;

	public CoordsHud(CheatConfig config) {
		this.config = config;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		if (!config.coordsHudEnabled()) {
			return;
		}
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null || minecraft.level == null || minecraft.gui.screen() != null) {
			return;
		}

		Vec3 position = minecraft.player.position();
		List<Component> lines = new ArrayList<>();
		lines.add(Component.translatable(
				"hud.shaderzen.coords.position",
				formatCoordinate(position.x),
				formatCoordinate(position.y),
				formatCoordinate(position.z)
		));
		lines.add(Component.translatable(
				"hud.shaderzen.coords.dimension",
				minecraft.level.dimension().identifier().toString()
		));
		lines.add(Component.translatable("hud.shaderzen.coords.fps", Integer.toString(minecraft.getFps())));

		int width = lines.stream().mapToInt(line -> minecraft.font.width(line)).max().orElse(0);
		int height = lines.size() * minecraft.font.lineHeight;
		int screenWidth = minecraft.getWindow().getGuiScaledWidth();
		int left = Math.max(2, screenWidth - width - 8);
		graphics.fill(left, 2, screenWidth - 2, height + 8, 0x80000000);
		int y = 5;
		for (Component line : lines) {
			graphics.text(minecraft.font, line, left + 3, y, 0xFF55FFFF, true);
			y += minecraft.font.lineHeight;
		}
	}

	static String formatCoordinate(double value) {
		return String.format(Locale.ROOT, "%.1f", value);
	}
}
