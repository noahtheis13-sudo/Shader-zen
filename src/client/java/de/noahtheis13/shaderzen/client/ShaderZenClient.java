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
import net.minecraft.client.gui.components.EditBox;

public class ShaderZenClient implements ClientModInitializer {
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(ShaderZen.id("cheats"));

	private final CheatConfig config = new CheatConfig();
	private final CheatController controller = new CheatController(config);
	private final CheatHud hud = new CheatHud(controller, config);
	private final CoordsHud coordsHud = new CoordsHud(config);
	private final EspHud espHud = new EspHud(controller, config);
	private KeyMapping menuKey;
	private KeyMapping masterKey;

	@Override
	public void onInitializeClient() {
		CombatAttackState.initialize(controller::flags);
		menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.shaderzen.menu",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_F6,
				CATEGORY
		));
		masterKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.shaderzen.panic",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_M,
				CATEGORY
		));

		ClientTickEvents.END_CLIENT_TICK.register(this::onEndTick);
		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> controller.close());
		HudElementRegistry.addLast(ShaderZen.id("cheats_hud"), hud);
		HudElementRegistry.addLast(ShaderZen.id("coords_hud"), coordsHud);
		HudElementRegistry.addLast(ShaderZen.id("esp_hud"), espHud);
	}

	private void onEndTick(Minecraft minecraft) {
		while (menuKey.consumeClick()) {
			if (minecraft.gui.screen() instanceof ShaderZenMenuScreen) {
				minecraft.gui.setScreen(null);
			} else if (minecraft.gui.screen() == null) {
				minecraft.gui.setScreen(new ShaderZenMenuScreen(minecraft, controller, config, menuKey, masterKey));
			}
		}
		while (masterKey.consumeClick()) {
			if (!(minecraft.gui.screen() instanceof ShaderZenMenuScreen) && !isTextInputFocused(minecraft)) {
				controller.toggleMaster(minecraft);
			}
		}
		controller.tick(minecraft);
	}

	private static boolean isTextInputFocused(Minecraft minecraft) {
		return minecraft.gui.screen() != null && minecraft.gui.screen().getFocused() instanceof EditBox;
	}
}
