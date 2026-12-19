package de.noahtheis13.shaderzen.client;

import com.mojang.blaze3d.platform.InputConstants;
import de.noahtheis13.shaderzen.ShaderZen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public class ShaderZenClient implements ClientModInitializer {
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(ShaderZen.id("cheats"));

	private final CheatController controller = new CheatController();
	private KeyMapping flyKey;
	private KeyMapping speedKey;
	private KeyMapping fullbrightKey;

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

		ClientTickEvents.END_CLIENT_TICK.register(this::onEndTick);
		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> controller.close());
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
		controller.tick(minecraft);
	}
}
