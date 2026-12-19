package de.noahtheis13.shaderzen.client;

import com.mojang.blaze3d.platform.InputConstants;
import de.noahtheis13.shaderzen.ShaderZen;
import de.noahtheis13.shaderzen.client.esp.EspHud;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public class ShaderZenClient implements ClientModInitializer {
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(ShaderZen.id("cheats"));

	private final CheatConfig config = new CheatConfig();
	private final CheatController controller = new CheatController(config);
	private final CheatHud hud = new CheatHud(controller, config);
	private final EspHud espHud = new EspHud(controller, config);
	private KeyMapping flyKey;
	private KeyMapping speedKey;
	private KeyMapping fullbrightKey;
	private KeyMapping noclipKey;
	private KeyMapping xrayKey;
	private KeyMapping reachKey;
	private KeyMapping noFallKey;
	private KeyMapping fastBreakKey;
	private KeyMapping autoSprintKey;
	private KeyMapping highJumpKey;
	private KeyMapping stepKey;
	private KeyMapping fakeLagKey;
	private KeyMapping entityEspKey;
	private KeyMapping blockEspKey;
	private KeyMapping autoClickKey;
	private KeyMapping reachLevelKey;
	private KeyMapping autoClickCpsKey;
	private KeyMapping speedLevelKey;
	private KeyMapping hudKey;
	private KeyMapping panicKey;

	@Override
	public void onInitializeClient() {
		flyKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.shaderzen.fly",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_R,
				CATEGORY
		));
		speedKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.shaderzen.speed",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_V,
				CATEGORY
		));
		fullbrightKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.shaderzen.fullbright",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_B,
				CATEGORY
		));
		noclipKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.shaderzen.noclip",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_J,
				CATEGORY
		));
		xrayKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.shaderzen.xray",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_X,
				CATEGORY
		));
		reachKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.shaderzen.reach",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_K,
				CATEGORY
		));
		noFallKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.shaderzen.no_fall",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_I,
				CATEGORY
		));
		fastBreakKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.shaderzen.fast_break",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_Z,
				CATEGORY
		));
		autoSprintKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.shaderzen.auto_sprint",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_F6,
				CATEGORY
		));
		highJumpKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.shaderzen.high_jump",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_F7,
				CATEGORY
		));
		stepKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.shaderzen.step",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_F8,
				CATEGORY
		));
		fakeLagKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.shaderzen.fake_lag",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_F9,
				CATEGORY
		));
		entityEspKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.shaderzen.entity_esp",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_F10,
				CATEGORY
		));
		blockEspKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.shaderzen.block_esp",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_F12,
				CATEGORY
		));
		autoClickKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.shaderzen.auto_click",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_C,
				CATEGORY
		));
		reachLevelKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.shaderzen.reach_level",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_Y,
				CATEGORY
		));
		autoClickCpsKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.shaderzen.auto_click_cps",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_U,
				CATEGORY
		));
		speedLevelKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.shaderzen.speed_level",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_N,
				CATEGORY
		));
		hudKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.shaderzen.hud",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_H,
				CATEGORY
		));
		panicKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.shaderzen.panic",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_M,
				CATEGORY
		));

		ClientTickEvents.END_CLIENT_TICK.register(this::onEndTick);
		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> controller.close());
		HudElementRegistry.addLast(ShaderZen.id("cheats_hud"), hud);
		HudElementRegistry.addLast(ShaderZen.id("esp_hud"), espHud);
	}

	private void onEndTick(Minecraft minecraft) {
		while (flyKey.consumeClick()) {
			controller.toggleFly(minecraft);
		}
		while (speedKey.consumeClick()) {
			controller.toggleSpeed(minecraft);
		}
		while (fullbrightKey.consumeClick()) {
			controller.toggleFullbright(minecraft);
		}
		while (noclipKey.consumeClick()) {
			controller.toggleNoclip(minecraft);
		}
		while (xrayKey.consumeClick()) {
			controller.toggleXray(minecraft);
		}
		while (reachKey.consumeClick()) {
			controller.toggleReach(minecraft);
		}
		while (noFallKey.consumeClick()) {
			controller.toggleNoFall(minecraft);
		}
		while (fastBreakKey.consumeClick()) {
			controller.toggleFastBreak(minecraft);
		}
		while (autoSprintKey.consumeClick()) {
			controller.toggleAutoSprint(minecraft);
		}
		while (highJumpKey.consumeClick()) {
			controller.toggleHighJump(minecraft);
		}
		while (stepKey.consumeClick()) {
			controller.toggleStep(minecraft);
		}
		while (fakeLagKey.consumeClick()) {
			controller.toggleFakeLag(minecraft);
		}
		while (entityEspKey.consumeClick()) {
			controller.toggleEntityEsp(minecraft);
		}
		while (blockEspKey.consumeClick()) {
			controller.toggleBlockEsp(minecraft);
		}
		while (autoClickKey.consumeClick()) {
			controller.toggleAutoClick(minecraft);
		}
		while (reachLevelKey.consumeClick()) {
			controller.cycleReachLevel(minecraft);
		}
		while (autoClickCpsKey.consumeClick()) {
			controller.cycleAutoClickCps(minecraft);
		}
		while (speedLevelKey.consumeClick()) {
			controller.cycleSpeedLevel(minecraft);
		}
		while (hudKey.consumeClick()) {
			controller.toggleHud(minecraft);
		}
		while (panicKey.consumeClick()) {
			controller.panic(minecraft);
		}
		controller.tick(minecraft);
	}
}
