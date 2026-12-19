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
	private static final long BLOCK_SCAN_INTERVAL = 10;
	private static final int MAX_BLOCK_TARGETS = 128;

	private final CheatController controller;
	private final CheatConfig config;
	private List<BlockEspTarget> blockTargets = List.of();
	private ClientLevel scannedLevel;
	private long scanTime = Long.MIN_VALUE;
	private long scannedRevision = Long.MIN_VALUE;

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

	private void renderEntities(
			GuiGraphicsExtractor graphics,
			Minecraft minecraft,
			LocalPlayer player,
			ClientLevel level
	) {
		Set<String> entityIds = Set.copyOf(config.entityEspEntityIds());
		if (entityIds.isEmpty()) {
			return;
		}
		double range = config.entityEspRange();
		for (Entity entity : level.entitiesForRendering()) {
			if (entity == player || !entity.isAlive()) {
				continue;
			}
			Identifier entityId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
			if (!isListed(entityIds, entityId)) {
				continue;
			}
			double distanceSq = entity.distanceToSqr(player);
			if (!EspMath.isWithinRange(distanceSq, range)) {
				continue;
			}
			drawTarget(
					graphics,
					minecraft,
					entity.getBoundingBox().getCenter(),
					entity.getDisplayName(),
					distanceSq,
					config.entityEspColor()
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
		long revision = config.revision();
		if (shouldScan(scanTime, gameTime, scannedRevision, revision, scannedLevel != level)) {
			blockTargets = scanBlocks(level, player, center);
			scannedLevel = level;
			scanTime = gameTime;
			scannedRevision = revision;
		}
		for (BlockEspTarget target : blockTargets) {
			Vec3 position = Vec3.atCenterOf(target.pos());
			double distanceSq = player.distanceToSqr(position);
			if (!EspMath.isWithinRange(distanceSq, config.blockEspRange())) {
				continue;
			}
			drawTarget(graphics, minecraft, position, target.name(), distanceSq, config.blockEspColor());
		}
	}

	static boolean isListed(Set<String> identifiers, Identifier target) {
		return target != null && identifiers.contains(target.toString());
	}

	static boolean shouldScan(long scanTime, long gameTime, long scannedRevision, long revision, boolean levelChanged) {
		return levelChanged
				|| scanTime == Long.MIN_VALUE
				|| gameTime < scanTime
				|| scannedRevision != revision
				|| gameTime - scanTime >= BLOCK_SCAN_INTERVAL;
	}

	private List<BlockEspTarget> scanBlocks(ClientLevel level, LocalPlayer player, BlockPos center) {
		Set<String> blockIds = Set.copyOf(config.blockEspBlockIds());
		if (blockIds.isEmpty()) {
			return List.of();
		}
		int range = config.blockEspRange();
		List<BlockEspTarget> targets = new ArrayList<>();
		BlockPos minimum = center.offset(-range, -range, -range);
		BlockPos maximum = center.offset(range, range, range);
		for (BlockPos pos : BlockPos.betweenClosed(minimum, maximum)) {
			if (level.isOutsideBuildHeight(pos)) {
				continue;
			}
			BlockState state = level.getBlockState(pos);
			Identifier blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock());
			if (!isListed(blockIds, blockId)) {
				continue;
			}
			BlockPos immutable = pos.immutable();
			double distanceSq = player.distanceToSqr(Vec3.atCenterOf(immutable));
			if (!EspMath.isWithinRange(distanceSq, range)) {
				continue;
			}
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
