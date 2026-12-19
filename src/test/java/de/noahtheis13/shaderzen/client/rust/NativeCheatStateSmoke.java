package de.noahtheis13.shaderzen.client.rust;

public final class NativeCheatStateSmoke {
	private NativeCheatStateSmoke() {
	}

	public static void main(String[] args) {
		try (NativeCheatState state = new NativeCheatState()) {
			require(state.flags() == 0, "Initial flags");
			require(Float.compare(NativeCheatState.SPEED_MULTIPLIER, 2.5F) == 0, "Speed multiplier");
			require(NativeCheatState.NIGHT_VISION_DURATION == 240, "Night vision duration");

			require(state.toggleFly(false, false), "Enable fly");
			require(state.toggleSpeed(0.1F, 0.05F), "Enable speed");
			require(state.toggleFullbright(), "Enable fullbright");
			require(state.flySnapshot() != null, "Fly snapshot present");
			require(!state.flySnapshot().mayfly() && !state.flySnapshot().flying(), "Fly snapshot values");
			require(state.speedSnapshot() != null, "Speed snapshot present");
			require(Float.compare(state.speedSnapshot().walkingSpeed(), 0.1F) == 0, "Walking snapshot");
			require(Float.compare(state.speedSnapshot().flyingSpeed(), 0.05F) == 0, "Flying snapshot");

			int actions = 0;
			for (int tick = 0; tick < 20; tick++) {
				actions = state.tick(false, 0.1F, 0.05F, -1);
			}
			int expected = NativeCheatState.REAPPLY_FLY
					| NativeCheatState.REAPPLY_SPEED
					| NativeCheatState.REAPPLY_FULLBRIGHT;
			require((actions & expected) == expected, "Reapply flags");

			require(!state.toggleFly(true, true), "Disable fly");
			require(!state.toggleSpeed(0.25F, 0.125F), "Disable speed");
			require(!state.toggleFullbright(), "Disable fullbright");
			require(state.flags() == 0, "Disabled flags");

			state.toggleSpeed(0.1F, 0.05F);
			state.reset();
			require(state.flags() == 0, "Reset flags");
		}
		System.out.println("JNI smoke test passed.");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
