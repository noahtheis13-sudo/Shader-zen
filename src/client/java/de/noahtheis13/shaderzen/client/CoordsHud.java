package de.noahtheis13.shaderzen.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.Direction;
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
				formatCoordinate(position.x, config.coordsHudDecimalPlaces()),
				formatCoordinate(position.y, config.coordsHudDecimalPlaces()),
				formatCoordinate(position.z, config.coordsHudDecimalPlaces())
		));
		if (config.coordsHudShowDirection()) {
			lines.add(Component.translatable(
					"hud.shaderzen.coords.direction",
					Component.translatable(directionKey(minecraft.player.getDirection()))
			));
		}
		if (config.coordsHudShowDimension()) {
			lines.add(Component.translatable(
					"hud.shaderzen.coords.dimension",
					minecraft.level.dimension().identifier().toString()
			));
		}
		if (config.coordsHudShowFps()) {
			lines.add(Component.translatable("hud.shaderzen.coords.fps", Integer.toString(minecraft.getFps())));
		}

		int width = lines.stream().mapToInt(line -> minecraft.font.width(line)).max().orElse(0);
		int height = lines.size() * minecraft.font.lineHeight;
		int padding = config.coordsHudPadding();
		int boxWidth = width + 2 * padding;
		int boxHeight = height + 2 * padding;
		int boxX = HudLayout.boxX(
				config.coordsHudPosition(),
				minecraft.getWindow().getGuiScaledWidth(),
				boxWidth
		);
		int boxY = HudLayout.boxY(
				config.coordsHudPosition(),
				minecraft.getWindow().getGuiScaledHeight(),
				boxHeight
		);
		if (config.coordsHudBackgroundEnabled()) {
			graphics.fill(
					boxX,
					boxY,
					boxX + boxWidth,
					boxY + boxHeight,
					HudLayout.backgroundColor(config.coordsHudBackgroundOpacity())
			);
		}
		int y = boxY + padding;
		for (Component line : lines) {
			graphics.text(
					minecraft.font,
					line,
					boxX + padding,
					y,
					config.coordsHudColor(),
					config.coordsHudTextShadow()
			);
			y += minecraft.font.lineHeight;
		}
	}

	static String formatCoordinate(double value) {
		return formatCoordinate(value, 1);
	}

	static String formatCoordinate(double value, int decimalPlaces) {
		int safeDecimalPlaces = Math.max(0, Math.min(3, decimalPlaces));
		return String.format(Locale.ROOT, "%." + safeDecimalPlaces + "f", value);
	}

	static String directionKey(Direction direction) {
		return "menu.shaderzen.direction." + direction.getName();
	}
}
