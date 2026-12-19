package de.noahtheis13.shaderzen.client.rust;

public final class NativeCheatStateSmoke {
	private NativeCheatStateSmoke() {
	}

	public static void main(String[] args) {
		try (NativeCheatState state = new NativeCheatState()) {
			require(state.flags() == 0, "Initial flags");
			require(NativeCheatState.SPEED_LEVEL_COUNT == 4, "Speed level count");
			require(NativeCheatState.REAPPLY_INTERVAL == 5, "Reapply interval");
			require(NativeCheatState.NIGHT_VISION_DURATION == 240, "Night vision duration");
			require(Float.compare(state.speedMultiplier(), 2.5F) == 0, "Default speed multiplier");
			require(state.setSpeedLevel(2) == 2, "Set speed level");
			require(Float.compare(state.speedMultiplier(), 5.0F) == 0, "Updated speed multiplier");
			require(state.setSpeedLevel(99) == 3, "Clamp high speed level");
			require(Float.compare(state.speedMultiplier(), 10.0F) == 0, "Maximum speed multiplier");
			require(state.setSpeedLevel(-1) == 0, "Clamp low speed level");
			require(Float.compare(state.speedMultiplier(), 1.5F) == 0, "Minimum speed multiplier");
			require(state.setSpeedLevel(1) == 1, "Restore default speed level");

			require(state.toggleNoclip(false, true, false), "Enable noclip");
			require(state.noclipSnapshot() != null, "Noclip snapshot present");
			require(!state.noclipSnapshot().noPhysics(), "Noclip physics snapshot");
			require(state.noclipSnapshot().mayfly(), "Noclip mayfly snapshot");
			require(!state.noclipSnapshot().flying(), "Noclip flying snapshot");
			require(!state.toggleNoclip(true, true, true), "Disable noclip");
			require(state.noclipSnapshot() == null, "Noclip snapshot cleared");
			require(state.toggleXray(), "Enable XRay");
			require(!state.toggleXray(), "Disable XRay");

			require(state.toggleFly(false, false), "Enable fly");
			require(state.toggleSpeed(0.1F, 0.05F), "Enable speed");
			require(state.toggleFullbright(), "Enable fullbright");
			require(state.toggleNoclip(false, false, false), "Enable noclip for reapply");
			require(state.toggleXray(), "Enable XRay for reset");
			require(state.flySnapshot() != null, "Fly snapshot present");
			require(!state.flySnapshot().mayfly() && !state.flySnapshot().flying(), "Fly snapshot values");
			require(state.speedSnapshot() != null, "Speed snapshot present");
			require(Float.compare(state.speedSnapshot().walkingSpeed(), 0.1F) == 0, "Walking snapshot");
			require(Float.compare(state.speedSnapshot().flyingSpeed(), 0.05F) == 0, "Flying snapshot");
			state.setSpeedLevel(2);

			int actions = 0;
			for (int tick = 0; tick < NativeCheatState.REAPPLY_INTERVAL; tick++) {
				actions = state.tick(false, false, 0.1F, 0.05F, -1);
			}
			int expected = NativeCheatState.REAPPLY_FLY
					| NativeCheatState.REAPPLY_SPEED
					| NativeCheatState.REAPPLY_FULLBRIGHT
					| NativeCheatState.REAPPLY_NOCLIP;
			require((actions & expected) == expected, "Reapply flags");

			require(!state.toggleFly(true, true), "Disable fly");
			require(!state.toggleSpeed(0.25F, 0.125F), "Disable speed");
			require(!state.toggleFullbright(), "Disable fullbright");
			require(!state.toggleNoclip(true, true, true), "Disable noclip after reapply");
			require(!state.toggleXray(), "Disable XRay after reapply");
			require(state.flags() == 0, "Disabled flags");

			state.setSpeedLevel(3);
			state.toggleSpeed(0.1F, 0.05F);
			state.toggleNoclip(false, false, false);
			state.toggleXray();
			state.reset();
			require(state.flags() == 0, "Reset flags");
			require(Float.compare(state.speedMultiplier(), 10.0F) == 0, "Reset preserves speed level");
		}
		System.out.println("JNI smoke test passed.");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
