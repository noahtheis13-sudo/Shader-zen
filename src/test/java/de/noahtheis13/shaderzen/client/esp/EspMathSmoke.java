package de.noahtheis13.shaderzen.client.esp;

import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class EspMathSmoke {
	private EspMathSmoke() {
	}

	public static void main(String[] args) {
		requirePoint(EspMath.project(new Vec3(0.0, 0.0, 0.0), 100, 100), 50, 50, "Center projection");
		requirePoint(EspMath.project(new Vec3(1.0, 0.0, 0.0), 100, 100), 99, 50, "Right edge projection");
		requirePoint(EspMath.project(new Vec3(0.0, 1.0, 0.0), 100, 100), 50, 0, "Top edge projection");
		requirePoint(EspMath.project(new Vec3(-1.0, -1.0, 0.0), 100, 100), 0, 99, "Bottom-left projection");
		require(EspMath.project(new Vec3(0.0, 0.0, 1.01), 100, 100) == null, "Reject target behind camera");
		require(EspMath.project(new Vec3(0.0, 0.0, -1.01), 100, 100) == null, "Reject target beyond near plane");
		require(EspMath.project(new Vec3(1.01, 0.0, 0.0), 100, 100) == null, "Reject target outside screen");
		require(EspMath.project(new Vec3(Double.NaN, 0.0, 0.0), 100, 100) == null, "Reject non-finite projection");
		require(EspMath.project(new Vec3(0.0, 0.0, 0.0), 0, 100) == null, "Reject invalid viewport");
		require(EspMath.isWithinRange(25.0, 5.0), "Accept target at range boundary");
		require(EspMath.isWithinRange(1_000_000.0, 1000.0), "Accept target at 1000-block boundary");
		require(!EspMath.isWithinRange(1_000_001.0, 1000.0), "Reject target beyond 1000 blocks");
		require(!EspMath.isWithinRange(25.01, 5.0), "Reject target outside range");
		require(EspMath.chunkRadius(1000, 12) == 12, "Limit block scan to loaded render distance");
		require(EspMath.chunkRadius(1000, 128) == 63, "Cover the 1000-block chunk boundary");
		require(EspMath.chunkRadius(24, 12) == 2, "Cover partial chunks at shorter ranges");
		require(EspMath.chunkRadius(-1, 12) == 0, "Reject negative block scan range");
		require(EspMath.chunkRadius(1000, 0) == 0, "Reject invalid render distance");
		require(EspMath.distanceToBoxSq(new Vec3(5.0, 5.0, 5.0), 0.0, 0.0, 0.0, 4.0, 4.0, 4.0) == 3.0,
				"Measure lower-bound distance to a section box");
		require(EspMath.distanceToBoxSq(new Vec3(2.0, 2.0, 2.0), 0.0, 0.0, 0.0, 4.0, 4.0, 4.0) == 0.0,
				"Accept a point inside a section box");
		require(!EspMath.isWithinRange(Double.NaN, 5.0), "Reject non-finite target distance");
		require(!EspMath.isWithinRange(1.0, Double.NaN), "Reject non-finite range");
		require(EspHud.shouldScan(Long.MIN_VALUE, 0, 0, 0, false), "Scan on first frame");
		require(EspHud.shouldScan(100, 100, 0, 0, true), "Scan after level change");
		require(EspHud.shouldScan(100, 100, 0, 1, false), "Scan after config change");
		require(EspHud.shouldScan(100, 99, 0, 0, false), "Scan after game-time rollback");
		require(!EspHud.shouldScan(100, 109, 0, 0, false), "Keep block cache inside scan interval");
		require(EspHud.shouldScan(100, 110, 0, 0, false), "Scan at interval boundary");
		PriorityQueue<EspHud.BlockEspTarget> nearest = new PriorityQueue<>(
				128,
				Comparator.comparingDouble(EspHud.BlockEspTarget::distanceSq).reversed()
		);
		for (int distance = 1000; distance >= 1; distance--) {
			EspHud.offerNearest(nearest, new EspHud.BlockEspTarget(null, null, null, null, distance));
		}
		require(nearest.size() == 128, "Cap block ESP target count");
		require(nearest.peek().distanceSq() == 128.0, "Keep the nearest block ESP targets");
		EspHud.offerNearest(nearest, new EspHud.BlockEspTarget(null, null, null, null, 999.0));
		require(nearest.peek().distanceSq() == 128.0, "Reject a farther block ESP target");
		EspHud.offerNearest(nearest, new EspHud.BlockEspTarget(null, null, null, null, 0.5));
		require(nearest.size() == 128 && nearest.peek().distanceSq() == 127.0,
				"Replace the farthest cached block ESP target");
		require(!EspHud.canImproveNearest(nearest, 127.0), "Stop when sections cannot improve the nearest targets");
		require(EspHud.canImproveNearest(nearest, 126.9), "Continue when a section can improve the nearest targets");
		require(EspHud.canImproveNearest(new PriorityQueue<>(), Double.POSITIVE_INFINITY),
				"Continue while the nearest-target cache is incomplete");
		Set<String> identifiers = Set.of("minecraft:zombie");
		require(EspHud.isListed(identifiers, Identifier.parse("zombie")), "Accept listed ESP target");
		require(!EspHud.isListed(identifiers, Identifier.parse("stone")), "Reject unlisted ESP target");
		require(!EspHud.isListed(identifiers, null), "Reject missing ESP identifier");
		require(!EspHud.isListed(Set.of(), Identifier.parse("zombie")), "Empty ESP list has no targets");
		requireBox(EspMath.projectBox(new Vec3[] {
			new Vec3(-0.5, 0.5, 0.0), new Vec3(0.5, -0.5, 0.0)
		}, 100, 100), 24, 24, 75, 75, "Project box bounds");
		requireBox(EspMath.projectBox(new Vec3[] {
			new Vec3(-2.0, 0.5, 0.0), new Vec3(-0.5, -0.5, 0.0)
		}, 100, 100), 0, 24, 25, 75, "Clamp partially visible box");
		require(EspMath.projectBox(new Vec3[] {
			new Vec3(2.0, 0.0, 0.0), new Vec3(3.0, 0.0, 0.0)
		}, 100, 100) == null, "Reject box entirely outside screen");
		require(EspMath.projectBox(new Vec3[] {new Vec3(0.0, 0.0, 1.01)}, 100, 100) == null,
				"Reject box behind camera");
		require(EspMath.projectBox(new Vec3[] {null}, 100, 100) == null, "Reject null box corner");
		require(EspMath.projectBox(new Vec3[0], 100, 100) == null, "Reject empty box corners");
		AABB bounds = new AABB(1.0, 2.0, 3.0, 4.0, 6.0, 8.0);
		List<Vec3> points = EspVisibility.samplePoints(bounds);
		require(points.size() == 3, "Sample center and two bounding corners");
		require(points.get(0).equals(new Vec3(2.5, 4.0, 5.5)), "Sample bounding box center");
		require(points.get(1).equals(new Vec3(1.0, 2.0, 3.0)), "Sample minimum bounding corner");
		require(points.get(2).equals(new Vec3(4.0, 6.0, 8.0)), "Sample maximum bounding corner");
		BlockPos target = new BlockPos(1, 2, 3);
		BlockHitResult miss = BlockHitResult.miss(Vec3.ZERO, Direction.UP, target);
		require(EspVisibility.isVisibleHit(miss, null), "Missing block hit is visible");
		require(EspVisibility.isVisibleHit(null, null), "Missing hit result is visible");
		BlockHitResult hit = new BlockHitResult(Vec3.ZERO, Direction.UP, target, false);
		require(EspVisibility.isVisibleHit(hit, target), "Own target block is visible");
		require(!EspVisibility.isVisibleHit(hit, null), "Entity hit requires an unobstructed ray");
		require(!EspVisibility.isVisibleHit(hit, new BlockPos(9, 9, 9)), "Other block occludes target");
		System.out.println("ESP math smoke test passed.");
	}

	private static void requirePoint(EspMath.ScreenPoint point, int x, int y, String message) {
		require(point != null && point.x() == x && point.y() == y, message);
	}

	private static void requireBox(EspMath.ScreenBox box, int left, int top, int right, int bottom, String message) {
		require(box != null
				&& box.left() == left
				&& box.top() == top
				&& box.right() == right
				&& box.bottom() == bottom, message);
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
