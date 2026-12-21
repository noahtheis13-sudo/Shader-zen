package de.noahtheis13.shaderzen.client;

import de.noahtheis13.shaderzen.client.rust.NativeCheatState;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class FreecamState {
	private static final float DEFAULT_TURN_SCALE = 0.15F;
	private static boolean enabled;
	private static Vec3 previousPosition = Vec3.ZERO;
	private static Vec3 position = Vec3.ZERO;
	private static float previousYaw;
	private static float previousPitch;
	private static float yaw;
	private static float pitch;
	private static LocalPlayer player;
	private static ClientLevel level;
	private static CameraType previousCameraType;
	private static boolean showPlayer = true;
	private static float turnScale = DEFAULT_TURN_SCALE;

	private FreecamState() {
	}

	public static boolean enabled() {
		return enabled;
	}

	public static boolean isActive() {
		Minecraft minecraft = Minecraft.getInstance();
		return enabled && minecraft != null && player == minecraft.player && level == minecraft.level;
	}

	public static boolean showPlayer() {
		return showPlayer;
	}

	static float turnScale() {
		return turnScale;
	}

	public static Vec3 cameraPosition(float partialTicks) {
		return previousPosition.lerp(position, unitInterval(partialTicks));
	}

	public static float cameraYaw(float partialTicks) {
		return FreecamMath.lerpAngle(previousYaw, yaw, unitInterval(partialTicks));
	}

	public static float cameraPitch(float partialTicks) {
		return Mth.lerp(unitInterval(partialTicks), previousPitch, pitch);
	}

	public static void configure(CheatConfig config) {
		showPlayer = config.freecamShowPlayer();
		turnScale = config.freecamTurnSensitivity();
	}

	public static void setEnabled(Minecraft minecraft, CheatConfig config, boolean newEnabled) {
		if (newEnabled) {
			enable(minecraft, config);
		} else {
			disable(minecraft);
		}
	}

	public static void reset(Minecraft minecraft) {
		disable(minecraft);
	}

	public static boolean resetCamera(Minecraft minecraft) {
		if (!isActive() || minecraft == null || minecraft.player == null) {
			return false;
		}
		snapCamera(minecraft.player);
		return true;
	}

	public static void tick(Minecraft minecraft, CheatConfig config, long flags) {
		if ((flags & NativeCheatState.FREECAM_ENABLED) == 0) {
			disable(minecraft);
			return;
		}
		if (minecraft == null || minecraft.player == null || minecraft.level == null) {
			disable(minecraft);
			return;
		}
		if (!enabled || player != minecraft.player || level != minecraft.level) {
			enable(minecraft, config);
		}
		if (!isActive()) {
			return;
		}
		configure(config);
		previousPosition = position;
		previousYaw = yaw;
		previousPitch = pitch;
		if (minecraft.gui.screen() != null || !minecraft.player.isAlive()) {
			return;
		}
		Options options = minecraft.options;
		double forward = impulse(options.keyUp.isDown(), options.keyDown.isDown());
		double left = impulse(options.keyLeft.isDown(), options.keyRight.isDown());
		double vertical = impulse(options.keyJump.isDown(), options.keyShift.isDown());
		double speed = config.freecamSpeed() / 20.0;
		if (options.keySprint.isDown()) {
			speed *= config.freecamSprintMultiplier();
		}
		position = FreecamMath.move(position, yaw, pitch, forward, left, vertical, speed);
		position = FreecamMath.clampToRange(position, minecraft.player.getEyePosition(), config.freecamDistance());
	}

	public static boolean turn(LocalPlayer localPlayer, double yawDelta, double pitchDelta) {
		if (!isActive() || player != localPlayer) {
			return false;
		}
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.gui == null || minecraft.gui.screen() == null) {
			yaw = FreecamMath.wrapYaw(yaw + (float) (yawDelta * turnScale));
			pitch = FreecamMath.clampPitch(pitch + (float) (pitchDelta * turnScale));
		}
		return true;
	}

	public static boolean suppressInput() {
		return isActive();
	}

	private static void enable(Minecraft minecraft, CheatConfig config) {
		if (minecraft == null || minecraft.player == null || minecraft.level == null) {
			return;
		}
		if (enabled && player == minecraft.player && level == minecraft.level) {
			configure(config);
			return;
		}
		restoreCameraType(minecraft);
		player = minecraft.player;
		level = minecraft.level;
		snapCamera(player);
		showPlayer = config.freecamShowPlayer();
		turnScale = config.freecamTurnSensitivity();
		previousCameraType = minecraft.options.getCameraType();
		minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK);
		enabled = true;
	}

	private static void disable(Minecraft minecraft) {
		restoreCameraType(minecraft);
		enabled = false;
		player = null;
		level = null;
		previousPosition = Vec3.ZERO;
		position = Vec3.ZERO;
		previousYaw = 0.0F;
		previousPitch = 0.0F;
		yaw = 0.0F;
		pitch = 0.0F;
		showPlayer = true;
		turnScale = DEFAULT_TURN_SCALE;
	}

	private static void snapCamera(LocalPlayer localPlayer) {
		previousPosition = localPlayer.getEyePosition();
		position = previousPosition;
		previousYaw = localPlayer.getYRot();
		previousPitch = localPlayer.getXRot();
		yaw = previousYaw;
		pitch = previousPitch;
	}

	private static float unitInterval(float partialTicks) {
		return Float.isFinite(partialTicks) ? Mth.clamp(partialTicks, 0.0F, 1.0F) : 1.0F;
	}

	private static void restoreCameraType(Minecraft minecraft) {
		if (previousCameraType != null && minecraft != null && minecraft.options != null) {
			minecraft.options.setCameraType(previousCameraType);
		}
		previousCameraType = null;
	}

	private static double impulse(boolean positive, boolean negative) {
		return positive == negative ? 0.0 : positive ? 1.0 : -1.0;
	}
}
