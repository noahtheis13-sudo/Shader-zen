package de.noahtheis13.shaderzen.client.esp;

import de.noahtheis13.shaderzen.client.CheatConfig;
import de.noahtheis13.shaderzen.client.CheatController;
import de.noahtheis13.shaderzen.client.rust.NativeCheatState;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class EspHud implements HudElement {
	public static final double ENTITY_RANGE = 32.0;
	public static final int BLOCK_RANGE = 12;
	private static final long BLOCK_SCAN_INTERVAL = 10;
	private static final int MAX_BLOCK_TARGETS = 128;
	private static final int ENTITY_COLOR = 0xFF55FFFF;
	private static final int BLOCK_COLOR = 0xFFFFFF55;

	private final CheatController controller;
	private final CheatConfig config;
	private List<BlockEspTarget> blockTargets = List.of();
	private ClientLevel scannedLevel;
	private BlockPos scanCenter;
	private long scanTime = Long.MIN_VALUE;

	public EspHud(CheatController controller, CheatConfig config) {
		this.controller = controller;
		this.config = config;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		ClientLevel level = minecraft.level;
		if (player == null || level == null || minecraft.gui.screen() != null) {
			return;
		}
		long flags = controller.flags();
		if ((flags & NativeCheatState.ENTITY_ESP_ENABLED) != 0) {
			renderEntities(graphics, minecraft, player, level);
		}
		if ((flags & NativeCheatState.BLOCK_ESP_ENABLED) != 0) {
			renderBlocks(graphics, minecraft, player, level);
		}
	}

	private static void renderEntities(
			GuiGraphicsExtractor graphics,
			Minecraft minecraft,
			LocalPlayer player,
			ClientLevel level
	) {
		for (Entity entity : level.entitiesForRendering()) {
			if (entity == player || !entity.isAlive()) {
				continue;
			}
			double distanceSq = entity.distanceToSqr(player);
			if (distanceSq > ENTITY_RANGE * ENTITY_RANGE) {
				continue;
			}
			drawTarget(
					graphics,
					minecraft,
					entity.getBoundingBox().getCenter(),
					entity.getDisplayName(),
					distanceSq,
					ENTITY_COLOR
			);
		}
	}

	private void renderBlocks(
			GuiGraphicsExtractor graphics,
			Minecraft minecraft,
			LocalPlayer player,
			ClientLevel level
	) {
		BlockPos center = player.blockPosition();
		long gameTime = level.getGameTime();
		if (scannedLevel != level
				|| scanTime == Long.MIN_VALUE
				|| !center.equals(scanCenter)
				|| gameTime < scanTime
				|| gameTime - scanTime >= BLOCK_SCAN_INTERVAL) {
			blockTargets = scanBlocks(level, player, center);
			scannedLevel = level;
			scanCenter = center.immutable();
			scanTime = gameTime;
		}
		for (BlockEspTarget target : blockTargets) {
			drawTarget(
					graphics,
					minecraft,
					Vec3.atCenterOf(target.pos()),
					target.name(),
					target.distanceSq(),
					BLOCK_COLOR
			);
		}
	}

	private List<BlockEspTarget> scanBlocks(ClientLevel level, LocalPlayer player, BlockPos center) {
		Set<String> blockIds = Set.copyOf(config.xrayBlockIds());
		List<BlockEspTarget> targets = new ArrayList<>();
		BlockPos minimum = center.offset(-BLOCK_RANGE, -BLOCK_RANGE, -BLOCK_RANGE);
		BlockPos maximum = center.offset(BLOCK_RANGE, BLOCK_RANGE, BLOCK_RANGE);
		for (BlockPos pos : BlockPos.betweenClosed(minimum, maximum)) {
			if (level.isOutsideBuildHeight(pos)) {
				continue;
			}
			BlockState state = level.getBlockState(pos);
			Identifier blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock());
			if (blockId == null || !blockIds.contains(blockId.toString())) {
				continue;
			}
			BlockPos immutable = pos.immutable();
			double distanceSq = player.distanceToSqr(Vec3.atCenterOf(immutable));
			targets.add(new BlockEspTarget(immutable, state.getBlock().getName(), distanceSq));
		}
		targets.sort(Comparator.comparingDouble(BlockEspTarget::distanceSq));
		if (targets.size() > MAX_BLOCK_TARGETS) {
			return List.copyOf(targets.subList(0, MAX_BLOCK_TARGETS));
		}
		return List.copyOf(targets);
	}

	private static void drawTarget(
			GuiGraphicsExtractor graphics,
			Minecraft minecraft,
			Vec3 worldPosition,
			Component name,
			double distanceSq,
			int color
	) {
		EspMath.ScreenPoint point = EspMath.project(
				minecraft.gameRenderer.projectPointToScreen(worldPosition),
				minecraft.getWindow().getGuiScaledWidth(),
				minecraft.getWindow().getGuiScaledHeight()
		);
		if (point == null) {
			return;
		}
		Component text = Component.translatable("esp.shaderzen.target", name, formatDistance(distanceSq));
		int textWidth = minecraft.font.width(text);
		int textX = Math.max(
				2,
				Math.min(point.x() + 5, minecraft.getWindow().getGuiScaledWidth() - textWidth - 2)
		);
		int textY = Math.max(
				2,
				Math.min(point.y() - 4, minecraft.getWindow().getGuiScaledHeight() - minecraft.font.lineHeight - 2)
		);
		graphics.fill(point.x() - 2, point.y() - 2, point.x() + 3, point.y() + 3, color);
		graphics.fill(textX - 2, textY - 2, textX + textWidth + 2, textY + minecraft.font.lineHeight + 2, 0x80000000);
		graphics.text(minecraft.font, text, textX, textY, color, true);
	}

	private static String formatDistance(double distanceSq) {
		return String.format(Locale.ROOT, "%.1f", Math.sqrt(distanceSq));
	}

	private record BlockEspTarget(BlockPos pos, Component name, double distanceSq) {
	}
}
