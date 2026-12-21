package de.noahtheis13.shaderzen.client;

import de.noahtheis13.shaderzen.client.fakelag.FakeLagState;
import de.noahtheis13.shaderzen.client.mixin.MinecraftInvoker;
import de.noahtheis13.shaderzen.client.rust.NativeCheatState;
import de.noahtheis13.shaderzen.client.xray.XrayState;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;

public final class CheatController {
	public static final long ENABLED_FEATURES = NativeCheatState.FLY_ENABLED
			| NativeCheatState.SPEED_ENABLED
			| NativeCheatState.FULLBRIGHT_ENABLED
			| NativeCheatState.NOCLIP_ENABLED
			| NativeCheatState.XRAY_ENABLED
			| NativeCheatState.AUTO_CLICK_ENABLED
			| NativeCheatState.REACH_ENABLED
			| NativeCheatState.NO_FALL_ENABLED
			| NativeCheatState.FAST_BREAK_ENABLED
			| NativeCheatState.AUTO_SPRINT_ENABLED
			| NativeCheatState.HIGH_JUMP_ENABLED
			| NativeCheatState.STEP_ENABLED
			| NativeCheatState.FAKE_LAG_ENABLED
			| NativeCheatState.ENTITY_ESP_ENABLED
			| NativeCheatState.BLOCK_ESP_ENABLED
			| NativeCheatState.AUTO_CRIT_ENABLED
			| NativeCheatState.AUTO_BREACH_SWAP_ENABLED
			| NativeCheatState.AUTO_MACE_ENABLED
			| NativeCheatState.AUTO_EAT_ENABLED
			| NativeCheatState.AUTO_TOTEM_ENABLED
			| NativeCheatState.INV_MOVE_ENABLED
			| NativeCheatState.HITBOX_SIZE_ENABLED
			| NativeCheatState.AUTO_ATTACK_ENABLED
			| NativeCheatState.AUTO_CRAFT_ENABLED
			| NativeCheatState.AUTO_STUN_SLAM_ENABLED
			| NativeCheatState.AIM_ASSIST_ENABLED
			| NativeCheatState.ANTI_HUNGER_ENABLED
			| NativeCheatState.NO_FOG_ENABLED
			| NativeCheatState.AUTO_RESPAWN_ENABLED
			| NativeCheatState.ANTI_AFK_ENABLED
			| NativeCheatState.AUTO_GAP_ENABLED
			| NativeCheatState.FREECAM_ENABLED;

	private final CheatConfig config;
	private final NativeCheatState nativeState = new NativeCheatState();
	private final ServerAutomation automation;
	private final MasterToggleState masterToggle = new MasterToggleState();
	private final ClientActivityState clientActivity = new ClientActivityState();
	private UUID masterPlayerId;
	private IntegratedServer masterServer;
	private ClientPacketListener masterConnection;
	private LocalPlayer masterClientPlayer;
	private boolean suppressStatusMessages;
	private MobEffectInstance previousNightVision;
	private boolean previousAttackKeyDown;
	private boolean previousSprintKeyDown;
	private UUID trackedPlayerId;
	private IntegratedServer trackedServer;
	private ClientPacketListener trackedConnection;
	private LocalPlayer trackedClientPlayer;
	private boolean closed;

	public CheatController(CheatConfig config) {
		this.config = config;
		this.automation = new ServerAutomation(config);
		nativeState.setSpeedLevel(config.speedLevelIndex());
		nativeState.setAutoClickCps(config.autoClickCps());
		AutoCritState.setEnabled(false);
		FakeLagState.setDelayTicks(config.fakeLagTicks());
		FakeLagState.reset();
		XrayState.configure(false, config.xrayBlockIds());
		HitboxState.configure(false, config.hitboxHeightScale(), config.hitboxWidthScale());
		FreecamState.reset(Minecraft.getInstance());
	}

	public void toggleFly(Minecraft minecraft) {
		LocalPlayer player = requireSingleplayerPlayer(minecraft);
		if (player == null) {
			return;
		}
		ensureTracking(minecraft, player);
		if ((nativeState.flags() & NativeCheatState.NOCLIP_ENABLED) != 0) {
			toggleNoclip(minecraft);
		}
		NativeCheatState.FlySnapshot snapshot = nativeState.flySnapshot();
		Abilities abilities = player.getAbilities();
		boolean enabled = nativeState.toggleFly(abilities.mayfly, abilities.flying);

		if (enabled) {
			abilities.mayfly = true;
			abilities.flying = true;
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> {
				Abilities serverAbilities = serverPlayer.getAbilities();
				serverAbilities.mayfly = true;
				serverAbilities.flying = true;
				serverPlayer.onUpdateAbilities();
			});
		} else if (snapshot != null) {
			restoreFly(player, snapshot);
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
		boolean enabled = nativeState.toggleSpeed(baseMovementSpeed(player), abilities.getFlyingSpeed());

		if (enabled) {
			applySpeed(player);
			showMessage(player, Component.translatable(
					"message.shaderzen.speed.enabled",
					formatMultiplier(nativeState.speedMultiplier())
			));
		} else {
			if (snapshot != null) {
				restoreSpeed(player, snapshot);
				runOnServer(trackedServer, trackedPlayerId, serverPlayer -> {
					restoreSpeed(serverPlayer, snapshot);
					serverPlayer.onUpdateAbilities();
				});
			}
			showStatus(player, "speed", false);
		}
	}

	public void toggleFullbright(Minecraft minecraft) {
		LocalPlayer player = requireClientPlayer(minecraft);
		if (player == null) {
			return;
		}
		ensureTracking(minecraft, player);
		boolean enabled = nativeState.toggleFullbright();

		if (enabled) {
			MobEffectInstance current = player.getEffect(MobEffects.NIGHT_VISION);
			previousNightVision = current == null ? null : new MobEffectInstance(current);
			if (trackedServer == null) {
				applyClientNightVision(player);
			} else {
				applyNightVision();
			}
		} else {
			MobEffectInstance previous = previousNightVision;
			previousNightVision = null;
			if (trackedServer == null) {
				restoreNightVision(player, previous);
			} else {
				runOnServer(trackedServer, trackedPlayerId,
						serverPlayer -> restoreNightVision(serverPlayer, previous));
			}
		}

		showStatus(player, "fullbright", enabled);
	}

	public void toggleFreecam(Minecraft minecraft) {
		LocalPlayer player = requireClientPlayer(minecraft);
		if (player == null) {
			return;
		}
		ensureTracking(minecraft, player);
		boolean enabled = nativeState.toggleFreecam();
		FreecamState.setEnabled(minecraft, config, enabled);
		showStatus(player, "freecam", enabled);
	}

	public void resetFreecam(Minecraft minecraft) {
		LocalPlayer player = requireClientPlayer(minecraft);
		if (player == null) {
			return;
		}
		if (!FreecamState.resetCamera(minecraft)) {
			showMessage(player, Component.translatable("message.shaderzen.freecam.reset_inactive"));
			return;
		}
		showMessage(player, Component.translatable("message.shaderzen.freecam.reset"));
	}

	public void toggleNoclip(Minecraft minecraft) {
		LocalPlayer player = requireSingleplayerPlayer(minecraft);
		if (player == null) {
			return;
		}
		ensureTracking(minecraft, player);
		if ((nativeState.flags() & NativeCheatState.NOCLIP_ENABLED) == 0
				&& (nativeState.flags() & NativeCheatState.FLY_ENABLED) != 0) {
			toggleFly(minecraft);
		}
		NativeCheatState.NoclipSnapshot snapshot = nativeState.noclipSnapshot();
		Abilities abilities = player.getAbilities();
		boolean enabled = nativeState.toggleNoclip(player.noPhysics, abilities.mayfly, abilities.flying);

		if (enabled) {
			applyNoclip(player);
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> applyNoclip(serverPlayer));
		} else if (snapshot != null) {
			restoreNoclip(player, snapshot);
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> {
				restoreNoclip(serverPlayer, snapshot);
				serverPlayer.onUpdateAbilities();
			});
		}

		showStatus(player, "noclip", enabled);
	}

	public void toggleXray(Minecraft minecraft) {
		LocalPlayer player = requireClientPlayer(minecraft);
		if (player == null) {
			return;
		}
		ensureTracking(minecraft, player);
		boolean enabled = nativeState.toggleXray();
		XrayState.configure(enabled, config.xrayBlockIds());
		refreshChunks(minecraft);
		showStatus(player, "xray", enabled);
	}

	public void toggleReach(Minecraft minecraft) {
		LocalPlayer player = requireSingleplayerPlayer(minecraft);
		if (player == null) {
			return;
		}
		ensureTracking(minecraft, player);
		NativeCheatState.ReachSnapshot snapshot = nativeState.reachSnapshot();
		float blockRange = baseValue(
				player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE),
				(float) Attributes.BLOCK_INTERACTION_RANGE.value().getDefaultValue()
		);
		float entityRange = baseValue(
				player.getAttribute(Attributes.ENTITY_INTERACTION_RANGE),
				(float) Attributes.ENTITY_INTERACTION_RANGE.value().getDefaultValue()
		);
		boolean enabled = nativeState.toggleReach(blockRange, entityRange);

		if (enabled) {
			applyReach(player);
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> applyReach(serverPlayer));
		} else if (snapshot != null) {
			restoreReach(player, snapshot);
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> restoreReach(serverPlayer, snapshot));
		}

		showStatus(player, "reach", enabled);
	}

	public void toggleNoFall(Minecraft minecraft) {
		LocalPlayer player = requireSingleplayerPlayer(minecraft);
		if (player == null) {
			return;
		}
		ensureTracking(minecraft, player);
		NativeCheatState.AttributeSnapshot snapshot = nativeState.noFallSnapshot();
		float fallDamageMultiplier = baseValue(
				player.getAttribute(Attributes.FALL_DAMAGE_MULTIPLIER),
				(float) Attributes.FALL_DAMAGE_MULTIPLIER.value().getDefaultValue()
		);
		boolean enabled = nativeState.toggleNoFall(fallDamageMultiplier);

		if (enabled) {
			applyNoFall(player);
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> applyNoFall(serverPlayer));
		} else if (snapshot != null) {
			restoreNoFall(player, snapshot);
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> restoreNoFall(serverPlayer, snapshot));
		}

		showStatus(player, "no_fall", enabled);
	}

	public void toggleFastBreak(Minecraft minecraft) {
		LocalPlayer player = requireSingleplayerPlayer(minecraft);
		if (player == null) {
			return;
		}
		ensureTracking(minecraft, player);
		NativeCheatState.AttributeSnapshot snapshot = nativeState.fastBreakSnapshot();
		float blockBreakSpeed = baseValue(
				player.getAttribute(Attributes.BLOCK_BREAK_SPEED),
				(float) Attributes.BLOCK_BREAK_SPEED.value().getDefaultValue()
		);
		boolean enabled = nativeState.toggleFastBreak(blockBreakSpeed);

		if (enabled) {
			applyFastBreak(player);
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> applyFastBreak(serverPlayer));
		} else if (snapshot != null) {
			restoreFastBreak(player, snapshot);
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> restoreFastBreak(serverPlayer, snapshot));
		}

		if (enabled) {
			showMessage(player, Component.translatable(
					"message.shaderzen.fast_break.enabled",
					formatMultiplier(config.fastBreakMultiplier())
			));
		} else {
			showStatus(player, "fast_break", false);
		}
	}

	public void toggleAutoSprint(Minecraft minecraft) {
		LocalPlayer player = requireSingleplayerPlayer(minecraft);
		if (player == null) {
			return;
		}
		ensureTracking(minecraft, player);
		if ((nativeState.flags() & NativeCheatState.AUTO_SPRINT_ENABLED) == 0) {
			previousSprintKeyDown = minecraft.options.keySprint.isDown();
		}
		boolean enabled = nativeState.toggleAutoSprint();
		if (enabled) {
			minecraft.options.keySprint.setDown(true);
		} else {
			minecraft.options.keySprint.setDown(previousSprintKeyDown);
		}
		showStatus(player, "auto_sprint", enabled);
	}

	public void toggleHighJump(Minecraft minecraft) {
		LocalPlayer player = requireSingleplayerPlayer(minecraft);
		if (player == null) {
			return;
		}
		ensureTracking(minecraft, player);
		NativeCheatState.AttributeSnapshot snapshot = nativeState.highJumpSnapshot();
		float jumpStrength = baseValue(
				player.getAttribute(Attributes.JUMP_STRENGTH),
				(float) Attributes.JUMP_STRENGTH.value().getDefaultValue()
		);
		boolean enabled = nativeState.toggleHighJump(jumpStrength);

		if (enabled) {
			applyHighJump(player);
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> applyHighJump(serverPlayer));
		} else if (snapshot != null) {
			restoreHighJump(player, snapshot);
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> restoreHighJump(serverPlayer, snapshot));
		}

		if (enabled) {
			showMessage(player, Component.translatable(
					"message.shaderzen.high_jump.enabled",
					String.format(Locale.ROOT, "%.2f", config.highJumpMultiplier())
			));
		} else {
			showStatus(player, "high_jump", false);
		}
	}

	public void toggleStep(Minecraft minecraft) {
		LocalPlayer player = requireSingleplayerPlayer(minecraft);
		if (player == null) {
			return;
		}
		ensureTracking(minecraft, player);
		NativeCheatState.AttributeSnapshot snapshot = nativeState.stepSnapshot();
		float stepHeight = baseValue(
				player.getAttribute(Attributes.STEP_HEIGHT),
				(float) Attributes.STEP_HEIGHT.value().getDefaultValue()
		);
		boolean enabled = nativeState.toggleStep(stepHeight);

		if (enabled) {
			applyStep(player);
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> applyStep(serverPlayer));
		} else if (snapshot != null) {
			restoreStep(player, snapshot);
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> restoreStep(serverPlayer, snapshot));
		}

		if (enabled) {
			showMessage(player, Component.translatable(
					"message.shaderzen.step.enabled",
					formatMultiplier(config.stepHeightBlocks())
			));
		} else {
			showStatus(player, "step", false);
		}
	}

	public void toggleFakeLag(Minecraft minecraft) {
		LocalPlayer player = requireSingleplayerPlayer(minecraft);
		if (player == null) {
			return;
		}
		ensureTracking(minecraft, player);
		boolean enabled = nativeState.toggleFakeLag();
		FakeLagState.setDelayTicks(config.fakeLagTicks());
		FakeLagState.setEnabled(enabled, minecraft.getConnection());
		if (enabled) {
			showMessage(player, Component.translatable(
					"message.shaderzen.fake_lag.enabled",
					Integer.toString(config.fakeLagTicks())
			));
		} else {
			showStatus(player, "fake_lag", false);
		}
	}

	public void toggleEntityEsp(Minecraft minecraft) {
		LocalPlayer player = requireClientPlayer(minecraft);
		if (player == null) {
			return;
		}
		ensureTracking(minecraft, player);
		boolean enabled = nativeState.toggleEntityEsp();
		showStatus(player, "entity_esp", enabled);
	}

	public void toggleBlockEsp(Minecraft minecraft) {
		LocalPlayer player = requireClientPlayer(minecraft);
		if (player == null) {
			return;
		}
		ensureTracking(minecraft, player);
		boolean enabled = nativeState.toggleBlockEsp();
		showStatus(player, "block_esp", enabled);
	}

	public void toggleAutoClick(Minecraft minecraft) {
		LocalPlayer player = requireSingleplayerPlayer(minecraft);
		if (player == null) {
			return;
		}
		ensureTracking(minecraft, player);
		if ((nativeState.flags() & NativeCheatState.AUTO_CLICK_ENABLED) == 0) {
			previousAttackKeyDown = minecraft.options.keyAttack.isDown();
		}
		boolean enabled = nativeState.toggleAutoClick();
		if (enabled) {
			nativeState.setAutoClickCps(config.autoClickCps());
			minecraft.options.keyAttack.setDown(true);
		} else {
			minecraft.options.keyAttack.setDown(previousAttackKeyDown);
		}
		showStatus(player, "auto_click", enabled);
	}

	public void toggleAutoCrit(Minecraft minecraft) {
		LocalPlayer player = requireSingleplayerPlayer(minecraft);
		if (player == null) {
			return;
		}
		ensureTracking(minecraft, player);
		boolean enabled = nativeState.toggleAutoCrit();
		AutoCritState.setEnabled(enabled);
		showStatus(player, "auto_crit", enabled);
	}

	public void toggleAutoBreachSwap(Minecraft minecraft) {
		toggleSimple(minecraft, "auto_breach_swap", nativeState::toggleAutoBreachSwap);
	}

	public void toggleAutoMace(Minecraft minecraft) {
		toggleSimple(minecraft, "auto_mace", nativeState::toggleAutoMace);
	}

	public void toggleAutoEat(Minecraft minecraft) {
		toggleSimple(minecraft, "auto_eat", nativeState::toggleAutoEat);
	}

	public void toggleAutoTotem(Minecraft minecraft) {
		toggleSimple(minecraft, "auto_totem", nativeState::toggleAutoTotem);
	}

	public void toggleInvMove(Minecraft minecraft) {
		LocalPlayer player = requireSingleplayerPlayer(minecraft);
		if (player == null) {
			return;
		}
		ensureTracking(minecraft, player);
		boolean enabled = nativeState.toggleInvMove();
		InvMoveState.setEnabled(enabled);
		showStatus(player, "inv_move", enabled);
	}

	public void toggleHitboxSize(Minecraft minecraft) {
		LocalPlayer player = requireSingleplayerPlayer(minecraft);
		if (player == null) {
			return;
		}
		ensureTracking(minecraft, player);
		boolean enabled = nativeState.toggleHitboxSize();
		HitboxState.configure(enabled, config.hitboxHeightScale(), config.hitboxWidthScale());
		player.refreshDimensions();
		runOnServer(trackedServer, trackedPlayerId, ServerPlayer::refreshDimensions);
		showStatus(player, "hitbox_size", enabled);
	}

	public void toggleAutoAttack(Minecraft minecraft) {
		toggleSimple(minecraft, "auto_attack", nativeState::toggleAutoAttack);
	}

	public void toggleAutoCraft(Minecraft minecraft) {
		toggleSimple(minecraft, "auto_craft", nativeState::toggleAutoCraft);
	}

	public void toggleAutoStunSlam(Minecraft minecraft) {
		toggleSimple(minecraft, "auto_stun_slam", nativeState::toggleAutoStunSlam);
	}

	public void toggleAimAssist(Minecraft minecraft) {
		toggleSimple(minecraft, "aim_assist", nativeState::toggleAimAssist);
	}

	public void toggleAntiHunger(Minecraft minecraft) {
		LocalPlayer player = requireSingleplayerPlayer(minecraft);
		if (player == null) {
			return;
		}
		ensureTracking(minecraft, player);
		boolean enabled = nativeState.toggleAntiHunger();
		AntiHungerState.setEnabled(enabled);
		showStatus(player, "anti_hunger", enabled);
	}

	public void toggleNoFog(Minecraft minecraft) {
		LocalPlayer player = requireClientPlayer(minecraft);
		if (player == null) {
			return;
		}
		ensureTracking(minecraft, player);
		boolean enabled = nativeState.toggleNoFog();
		NoFogState.setEnabled(enabled);
		showStatus(player, "no_fog", enabled);
	}

	public void toggleAutoRespawn(Minecraft minecraft) {
		toggleSimple(minecraft, "auto_respawn", nativeState::toggleAutoRespawn);
		clientActivity.reset();
	}

	public void toggleAntiAfk(Minecraft minecraft) {
		toggleSimple(minecraft, "anti_afk", nativeState::toggleAntiAfk);
		clientActivity.reset();
	}

	public void toggleAutoGap(Minecraft minecraft) {
		toggleSimple(minecraft, "auto_gap", nativeState::toggleAutoGap);
	}

	private void toggleSimple(Minecraft minecraft, String feature, Supplier<Boolean> toggle) {
		LocalPlayer player = requireSingleplayerPlayer(minecraft);
		if (player == null) {
			return;
		}
		ensureTracking(minecraft, player);
		showStatus(player, feature, toggle.get());
	}

	public void cycleReachLevel(Minecraft minecraft) {
		LocalPlayer player = minecraft.player;
		if (player == null) {
			return;
		}
		config.cycleReachLevel();
		settingsChanged(minecraft);
		showMessage(player, Component.translatable(
				"message.shaderzen.reach_level",
				formatReachMultiplier(config.reachMultiplier())
		));
	}

	public void cycleAutoClickCps(Minecraft minecraft) {
		LocalPlayer player = minecraft.player;
		if (player == null) {
			return;
		}
		config.cycleAutoClickCps();
		settingsChanged(minecraft);
		showMessage(player, Component.translatable(
				"message.shaderzen.auto_click_cps",
				Integer.toString(config.autoClickCps())
		));
	}

	public void cycleSpeedLevel(Minecraft minecraft) {
		LocalPlayer player = minecraft.player;
		if (player == null) {
			return;
		}
		config.cycleSpeedLevel();
		settingsChanged(minecraft);
		showMessage(player, Component.translatable(
				"message.shaderzen.speed_level",
				formatMultiplier(nativeState.speedMultiplier())
		));
	}

	public void settingsChanged(Minecraft minecraft) {
		nativeState.setSpeedLevel(config.speedLevelIndex());
		nativeState.setAutoClickCps(config.autoClickCps());
		FakeLagState.setDelayTicks(config.fakeLagTicks());
		FreecamState.configure(config);
		LocalPlayer player = minecraft.player;
		if (player == null) {
			return;
		}
		long flags = nativeState.flags();
		if ((flags & NativeCheatState.SPEED_ENABLED) != 0) {
			applySpeed(player);
		}
		if ((flags & NativeCheatState.REACH_ENABLED) != 0) {
			applyReach(player);
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> applyReach(serverPlayer));
		}
		if ((flags & NativeCheatState.FAST_BREAK_ENABLED) != 0) {
			applyFastBreak(player);
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> applyFastBreak(serverPlayer));
		}
		if ((flags & NativeCheatState.HIGH_JUMP_ENABLED) != 0) {
			applyHighJump(player);
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> applyHighJump(serverPlayer));
		}
		if ((flags & NativeCheatState.STEP_ENABLED) != 0) {
			applyStep(player);
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> applyStep(serverPlayer));
		}
		if ((flags & NativeCheatState.HITBOX_SIZE_ENABLED) != 0) {
			HitboxState.configure(true, config.hitboxHeightScale(), config.hitboxWidthScale());
			player.refreshDimensions();
			runOnServer(trackedServer, trackedPlayerId, ServerPlayer::refreshDimensions);
		}
		if ((flags & NativeCheatState.XRAY_ENABLED) != 0) {
			XrayState.configure(true, config.xrayBlockIds());
			refreshChunks(minecraft);
		}
	}

	public void toggleHud(Minecraft minecraft) {
		config.toggleHud();
		if (minecraft.player != null) {
			String state = config.hudEnabled() ? "enabled" : "disabled";
			showMessage(minecraft.player, Component.translatable("message.shaderzen.hud." + state));
		}
	}

	public void toggleCoordsHud(Minecraft minecraft) {
		config.toggleCoordsHud();
		if (minecraft.player != null) {
			String state = config.coordsHudEnabled() ? "enabled" : "disabled";
			showMessage(minecraft.player, Component.translatable("message.shaderzen.coords_hud." + state));
		}
	}

	public void panic(Minecraft minecraft) {
		reset();
		if (minecraft.player != null) {
			showMessage(minecraft.player, Component.translatable("message.shaderzen.panic"));
		}
	}

	public void toggleMaster(Minecraft minecraft) {
		LocalPlayer player = requireClientPlayer(minecraft);
		if (player == null) {
			return;
		}
		clearMasterIfContextChanged(player.getUUID(), integratedServer(minecraft), minecraft.getConnection(), player);
		ensureTracking(minecraft, player);
		long activeFlags = nativeState.flags() & ENABLED_FEATURES;
		if (activeFlags != 0) {
			suppressStatusMessages = true;
			try {
				reset();
			} finally {
				suppressStatusMessages = false;
			}
			long savedFeatures = MultiplayerPolicy.allowedFeatures(activeFlags, hasIntegratedServer(minecraft));
			if (savedFeatures != 0) {
				masterToggle.save(savedFeatures);
				masterPlayerId = player.getUUID();
				masterServer = integratedServer(minecraft);
				masterConnection = minecraft.getConnection();
				masterClientPlayer = player;
			}
			showMessage(player, Component.translatable("message.shaderzen.master.disabled"));
			return;
		}

		Long savedFlags = masterToggle.restore();
		clearMasterToggle();
		if (savedFlags == null) {
			showMessage(player, Component.translatable("message.shaderzen.master.empty"));
			return;
		}
		long allowedFlags = MultiplayerPolicy.allowedFeatures(savedFlags, hasIntegratedServer(minecraft));
		if (allowedFlags == 0) {
			showMessage(player, Component.translatable("message.shaderzen.master.empty"));
			return;
		}
		suppressStatusMessages = true;
		try {
			restoreMasterFeatures(minecraft, allowedFlags);
		} finally {
			suppressStatusMessages = false;
		}
		showMessage(player, Component.translatable("message.shaderzen.master.enabled"));
	}

	private void restoreMasterFeatures(Minecraft minecraft, long savedFlags) {
		restoreFeature(minecraft, savedFlags, NativeCheatState.FLY_ENABLED, this::toggleFly);
		restoreFeature(minecraft, savedFlags, NativeCheatState.SPEED_ENABLED, this::toggleSpeed);
		restoreFeature(minecraft, savedFlags, NativeCheatState.FULLBRIGHT_ENABLED, this::toggleFullbright);
		restoreFeature(minecraft, savedFlags, NativeCheatState.FREECAM_ENABLED, this::toggleFreecam);
		restoreFeature(minecraft, savedFlags, NativeCheatState.NOCLIP_ENABLED, this::toggleNoclip);
		restoreFeature(minecraft, savedFlags, NativeCheatState.XRAY_ENABLED, this::toggleXray);
		restoreFeature(minecraft, savedFlags, NativeCheatState.AUTO_CLICK_ENABLED, this::toggleAutoClick);
		restoreFeature(minecraft, savedFlags, NativeCheatState.REACH_ENABLED, this::toggleReach);
		restoreFeature(minecraft, savedFlags, NativeCheatState.NO_FALL_ENABLED, this::toggleNoFall);
		restoreFeature(minecraft, savedFlags, NativeCheatState.FAST_BREAK_ENABLED, this::toggleFastBreak);
		restoreFeature(minecraft, savedFlags, NativeCheatState.AUTO_SPRINT_ENABLED, this::toggleAutoSprint);
		restoreFeature(minecraft, savedFlags, NativeCheatState.HIGH_JUMP_ENABLED, this::toggleHighJump);
		restoreFeature(minecraft, savedFlags, NativeCheatState.STEP_ENABLED, this::toggleStep);
		restoreFeature(minecraft, savedFlags, NativeCheatState.FAKE_LAG_ENABLED, this::toggleFakeLag);
		restoreFeature(minecraft, savedFlags, NativeCheatState.ENTITY_ESP_ENABLED, this::toggleEntityEsp);
		restoreFeature(minecraft, savedFlags, NativeCheatState.BLOCK_ESP_ENABLED, this::toggleBlockEsp);
		restoreFeature(minecraft, savedFlags, NativeCheatState.AUTO_CRIT_ENABLED, this::toggleAutoCrit);
		restoreFeature(minecraft, savedFlags, NativeCheatState.AUTO_BREACH_SWAP_ENABLED, this::toggleAutoBreachSwap);
		restoreFeature(minecraft, savedFlags, NativeCheatState.AUTO_MACE_ENABLED, this::toggleAutoMace);
		restoreFeature(minecraft, savedFlags, NativeCheatState.AUTO_EAT_ENABLED, this::toggleAutoEat);
		restoreFeature(minecraft, savedFlags, NativeCheatState.AUTO_TOTEM_ENABLED, this::toggleAutoTotem);
		restoreFeature(minecraft, savedFlags, NativeCheatState.INV_MOVE_ENABLED, this::toggleInvMove);
		restoreFeature(minecraft, savedFlags, NativeCheatState.HITBOX_SIZE_ENABLED, this::toggleHitboxSize);
		restoreFeature(minecraft, savedFlags, NativeCheatState.AUTO_ATTACK_ENABLED, this::toggleAutoAttack);
		restoreFeature(minecraft, savedFlags, NativeCheatState.AUTO_CRAFT_ENABLED, this::toggleAutoCraft);
		restoreFeature(minecraft, savedFlags, NativeCheatState.AUTO_STUN_SLAM_ENABLED, this::toggleAutoStunSlam);
		restoreFeature(minecraft, savedFlags, NativeCheatState.AIM_ASSIST_ENABLED, this::toggleAimAssist);
		restoreFeature(minecraft, savedFlags, NativeCheatState.ANTI_HUNGER_ENABLED, this::toggleAntiHunger);
		restoreFeature(minecraft, savedFlags, NativeCheatState.NO_FOG_ENABLED, this::toggleNoFog);
		restoreFeature(minecraft, savedFlags, NativeCheatState.AUTO_RESPAWN_ENABLED, this::toggleAutoRespawn);
		restoreFeature(minecraft, savedFlags, NativeCheatState.ANTI_AFK_ENABLED, this::toggleAntiAfk);
		restoreFeature(minecraft, savedFlags, NativeCheatState.AUTO_GAP_ENABLED, this::toggleAutoGap);
	}

	private void restoreFeature(Minecraft minecraft, long savedFlags, long flag, Consumer<Minecraft> toggle) {
		if ((savedFlags & flag) != 0
				&& (nativeState.flags() & flag) == 0
				&& MultiplayerPolicy.isFeatureAllowed(flag, hasIntegratedServer(minecraft))) {
			toggle.accept(minecraft);
		}
	}

	public void tick(Minecraft minecraft) {
		if (closed) {
			return;
		}
		LocalPlayer player = minecraft.player;
		UUID currentPlayerId = player == null ? null : player.getUUID();
		IntegratedServer currentServer = integratedServer(minecraft);
		ClientPacketListener currentConnection = minecraft.getConnection();
		boolean singleplayer = currentServer != null;

		clearMasterIfContextChanged(currentPlayerId, currentServer, currentConnection, player);
		if (trackedPlayerId != null
				&& (!Objects.equals(trackedPlayerId, currentPlayerId)
					|| trackedServer != currentServer
					|| trackedConnection != currentConnection
					|| trackedClientPlayer != player)) {
			reset();
		}
		long activeFlags = nativeState.flags();
		long enabledFlags = activeFlags & ENABLED_FEATURES;
		AutoCritState.setEnabled(singleplayer && (activeFlags & NativeCheatState.AUTO_CRIT_ENABLED) != 0);
		AntiHungerState.setEnabled(singleplayer && (activeFlags & NativeCheatState.ANTI_HUNGER_ENABLED) != 0);
		NoFogState.setEnabled((activeFlags & NativeCheatState.NO_FOG_ENABLED) != 0);
		FreecamState.tick(minecraft, config, activeFlags);
		if (enabledFlags == 0 && !automation.hasPersistentState()) {
			return;
		}
		if (player == null) {
			reset();
			return;
		}
		if (!singleplayer) {
			if (!MultiplayerPolicy.canRunClientOnly(enabledFlags, automation.hasPersistentState())) {
				reset();
				return;
			}
			if (trackedPlayerId == null) {
				trackedPlayerId = currentPlayerId;
				trackedServer = null;
				trackedConnection = currentConnection;
				trackedClientPlayer = player;
			}
			tickMultiplayerVisuals(player, enabledFlags);
			return;
		}
		if (trackedPlayerId == null) {
			trackedPlayerId = currentPlayerId;
			trackedServer = currentServer;
			trackedConnection = currentConnection;
			trackedClientPlayer = player;
		}

		handleClientActivity(minecraft, player, activeFlags);
		if ((activeFlags & NativeCheatState.FREECAM_ENABLED) == 0) {
			AimAssistState.tick(minecraft, config, activeFlags);
		}
		Abilities abilities = player.getAbilities();
		MobEffectInstance nightVision = player.getEffect(MobEffects.NIGHT_VISION);
		int nightVisionDuration = nightVision == null ? -1 : nightVision.getDuration();
		int actions = nativeState.tick(
				player.noPhysics,
				abilities.mayfly,
				baseMovementSpeed(player),
				abilities.getFlyingSpeed(),
				nightVisionDuration,
				canAutoClick(
						minecraft.gui.screen() != null,
						player.isAlive(),
						player.isSpectator(),
						(activeFlags & NativeCheatState.AUTO_ATTACK_ENABLED) != 0
				)
		);

		FakeLagState.tick(minecraft.getConnection(), minecraft.level.getGameTime());
		handleAutoClick(minecraft, actions);
		handleAutoSprint(minecraft);
		if (ServerAutomation.requiresServerTick(activeFlags) || automation.hasPersistentState()) {
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> automation.tick(serverPlayer, activeFlags));
		}
		if ((actions & NativeCheatState.REAPPLY_REACH) != 0) {
			applyReach(player);
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> applyReach(serverPlayer));
		}
		if ((actions & NativeCheatState.REAPPLY_NO_FALL) != 0) {
			applyNoFall(player);
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> applyNoFall(serverPlayer));
		}
		if ((actions & NativeCheatState.REAPPLY_FAST_BREAK) != 0) {
			applyFastBreak(player);
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> applyFastBreak(serverPlayer));
		}
		if ((actions & NativeCheatState.REAPPLY_HIGH_JUMP) != 0) {
			applyHighJump(player);
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> applyHighJump(serverPlayer));
		}
		if ((actions & NativeCheatState.REAPPLY_STEP) != 0) {
			applyStep(player);
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> applyStep(serverPlayer));
		}
		if ((nativeState.flags() & NativeCheatState.NOCLIP_ENABLED) != 0) {
			applyNoclip(player);
		}
		if ((actions & NativeCheatState.REAPPLY_NOCLIP) != 0) {
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> applyNoclip(serverPlayer));
		}
		if ((actions & NativeCheatState.REAPPLY_FLY) != 0) {
			runOnServer(trackedServer, trackedPlayerId, serverPlayer -> {
				Abilities serverAbilities = serverPlayer.getAbilities();
				serverAbilities.mayfly = true;
				serverAbilities.flying = true;
				serverPlayer.onUpdateAbilities();
			});
		}
		if ((actions & NativeCheatState.REAPPLY_SPEED) != 0) {
			applySpeed(player);
		}
		if ((actions & NativeCheatState.REAPPLY_FULLBRIGHT) != 0) {
			applyNightVision();
		}
	}

	private void tickMultiplayerVisuals(LocalPlayer player, long activeFlags) {
		if ((activeFlags & NativeCheatState.FULLBRIGHT_ENABLED) == 0) {
			return;
		}
		Abilities abilities = player.getAbilities();
		MobEffectInstance nightVision = player.getEffect(MobEffects.NIGHT_VISION);
		int nightVisionDuration = nightVision == null ? -1 : nightVision.getDuration();
		int actions = nativeState.tick(
				player.noPhysics,
				abilities.mayfly,
				baseMovementSpeed(player),
				abilities.getFlyingSpeed(),
				nightVisionDuration,
				false
		);
		if ((actions & NativeCheatState.REAPPLY_FULLBRIGHT) != 0) {
			applyClientNightVision(player);
		}
	}

	public long flags() {
		return nativeState.flags();
	}

	public float speedMultiplier() {
		return nativeState.speedMultiplier();
	}

	public void close() {
		if (closed) {
			return;
		}
		reset();
		closed = true;
		nativeState.close();
	}

	private void applyReach(Player player) {
		NativeCheatState.ReachSnapshot snapshot = nativeState.reachSnapshot();
		if (snapshot == null) {
			return;
		}
		float multiplier = config.reachMultiplier();
		AttributeInstance blockRange = player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
		if (blockRange != null) {
			blockRange.setBaseValue(snapshot.blockRange() * multiplier);
		}
		AttributeInstance entityRange = player.getAttribute(Attributes.ENTITY_INTERACTION_RANGE);
		if (entityRange != null) {
			entityRange.setBaseValue(snapshot.entityRange() * multiplier);
		}
	}

	private static void restoreReach(Player player, NativeCheatState.ReachSnapshot snapshot) {
		AttributeInstance blockRange = player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE);
		if (blockRange != null) {
			blockRange.setBaseValue(snapshot.blockRange());
		}
		AttributeInstance entityRange = player.getAttribute(Attributes.ENTITY_INTERACTION_RANGE);
		if (entityRange != null) {
			entityRange.setBaseValue(snapshot.entityRange());
		}
	}

	private void applyNoFall(Player player) {
		NativeCheatState.AttributeSnapshot snapshot = nativeState.noFallSnapshot();
		if (snapshot == null) {
			return;
		}
		setBaseValue(player.getAttribute(Attributes.FALL_DAMAGE_MULTIPLIER), 0.0F);
	}

	private static void restoreNoFall(Player player, NativeCheatState.AttributeSnapshot snapshot) {
		setBaseValue(player.getAttribute(Attributes.FALL_DAMAGE_MULTIPLIER), snapshot.value());
	}

	private void applyFastBreak(Player player) {
		NativeCheatState.AttributeSnapshot snapshot = nativeState.fastBreakSnapshot();
		if (snapshot == null) {
			return;
		}
		setBaseValue(
				player.getAttribute(Attributes.BLOCK_BREAK_SPEED),
				snapshot.value() * config.fastBreakMultiplier()
		);
	}

	private static void restoreFastBreak(Player player, NativeCheatState.AttributeSnapshot snapshot) {
		setBaseValue(player.getAttribute(Attributes.BLOCK_BREAK_SPEED), snapshot.value());
	}

	private void applyHighJump(Player player) {
		NativeCheatState.AttributeSnapshot snapshot = nativeState.highJumpSnapshot();
		if (snapshot == null) {
			return;
		}
		setBaseValue(
				player.getAttribute(Attributes.JUMP_STRENGTH),
				snapshot.value() * config.highJumpMultiplier()
		);
	}

	private static void restoreHighJump(Player player, NativeCheatState.AttributeSnapshot snapshot) {
		setBaseValue(player.getAttribute(Attributes.JUMP_STRENGTH), snapshot.value());
	}

	private void applyStep(Player player) {
		NativeCheatState.AttributeSnapshot snapshot = nativeState.stepSnapshot();
		if (snapshot == null) {
			return;
		}
		setBaseValue(player.getAttribute(Attributes.STEP_HEIGHT), config.stepHeightBlocks());
	}

	private static void restoreStep(Player player, NativeCheatState.AttributeSnapshot snapshot) {
		setBaseValue(player.getAttribute(Attributes.STEP_HEIGHT), snapshot.value());
	}

	private static void setBaseValue(AttributeInstance instance, float value) {
		if (instance != null) {
			instance.setBaseValue(value);
		}
	}

	private static float baseValue(AttributeInstance instance, float fallback) {
		return instance == null ? fallback : (float) instance.getBaseValue();
	}

	private static float baseMovementSpeed(Player player) {
		return baseValue(
				player.getAttribute(Attributes.MOVEMENT_SPEED),
				(float) Attributes.MOVEMENT_SPEED.value().getDefaultValue()
		);
	}

	private void handleClientActivity(Minecraft minecraft, LocalPlayer player, long flags) {
		boolean deathScreen = minecraft.gui.screen() instanceof DeathScreen;
		boolean hardcore = minecraft.level != null && minecraft.level.getLevelData().isHardcore();
		if (clientActivity.shouldRespawn(
				deathScreen && !hardcore && (flags & NativeCheatState.AUTO_RESPAWN_ENABLED) != 0,
				config.autoRespawnIntervalTicks()
		)) {
			player.respawn();
		}
		boolean antiAfkReady = (flags & NativeCheatState.ANTI_AFK_ENABLED) != 0
				&& player.isAlive()
				&& player.input != null
				&& player.input.keyPresses != null
				&& minecraft.getConnection() != null;
		if (clientActivity.shouldSendAntiAfk(antiAfkReady, config.antiAfkIntervalTicks())) {
			minecraft.getConnection().send(new ServerboundPlayerInputPacket(player.input.keyPresses));
		}
	}

	private void handleAutoClick(Minecraft minecraft, int actions) {
		long flags = nativeState.flags();
		if ((flags & NativeCheatState.AUTO_CLICK_ENABLED) == 0) {
			return;
		}
		LocalPlayer player = minecraft.player;
		if (player == null
				|| !canAutoClick(
						minecraft.gui.screen() != null,
						player.isAlive(),
						player.isSpectator(),
						(flags & NativeCheatState.AUTO_ATTACK_ENABLED) != 0
				)) {
			minecraft.options.keyAttack.setDown(false);
			return;
		}
		minecraft.options.keyAttack.setDown(true);
		if ((actions & NativeCheatState.AUTO_CLICK_ACTION) != 0
				&& minecraft.hitResult instanceof EntityHitResult) {
			((MinecraftInvoker) minecraft).shaderzen$startAttack();
		}
	}

	static boolean canAutoClick(boolean alive, boolean spectator) {
		return alive && !spectator;
	}

	static boolean canAutoClick(boolean screenOpen, boolean alive, boolean spectator, boolean killAuraActive) {
		return !screenOpen && canAutoClick(alive, spectator) && !killAuraActive;
	}

	private void handleAutoSprint(Minecraft minecraft) {
		if ((nativeState.flags() & NativeCheatState.AUTO_SPRINT_ENABLED) == 0) {
			return;
		}
		if (minecraft.gui.screen() != null) {
			minecraft.options.keySprint.setDown(false);
			return;
		}
		minecraft.options.keySprint.setDown(true);
	}

	private void applySpeed(LocalPlayer player) {
		NativeCheatState.SpeedSnapshot snapshot = nativeState.speedSnapshot();
		if (snapshot == null) {
			return;
		}
		float multiplier = nativeState.speedMultiplier();
		applySpeed(player.getAttribute(Attributes.MOVEMENT_SPEED), player.getAbilities(), snapshot, multiplier);
		runOnServer(trackedServer, trackedPlayerId, serverPlayer -> {
			applySpeed(
					serverPlayer.getAttribute(Attributes.MOVEMENT_SPEED),
					serverPlayer.getAbilities(),
					snapshot,
					multiplier
			);
			serverPlayer.onUpdateAbilities();
		});
	}

	static void applySpeed(
			AttributeInstance movementAttribute,
			Abilities abilities,
			NativeCheatState.SpeedSnapshot snapshot,
			float multiplier
	) {
		setBaseValue(movementAttribute, snapshot.movementSpeed() * multiplier);
		abilities.setFlyingSpeed(snapshot.flyingSpeed() * multiplier);
	}

	private void applyNightVision() {
		runOnServer(trackedServer, trackedPlayerId,
				serverPlayer -> serverPlayer.forceAddEffect(createNightVision(), serverPlayer));
	}

	private static void applyClientNightVision(LocalPlayer player) {
		player.forceAddEffect(createNightVision(), player);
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

	private static void applyNoclip(LocalPlayer player) {
		player.noPhysics = true;
		Abilities abilities = player.getAbilities();
		abilities.mayfly = true;
		abilities.flying = true;
	}

	private static void applyNoclip(ServerPlayer player) {
		player.noPhysics = true;
		Abilities abilities = player.getAbilities();
		abilities.mayfly = true;
		abilities.flying = true;
		player.onUpdateAbilities();
	}

	private static void restoreNoclip(LocalPlayer player, NativeCheatState.NoclipSnapshot snapshot) {
		player.noPhysics = snapshot.noPhysics();
		Abilities abilities = player.getAbilities();
		abilities.mayfly = snapshot.mayfly();
		abilities.flying = snapshot.flying();
	}

	private static void restoreNoclip(ServerPlayer player, NativeCheatState.NoclipSnapshot snapshot) {
		player.noPhysics = snapshot.noPhysics();
		Abilities abilities = player.getAbilities();
		abilities.mayfly = snapshot.mayfly();
		abilities.flying = snapshot.flying();
	}

	private static void restoreFly(LocalPlayer player, NativeCheatState.FlySnapshot snapshot) {
		Abilities abilities = player.getAbilities();
		abilities.mayfly = snapshot.mayfly();
		abilities.flying = snapshot.flying();
	}

	private static void restoreFly(ServerPlayer player, NativeCheatState.FlySnapshot snapshot) {
		Abilities abilities = player.getAbilities();
		abilities.mayfly = snapshot.mayfly();
		abilities.flying = snapshot.flying();
	}

	private static void restoreSpeed(Player player, NativeCheatState.SpeedSnapshot snapshot) {
		restoreSpeed(player.getAttribute(Attributes.MOVEMENT_SPEED), player.getAbilities(), snapshot);
	}

	static void restoreSpeed(
			AttributeInstance movementAttribute,
			Abilities abilities,
			NativeCheatState.SpeedSnapshot snapshot
	) {
		setBaseValue(movementAttribute, snapshot.movementSpeed());
		abilities.setFlyingSpeed(snapshot.flyingSpeed());
	}

	private static void restoreNightVision(Player player, MobEffectInstance previous) {
		player.removeEffect(MobEffects.NIGHT_VISION);
		if (previous != null) {
			player.forceAddEffect(new MobEffectInstance(previous), player);
		}
	}

	private static LocalPlayer requireClientPlayer(Minecraft minecraft) {
		return minecraft.player;
	}

	private static boolean hasIntegratedServer(Minecraft minecraft) {
		return minecraft.hasSingleplayerServer() && minecraft.getSingleplayerServer() != null;
	}

	private static IntegratedServer integratedServer(Minecraft minecraft) {
		return hasIntegratedServer(minecraft) ? minecraft.getSingleplayerServer() : null;
	}

	private LocalPlayer requireSingleplayerPlayer(Minecraft minecraft) {
		LocalPlayer player = minecraft.player;
		if (player == null) {
			return null;
		}
		if (!hasIntegratedServer(minecraft)) {
			player.sendOverlayMessage(Component.translatable("message.shaderzen.singleplayer_only"));
			return null;
		}
		return player;
	}

	private void ensureTracking(Minecraft minecraft, LocalPlayer player) {
		UUID playerId = player.getUUID();
		IntegratedServer server = integratedServer(minecraft);
		ClientPacketListener connection = minecraft.getConnection();
		if (trackedPlayerId != null
				&& (!trackedPlayerId.equals(playerId)
					|| trackedServer != server
					|| trackedConnection != connection
					|| trackedClientPlayer != player)) {
			reset();
		}
		if (trackedPlayerId == null) {
			trackedPlayerId = playerId;
			trackedServer = server;
			trackedConnection = connection;
			trackedClientPlayer = player;
		}
	}

	private void clearMasterToggle() {
		masterToggle.clear();
		masterPlayerId = null;
		masterServer = null;
		masterConnection = null;
		masterClientPlayer = null;
	}

	private void clearMasterIfContextChanged(
			UUID playerId,
			IntegratedServer server,
			ClientPacketListener connection,
			LocalPlayer clientPlayer
	) {
		if (masterToggle.hasSavedFlags()
				&& (!Objects.equals(masterPlayerId, playerId)
					|| masterServer != server
					|| masterConnection != connection
					|| masterClientPlayer != clientPlayer)) {
			clearMasterToggle();
		}
	}

	private void reset() {
		if (closed) {
			return;
		}
		clearMasterToggle();
		Minecraft minecraft = Minecraft.getInstance();
		long flags = nativeState.flags();
		clientActivity.reset();
		NativeCheatState.FlySnapshot fly = nativeState.flySnapshot();
		NativeCheatState.NoclipSnapshot noclip = nativeState.noclipSnapshot();
		NativeCheatState.ReachSnapshot reach = nativeState.reachSnapshot();
		NativeCheatState.AttributeSnapshot noFall = nativeState.noFallSnapshot();
		NativeCheatState.AttributeSnapshot fastBreak = nativeState.fastBreakSnapshot();
		NativeCheatState.AttributeSnapshot highJump = nativeState.highJumpSnapshot();
		NativeCheatState.AttributeSnapshot step = nativeState.stepSnapshot();
		NativeCheatState.SpeedSnapshot speed = nativeState.speedSnapshot();
		MobEffectInstance previous = previousNightVision;
		boolean restoreFullbright = (flags & NativeCheatState.FULLBRIGHT_ENABLED) != 0;
		boolean restoreXray = (flags & NativeCheatState.XRAY_ENABLED) != 0;
		boolean restoreAutoClick = (flags & NativeCheatState.AUTO_CLICK_ENABLED) != 0;
		boolean restoreAutoSprint = (flags & NativeCheatState.AUTO_SPRINT_ENABLED) != 0;
		boolean restoreHitbox = (flags & NativeCheatState.HITBOX_SIZE_ENABLED) != 0;
		boolean restoreAutomation = ServerAutomation.requiresServerTick(flags) || automation.hasPersistentState();
		IntegratedServer server = trackedServer;
		UUID playerId = trackedPlayerId;
		LocalPlayer clientPlayer = minecraft.player;
		boolean sameClient = clientPlayer != null
				&& trackedServer == integratedServer(minecraft)
				&& trackedConnection == minecraft.getConnection()
				&& trackedClientPlayer == clientPlayer
				&& Objects.equals(playerId, clientPlayer.getUUID());

		InvMoveState.setEnabled(false);
		AutoCritState.setEnabled(false);
		AntiHungerState.setEnabled(false);
		NoFogState.setEnabled(false);
		FreecamState.reset(minecraft);
		if (clientPlayer != null) {
			CombatAttackState.finish(minecraft, clientPlayer);
		}
		HitboxState.configure(false, config.hitboxHeightScale(), config.hitboxWidthScale());
		if (clientPlayer != null && restoreHitbox) {
			clientPlayer.refreshDimensions();
		}
		FakeLagState.reset();
		nativeState.reset();
		if (sameClient && fly != null) {
			restoreFly(clientPlayer, fly);
		}
		if (sameClient && noclip != null) {
			restoreNoclip(clientPlayer, noclip);
		}
		if (sameClient && reach != null) {
			restoreReach(clientPlayer, reach);
		}
		if (sameClient && noFall != null) {
			restoreNoFall(clientPlayer, noFall);
		}
		if (sameClient && fastBreak != null) {
			restoreFastBreak(clientPlayer, fastBreak);
		}
		if (sameClient && highJump != null) {
			restoreHighJump(clientPlayer, highJump);
		}
		if (sameClient && step != null) {
			restoreStep(clientPlayer, step);
		}
		if (sameClient && speed != null) {
			restoreSpeed(clientPlayer, speed);
		}
		if (restoreFullbright && server == null) {
			LocalPlayer fullbrightPlayer = sameClient ? clientPlayer : trackedClientPlayer;
			if (fullbrightPlayer != null) {
				restoreNightVision(fullbrightPlayer, previous);
			}
		}
		if (restoreAutoClick) {
			minecraft.options.keyAttack.setDown(previousAttackKeyDown);
		}
		if (restoreAutoSprint) {
			minecraft.options.keySprint.setDown(previousSprintKeyDown);
		}
		XrayState.configure(false, config.xrayBlockIds());
		if (restoreXray) {
			refreshChunks(minecraft);
		}
		previousNightVision = null;
		trackedPlayerId = null;
		trackedServer = null;
		trackedConnection = null;
		trackedClientPlayer = null;

		if ((flags & ENABLED_FEATURES) == 0 && !restoreAutomation) {
			return;
		}
		runOnServer(server, playerId, serverPlayer -> {
			if (restoreAutomation) {
				automation.reset(serverPlayer);
			}
			if (restoreHitbox) {
				serverPlayer.refreshDimensions();
			}
			if (fly != null) {
				restoreFly(serverPlayer, fly);
			}
			if (noclip != null) {
				restoreNoclip(serverPlayer, noclip);
			}
			if (reach != null) {
				restoreReach(serverPlayer, reach);
			}
			if (noFall != null) {
				restoreNoFall(serverPlayer, noFall);
			}
			if (fastBreak != null) {
				restoreFastBreak(serverPlayer, fastBreak);
			}
			if (highJump != null) {
				restoreHighJump(serverPlayer, highJump);
			}
			if (step != null) {
				restoreStep(serverPlayer, step);
			}
			if (speed != null) {
				restoreSpeed(serverPlayer, speed);
			}
			if (fly != null || noclip != null || speed != null) {
				serverPlayer.onUpdateAbilities();
			}
			if (restoreFullbright) {
				restoreNightVision(serverPlayer, previous);
			}
		});
	}

	private static void refreshChunks(Minecraft minecraft) {
		if (minecraft.level != null) {
			minecraft.levelRenderer.invalidateCompiledGeometry(
					minecraft.level,
					minecraft.options,
					minecraft.gameRenderer.mainCamera(),
					minecraft.getBlockColors()
			);
		}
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

	private static String formatMultiplier(float multiplier) {
		return String.format(Locale.ROOT, "%.1f", multiplier);
	}

	private static String formatReachMultiplier(float multiplier) {
		return String.format(Locale.ROOT, "%.2f", multiplier);
	}

	private void showStatus(LocalPlayer player, String feature, boolean enabled) {
		String state = enabled ? "enabled" : "disabled";
		showMessage(player, Component.translatable("message.shaderzen." + feature + "." + state));
	}

	private void showMessage(LocalPlayer player, Component message) {
		if (!suppressStatusMessages) {
			player.sendOverlayMessage(message);
		}
	}
}
