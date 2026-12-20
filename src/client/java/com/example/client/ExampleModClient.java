package com.example.client;

import com.example.ExampleMod;
import com.example.client.gui.ClickGuiScreen;
import com.example.client.module.ModuleRegistry;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;

public class ExampleModClient implements ClientModInitializer {
	private static final ModuleRegistry MODULES = new ModuleRegistry();

	@Override
	public void onInitializeClient() {
		MODULES.initialize();
		MODULES.load();
		KeyMapping.Category category = KeyMapping.Category.register(ExampleMod.id("client"));
		KeyMapping openGui = KeyMappingHelper.registerKeyMapping(
			new KeyMapping("key.modid.click_gui", InputConstants.KEY_RSHIFT, category), KeyMappingContext.ALL);
		ClientTickEvents.END_CLIENT_TICK.register(minecraft -> {
			while (openGui.consumeClick()) {
				Screen current = minecraft.gui.screen();
				if (current instanceof ClickGuiScreen clickGui) {
					clickGui.onClose();
				} else {
					minecraft.gui.setScreen(new ClickGuiScreen(MODULES, current));
				}
			}
			MODULES.tick(minecraft);
		});
		ClientLifecycleEvents.CLIENT_STOPPING.register(minecraft -> MODULES.save());
	}
}
