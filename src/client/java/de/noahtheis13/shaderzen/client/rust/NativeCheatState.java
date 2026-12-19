package de.noahtheis13.shaderzen.client.rust;

public final class NativeCheatState implements AutoCloseable {
	static {
		NativeLibraryLoader.load();
	}

	public static final int FLY_ENABLED = 1;
	public static final int SPEED_ENABLED = 2;
	public static final int FULLBRIGHT_ENABLED = 4;
	public static final int FLY_SNAPSHOT = 8;
	public static final int SPEED_SNAPSHOT = 16;
	public static final int REAPPLY_FLY = 32;
	public static final int REAPPLY_SPEED = 64;
	public static final int REAPPLY_FULLBRIGHT = 128;
	public static final int NOCLIP_ENABLED = 256;
	public static final int XRAY_ENABLED = 512;
	public static final int NOCLIP_SNAPSHOT = 1024;
	public static final int REAPPLY_NOCLIP = 2048;
	public static final int SPEED_LEVEL_COUNT = nativeSpeedLevelCount();
	public static final int REAPPLY_INTERVAL = nativeReapplyInterval();
	public static final int NIGHT_VISION_DURATION = nativeNightVisionDuration();

	private long handle;

	public NativeCheatState() {
		handle = nativeCreate();
		if (handle == 0) {
			throw new IllegalStateException("Der native Rust-Zustand konnte nicht erstellt werden.");
		}
	}

	public int flags() {
		return nativeFlags(requireHandle());
	}

	public boolean toggleFly(boolean mayfly, boolean flying) {
		return nativeToggleFly(requireHandle(), mayfly, flying);
	}

	public boolean toggleSpeed(float walkingSpeed, float flyingSpeed) {
		return nativeToggleSpeed(requireHandle(), walkingSpeed, flyingSpeed);
	}

	public boolean toggleFullbright() {
		return nativeToggleFullbright(requireHandle());
	}

	public boolean toggleNoclip(boolean noPhysics, boolean mayfly, boolean flying) {
		return nativeToggleNoclip(requireHandle(), noPhysics, mayfly, flying);
	}

	public boolean toggleXray() {
		return nativeToggleXray(requireHandle());
	}

	public float speedMultiplier() {
		return nativeSpeedMultiplier(requireHandle());
	}

	public int setSpeedLevel(int index) {
		return nativeSetSpeedLevel(requireHandle(), index);
	}

	public FlySnapshot flySnapshot() {
		if ((flags() & FLY_SNAPSHOT) == 0) {
			return null;
		}
		int snapshot = nativeFlySnapshot(requireHandle());
		return new FlySnapshot((snapshot & 1) != 0, (snapshot & 2) != 0);
	}

	public NoclipSnapshot noclipSnapshot() {
		if ((flags() & NOCLIP_SNAPSHOT) == 0) {
			return null;
		}
		int snapshot = nativeNoclipSnapshot(requireHandle());
		return new NoclipSnapshot((snapshot & 1) != 0, (snapshot & 2) != 0, (snapshot & 4) != 0);
	}

	public SpeedSnapshot speedSnapshot() {
		if ((flags() & SPEED_SNAPSHOT) == 0) {
			return null;
		}
		long snapshot = nativeSpeedSnapshot(requireHandle());
		float walkingSpeed = Float.intBitsToFloat((int) (snapshot >>> 32));
		float flyingSpeed = Float.intBitsToFloat((int) snapshot);
		return new SpeedSnapshot(walkingSpeed, flyingSpeed);
	}

	public int tick(
			boolean noPhysics,
			boolean mayfly,
			float walkingSpeed,
			float flyingSpeed,
			int nightVisionDuration
	) {
		return nativeTick(requireHandle(), noPhysics, mayfly, walkingSpeed, flyingSpeed, nightVisionDuration);
	}

	public void reset() {
		nativeReset(requireHandle());
	}

	@Override
	public void close() {
		if (handle != 0) {
			nativeDestroy(handle);
			handle = 0;
		}
	}

	private long requireHandle() {
		if (handle == 0) {
			throw new IllegalStateException("Der native Rust-Zustand ist geschlossen.");
		}
		return handle;
	}

	private static native long nativeCreate();

	private static native void nativeDestroy(long handle);

	private static native int nativeFlags(long handle);

	private static native boolean nativeToggleFly(long handle, boolean mayfly, boolean flying);

	private static native boolean nativeToggleSpeed(long handle, float walkingSpeed, float flyingSpeed);

	private static native boolean nativeToggleFullbright(long handle);

	private static native boolean nativeToggleNoclip(
			long handle,
			boolean noPhysics,
			boolean mayfly,
			boolean flying
	);

	private static native boolean nativeToggleXray(long handle);

	private static native float nativeSpeedMultiplier(long handle);

	private static native int nativeSetSpeedLevel(long handle, int index);

	private static native int nativeSpeedLevelCount();

	private static native int nativeReapplyInterval();

	private static native int nativeFlySnapshot(long handle);

	private static native int nativeNoclipSnapshot(long handle);

	private static native long nativeSpeedSnapshot(long handle);

	private static native int nativeTick(
			long handle,
			boolean noPhysics,
			boolean mayfly,
			float walkingSpeed,
			float flyingSpeed,
			int nightVisionDuration
	);

	private static native void nativeReset(long handle);

	private static native int nativeNightVisionDuration();

	public record FlySnapshot(boolean mayfly, boolean flying) {
	}

	public record NoclipSnapshot(boolean noPhysics, boolean mayfly, boolean flying) {
	}

	public record SpeedSnapshot(float walkingSpeed, float flyingSpeed) {
	}
}
