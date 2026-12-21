package de.noahtheis13.shaderzen.client;

public final class MasterToggleStateSmoke {
	private MasterToggleStateSmoke() {
	}

	public static void main(String[] args) {
		MasterToggleState state = new MasterToggleState();
		require(!state.hasSavedFlags(), "Empty initial state");
		require(state.restore() == null, "Empty initial restore");

		long first = 1L | 32768L << 32;
		state.save(first);
		require(state.hasSavedFlags(), "Saved state is present");
		require(state.restore() == first, "Restore exact saved flags");
		require(!state.hasSavedFlags(), "Restore clears saved state");
		require(state.restore() == null, "Restore is one-shot");

		long second = 64L << 32 | 4096L;
		state.save(first);
		state.save(second);
		require(state.restore() == second, "Latest selection replaces previous selection");

		state.save(first);
		state.clear();
		require(!state.hasSavedFlags(), "Clear removes saved state");
		require(state.restore() == null, "Clear removes saved selection");
		System.out.println("Master toggle smoke test passed.");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
