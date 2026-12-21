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
	public static final int AUTO_CLICK_ENABLED = 4096;
	public static final int AUTO_CLICK_ACTION = 8192;
	public static final int REACH_ENABLED = 16384;
	public static final int REACH_SNAPSHOT = 32768;
	public static final int REAPPLY_REACH = 65536;
	public static final int NO_FALL_ENABLED = 131072;
	public static final int NO_FALL_SNAPSHOT = 262144;
	public static final int REAPPLY_NO_FALL = 524288;
	public static final int FAST_BREAK_ENABLED = 1048576;
	public static final int FAST_BREAK_SNAPSHOT = 2097152;
	public static final int REAPPLY_FAST_BREAK = 4194304;
	public static final int AUTO_SPRINT_ENABLED = 8388608;
	public static final int HIGH_JUMP_ENABLED = 16777216;
	public static final int HIGH_JUMP_SNAPSHOT = 33554432;
	public static final int REAPPLY_HIGH_JUMP = 67108864;
	public static final int STEP_ENABLED = 134217728;
	public static final int STEP_SNAPSHOT = 268435456;
	public static final int REAPPLY_STEP = 536870912;
	public static final long FAKE_LAG_ENABLED = 1L << 32;
	public static final long ENTITY_ESP_ENABLED = 2L << 32;
	public static final long BLOCK_ESP_ENABLED = 4L << 32;
	public static final long AUTO_CRIT_ENABLED = 8L << 32;
	public static final long AUTO_BREACH_SWAP_ENABLED = 16L << 32;
	public static final long AUTO_MACE_ENABLED = 32L << 32;
	public static final long AUTO_EAT_ENABLED = 64L << 32;
	public static final long AUTO_TOTEM_ENABLED = 128L << 32;
	public static final long INV_MOVE_ENABLED = 256L << 32;
	public static final long HITBOX_SIZE_ENABLED = 512L << 32;
	public static final long AUTO_ATTACK_ENABLED = 1024L << 32;
	public static final long AUTO_CRAFT_ENABLED = 2048L << 32;
	public static final long AUTO_STUN_SLAM_ENABLED = 4096L << 32;
	public static final long AIM_ASSIST_ENABLED = 8192L << 32;
	public static final long ANTI_HUNGER_ENABLED = 16384L << 32;
	public static final long NO_FOG_ENABLED = 32768L << 32;
	public static final long AUTO_RESPAWN_ENABLED = 65536L << 32;
	public static final long ANTI_AFK_ENABLED = 131072L << 32;
	public static final long AUTO_GAP_ENABLED = 262144L << 32;
	public static final long FREECAM_ENABLED = 524288L << 32;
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

	public long flags() {
		long handle = requireHandle();
		return Integer.toUnsignedLong(nativeFlags(handle)) | nativeExtendedFlags(handle);
	}

	public boolean toggleFly(boolean mayfly, boolean flying) {
		return nativeToggleFly(requireHandle(), mayfly, flying);
	}

	public boolean toggleSpeed(float movementSpeed, float flyingSpeed) {
		return nativeToggleSpeed(requireHandle(), movementSpeed, flyingSpeed);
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

	public boolean toggleAutoClick() {
		return nativeToggleAutoClick(requireHandle());
	}

	public int setAutoClickCps(int cps) {
		return nativeSetAutoClickCps(requireHandle(), cps);
	}

	public boolean toggleReach(float blockRange, float entityRange) {
		return nativeToggleReach(requireHandle(), blockRange, entityRange);
	}

	public boolean toggleNoFall(float fallDamageMultiplier) {
		return nativeToggleNoFall(requireHandle(), fallDamageMultiplier);
	}

	public boolean toggleFastBreak(float blockBreakSpeed) {
		return nativeToggleFastBreak(requireHandle(), blockBreakSpeed);
	}

	public boolean toggleAutoSprint() {
		return nativeToggleAutoSprint(requireHandle());
	}

	public boolean toggleHighJump(float jumpStrength) {
		return nativeToggleHighJump(requireHandle(), jumpStrength);
	}

	public boolean toggleStep(float stepHeight) {
		return nativeToggleStep(requireHandle(), stepHeight);
	}

	public boolean toggleFakeLag() {
		return nativeToggleFakeLag(requireHandle());
	}

	public boolean toggleEntityEsp() {
		return nativeToggleEntityEsp(requireHandle());
	}

	public boolean toggleBlockEsp() {
		return nativeToggleBlockEsp(requireHandle());
	}

	public boolean toggleAutoCrit() {
		return nativeToggleAutoCrit(requireHandle());
	}

	public boolean toggleAutoBreachSwap() {
		return nativeToggleAutoBreachSwap(requireHandle());
	}

	public boolean toggleAutoMace() {
		return nativeToggleAutoMace(requireHandle());
	}

	public boolean toggleAutoEat() {
		return nativeToggleAutoEat(requireHandle());
	}

	public boolean toggleAutoTotem() {
		return nativeToggleAutoTotem(requireHandle());
	}

	public boolean toggleInvMove() {
		return nativeToggleInvMove(requireHandle());
	}

	public boolean toggleHitboxSize() {
		return nativeToggleHitboxSize(requireHandle());
	}

	public boolean toggleAutoAttack() {
		return nativeToggleAutoAttack(requireHandle());
	}

	public boolean toggleAutoCraft() {
		return nativeToggleAutoCraft(requireHandle());
	}

	public boolean toggleAutoStunSlam() {
		return nativeToggleAutoStunSlam(requireHandle());
	}

	public boolean toggleAimAssist() {
		return nativeToggleAimAssist(requireHandle());
	}

	public boolean toggleAntiHunger() {
		return nativeToggleAntiHunger(requireHandle());
	}

	public boolean toggleNoFog() {
		return nativeToggleNoFog(requireHandle());
	}

	public boolean toggleAutoRespawn() {
		return nativeToggleAutoRespawn(requireHandle());
	}

	public boolean toggleAntiAfk() {
		return nativeToggleAntiAfk(requireHandle());
	}

	public boolean toggleAutoGap() {
		return nativeToggleAutoGap(requireHandle());
	}

	public boolean toggleFreecam() {
		return nativeToggleFreecam(requireHandle());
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

	public ReachSnapshot reachSnapshot() {
		if ((flags() & REACH_SNAPSHOT) == 0) {
			return null;
		}
		long snapshot = nativeReachSnapshot(requireHandle());
		float blockRange = Float.intBitsToFloat((int) (snapshot >>> 32));
		float entityRange = Float.intBitsToFloat((int) snapshot);
		return new ReachSnapshot(blockRange, entityRange);
	}

	public AttributeSnapshot noFallSnapshot() {
		if ((flags() & NO_FALL_SNAPSHOT) == 0) {
			return null;
		}
		return new AttributeSnapshot(nativeNoFallSnapshot(requireHandle()));
	}

	public AttributeSnapshot fastBreakSnapshot() {
		if ((flags() & FAST_BREAK_SNAPSHOT) == 0) {
			return null;
		}
		return new AttributeSnapshot(nativeFastBreakSnapshot(requireHandle()));
	}

	public AttributeSnapshot highJumpSnapshot() {
		if ((flags() & HIGH_JUMP_SNAPSHOT) == 0) {
			return null;
		}
		return new AttributeSnapshot(nativeHighJumpSnapshot(requireHandle()));
	}

	public AttributeSnapshot stepSnapshot() {
		if ((flags() & STEP_SNAPSHOT) == 0) {
			return null;
		}
		return new AttributeSnapshot(nativeStepSnapshot(requireHandle()));
	}

	public SpeedSnapshot speedSnapshot() {
		if ((flags() & SPEED_SNAPSHOT) == 0) {
			return null;
		}
		long snapshot = nativeSpeedSnapshot(requireHandle());
		float movementSpeed = Float.intBitsToFloat((int) (snapshot >>> 32));
		float flyingSpeed = Float.intBitsToFloat((int) snapshot);
		return new SpeedSnapshot(movementSpeed, flyingSpeed);
	}

	public int tick(
			boolean noPhysics,
			boolean mayfly,
			float movementSpeed,
			float flyingSpeed,
			int nightVisionDuration
	) {
		return tick(noPhysics, mayfly, movementSpeed, flyingSpeed, nightVisionDuration, true);
	}

	public int tick(
			boolean noPhysics,
			boolean mayfly,
			float movementSpeed,
			float flyingSpeed,
			int nightVisionDuration,
			boolean autoClickAllowed
	) {
		return nativeTick(
				requireHandle(),
				noPhysics,
				mayfly,
				movementSpeed,
				flyingSpeed,
				nightVisionDuration,
				autoClickAllowed
		);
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

	private static native long nativeExtendedFlags(long handle);

	private static native boolean nativeToggleFly(long handle, boolean mayfly, boolean flying);

	private static native boolean nativeToggleSpeed(long handle, float movementSpeed, float flyingSpeed);

	private static native boolean nativeToggleFullbright(long handle);

	private static native boolean nativeToggleNoclip(
			long handle,
			boolean noPhysics,
			boolean mayfly,
			boolean flying
	);

	private static native boolean nativeToggleXray(long handle);

	private static native boolean nativeToggleAutoClick(long handle);

	private static native int nativeSetAutoClickCps(long handle, int cps);

	private static native boolean nativeToggleReach(long handle, float blockRange, float entityRange);

	private static native boolean nativeToggleNoFall(long handle, float fallDamageMultiplier);

	private static native boolean nativeToggleFastBreak(long handle, float blockBreakSpeed);

	private static native boolean nativeToggleAutoSprint(long handle);

	private static native boolean nativeToggleHighJump(long handle, float jumpStrength);

	private static native boolean nativeToggleStep(long handle, float stepHeight);

	private static native boolean nativeToggleFakeLag(long handle);

	private static native boolean nativeToggleEntityEsp(long handle);

	private static native boolean nativeToggleBlockEsp(long handle);

	private static native boolean nativeToggleAutoCrit(long handle);

	private static native boolean nativeToggleAutoBreachSwap(long handle);

	private static native boolean nativeToggleAutoMace(long handle);

	private static native boolean nativeToggleAutoEat(long handle);

	private static native boolean nativeToggleAutoTotem(long handle);

	private static native boolean nativeToggleInvMove(long handle);

	private static native boolean nativeToggleHitboxSize(long handle);

	private static native boolean nativeToggleAutoAttack(long handle);

	private static native boolean nativeToggleAutoCraft(long handle);

	private static native boolean nativeToggleAutoStunSlam(long handle);

	private static native boolean nativeToggleAimAssist(long handle);

	private static native boolean nativeToggleAntiHunger(long handle);

	private static native boolean nativeToggleNoFog(long handle);

	private static native boolean nativeToggleAutoRespawn(long handle);

	private static native boolean nativeToggleAntiAfk(long handle);

	private static native boolean nativeToggleAutoGap(long handle);

	private static native boolean nativeToggleFreecam(long handle);

	private static native float nativeSpeedMultiplier(long handle);

	private static native int nativeSetSpeedLevel(long handle, int index);

	private static native int nativeSpeedLevelCount();

	private static native int nativeReapplyInterval();

	private static native int nativeFlySnapshot(long handle);

	private static native int nativeNoclipSnapshot(long handle);

	private static native long nativeReachSnapshot(long handle);

	private static native float nativeNoFallSnapshot(long handle);

	private static native float nativeFastBreakSnapshot(long handle);

	private static native float nativeHighJumpSnapshot(long handle);

	private static native float nativeStepSnapshot(long handle);

	private static native long nativeSpeedSnapshot(long handle);

	private static native int nativeTick(
			long handle,
			boolean noPhysics,
			boolean mayfly,
			float movementSpeed,
			float flyingSpeed,
			int nightVisionDuration,
			boolean autoClickAllowed
	);

	private static native void nativeReset(long handle);

	private static native int nativeNightVisionDuration();

	public record FlySnapshot(boolean mayfly, boolean flying) {
	}

	public record NoclipSnapshot(boolean noPhysics, boolean mayfly, boolean flying) {
	}

	public record ReachSnapshot(float blockRange, float entityRange) {
	}

	public record AttributeSnapshot(float value) {
	}

	public record SpeedSnapshot(float movementSpeed, float flyingSpeed) {
	}
}
