package de.noahtheis13.shaderzen.client.esp;

import de.noahtheis13.shaderzen.client.EspTargetPriority;
import de.noahtheis13.shaderzen.client.EspTextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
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
		List<Long> diagonal = new ArrayList<>();
		EspMath.traceLine(0, 0, 2, 1, diagonal::add);
		require(diagonal.equals(List.of(pixel(0, 0), pixel(1, 1), pixel(2, 1))),
				"Trace diagonal line including both endpoints");
		List<Long> horizontal = new ArrayList<>();
		EspMath.traceLine(2, 2, 5, 2, horizontal::add);
		require(horizontal.equals(List.of(pixel(2, 2), pixel(3, 2), pixel(4, 2), pixel(5, 2))),
				"Trace horizontal line without gaps");
		List<Long> reverse = new ArrayList<>();
		EspMath.traceLine(3, 3, 0, 0, reverse::add);
		require(reverse.size() == 4 && reverse.getFirst().equals(pixel(3, 3))
				&& reverse.getLast().equals(pixel(0, 0)), "Trace reverse line endpoints");
		List<Long> single = new ArrayList<>();
		EspMath.traceLine(4, 4, 4, 4, single::add);
		require(single.equals(List.of(pixel(4, 4))), "Trace single-pixel line once");
		require(EspMath.distanceToBoxSq(new Vec3(5.0, 5.0, 5.0), 0.0, 0.0, 0.0, 4.0, 4.0, 4.0) == 3.0,
				"Measure lower-bound distance to a section box");
		require(EspMath.distanceToBoxSq(new Vec3(2.0, 2.0, 2.0), 0.0, 0.0, 0.0, 4.0, 4.0, 4.0) == 0.0,
				"Accept a point inside a section box");
		require(!EspMath.isWithinRange(Double.NaN, 5.0), "Reject non-finite target distance");
		require(!EspMath.isWithinRange(1.0, Double.NaN), "Reject non-finite range");
		require(EspHud.shouldScan(Long.MIN_VALUE, 0, 0, 0, false, 10), "Scan on first frame");
		require(EspHud.shouldScan(100, 100, 0, 0, true, 10), "Scan after level change");
		require(EspHud.shouldScan(100, 100, 0, 1, false, 10), "Scan after config change");
		require(EspHud.shouldScan(100, 99, 0, 0, false, 10), "Scan after game-time rollback");
		require(!EspHud.shouldScan(100, 109, 0, 0, false, 10), "Keep block cache inside scan interval");
		require(EspHud.shouldScan(100, 110, 0, 0, false, 10), "Scan at interval boundary");
		require(!EspHud.shouldScan(100, 119, 0, 0, false, 20), "Keep custom scan cache inside interval");
		require(EspHud.shouldScan(100, 120, 0, 0, false, 20), "Scan at custom interval boundary");
		require(EspHud.shouldScan(100, 100, 0, 0, false, 0), "Scan every frame at zero interval");
		PriorityQueue<EspHud.BlockEspTarget> nearest = new PriorityQueue<>(
				128,
				Comparator.comparingDouble(EspHud.BlockEspTarget::distanceSq).reversed()
		);
		for (int distance = 1000; distance >= 1; distance--) {
			EspHud.offerNearest(nearest, new EspHud.BlockEspTarget(null, null, null, null, distance), 128);
		}
		require(nearest.size() == 128, "Cap block ESP target count");
		require(nearest.peek().distanceSq() == 128.0, "Keep the nearest block ESP targets");
		EspHud.offerNearest(nearest, new EspHud.BlockEspTarget(null, null, null, null, 999.0), 128);
		require(nearest.peek().distanceSq() == 128.0, "Reject a farther block ESP target");
		EspHud.offerNearest(nearest, new EspHud.BlockEspTarget(null, null, null, null, 0.5), 128);
		require(nearest.size() == 128 && nearest.peek().distanceSq() == 127.0,
				"Replace the farthest cached block ESP target");
		require(!EspHud.canImproveNearest(nearest, 127.0, 128),
				"Stop when sections cannot improve the nearest targets");
		require(EspHud.canImproveNearest(nearest, 126.9, 128),
				"Continue when a section can improve the nearest targets");
		require(EspHud.canImproveNearest(new PriorityQueue<>(), Double.POSITIVE_INFINITY, 128),
				"Continue while the nearest-target cache is incomplete");
		PriorityQueue<EspHud.BlockEspTarget> small = new PriorityQueue<>(
				2,
				Comparator.comparingDouble(EspHud.BlockEspTarget::distanceSq).reversed()
		);
		for (double distance : new double[] {10.0, 2.0, 5.0, 1.0}) {
			EspHud.offerNearest(small, new EspHud.BlockEspTarget(null, null, null, null, distance), 2);
		}
		require(small.size() == 2 && small.peek().distanceSq() == 2.0, "Apply a custom block target limit");

		List<TestTarget> candidates = List.of(
				new TestTarget(100.0, 0.9),
				new TestTarget(1.0, 0.1),
				new TestTarget(4.0, 0.5)
		);
		Comparator<TestTarget> nearestFirst = EspPerformance.comparator(
				EspTargetPriority.NEAREST,
				TestTarget::distanceSq,
				TestTarget::centerScore
		);
		Comparator<TestTarget> centerFirst = EspPerformance.comparator(
				EspTargetPriority.LOOK_CENTER,
				TestTarget::distanceSq,
				TestTarget::centerScore
		);
		require(EspPerformance.select(candidates, 2, nearestFirst).equals(
				List.of(candidates.get(1), candidates.get(2))), "Select nearest targets");
		require(EspPerformance.select(candidates, 2, centerFirst).equals(
				List.of(candidates.get(0), candidates.get(2))), "Select look-center targets before nearer outliers");
		require(EspPerformance.select(candidates, 0, nearestFirst).equals(candidates),
				"Zero entity limit preserves unlimited encounter order");
		PriorityQueue<TestTarget> centerBest = new PriorityQueue<>(2, centerFirst.reversed());
		for (TestTarget candidate : candidates) {
			EspPerformance.offerBest(centerBest, candidate, 2, centerFirst);
		}
		require(centerBest.size() == 2 && centerBest.peek().equals(candidates.get(2)),
				"Priority queue retains the best look-center targets");
		require(EspPerformance.lookCenterScore(Vec3.ZERO, new Vec3(0.0, 0.0, 1.0), new Vec3(0.0, 0.0, 10.0)) == 1.0,
				"Look-center score favors the view direction");
		require(EspPerformance.lookCenterScore(Vec3.ZERO, new Vec3(0.0, 0.0, 1.0), new Vec3(10.0, 0.0, 0.0)) == 0.0,
				"Look-center score for a perpendicular target");
		require(EspPerformance.lookCenterScore(Vec3.ZERO, new Vec3(0.0, 0.0, 1.0), new Vec3(0.0, 0.0, -10.0)) == -1.0,
				"Look-center score for a target behind the player");
		require(EspPerformance.lookCenterScore(Vec3.ZERO, new Vec3(0.0, 0.0, 1.0), Vec3.ZERO) == -1.0,
				"Look-center score rejects a zero-length offset");
		Component targetName = Component.literal("Zombie");
		require(EspHud.targetText(targetName, 25.0, true, false) == targetName,
				"Names-only text uses the original component");
		require(EspHud.targetText(targetName, 25.0, false, false).getString().isEmpty(),
				"Disabled names and distance produce no text");
		TranslatableContents combinedText = (TranslatableContents) EspHud.targetText(
				targetName,
				25.0,
				true,
				true
		).getContents();
		require(combinedText.getKey().equals("esp.shaderzen.target")
				&& combinedText.getArgs().length == 2
				&& combinedText.getArgs()[0] == targetName
				&& combinedText.getArgs()[1].equals("5.0"), "Combined text contains name and distance arguments");
		TranslatableContents distanceText = (TranslatableContents) EspHud.targetText(
				targetName,
				25.0,
				false,
				true
		).getContents();
		require(distanceText.getKey().equals("esp.shaderzen.distance")
				&& distanceText.getArgs().length == 1
				&& distanceText.getArgs()[0].equals("5.0"), "Distance-only text omits the name");
		TranslatableContents preciseDistance = (TranslatableContents) EspHud.targetText(
				targetName,
				25.0,
				false,
				true,
				3
		).getContents();
		require(preciseDistance.getArgs()[0].equals("5.000"), "Custom distance precision");
		TranslatableContents wholeDistance = (TranslatableContents) EspHud.targetText(
				targetName,
				25.0,
				false,
				true,
				0
		).getContents();
		require(wholeDistance.getArgs()[0].equals("5"), "Whole-block distance precision");
		require(EspHud.textColor(0xFF123ABC, EspTextStyle.WHITE) == 0xFFFFFFFF,
				"White text style overrides target color");
		require(EspHud.textColor(0xFF123ABC, EspTextStyle.TARGET) == 0xFF123ABC
				&& EspHud.textColor(0xFF123ABC, EspTextStyle.PLAIN) == 0xFF123ABC,
				"Target and plain styles retain target color");
		require(EspHud.hasTextBackground(EspTextStyle.TARGET)
				&& EspHud.hasTextBackground(EspTextStyle.WHITE)
				&& !EspHud.hasTextBackground(EspTextStyle.PLAIN), "Text background follows text style");
		require(!EspHud.hasTextBackground(EspTextStyle.TARGET, 0), "Zero text background opacity disables background");
		require(!EspHud.hasTextBackground(EspTextStyle.PLAIN, 100), "Plain text never adds a background");
		require(EspHud.hasTextBackground(EspTextStyle.TARGET, 100), "Custom text background opacity");
		require(EspHud.textBackgroundColor(0) == 0, "Transparent ESP text background");
		require(EspHud.textBackgroundColor(50) == 0x80000000, "Legacy ESP text background opacity");
		require(EspHud.textBackgroundColor(100) == 0xFF000000, "Opaque ESP text background");
		require(EspHud.fillColor(0xFF123ABC) == 0x30123ABC, "Fill preserves RGB and applies translucent alpha");
		require(EspHud.fillColor(0xFF123ABC, 0) == 0x00123ABC, "Zero fill opacity is transparent");
		require(EspHud.fillColor(0xFF123ABC, 50) == 0x80123ABC, "Custom fill opacity converts to alpha");
		require(EspHud.fillColor(0xFF123ABC, 100) == 0xFF123ABC, "Full fill opacity is opaque");
		require(EspHud.colorWithOpacity(0xFF123ABC, 100) == 0xFF123ABC,
				"Full effect opacity preserves legacy color");
		require(EspHud.colorWithOpacity(0xFF123ABC, 50) == 0x80123ABC,
				"Effect opacity converts to alpha");
		require(EspHud.colorWithOpacity(0xFF123ABC, 0) == 0x00123ABC,
				"Zero effect opacity is transparent");
		expectInvalidFillOpacity(-1);
		expectInvalidFillOpacity(101);
		require(EspHud.cornerLength(1) == 1 && EspHud.cornerLength(2) == 1
				&& EspHud.cornerLength(16) == 8 && EspHud.cornerLength(100) == 8,
				"Corner length adapts to box size and caps at eight pixels");
		require(EspHud.cornerLength(100, 4) == 4, "Custom maximum corner length");
		require(EspHud.cornerLength(100, 32) == 32, "Large custom corner length");
		require(EspHud.cornerLength(4, 32) == 2, "Custom corner length still adapts to small boxes");
		require(EspHud.cornerLength(100, 0) == 1, "Clamp custom corner length minimum");
		require(EspHud.cornerLength(100, 99) == 32, "Clamp custom corner length maximum");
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

	private record TestTarget(double distanceSq, double centerScore) {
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

	private static long pixel(int x, int y) {
		return (long) x << 32 | y & 0xFFFFFFFFL;
	}

	private static void expectInvalidFillOpacity(int opacity) {
		boolean rejected = false;
		try {
			EspHud.fillColor(0xFF123ABC, opacity);
		} catch (IllegalArgumentException exception) {
			rejected = true;
		}
		require(rejected, "Reject invalid fill opacity " + opacity);
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
