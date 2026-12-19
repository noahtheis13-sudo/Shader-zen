package de.noahtheis13.shaderzen.client;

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
	private static final float SPEED_MULTIPLIER = 2.5F;
	private static final int NIGHT_VISION_DURATION = 240;
	private static final int REAPPLY_INTERVAL = 20;

	private boolean flyEnabled;
	private boolean speedEnabled;
	private boolean fullbrightEnabled;
	private FlySnapshot flySnapshot;
	private SpeedSnapshot speedSnapshot;
	private MobEffectInstance previousNightVision;
	private UUID trackedPlayerId;
	private IntegratedServer trackedServer;
	private int ticksUntilReapply;

	public void toggleFly(Minecraft minecraft) {
		LocalPlayer player = requireSingleplayerPlayer(minecraft);
		if (player == null) {
			return;
		}
		ensureTracking(minecraft, player);
		flyEnabled = !flyEnabled;

		if (flyEnabled) {
			flySnapshot = new FlySnapshot(player.getAbilities());
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> {
				Abilities abilities = serverPlayer.getAbilities();
				abilities.mayfly = true;
				abilities.flying = true;
				serverPlayer.onUpdateAbilities();
			});
		} else {
			FlySnapshot snapshot = flySnapshot;
			flySnapshot = null;
			if (snapshot != null) {
				runOnServer(trackedServer, trackedPlayerId, serverPlayer -> {
					snapshot.restore(serverPlayer);
					serverPlayer.onUpdateAbilities();
				});
			}
		}

		showStatus(player, "fly", flyEnabled);
		ticksUntilReapply = REAPPLY_INTERVAL;
	}

	public void toggleSpeed(Minecraft minecraft) {
		LocalPlayer player = requireSingleplayerPlayer(minecraft);
		if (player == null) {
			return;
		}
		ensureTracking(minecraft, player);
		speedEnabled = !speedEnabled;

		if (speedEnabled) {
			speedSnapshot = new SpeedSnapshot(player.getAbilities());
			applySpeed();
		} else {
			SpeedSnapshot snapshot = speedSnapshot;
			speedSnapshot = null;
			if (snapshot != null) {
				runOnServer(trackedServer, trackedPlayerId, serverPlayer -> {
					snapshot.restore(serverPlayer);
					serverPlayer.onUpdateAbilities();
				});
			}
		}

		showStatus(player, "speed", speedEnabled);
		ticksUntilReapply = REAPPLY_INTERVAL;
	}

	public void toggleFullbright(Minecraft minecraft) {
		LocalPlayer player = requireSingleplayerPlayer(minecraft);
		if (player == null) {
			return;
		}
		ensureTracking(minecraft, player);
		fullbrightEnabled = !fullbrightEnabled;

		if (fullbrightEnabled) {
			MobEffectInstance current = player.getEffect(MobEffects.NIGHT_VISION);
			previousNightVision = current == null ? null : new MobEffectInstance(current);
			applyNightVision();
		} else {
			MobEffectInstance previous = previousNightVision;
			previousNightVision = null;
			runOnServer(trackedServer, trackedPlayerId,
					serverPlayer -> restoreNightVision(serverPlayer, previous));
		}

		showStatus(player, "fullbright", fullbrightEnabled);
		ticksUntilReapply = REAPPLY_INTERVAL;
	}

	public void tick(Minecraft minecraft) {
		LocalPlayer player = minecraft.player;
		UUID currentPlayerId = player == null ? null : player.getUUID();
		IntegratedServer currentServer = minecraft.getSingleplayerServer();

		if (trackedPlayerId != null
				&& (!Objects.equals(trackedPlayerId, currentPlayerId) || trackedServer != currentServer)) {
			reset();
		}
		if (!isAnyEnabled()) {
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
		if (--ticksUntilReapply > 0) {
			return;
		}
		ticksUntilReapply = REAPPLY_INTERVAL;

		Abilities abilities = player.getAbilities();
		if (flyEnabled && !abilities.mayfly) {
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> {
				serverPlayer.getAbilities().mayfly = true;
				serverPlayer.onUpdateAbilities();
			});
		}
		if (speedEnabled && speedSnapshot != null) {
			float walkingSpeed = speedSnapshot.walkingSpeed() * SPEED_MULTIPLIER;
			float flyingSpeed = speedSnapshot.flyingSpeed() * SPEED_MULTIPLIER;
			if (Float.compare(abilities.getWalkingSpeed(), walkingSpeed) != 0
					|| Float.compare(abilities.getFlyingSpeed(), flyingSpeed) != 0) {
				applySpeed();
			}
		}
		if (fullbrightEnabled) {
			MobEffectInstance nightVision = player.getEffect(MobEffects.NIGHT_VISION);
			if (nightVision == null || nightVision.getDuration() <= REAPPLY_INTERVAL * 2) {
				applyNightVision();
			}
		}
	}

	private void applySpeed() {
		SpeedSnapshot snapshot = speedSnapshot;
		if (snapshot == null) {
			return;
		}
		float walkingSpeed = snapshot.walkingSpeed() * SPEED_MULTIPLIER;
		float flyingSpeed = snapshot.flyingSpeed() * SPEED_MULTIPLIER;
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
		return new MobEffectInstance(MobEffects.NIGHT_VISION, NIGHT_VISION_DURATION, 0, true, false, false);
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
		if (isAnyEnabled()) {
			IntegratedServer server = trackedServer;
			UUID playerId = trackedPlayerId;
			FlySnapshot fly = flySnapshot;
			SpeedSnapshot speed = speedSnapshot;
			MobEffectInstance previous = previousNightVision;
			boolean restoreFullbright = fullbrightEnabled;
			runOnServer(server, playerId, serverPlayer -> {
				if (fly != null) {
					fly.restore(serverPlayer);
				}
				if (speed != null) {
					speed.restore(serverPlayer);
				}
				if (fly != null || speed != null) {
					serverPlayer.onUpdateAbilities();
				}
				if (restoreFullbright) {
					restoreNightVision(serverPlayer, previous);
				}
			});
		}

		flyEnabled = false;
		speedEnabled = false;
		fullbrightEnabled = false;
		flySnapshot = null;
		speedSnapshot = null;
		previousNightVision = null;
		trackedPlayerId = null;
		trackedServer = null;
		ticksUntilReapply = 0;
	}

	private boolean isAnyEnabled() {
		return flyEnabled || speedEnabled || fullbrightEnabled;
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

	private record FlySnapshot(boolean mayfly, boolean flying) {
		private FlySnapshot(Abilities abilities) {
			this(abilities.mayfly, abilities.flying);
		}

		private void restore(ServerPlayer player) {
			Abilities abilities = player.getAbilities();
			abilities.mayfly = mayfly;
			abilities.flying = flying;
		}
	}

	private record SpeedSnapshot(float walkingSpeed, float flyingSpeed) {
		private SpeedSnapshot(Abilities abilities) {
			this(abilities.getWalkingSpeed(), abilities.getFlyingSpeed());
		}

		private void restore(ServerPlayer player) {
			Abilities abilities = player.getAbilities();
			abilities.setWalkingSpeed(walkingSpeed);
			abilities.setFlyingSpeed(flyingSpeed);
		}
	}
}
