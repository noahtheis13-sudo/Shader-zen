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

			require(state.toggleReach(4.5F, 3.0F), "Enable reach");
			NativeCheatState.ReachSnapshot reach = state.reachSnapshot();
			require(reach != null, "Reach snapshot present");
			require(Float.compare(reach.blockRange(), 4.5F) == 0, "Block reach snapshot");
			require(Float.compare(reach.entityRange(), 3.0F) == 0, "Entity reach snapshot");
			int reachActions = 0;
			for (int tick = 0; tick < NativeCheatState.REAPPLY_INTERVAL; tick++) {
				reachActions |= state.tick(false, true, 0.1F, 0.05F, -1);
			}
			require((reachActions & NativeCheatState.REAPPLY_REACH) != 0, "Reach reapply flag");
			require(!state.toggleReach(9.0F, 6.0F), "Disable reach");
			require(state.reachSnapshot() == null, "Reach snapshot cleared");

			require(state.toggleNoFall(1.0F), "Enable NoFall");
			NativeCheatState.AttributeSnapshot noFall = state.noFallSnapshot();
			require(noFall != null, "NoFall snapshot present");
			require(Float.compare(noFall.value(), 1.0F) == 0, "NoFall snapshot value");
			require(state.toggleFastBreak(1.0F), "Enable FastBreak");
			NativeCheatState.AttributeSnapshot fastBreak = state.fastBreakSnapshot();
			require(fastBreak != null, "FastBreak snapshot present");
			require(Float.compare(fastBreak.value(), 1.0F) == 0, "FastBreak snapshot value");
			int attributeActions = 0;
			for (int tick = 0; tick < NativeCheatState.REAPPLY_INTERVAL; tick++) {
				attributeActions |= state.tick(false, true, 0.1F, 0.05F, -1);
			}
			require((attributeActions & NativeCheatState.REAPPLY_NO_FALL) != 0, "NoFall reapply flag");
			require((attributeActions & NativeCheatState.REAPPLY_FAST_BREAK) != 0, "FastBreak reapply flag");
			require(!state.toggleNoFall(0.0F), "Disable NoFall");
			require(state.noFallSnapshot() == null, "NoFall snapshot cleared");
			require(!state.toggleFastBreak(3.0F), "Disable FastBreak");
			require(state.fastBreakSnapshot() == null, "FastBreak snapshot cleared");

			require(state.toggleAutoSprint(), "Enable AutoSprint");
			require((state.flags() & NativeCheatState.AUTO_SPRINT_ENABLED) != 0, "AutoSprint enabled flag");
			require(!state.toggleAutoSprint(), "Disable AutoSprint");
			require((state.flags() & NativeCheatState.AUTO_SPRINT_ENABLED) == 0, "AutoSprint disabled flag");
			require(state.toggleHighJump(0.42F), "Enable HighJump");
			NativeCheatState.AttributeSnapshot highJump = state.highJumpSnapshot();
			require(highJump != null, "HighJump snapshot present");
			require(Float.compare(highJump.value(), 0.42F) == 0, "HighJump snapshot value");
			require(state.toggleStep(0.6F), "Enable Step");
			NativeCheatState.AttributeSnapshot step = state.stepSnapshot();
			require(step != null, "Step snapshot present");
			require(Float.compare(step.value(), 0.6F) == 0, "Step snapshot value");
			int movementActions = 0;
			for (int tick = 0; tick < NativeCheatState.REAPPLY_INTERVAL; tick++) {
				movementActions |= state.tick(false, true, 0.1F, 0.05F, -1);
			}
			require((movementActions & NativeCheatState.REAPPLY_HIGH_JUMP) != 0, "HighJump reapply flag");
			require((movementActions & NativeCheatState.REAPPLY_STEP) != 0, "Step reapply flag");
			require(!state.toggleHighJump(0.63F), "Disable HighJump");
			require(state.highJumpSnapshot() == null, "HighJump snapshot cleared");
			require(!state.toggleStep(2.0F), "Disable Step");
			require(state.stepSnapshot() == null, "Step snapshot cleared");

			require(state.toggleFakeLag(), "Enable FakeLag");
			require((state.flags() & NativeCheatState.FAKE_LAG_ENABLED) != 0, "FakeLag extended flag");
			require(!state.toggleFakeLag(), "Disable FakeLag");
			require(state.toggleEntityEsp(), "Enable Entity ESP");
			require((state.flags() & NativeCheatState.ENTITY_ESP_ENABLED) != 0, "Entity ESP extended flag");
			require(!state.toggleEntityEsp(), "Disable Entity ESP");
			require(state.toggleBlockEsp(), "Enable Block ESP");
			require((state.flags() & NativeCheatState.BLOCK_ESP_ENABLED) != 0, "Block ESP extended flag");
			require(!state.toggleBlockEsp(), "Disable Block ESP");
			require(state.toggleAutoCrit(), "Enable AutoCrit");
			require((state.flags() & NativeCheatState.AUTO_CRIT_ENABLED) != 0, "AutoCrit flag");
			require(!state.toggleAutoCrit(), "Disable AutoCrit");
			require(state.toggleAutoBreachSwap(), "Enable AutoBreachSwap");
			require((state.flags() & NativeCheatState.AUTO_BREACH_SWAP_ENABLED) != 0, "AutoBreachSwap flag");
			require(!state.toggleAutoBreachSwap(), "Disable AutoBreachSwap");
			require(state.toggleAutoMace(), "Enable AutoMace");
			require((state.flags() & NativeCheatState.AUTO_MACE_ENABLED) != 0, "AutoMace flag");
			require(!state.toggleAutoMace(), "Disable AutoMace");
			require(state.toggleAutoEat(), "Enable AutoEat");
			require((state.flags() & NativeCheatState.AUTO_EAT_ENABLED) != 0, "AutoEat flag");
			require(!state.toggleAutoEat(), "Disable AutoEat");
			require(state.toggleAutoTotem(), "Enable AutoTotem");
			require((state.flags() & NativeCheatState.AUTO_TOTEM_ENABLED) != 0, "AutoTotem flag");
			require(!state.toggleAutoTotem(), "Disable AutoTotem");
			require(state.toggleInvMove(), "Enable InvMove");
			require((state.flags() & NativeCheatState.INV_MOVE_ENABLED) != 0, "InvMove flag");
			require(!state.toggleInvMove(), "Disable InvMove");
			require(state.toggleHitboxSize(), "Enable hitbox size");
			require((state.flags() & NativeCheatState.HITBOX_SIZE_ENABLED) != 0, "Hitbox size flag");
			require(!state.toggleHitboxSize(), "Disable hitbox size");
			require(state.toggleAutoAttack(), "Enable AutoAttack");
			require((state.flags() & NativeCheatState.AUTO_ATTACK_ENABLED) != 0, "AutoAttack flag");
			require(!state.toggleAutoAttack(), "Disable AutoAttack");
			require(state.toggleAutoCraft(), "Enable AutoCraft");
			require((state.flags() & NativeCheatState.AUTO_CRAFT_ENABLED) != 0, "AutoCraft flag");
			require(!state.toggleAutoCraft(), "Disable AutoCraft");
			require(state.toggleAutoStunSlam(), "Enable AutoStunSlam");
			require((state.flags() & NativeCheatState.AUTO_STUN_SLAM_ENABLED) != 0, "AutoStunSlam flag");
			require(!state.toggleAutoStunSlam(), "Disable AutoStunSlam");
			require(state.toggleAimAssist(), "Enable AimAssist");
			require((state.flags() & NativeCheatState.AIM_ASSIST_ENABLED) != 0, "AimAssist flag");
			require(!state.toggleAimAssist(), "Disable AimAssist");
			require(state.toggleAntiHunger(), "Enable AntiHunger");
			require((state.flags() & NativeCheatState.ANTI_HUNGER_ENABLED) != 0, "AntiHunger flag");
			require(!state.toggleAntiHunger(), "Disable AntiHunger");
			require(state.toggleNoFog(), "Enable NoFog");
			require((state.flags() & NativeCheatState.NO_FOG_ENABLED) != 0, "NoFog flag");
			require(!state.toggleNoFog(), "Disable NoFog");
			require(state.toggleAutoRespawn(), "Enable AutoRespawn");
			require((state.flags() & NativeCheatState.AUTO_RESPAWN_ENABLED) != 0, "AutoRespawn flag");
			require(!state.toggleAutoRespawn(), "Disable AutoRespawn");
			require(state.toggleAntiAfk(), "Enable AntiAFK");
			require((state.flags() & NativeCheatState.ANTI_AFK_ENABLED) != 0, "AntiAFK flag");
			require(!state.toggleAntiAfk(), "Disable AntiAFK");
			require(state.toggleAutoGap(), "Enable AutoGap");
			require((state.flags() & NativeCheatState.AUTO_GAP_ENABLED) != 0, "AutoGap flag");
			require(!state.toggleAutoGap(), "Disable AutoGap");
			require(state.toggleFreecam(), "Enable Freecam");
			require((state.flags() & NativeCheatState.FREECAM_ENABLED) != 0, "Freecam flag");
			require(!state.toggleFreecam(), "Disable Freecam");
			require(state.flags() == 0, "Extended flags cleared after disabling");

			require(state.setAutoClickCps(0) == 1, "Clamp minimum AutoClick CPS");
			require(state.setAutoClickCps(99) == 20, "Clamp maximum AutoClick CPS");
			require(state.setAutoClickCps(4) == 4, "Set AutoClick CPS");
			require(state.toggleAutoClick(), "Enable AutoClick");
			int clickActions = 0;
			for (int tick = 0; tick < 4; tick++) {
				clickActions |= state.tick(false, true, 0.1F, 0.05F, -1);
			}
			require((clickActions & NativeCheatState.AUTO_CLICK_ACTION) == 0, "AutoClick waits for CPS interval");
			for (int tick = 0; tick < 10; tick++) {
				clickActions |= state.tick(false, true, 0.1F, 0.05F, -1, false);
			}
			require((clickActions & NativeCheatState.AUTO_CLICK_ACTION) == 0, "AutoClick pauses with a screen open");
			clickActions |= state.tick(false, true, 0.1F, 0.05F, -1);
			require((clickActions & NativeCheatState.AUTO_CLICK_ACTION) != 0, "AutoClick acts at configured CPS");
			require(state.setAutoClickCps(20) == 20, "Set maximum AutoClick CPS");
			require((state.tick(false, true, 0.1F, 0.05F, -1, false)
					& NativeCheatState.AUTO_CLICK_ACTION) == 0, "Paused AutoClick does not advance at 20 CPS");
			require((state.tick(false, true, 0.1F, 0.05F, -1)
					& NativeCheatState.AUTO_CLICK_ACTION) != 0, "AutoClick acts every tick at 20 CPS");
			require(!state.toggleAutoClick(), "Disable AutoClick");
			require((state.tick(false, true, 0.1F, 0.05F, -1)
					& NativeCheatState.AUTO_CLICK_ACTION) == 0, "Disabled AutoClick does not act");

			require(state.toggleFly(false, false), "Enable fly");
			require(state.toggleSpeed(0.1F, 0.05F), "Enable speed");
			require(state.toggleFullbright(), "Enable fullbright");
			require(state.toggleNoclip(false, false, false), "Enable noclip for reapply");
			require(state.toggleXray(), "Enable XRay for reset");
			require(state.toggleReach(4.5F, 3.0F), "Enable reach for reapply");
			require(state.toggleNoFall(1.0F), "Enable NoFall for reapply");
			require(state.toggleFastBreak(1.0F), "Enable FastBreak for reapply");
			require(state.toggleAutoSprint(), "Enable AutoSprint for reapply");
			require(state.toggleHighJump(0.42F), "Enable HighJump for reapply");
			require(state.toggleStep(0.6F), "Enable Step for reapply");
			require(state.toggleAutoClick(), "Enable AutoClick for reapply");
			require(state.flySnapshot() != null, "Fly snapshot present");
			require(!state.flySnapshot().mayfly() && !state.flySnapshot().flying(), "Fly snapshot values");
			require(state.speedSnapshot() != null, "Speed snapshot present");
			require(Float.compare(state.speedSnapshot().movementSpeed(), 0.1F) == 0, "Movement snapshot");
			require(Float.compare(state.speedSnapshot().flyingSpeed(), 0.05F) == 0, "Flying snapshot");
			state.setSpeedLevel(2);
			state.setAutoClickCps(1);

			int actions = 0;
			for (int tick = 0; tick < NativeCheatState.REAPPLY_INTERVAL; tick++) {
				actions |= state.tick(false, false, 0.1F, 0.05F, -1);
			}
			int expected = NativeCheatState.REAPPLY_FLY
					| NativeCheatState.REAPPLY_SPEED
					| NativeCheatState.REAPPLY_FULLBRIGHT
					| NativeCheatState.REAPPLY_NOCLIP
					| NativeCheatState.REAPPLY_REACH
					| NativeCheatState.REAPPLY_NO_FALL
					| NativeCheatState.REAPPLY_FAST_BREAK
					| NativeCheatState.REAPPLY_HIGH_JUMP
					| NativeCheatState.REAPPLY_STEP;
			require((actions & expected) == expected, "Reapply flags");

			require(!state.toggleFly(true, true), "Disable fly");
			require(!state.toggleSpeed(0.25F, 0.125F), "Disable speed");
			require(!state.toggleFullbright(), "Disable fullbright");
			require(!state.toggleNoclip(true, true, true), "Disable noclip after reapply");
			require(!state.toggleXray(), "Disable XRay after reapply");
			require(!state.toggleReach(9.0F, 6.0F), "Disable reach after reapply");
			require(!state.toggleNoFall(0.0F), "Disable NoFall after reapply");
			require(!state.toggleFastBreak(3.0F), "Disable FastBreak after reapply");
			require(!state.toggleAutoSprint(), "Disable AutoSprint after reapply");
			require(!state.toggleHighJump(0.63F), "Disable HighJump after reapply");
			require(!state.toggleStep(2.0F), "Disable Step after reapply");
			require(!state.toggleAutoClick(), "Disable AutoClick after reapply");
			require(state.flags() == 0, "Disabled flags");

			state.setSpeedLevel(3);
			state.setAutoClickCps(20);
			state.toggleSpeed(0.1F, 0.05F);
			state.toggleNoclip(false, false, false);
			state.toggleXray();
			state.toggleReach(4.5F, 3.0F);
			state.toggleNoFall(1.0F);
			state.toggleFastBreak(1.0F);
			state.toggleAutoSprint();
			state.toggleHighJump(0.42F);
			state.toggleStep(0.6F);
			state.toggleFakeLag();
			state.toggleEntityEsp();
			state.toggleBlockEsp();
			state.toggleAutoClick();
			state.toggleAutoCrit();
			state.toggleAutoBreachSwap();
			state.toggleAutoMace();
			state.toggleAutoEat();
			state.toggleAutoTotem();
			state.toggleInvMove();
			state.toggleHitboxSize();
			state.toggleAutoAttack();
			state.toggleAutoCraft();
			state.toggleAutoStunSlam();
			state.toggleAimAssist();
			state.toggleAntiHunger();
			state.toggleNoFog();
			state.toggleAutoRespawn();
			state.toggleAntiAfk();
			state.toggleAutoGap();
			state.toggleFreecam();
			state.reset();
			require(state.flags() == 0, "Reset flags");
			require(state.flySnapshot() == null && state.speedSnapshot() == null, "Reset clears fly and speed snapshots");
			require(state.noclipSnapshot() == null && state.reachSnapshot() == null, "Reset clears noclip and reach snapshots");
			require(state.noFallSnapshot() == null && state.fastBreakSnapshot() == null, "Reset clears NoFall and FastBreak snapshots");
			require(state.highJumpSnapshot() == null && state.stepSnapshot() == null, "Reset clears HighJump and Step snapshots");
			require(Float.compare(state.speedMultiplier(), 10.0F) == 0, "Reset preserves speed level");
			require(state.toggleAutoClick(), "Re-enable AutoClick after reset");
			require((state.tick(false, true, 0.1F, 0.05F, -1)
					& NativeCheatState.AUTO_CLICK_ACTION) != 0, "Reset preserves AutoClick CPS");
		}
		System.out.println("JNI smoke test passed.");
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
