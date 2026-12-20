package de.noahtheis13.shaderzen.client.esp;

import de.noahtheis13.shaderzen.client.CheatConfig;
import de.noahtheis13.shaderzen.client.CheatController;
import de.noahtheis13.shaderzen.client.rust.NativeCheatState;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.PriorityQueue;
import java.util.Set;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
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
		for (Entity entity : level.entitiesForRendering()) {
			if (entity == player || !entity.isAlive()) {
				continue;
			}
			Identifier entityId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
			if (!isListed(entityIds, entityId)) {
				continue;
			}
			if (!config.entityEspGroup().matches(
					entity instanceof Player,
					entity instanceof LivingEntity,
					entity instanceof Enemy
			)) {
				continue;
			}
			double distanceSq = entity.distanceToSqr(player);
			if (!EspMath.isWithinRange(distanceSq, config.entityEspRangeFor(entityId))) {
				continue;
			}
			if (!config.entityEspThroughWalls() && !player.hasLineOfSight(entity)) {
				continue;
			}
			drawTarget(
					graphics,
					minecraft,
					entity.getBoundingBox(),
					entity.getDisplayName(),
					distanceSq,
					config.entityEspColorFor(entityId)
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
			int scanRange = config.blockEspScanRange();
			int chunkRadius = EspMath.chunkRadius(
					scanRange,
					minecraft.options.getEffectiveRenderDistance()
			);
			blockTargets = scanBlocks(level, player, center, chunkRadius, scanRange);
			scannedLevel = level;
			scanTime = gameTime;
			scannedRevision = revision;
		}
		for (BlockEspTarget target : blockTargets) {
			Vec3 position = Vec3.atCenterOf(target.pos());
			double distanceSq = player.distanceToSqr(position);
			if (!EspMath.isWithinRange(distanceSq, config.blockEspRangeFor(target.id()))) {
				continue;
			}
			if (!config.blockEspThroughWalls()
					&& !EspVisibility.isVisible(level, player, target.box(), target.pos())) {
				continue;
			}
			drawTarget(
					graphics,
					minecraft,
					target.box(),
					target.name(),
					distanceSq,
					config.blockEspColorFor(target.id())
			);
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

	private List<BlockEspTarget> scanBlocks(
			ClientLevel level,
			LocalPlayer player,
			BlockPos center,
			int chunkRadius,
			int range
	) {
		Set<Block> blockTypes = new HashSet<>();
		for (String blockId : config.blockEspBlockIds()) {
			BuiltInRegistries.BLOCK.get(Identifier.parse(blockId))
					.ifPresent(holder -> blockTypes.add(holder.value()));
		}
		if (blockTypes.isEmpty()) {
			return List.of();
		}
		Vec3 playerPosition = player.position();
		int minimumSectionY = Math.max(
				level.getMinSectionY(),
				SectionPos.blockToSectionCoord(center.getY() - range)
		);
		int maximumSectionY = Math.min(
				level.getMaxSectionY(),
				SectionPos.blockToSectionCoord(center.getY() + range)
		);
		List<SectionScanTarget> sections = new ArrayList<>();
		ChunkPos centerChunk = ChunkPos.containing(center);
		for (int chunkX = centerChunk.x() - chunkRadius; chunkX <= centerChunk.x() + chunkRadius; chunkX++) {
			for (int chunkZ = centerChunk.z() - chunkRadius; chunkZ <= centerChunk.z() + chunkRadius; chunkZ++) {
				LevelChunk chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
				if (chunk == null) {
					continue;
				}
				for (int sectionY = minimumSectionY; sectionY <= maximumSectionY; sectionY++) {
					BlockPos origin = SectionPos.of(chunk.getPos(), sectionY).origin();
					int minimumX = Math.max(0, center.getX() - range - origin.getX());
					int minimumY = Math.max(0, center.getY() - range - origin.getY());
					int minimumZ = Math.max(0, center.getZ() - range - origin.getZ());
					int maximumX = Math.min(SectionPos.SECTION_MASK, center.getX() + range - origin.getX());
					int maximumY = Math.min(SectionPos.SECTION_MASK, center.getY() + range - origin.getY());
					int maximumZ = Math.min(SectionPos.SECTION_MASK, center.getZ() + range - origin.getZ());
					if (minimumX > maximumX || minimumY > maximumY || minimumZ > maximumZ) {
						continue;
					}
					double distanceSq = EspMath.distanceToBoxSq(
							playerPosition,
							origin.getX() + minimumX,
							origin.getY() + minimumY,
							origin.getZ() + minimumZ,
							origin.getX() + maximumX + 1.0,
							origin.getY() + maximumY + 1.0,
							origin.getZ() + maximumZ + 1.0
					);
					sections.add(new SectionScanTarget(
							chunk.getSection(chunk.getSectionIndexFromSectionY(sectionY)),
							origin,
							minimumX,
							minimumY,
							minimumZ,
							maximumX,
							maximumY,
							maximumZ,
							distanceSq
					));
				}
			}
		}
		sections.sort(Comparator.comparingDouble(SectionScanTarget::distanceSq));
		PriorityQueue<BlockEspTarget> nearest = new PriorityQueue<>(
				MAX_BLOCK_TARGETS,
				Comparator.comparingDouble(BlockEspTarget::distanceSq).reversed()
		);
		for (SectionScanTarget target : sections) {
			if (!canImproveNearest(nearest, target.distanceSq())) {
				break;
			}
			LevelChunkSection section = target.section();
			if (!section.maybeHas(state -> blockTypes.contains(state.getBlock()))) {
				continue;
			}
			for (int x = target.minimumX(); x <= target.maximumX(); x++) {
				for (int y = target.minimumY(); y <= target.maximumY(); y++) {
					for (int z = target.minimumZ(); z <= target.maximumZ(); z++) {
						BlockState state = section.getBlockState(x, y, z);
						if (!blockTypes.contains(state.getBlock())) {
							continue;
						}
						BlockPos pos = target.origin().offset(x, y, z);
						Identifier blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock());
						double distanceSq = player.distanceToSqr(Vec3.atCenterOf(pos));
						if (!EspMath.isWithinRange(distanceSq, config.blockEspRangeFor(blockId))) {
							continue;
						}
						AABB box = new AABB(
								pos.getX(),
								pos.getY(),
								pos.getZ(),
								pos.getX() + 1.0,
								pos.getY() + 1.0,
								pos.getZ() + 1.0
						);
						if (!config.blockEspThroughWalls()
								&& !EspVisibility.isVisible(level, player, box, pos)) {
							continue;
						}
						offerNearest(nearest, new BlockEspTarget(
							pos,
							box,
							state.getBlock().getName(),
							blockId,
							distanceSq
					));
					}
				}
			}
		}
		List<BlockEspTarget> targets = new ArrayList<>(nearest);
		targets.sort(Comparator.comparingDouble(BlockEspTarget::distanceSq));
		return List.copyOf(targets);
	}

	static void offerNearest(PriorityQueue<BlockEspTarget> targets, BlockEspTarget target) {
		if (targets.size() < MAX_BLOCK_TARGETS) {
			targets.add(target);
			return;
		}
		if (target.distanceSq() < targets.peek().distanceSq()) {
			targets.poll();
			targets.add(target);
		}
	}

	static boolean canImproveNearest(PriorityQueue<BlockEspTarget> targets, double minimumDistanceSq) {
		return targets.size() < MAX_BLOCK_TARGETS || minimumDistanceSq < targets.peek().distanceSq();
	}

	private static void drawTarget(
			GuiGraphicsExtractor graphics,
			Minecraft minecraft,
			AABB bounds,
			Component name,
			double distanceSq,
			int color
	) {
		Vec3[] corners = boxCorners(bounds);
		Vec3[] projectedCorners = new Vec3[corners.length];
		for (int index = 0; index < corners.length; index++) {
			projectedCorners[index] = minecraft.gameRenderer.projectPointToScreen(corners[index]);
		}
		EspMath.ScreenBox outline = EspMath.projectBox(
				projectedCorners,
				minecraft.getWindow().getGuiScaledWidth(),
				minecraft.getWindow().getGuiScaledHeight()
		);
		if (outline == null) {
			return;
		}
		drawOutline(graphics, outline, color);
		Component text = Component.translatable("esp.shaderzen.target", name, formatDistance(distanceSq));
		int textWidth = minecraft.font.width(text);
		int textX = Math.max(
				2,
				Math.min(outline.left() + 2, minecraft.getWindow().getGuiScaledWidth() - textWidth - 2)
		);
		int textY = outline.top() - minecraft.font.lineHeight - 4;
		if (textY < 2) {
			textY = outline.top() + 2;
		}
		textY = Math.max(
				2,
				Math.min(textY, minecraft.getWindow().getGuiScaledHeight() - minecraft.font.lineHeight - 2)
		);
		graphics.fill(textX - 2, textY - 2, textX + textWidth + 2, textY + minecraft.font.lineHeight + 2, 0x80000000);
		graphics.text(minecraft.font, text, textX, textY, color, true);
	}

	private static Vec3[] boxCorners(AABB box) {
		return new Vec3[] {
			new Vec3(box.minX, box.minY, box.minZ),
			new Vec3(box.minX, box.minY, box.maxZ),
			new Vec3(box.minX, box.maxY, box.minZ),
			new Vec3(box.minX, box.maxY, box.maxZ),
			new Vec3(box.maxX, box.minY, box.minZ),
			new Vec3(box.maxX, box.minY, box.maxZ),
			new Vec3(box.maxX, box.maxY, box.minZ),
			new Vec3(box.maxX, box.maxY, box.maxZ)
		};
	}

	private static void drawOutline(GuiGraphicsExtractor graphics, EspMath.ScreenBox box, int color) {
		int right = box.right() + 1;
		int bottom = box.bottom() + 1;
		int thicknessX = Math.min(2, right - box.left());
		int thicknessY = Math.min(2, bottom - box.top());
		graphics.fill(box.left(), box.top(), right, box.top() + thicknessY, color);
		graphics.fill(box.left(), bottom - thicknessY, right, bottom, color);
		graphics.fill(box.left(), box.top(), box.left() + thicknessX, bottom, color);
		graphics.fill(right - thicknessX, box.top(), right, bottom, color);
	}

	private static String formatDistance(double distanceSq) {
		return String.format(Locale.ROOT, "%.1f", Math.sqrt(distanceSq));
	}

	record BlockEspTarget(BlockPos pos, AABB box, Component name, Identifier id, double distanceSq) {
	}

	private record SectionScanTarget(
		LevelChunkSection section,
		BlockPos origin,
		int minimumX,
		int minimumY,
		int minimumZ,
		int maximumX,
		int maximumY,
		int maximumZ,
		double distanceSq
	) {
	}
}
