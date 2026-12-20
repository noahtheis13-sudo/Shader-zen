package de.noahtheis13.shaderzen.client.esp;

import java.util.Set;
import net.minecraft.resources.Identifier;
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
		require(!EspMath.isWithinRange(25.01, 5.0), "Reject target outside range");
		require(!EspMath.isWithinRange(Double.NaN, 5.0), "Reject non-finite target distance");
		require(!EspMath.isWithinRange(1.0, Double.NaN), "Reject non-finite range");
		require(EspHud.shouldScan(Long.MIN_VALUE, 0, 0, 0, false), "Scan on first frame");
		require(EspHud.shouldScan(100, 100, 0, 0, true), "Scan after level change");
		require(EspHud.shouldScan(100, 100, 0, 1, false), "Scan after config change");
		require(EspHud.shouldScan(100, 99, 0, 0, false), "Scan after game-time rollback");
		require(!EspHud.shouldScan(100, 109, 0, 0, false), "Keep block cache inside scan interval");
		require(EspHud.shouldScan(100, 110, 0, 0, false), "Scan at interval boundary");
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
