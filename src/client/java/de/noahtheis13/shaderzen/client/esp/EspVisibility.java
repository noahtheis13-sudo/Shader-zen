package de.noahtheis13.shaderzen.client.esp;

import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

final class EspVisibility {
	private EspVisibility() {
	}

	static boolean isVisible(
			ClientLevel level,
			LocalPlayer player,
			AABB bounds,
			BlockPos targetBlock
	) {
		Vec3 eye = player.getEyePosition();
		for (Vec3 point : samplePoints(bounds)) {
			BlockHitResult hit = level.clip(new ClipContext(
					eye,
					point,
					ClipContext.Block.COLLIDER,
					ClipContext.Fluid.NONE,
					player
			));
			if (isVisibleHit(hit, targetBlock)) {
				return true;
			}
		}
		return false;
	}

	static List<Vec3> samplePoints(AABB bounds) {
		return List.of(
				bounds.getCenter(),
				new Vec3(bounds.minX, bounds.minY, bounds.minZ),
				new Vec3(bounds.maxX, bounds.maxY, bounds.maxZ)
		);
	}

	static boolean isVisibleHit(BlockHitResult hit, BlockPos targetBlock) {
		if (hit == null || hit.getType() == HitResult.Type.MISS) {
			return true;
		}
		return targetBlock != null && targetBlock.equals(hit.getBlockPos());
	}
}
