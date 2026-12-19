package de.noahtheis13.shaderzen.client;

import de.noahtheis13.shaderzen.client.rust.NativeCheatState;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Abilities;

public final class CheatController {
	private static final int ENABLED_FEATURES = NativeCheatState.FLY_ENABLED
			| NativeCheatState.SPEED_ENABLED
			| NativeCheatState.FULLBRIGHT_ENABLED;

	private final NativeCheatState nativeState = new NativeCheatState();
	private MobEffectInstance previousNightVision;
	private UUID trackedPlayerId;
	private IntegratedServer trackedServer;
	private boolean closed;

	public void toggleFly(Minecraft minecraft) {
		LocalPlayer player = requireSingleplayerPlayer(minecraft);
		if (player == null) {
			return;
		}
		ensureTracking(minecraft, player);
		NativeCheatState.FlySnapshot snapshot = nativeState.flySnapshot();
		Abilities abilities = player.getAbilities();
		boolean enabled = nativeState.toggleFly(abilities.mayfly, abilities.flying);

		if (enabled) {
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> {
				Abilities serverAbilities = serverPlayer.getAbilities();
				serverAbilities.mayfly = true;
				serverAbilities.flying = true;
				serverPlayer.onUpdateAbilities();
			});
		} else if (snapshot != null) {
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> {
				restoreFly(serverPlayer, snapshot);
				serverPlayer.onUpdateAbilities();
			});
		}

		showStatus(player, "fly", enabled);
	}

	public void toggleSpeed(Minecraft minecraft) {
		LocalPlayer player = requireSingleplayerPlayer(minecraft);
		if (player == null) {
			return;
		}
		ensureTracking(minecraft, player);
		NativeCheatState.SpeedSnapshot snapshot = nativeState.speedSnapshot();
		Abilities abilities = player.getAbilities();
		boolean enabled = nativeState.toggleSpeed(abilities.getWalkingSpeed(), abilities.getFlyingSpeed());

		if (enabled) {
			applySpeed();
		} else if (snapshot != null) {
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> {
				restoreSpeed(serverPlayer, snapshot);
				serverPlayer.onUpdateAbilities();
			});
		}

		showStatus(player, "speed", enabled);
	}

	public void toggleFullbright(Minecraft minecraft) {
		LocalPlayer player = requireSingleplayerPlayer(minecraft);
		if (player == null) {
			return;
		}
		ensureTracking(minecraft, player);
		boolean enabled = nativeState.toggleFullbright();

		if (enabled) {
			MobEffectInstance current = player.getEffect(MobEffects.NIGHT_VISION);
			previousNightVision = current == null ? null : new MobEffectInstance(current);
			applyNightVision();
		} else {
			MobEffectInstance previous = previousNightVision;
			previousNightVision = null;
			runOnServer(trackedServer, trackedPlayerId,
					serverPlayer -> restoreNightVision(serverPlayer, previous));
		}

		showStatus(player, "fullbright", enabled);
	}

	public void tick(Minecraft minecraft) {
		if (closed) {
			return;
		}
		LocalPlayer player = minecraft.player;
		UUID currentPlayerId = player == null ? null : player.getUUID();
		IntegratedServer currentServer = minecraft.getSingleplayerServer();

		if (trackedPlayerId != null
				&& (!Objects.equals(trackedPlayerId, currentPlayerId) || trackedServer != currentServer)) {
			reset();
		}
		if ((nativeState.flags() & ENABLED_FEATURES) == 0) {
			return;
		}
		if (player == null || currentServer == null || !minecraft.hasSingleplayerServer()) {
			reset();
			return;
		}
		if (trackedPlayerId == null) {
			trackedPlayerId = currentPlayerId;
			trackedServer = currentServer;
		}

		Abilities abilities = player.getAbilities();
		MobEffectInstance nightVision = player.getEffect(MobEffects.NIGHT_VISION);
		int nightVisionDuration = nightVision == null ? -1 : nightVision.getDuration();
		int actions = nativeState.tick(
				abilities.mayfly,
				abilities.getWalkingSpeed(),
				abilities.getFlyingSpeed(),
				nightVisionDuration
		);

		if ((actions & NativeCheatState.REAPPLY_FLY) != 0) {
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> {
				Abilities serverAbilities = serverPlayer.getAbilities();
				serverAbilities.mayfly = true;
				serverAbilities.flying = true;
				serverPlayer.onUpdateAbilities();
			});
		}
		if ((actions & NativeCheatState.REAPPLY_SPEED) != 0) {
			applySpeed();
		}
		if ((actions & NativeCheatState.REAPPLY_FULLBRIGHT) != 0) {
			applyNightVision();
		}
	}

	public void close() {
		if (closed) {
			return;
		}
		reset();
		closed = true;
		nativeState.close();
	}

	private void applySpeed() {
		NativeCheatState.SpeedSnapshot snapshot = nativeState.speedSnapshot();
		if (snapshot == null) {
			return;
		}
		float walkingSpeed = snapshot.walkingSpeed() * NativeCheatState.SPEED_MULTIPLIER;
		float flyingSpeed = snapshot.flyingSpeed() * NativeCheatState.SPEED_MULTIPLIER;
		runOnServer(trackedServer, trackedPlayerId, serverPlayer -> {
			Abilities abilities = serverPlayer.getAbilities();
			abilities.setWalkingSpeed(walkingSpeed);
			abilities.setFlyingSpeed(flyingSpeed);
			serverPlayer.onUpdateAbilities();
		});
	}

	private void applyNightVision() {
		runOnServer(trackedServer, trackedPlayerId,
				serverPlayer -> serverPlayer.forceAddEffect(createNightVision(), serverPlayer));
	}

	private static MobEffectInstance createNightVision() {
		return new MobEffectInstance(
				MobEffects.NIGHT_VISION,
				NativeCheatState.NIGHT_VISION_DURATION,
				0,
				true,
				false,
				false
		);
	}

	private static void restoreFly(ServerPlayer player, NativeCheatState.FlySnapshot snapshot) {
		Abilities abilities = player.getAbilities();
		abilities.mayfly = snapshot.mayfly();
		abilities.flying = snapshot.flying();
	}

	private static void restoreSpeed(ServerPlayer player, NativeCheatState.SpeedSnapshot snapshot) {
		Abilities abilities = player.getAbilities();
		abilities.setWalkingSpeed(snapshot.walkingSpeed());
		abilities.setFlyingSpeed(snapshot.flyingSpeed());
	}

	private static void restoreNightVision(ServerPlayer player, MobEffectInstance previous) {
		player.removeEffect(MobEffects.NIGHT_VISION);
		if (previous != null) {
			player.forceAddEffect(new MobEffectInstance(previous), player);
		}
	}

	private LocalPlayer requireSingleplayerPlayer(Minecraft minecraft) {
		LocalPlayer player = minecraft.player;
		if (player == null) {
			return null;
		}
		if (!minecraft.hasSingleplayerServer() || minecraft.getSingleplayerServer() == null) {
			player.sendOverlayMessage(Component.translatable("message.shaderzen.singleplayer_only"));
			return null;
		}
		return player;
	}

	private void ensureTracking(Minecraft minecraft, LocalPlayer player) {
		UUID playerId = player.getUUID();
		IntegratedServer server = minecraft.getSingleplayerServer();
		if (trackedPlayerId != null && (!trackedPlayerId.equals(playerId) || trackedServer != server)) {
			reset();
		}
		if (trackedPlayerId == null) {
			trackedPlayerId = playerId;
			trackedServer = server;
		}
	}

	private void reset() {
		if (closed) {
			return;
		}
		int flags = nativeState.flags();
		NativeCheatState.FlySnapshot fly = nativeState.flySnapshot();
		NativeCheatState.SpeedSnapshot speed = nativeState.speedSnapshot();
		MobEffectInstance previous = previousNightVision;
		boolean restoreFullbright = (flags & NativeCheatState.FULLBRIGHT_ENABLED) != 0;
		IntegratedServer server = trackedServer;
		UUID playerId = trackedPlayerId;

		nativeState.reset();
		previousNightVision = null;
		trackedPlayerId = null;
		trackedServer = null;

		if ((flags & ENABLED_FEATURES) == 0) {
			return;
		}
		runOnServer(server, playerId, serverPlayer -> {
			if (fly != null) {
				restoreFly(serverPlayer, fly);
			}
			if (speed != null) {
				restoreSpeed(serverPlayer, speed);
			}
			if (fly != null || speed != null) {
				serverPlayer.onUpdateAbilities();
			}
			if (restoreFullbright) {
				restoreNightVision(serverPlayer, previous);
			}
		});
	}

	private static void runOnServer(IntegratedServer server, UUID playerId, Consumer<ServerPlayer> action) {
		if (server == null || playerId == null || !server.isRunning()) {
			return;
		}
		server.execute(() -> {
			ServerPlayer player = server.getPlayerList().getPlayer(playerId);
			if (player != null) {
				action.accept(player);
			}
		});
	}

	private static void showStatus(LocalPlayer player, String feature, boolean enabled) {
		String state = enabled ? "enabled" : "disabled";
		player.sendOverlayMessage(Component.translatable("message.shaderzen." + feature + "." + state));
	}
}
