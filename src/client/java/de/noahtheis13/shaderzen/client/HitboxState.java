package de.noahtheis13.shaderzen.client;

import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

public final class HitboxState {
	private static volatile boolean enabled;
	private static volatile float heightScale = 1.0F;
	private static volatile float widthScale = 1.0F;

	private HitboxState() {
	}

	public static void configure(boolean newEnabled, float newHeightScale, float newWidthScale) {
		heightScale = validScale(newHeightScale) ? newHeightScale : 1.0F;
		widthScale = validScale(newWidthScale) ? newWidthScale : 1.0F;
		enabled = newEnabled;
	}

	public static AABB apply(Entity entity, AABB box) {
		if (!enabled || !isOwner(entity)) {
			return box;
		}
		return scaleBox(box, heightScale, widthScale);
	}

	static AABB scaleBox(AABB box, double multiplier) {
		return scaleBox(box, multiplier, multiplier);
	}

	static AABB scaleBox(AABB box, double heightMultiplier, double widthMultiplier) {
		if (box == null
				|| !isFinite(box)
				|| !validScale(heightMultiplier)
				|| !validScale(widthMultiplier)
				|| (heightMultiplier == 1.0 && widthMultiplier == 1.0)) {
			return box;
		}
		double centerX = (box.minX + box.maxX) * 0.5;
		double centerZ = (box.minZ + box.maxZ) * 0.5;
		double halfWidthX = (box.maxX - box.minX) * widthMultiplier * 0.5;
		double halfWidthZ = (box.maxZ - box.minZ) * widthMultiplier * 0.5;
		double height = (box.maxY - box.minY) * heightMultiplier;
		AABB scaled = new AABB(
				centerX - halfWidthX,
				box.minY,
				centerZ - halfWidthZ,
				centerX + halfWidthX,
				box.minY + height,
				centerZ + halfWidthZ
		);
		return isFinite(scaled) ? scaled : box;
	}

	private static boolean validScale(double multiplier) {
		return Double.isFinite(multiplier) && multiplier > 0.0;
	}

	private static boolean isOwner(Entity entity) {
		if (entity.level().isClientSide()) {
			return entity == Minecraft.getInstance().player;
		}
		if (entity instanceof ServerPlayer player) {
			MinecraftServer server = player.level().getServer();
			return server != null
					&& server.isSingleplayer()
					&& server.isSingleplayerOwner(player.nameAndId());
		}
		return false;
	}

	private static boolean isFinite(AABB box) {
		return Double.isFinite(box.minX)
				&& Double.isFinite(box.minY)
				&& Double.isFinite(box.minZ)
				&& Double.isFinite(box.maxX)
				&& Double.isFinite(box.maxY)
				&& Double.isFinite(box.maxZ);
	}
}
