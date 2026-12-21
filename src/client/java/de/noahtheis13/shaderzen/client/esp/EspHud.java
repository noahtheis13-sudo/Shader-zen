package de.noahtheis13.shaderzen.client.esp;

import de.noahtheis13.shaderzen.client.CheatConfig;
import de.noahtheis13.shaderzen.client.CheatController;
import de.noahtheis13.shaderzen.client.EspOutlineMode;
import de.noahtheis13.shaderzen.client.EspTargetPriority;
import de.noahtheis13.shaderzen.client.EspTextStyle;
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
	private final CheatController controller;
	private final CheatConfig config;
	private List<Entity> entityCandidates = List.of();
	private ClientLevel entityScannedLevel;
	private long entityScanTime = Long.MIN_VALUE;
	private long entityScannedRevision = Long.MIN_VALUE;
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
		EspRenderStyle style = renderStyle(true);
		if (config.entityEspScanInterval() <= 0 && config.entityEspMaxTargets() <= 0) {
			renderAllEntities(graphics, minecraft, player, level, entityIds, style);
			return;
		}
		long gameTime = level.getGameTime();
		long revision = config.revision();
		if (shouldScan(
				entityScanTime,
				gameTime,
				entityScannedRevision,
				revision,
				entityScannedLevel != level,
				config.entityEspScanInterval()
		)) {
			entityCandidates = scanEntities(level, player, entityIds);
			entityScannedLevel = level;
			entityScanTime = gameTime;
			entityScannedRevision = revision;
		}
		int maximum = config.entityEspMaxTargets();
		EspTargetPriority priority = config.entityEspPriority();
		Vec3 playerPosition = player.position();
		Vec3 lookAngle = maximum > 0 && priority == EspTargetPriority.LOOK_CENTER
				? player.getLookAngle()
				: null;
		List<EntityEspTarget> targets = new ArrayList<>();
		for (Entity entity : entityCandidates) {
			if (entity == player || !entity.isAlive() || entity.isRemoved()) {
				continue;
			}
			Identifier entityId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
			double distanceSq = entity.distanceToSqr(player);
			if (!EspMath.isWithinRange(distanceSq, config.entityEspRangeFor(entityId))) {
				continue;
			}
			if (!config.entityEspThroughWalls() && !player.hasLineOfSight(entity)) {
				continue;
			}
			double centerScore = lookAngle == null
					? 0.0
					: EspPerformance.lookCenterScore(playerPosition, lookAngle, entity.position());
			targets.add(new EntityEspTarget(entity, entityId, distanceSq, centerScore));
		}
		List<EntityEspTarget> selected = targets;
		if (maximum > 0) {
			Comparator<EntityEspTarget> comparator = EspPerformance.comparator(
					priority,
					EntityEspTarget::distanceSq,
					EntityEspTarget::centerScore
			);
			selected = EspPerformance.select(targets, maximum, comparator);
		}
		for (EntityEspTarget target : selected) {
			Entity entity = target.entity();
			drawTarget(
					graphics,
					minecraft,
					entity.getBoundingBox(),
					entity.getDisplayName(),
					target.distanceSq(),
					config.entityEspColorFor(target.id()),
					style
			);
		}
	}

	private void renderAllEntities(
			GuiGraphicsExtractor graphics,
			Minecraft minecraft,
			LocalPlayer player,
			ClientLevel level,
			Set<String> entityIds,
			EspRenderStyle style
	) {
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
					config.entityEspColorFor(entityId),
					style
			);
		}
	}

	private List<Entity> scanEntities(ClientLevel level, LocalPlayer player, Set<String> entityIds) {
		List<Entity> candidates = new ArrayList<>();
		for (Entity entity : level.entitiesForRendering()) {
			if (entity == player || !entity.isAlive() || entity.isRemoved()) {
				continue;
			}
			Identifier entityId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
			if (!isListed(entityIds, entityId)) {
				continue;
			}
			if (config.entityEspGroup().matches(
					entity instanceof Player,
					entity instanceof LivingEntity,
					entity instanceof Enemy
			)) {
				candidates.add(entity);
			}
		}
		return List.copyOf(candidates);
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
		if (shouldScan(
				scanTime,
				gameTime,
				scannedRevision,
				revision,
				scannedLevel != level,
				config.blockEspScanInterval()
		)) {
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
		EspRenderStyle style = renderStyle(false);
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
					config.blockEspColorFor(target.id()),
					style
			);
		}
	}

	static boolean isListed(Set<String> identifiers, Identifier target) {
		return target != null && identifiers.contains(target.toString());
	}

	static boolean shouldScan(
			long scanTime,
			long gameTime,
			long scannedRevision,
			long revision,
			boolean levelChanged,
			long scanInterval
	) {
		return EspPerformance.shouldScan(
				scanTime,
				gameTime,
				scannedRevision,
				revision,
				levelChanged,
				scanInterval
		);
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
			BuiltInRegistries.BLOCK.get(Identifier.parse(blockId)).ifPresent(holder -> {
				Block block = holder.value();
				if (config.blockEspGroup().matchesType(block.defaultBlockState())) {
					blockTypes.add(block);
				}
			});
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
		EspTargetPriority priority = config.blockEspPriority();
		int maximum = config.blockEspMaxTargets();
		Vec3 lookAngle = priority == EspTargetPriority.LOOK_CENTER ? player.getLookAngle() : null;
		Comparator<BlockEspTarget> comparator = EspPerformance.comparator(
				priority,
				BlockEspTarget::distanceSq,
				BlockEspTarget::centerScore
		);
		PriorityQueue<BlockEspTarget> best = new PriorityQueue<>(maximum, comparator.reversed());
		for (SectionScanTarget target : sections) {
			if (priority == EspTargetPriority.NEAREST
					&& !canImproveNearest(best, target.distanceSq(), maximum)) {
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
						if (!config.blockEspGroup().matches(state, level, pos)) {
							continue;
						}
						Identifier blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock());
						Vec3 position = Vec3.atCenterOf(pos);
						double distanceSq = player.distanceToSqr(position);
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
						double centerScore = lookAngle == null
								? 0.0
								: EspPerformance.lookCenterScore(playerPosition, lookAngle, position);
						EspPerformance.offerBest(best, new BlockEspTarget(
								pos,
								box,
								state.getBlock().getName(),
								blockId,
								distanceSq,
								centerScore
						), maximum, comparator);
					}
				}
			}
		}
		List<BlockEspTarget> targets = new ArrayList<>(best);
		targets.sort(comparator);
		return List.copyOf(targets);
	}

	static void offerNearest(PriorityQueue<BlockEspTarget> targets, BlockEspTarget target, int maximum) {
		EspPerformance.offerBest(
				targets,
				target,
				maximum,
				Comparator.comparingDouble(BlockEspTarget::distanceSq)
		);
	}

	static boolean canImproveNearest(
			PriorityQueue<BlockEspTarget> targets,
			double minimumDistanceSq,
			int maximum
	) {
		return targets.size() < maximum || minimumDistanceSq < targets.peek().distanceSq();
	}

	private EspRenderStyle renderStyle(boolean entity) {
		return new EspRenderStyle(
				entity ? config.entityEspShowNames() : config.blockEspShowNames(),
				entity ? config.entityEspShowDistance() : config.blockEspShowDistance(),
				entity ? config.entityEspOutlineMode() : config.blockEspOutlineMode(),
				entity ? config.entityEspOutlineThickness() : config.blockEspOutlineThickness(),
				entity ? config.entityEspOutlineOpacity() : config.blockEspOutlineOpacity(),
				entity ? config.entityEspTracers() : config.blockEspTracers(),
				entity ? config.entityEspTracerOpacity() : config.blockEspTracerOpacity(),
				entity ? config.entityEspDistanceDecimals() : config.blockEspDistanceDecimals(),
				entity ? config.entityEspFill() : config.blockEspFill(),
				entity ? config.entityEspFillOpacity() : config.blockEspFillOpacity(),
				entity ? config.entityEspTextStyle() : config.blockEspTextStyle(),
				entity ? config.entityEspTextShadow() : config.blockEspTextShadow(),
				entity ? config.entityEspTextOpacity() : config.blockEspTextOpacity(),
				entity ? config.entityEspTextBackgroundOpacity() : config.blockEspTextBackgroundOpacity(),
				entity ? config.entityEspTextBackgroundPadding() : config.blockEspTextBackgroundPadding(),
				entity ? config.entityEspCornerLength() : config.blockEspCornerLength()
		);
	}

	private static void drawTarget(
			GuiGraphicsExtractor graphics,
			Minecraft minecraft,
			AABB bounds,
			Component name,
			double distanceSq,
			int color,
			EspRenderStyle style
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
		if (style.tracers()) {
			drawTracer(graphics, minecraft, outline, color, style.tracerOpacity());
		}
		if (style.fill()) {
			drawFill(graphics, outline, color, style.fillOpacity());
		}
		switch (style.outlineMode()) {
			case FULL -> drawOutline(graphics, outline, color, style.outlineThickness(), style.outlineOpacity());
			case CORNERS -> drawCorners(
					graphics,
					outline,
					color,
					style.outlineThickness(),
					style.cornerLength(),
					style.outlineOpacity()
			);
			case OFF -> { }
		}
		if (!style.showNames() && !style.showDistance()) {
			return;
		}
		Component text = targetText(
				name,
				distanceSq,
				style.showNames(),
				style.showDistance(),
				style.distanceDecimals()
		);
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
		int textPadding = style.textBackgroundPadding();
		if (hasTextBackground(style.textStyle(), style.textBackgroundOpacity())) {
			graphics.fill(
					textX - textPadding,
					textY - textPadding,
					textX + textWidth + textPadding,
					textY + minecraft.font.lineHeight + textPadding,
					textBackgroundColor(style.textBackgroundOpacity())
			);
		}
		graphics.text(
				minecraft.font,
				text,
				textX,
				textY,
				colorWithOpacity(textColor(color, style.textStyle()), style.textOpacity()),
				style.textShadow()
		);
	}

	static Component targetText(Component name, double distanceSq, boolean showNames, boolean showDistance) {
		return targetText(name, distanceSq, showNames, showDistance, 1);
	}

	static Component targetText(
			Component name,
			double distanceSq,
			boolean showNames,
			boolean showDistance,
			int distanceDecimals
	) {
		if (showNames && showDistance) {
			return Component.translatable(
					"esp.shaderzen.target", name, formatDistance(distanceSq, distanceDecimals));
		}
		if (showNames) {
			return name;
		}
		if (showDistance) {
			return Component.translatable("esp.shaderzen.distance", formatDistance(distanceSq, distanceDecimals));
		}
		return Component.empty();
	}

	static int textColor(int color, EspTextStyle style) {
		return style == EspTextStyle.WHITE ? 0xFFFFFFFF : color;
	}

	static boolean hasTextBackground(EspTextStyle style) {
		return hasTextBackground(style, CheatConfig.ESP_TEXT_BACKGROUND_OPACITY_DEFAULT);
	}

	static boolean hasTextBackground(EspTextStyle style, int opacity) {
		return style != EspTextStyle.PLAIN && opacity > CheatConfig.ESP_TEXT_BACKGROUND_OPACITY_MIN;
	}

	static int textBackgroundColor(int opacity) {
		if (opacity < CheatConfig.ESP_TEXT_BACKGROUND_OPACITY_MIN
				|| opacity > CheatConfig.ESP_TEXT_BACKGROUND_OPACITY_MAX) {
			throw new IllegalArgumentException("ESP text background opacity must be between 0 and 100");
		}
		return Math.round(opacity * 255 / 100.0F) << 24;
	}

	static int fillColor(int color) {
		return fillColor(color, CheatConfig.ESP_FILL_OPACITY_DEFAULT);
	}

	static int fillColor(int color, int opacity) {
		if (opacity < CheatConfig.ESP_FILL_OPACITY_MIN || opacity > CheatConfig.ESP_FILL_OPACITY_MAX) {
			throw new IllegalArgumentException("ESP fill opacity must be between 0 and 100");
		}
		return colorWithOpacity(color, opacity);
	}

	static int colorWithOpacity(int color, int opacity) {
		if (opacity < 0 || opacity > 100) {
			throw new IllegalArgumentException("Color opacity must be between 0 and 100");
		}
		int alpha = Math.round(opacity * 255 / 100.0F);
		return (color & 0x00FFFFFF) | alpha << 24;
	}

	static int cornerLength(int size) {
		return cornerLength(size, CheatConfig.ESP_CORNER_LENGTH_DEFAULT);
	}

	static int cornerLength(int size, int maximumLength) {
		int safeMaximum = Math.max(
				CheatConfig.ESP_CORNER_LENGTH_MIN,
				Math.min(maximumLength, CheatConfig.ESP_CORNER_LENGTH_MAX)
		);
		return size <= 1 ? 1 : Math.min(safeMaximum, size / 2);
	}

	private static void drawTracer(
			GuiGraphicsExtractor graphics,
			Minecraft minecraft,
			EspMath.ScreenBox box,
			int color,
			int opacity
	) {
		int startX = minecraft.getWindow().getGuiScaledWidth() / 2;
		int startY = minecraft.getWindow().getGuiScaledHeight() - 1;
		int endX = (box.left() + box.right()) / 2;
		int endY = (box.top() + box.bottom()) / 2;
		int drawColor = colorWithOpacity(color, opacity);
		EspMath.traceLine(startX, startY, endX, endY, packed -> {
			int x = (int) (packed >> 32);
			int y = (int) packed;
			graphics.fill(x, y, x + 1, y + 1, drawColor);
		});
	}

	private static void drawFill(GuiGraphicsExtractor graphics, EspMath.ScreenBox box, int color, int opacity) {
		graphics.fill(box.left(), box.top(), box.right() + 1, box.bottom() + 1, fillColor(color, opacity));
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

	private static void drawOutline(
			GuiGraphicsExtractor graphics,
			EspMath.ScreenBox box,
			int color,
			int thickness,
			int opacity
	) {
		int right = box.right() + 1;
		int bottom = box.bottom() + 1;
		int thicknessX = Math.min(thickness, right - box.left());
		int thicknessY = Math.min(thickness, bottom - box.top());
		int drawColor = colorWithOpacity(color, opacity);
		graphics.fill(box.left(), box.top(), right, box.top() + thicknessY, drawColor);
		graphics.fill(box.left(), bottom - thicknessY, right, bottom, drawColor);
		graphics.fill(box.left(), box.top(), box.left() + thicknessX, bottom, drawColor);
		graphics.fill(right - thicknessX, box.top(), right, bottom, drawColor);
	}

	private static void drawCorners(
			GuiGraphicsExtractor graphics,
			EspMath.ScreenBox box,
			int color,
			int thickness,
			int maximumLength,
			int opacity
	) {
		int right = box.right() + 1;
		int bottom = box.bottom() + 1;
		int width = right - box.left();
		int height = bottom - box.top();
		int lengthX = cornerLength(width, maximumLength);
		int lengthY = cornerLength(height, maximumLength);
		int thicknessX = Math.min(thickness, width);
		int thicknessY = Math.min(thickness, height);
		int drawColor = colorWithOpacity(color, opacity);
		graphics.fill(box.left(), box.top(), box.left() + lengthX, box.top() + thicknessY, drawColor);
		graphics.fill(box.left(), box.top(), box.left() + thicknessX, box.top() + lengthY, drawColor);
		graphics.fill(right - lengthX, box.top(), right, box.top() + thicknessY, drawColor);
		graphics.fill(right - thicknessX, box.top(), right, box.top() + lengthY, drawColor);
		graphics.fill(box.left(), bottom - thicknessY, box.left() + lengthX, bottom, drawColor);
		graphics.fill(box.left(), bottom - lengthY, box.left() + thicknessX, bottom, drawColor);
		graphics.fill(right - lengthX, bottom - thicknessY, right, bottom, drawColor);
		graphics.fill(right - thicknessX, bottom - lengthY, right, bottom, drawColor);
	}

	private static String formatDistance(double distanceSq, int decimalPlaces) {
		int safeDecimalPlaces = Math.max(0, Math.min(3, decimalPlaces));
		return String.format(Locale.ROOT, "%." + safeDecimalPlaces + "f", Math.sqrt(distanceSq));
	}

	private record EspRenderStyle(
			boolean showNames,
			boolean showDistance,
			EspOutlineMode outlineMode,
			int outlineThickness,
			int outlineOpacity,
			boolean tracers,
			int tracerOpacity,
			int distanceDecimals,
			boolean fill,
			int fillOpacity,
			EspTextStyle textStyle,
			boolean textShadow,
			int textOpacity,
			int textBackgroundOpacity,
			int textBackgroundPadding,
			int cornerLength
	) {
	}

	record BlockEspTarget(
			BlockPos pos,
			AABB box,
			Component name,
			Identifier id,
			double distanceSq,
			double centerScore
	) {
		BlockEspTarget(BlockPos pos, AABB box, Component name, Identifier id, double distanceSq) {
			this(pos, box, name, id, distanceSq, 0.0);
		}
	}

	private record EntityEspTarget(Entity entity, Identifier id, double distanceSq, double centerScore) {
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
