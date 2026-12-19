package de.noahtheis13.shaderzen.client;

import com.mojang.blaze3d.platform.InputConstants;
import de.noahtheis13.shaderzen.client.rust.NativeCheatState;
import java.util.Arrays;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public final class ShaderZenMenuScreen extends Screen {
	private static final int ROW_HEIGHT = 20;
	private final CheatController controller;
	private final CheatConfig config;
	private int page;
	private EditBox blockListEditor;
	private EditBox recipeEditor;
	private Component listStatus;
	private int listStatusColor = 0xFF55FF55;

	public ShaderZenMenuScreen(Minecraft minecraft, CheatController controller, CheatConfig config) {
		super(minecraft, minecraft.font, Component.translatable("menu.shaderzen.title"));
		this.controller = controller;
		this.config = config;
	}

	@Override
	protected void init() {
		buildWidgets();
	}

	private void buildWidgets() {
		blockListEditor = null;
		recipeEditor = null;
		int tabWidth = Math.min(90, (width - 40) / 5);
		int tabsWidth = tabWidth * 5 + 16;
		int tabX = (width - tabsWidth) / 2;
		String[] tabs = {"features", "values", "blocks", "extras", "combat"};
		for (int index = 0; index < tabs.length; index++) {
			int pageIndex = index;
			addButton(
					tabX + index * (tabWidth + 4),
					22,
					tabWidth,
					"menu.shaderzen.tab." + tabs[index],
					() -> setPage(pageIndex)
			);
		}
		if (page == 0) {
			buildFeaturePage();
		} else if (page == 1) {
			buildValuePage();
		} else if (page == 2) {
			buildBlockListPage();
		} else if (page == 3) {
			buildExtrasPage();
		} else {
			buildCombatPage();
		}
		addButton(10, height - 25, 90, "menu.shaderzen.close", this::onClose);
		addButton(width - 110, height - 25, 100, "menu.shaderzen.panic", () -> {
			controller.panic(minecraft);
			rebuildWidgets();
		});
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		extractTransparentBackground(graphics);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		graphics.centeredText(font, title, width / 2, 8, 0xFFFFFFFF);
		if (page == 2) {
			graphics.centeredText(
					font,
					Component.translatable("menu.shaderzen.list_help"),
					width / 2,
					82,
					0xFFAAAAAA
			);
			if (listStatus != null) {
				graphics.centeredText(font, listStatus, width / 2, 108, listStatusColor);
			}
		} else if (page == 3 && listStatus != null) {
			graphics.centeredText(font, listStatus, width / 2, 205, listStatusColor);
		}
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.shortcutKey() == InputConstants.KEY_F6) {
			onClose();
			return true;
		}
		boolean editing = (blockListEditor != null && blockListEditor.isFocused())
				|| (recipeEditor != null && recipeEditor.isFocused());
		if (!editing && event.shortcutKey() == InputConstants.KEY_M) {
			controller.toggleMaster(minecraft);
			rebuildWidgets();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(null);
	}

	private void buildFeaturePage() {
		int columnWidth = Math.min(190, (width - 30) / 2);
		int left = (width - (columnWidth * 2 + 10)) / 2;
		int right = left + columnWidth + 10;
		int top = 50;
		addToggle(left, top, "fly", NativeCheatState.FLY_ENABLED, controller::toggleFly);
		addToggle(left, top + 20, "speed", NativeCheatState.SPEED_ENABLED, controller::toggleSpeed);
		addToggle(left, top + 40, "fullbright", NativeCheatState.FULLBRIGHT_ENABLED, controller::toggleFullbright);
		addToggle(left, top + 60, "noclip", NativeCheatState.NOCLIP_ENABLED, controller::toggleNoclip);
		addToggle(left, top + 80, "xray", NativeCheatState.XRAY_ENABLED, controller::toggleXray);
		addToggle(left, top + 100, "reach", NativeCheatState.REACH_ENABLED, controller::toggleReach);
		addToggle(left, top + 120, "no_fall", NativeCheatState.NO_FALL_ENABLED, controller::toggleNoFall);
		addToggle(left, top + 140, "fast_break", NativeCheatState.FAST_BREAK_ENABLED, controller::toggleFastBreak);
		addToggle(right, top, "auto_sprint", NativeCheatState.AUTO_SPRINT_ENABLED, controller::toggleAutoSprint);
		addToggle(right, top + 20, "high_jump", NativeCheatState.HIGH_JUMP_ENABLED, controller::toggleHighJump);
		addToggle(right, top + 40, "step", NativeCheatState.STEP_ENABLED, controller::toggleStep);
		addToggle(right, top + 60, "fake_lag", NativeCheatState.FAKE_LAG_ENABLED, controller::toggleFakeLag);
		addToggle(right, top + 80, "entity_esp", NativeCheatState.ENTITY_ESP_ENABLED, controller::toggleEntityEsp);
		addToggle(right, top + 100, "block_esp", NativeCheatState.BLOCK_ESP_ENABLED, controller::toggleBlockEsp);
		addToggle(right, top + 120, "auto_click", NativeCheatState.AUTO_CLICK_ENABLED, controller::toggleAutoClick);
		addRenderableWidget(Button.builder(featureLabel("hud", config.hudEnabled()), button -> {
			controller.toggleHud(minecraft);
			rebuildWidgets();
		}).bounds(right, top + 140, columnWidth, ROW_HEIGHT).build());
	}

	private void buildValuePage() {
		int columnWidth = Math.min(190, (width - 30) / 2);
		int left = (width - (columnWidth * 2 + 10)) / 2;
		int right = left + columnWidth + 10;
		int top = 50;
		addValue(left, top, "speed", () -> format(controller.speedMultiplier(), 1), () -> {
			config.cycleSpeedLevel();
			controller.settingsChanged(minecraft);
		});
		addValue(right, top, "reach", () -> format(config.reachMultiplier(), 2), () -> {
			config.cycleReachLevel();
			controller.settingsChanged(minecraft);
		});
		addValue(left, top + 20, "fast_break", () -> format(config.fastBreakMultiplier(), 1), () -> {
			config.cycleFastBreakLevel();
			controller.settingsChanged(minecraft);
		});
		addValue(right, top + 20, "high_jump", () -> format(config.highJumpMultiplier(), 2), () -> {
			config.cycleHighJumpLevel();
			controller.settingsChanged(minecraft);
		});
		addValue(left, top + 40, "step", () -> format(config.stepHeightBlocks(), 1), () -> {
			config.cycleStepHeight();
			controller.settingsChanged(minecraft);
		});
		addRange(
				right,
				top + 40,
				"auto_click_cps",
				CheatConfig.AUTO_CLICK_CPS_MIN,
				CheatConfig.AUTO_CLICK_CPS_MAX,
				config.autoClickCps(),
				value -> {
					config.setAutoClickCps(value);
					controller.settingsChanged(minecraft);
				}
		);
		addRange(
				left,
				top + 60,
				"fake_lag_ticks",
				CheatConfig.FAKE_LAG_TICKS_MIN,
				CheatConfig.FAKE_LAG_TICKS_MAX,
				config.fakeLagTicks(),
				value -> {
					config.setFakeLagTicks(value);
					controller.settingsChanged(minecraft);
				}
		);
		addValue(right, top + 60, "entity_esp_range", () -> format(config.entityEspRange(), 0), () -> {
			config.cycleEntityEspRange();
			controller.settingsChanged(minecraft);
		});
		addValue(left, top + 80, "block_esp_range", () -> Integer.toString(config.blockEspRange()), () -> {
			config.cycleBlockEspRange();
			controller.settingsChanged(minecraft);
		});
		addValue(right, top + 80, "auto_attack_range", () -> format(config.autoAttackRange(), 0), () -> {
			config.cycleAutoAttackRange();
			controller.settingsChanged(minecraft);
		});
		addValue(left, top + 100, "auto_attack_cps", () -> Integer.toString(config.autoAttackCps()), () -> {
			config.cycleAutoAttackCps();
			controller.settingsChanged(minecraft);
		});
		addValue(right, top + 100, "auto_eat_food", () -> Integer.toString(config.autoEatFoodLevel()), () -> {
			config.cycleAutoEatFoodLevel();
			controller.settingsChanged(minecraft);
		});
		addValue(left, top + 120, "auto_totem_health", () -> format(config.autoTotemHealth(), 0), () -> {
			config.cycleAutoTotemHealth();
			controller.settingsChanged(minecraft);
		});
		addValue(right, top + 120, "hitbox_scale", () -> format(config.hitboxScale(), 2), () -> {
			config.cycleHitboxScale();
			controller.settingsChanged(minecraft);
		});
		addValue(left, top + 140, "auto_craft_interval", () -> Integer.toString(config.autoCraftIntervalTicks()), () -> {
			config.cycleAutoCraftInterval();
			controller.settingsChanged(minecraft);
		});
	}

	private void buildExtrasPage() {
		int columnWidth = Math.min(190, (width - 30) / 2);
		int left = (width - (columnWidth * 2 + 10)) / 2;
		int right = left + columnWidth + 10;
		int top = 50;
		addToggle(left, top, "auto_crit", NativeCheatState.AUTO_CRIT_ENABLED, controller::toggleAutoCrit);
		addToggle(left, top + 20, "auto_breach_swap", NativeCheatState.AUTO_BREACH_SWAP_ENABLED, controller::toggleAutoBreachSwap);
		addToggle(left, top + 40, "auto_mace", NativeCheatState.AUTO_MACE_ENABLED, controller::toggleAutoMace);
		addToggle(left, top + 60, "auto_eat", NativeCheatState.AUTO_EAT_ENABLED, controller::toggleAutoEat);
		addToggle(left, top + 80, "auto_totem", NativeCheatState.AUTO_TOTEM_ENABLED, controller::toggleAutoTotem);
		addToggle(right, top, "inv_move", NativeCheatState.INV_MOVE_ENABLED, controller::toggleInvMove);
		addToggle(right, top + 20, "hitbox_size", NativeCheatState.HITBOX_SIZE_ENABLED, controller::toggleHitboxSize);
		addToggle(right, top + 40, "auto_attack", NativeCheatState.AUTO_ATTACK_ENABLED, controller::toggleAutoAttack);
		addToggle(right, top + 60, "auto_craft", NativeCheatState.AUTO_CRAFT_ENABLED, controller::toggleAutoCraft);
		addToggle(right, top + 80, "anti_hunger", NativeCheatState.ANTI_HUNGER_ENABLED, controller::toggleAntiHunger);
		addToggle(left, top + 100, "no_fog", NativeCheatState.NO_FOG_ENABLED, controller::toggleNoFog);
		recipeEditor = new EditBox(
				font,
				20,
				178,
				width - 200,
				ROW_HEIGHT,
				Component.translatable("menu.shaderzen.recipe_label")
		);
		recipeEditor.setMaxLength(256);
		recipeEditor.setHint(Component.translatable("menu.shaderzen.recipe_hint"));
		recipeEditor.setValue(config.autoCraftRecipe());
		addRenderableWidget(recipeEditor);
		addButton(width - 170, 178, 150, "menu.shaderzen.save_recipe", this::saveRecipe);
	}

	private void buildCombatPage() {
		int columnWidth = Math.min(190, (width - 30) / 2);
		int left = (width - (columnWidth * 2 + 10)) / 2;
		int right = left + columnWidth + 10;
		int top = 50;
		addToggle(left, top, "auto_stun_slam", NativeCheatState.AUTO_STUN_SLAM_ENABLED, controller::toggleAutoStunSlam);
		addToggle(right, top, "aim_assist", NativeCheatState.AIM_ASSIST_ENABLED, controller::toggleAimAssist);
		addValue(left, top + 40, "aim_assist_range", () -> format(config.aimAssistRange(), 0), () -> {
			config.cycleAimAssistRange();
			controller.settingsChanged(minecraft);
		});
		addValue(right, top + 40, "aim_assist_strength", () -> format(config.aimAssistStrength() * 100.0F, 0), () -> {
			config.cycleAimAssistStrength();
			controller.settingsChanged(minecraft);
		});
	}

	private void buildBlockListPage() {
		int x = 20;
		int editorWidth = width - 40;
		blockListEditor = new EditBox(
				font,
				x,
				52,
				editorWidth,
				ROW_HEIGHT,
				Component.translatable("menu.shaderzen.block_list")
		);
		blockListEditor.setMaxLength(32767);
		blockListEditor.setHint(Component.translatable("menu.shaderzen.list_hint"));
		blockListEditor.setValue(String.join(", ", config.xrayBlockIds()));
		addRenderableWidget(blockListEditor);
		addButton(x, 122, 110, "menu.shaderzen.save_list", this::saveBlockList);
		addButton(x + 116, 122, 110, "menu.shaderzen.reset_list", () -> {
			config.resetXrayBlockIds();
			controller.settingsChanged(minecraft);
			listStatus = Component.translatable("menu.shaderzen.list_reset");
			listStatusColor = 0xFF55FF55;
			rebuildWidgets();
		});
	}

	private void saveRecipe() {
		try {
			config.setAutoCraftRecipe(recipeEditor.getValue());
			controller.settingsChanged(minecraft);
			listStatus = Component.translatable("menu.shaderzen.recipe_saved");
			listStatusColor = 0xFF55FF55;
		} catch (IllegalArgumentException exception) {
			listStatus = Component.translatable("menu.shaderzen.recipe_invalid");
			listStatusColor = 0xFFFF5555;
		}
	}

	private void saveBlockList() {
		try {
			String value = blockListEditor.getValue().trim();
			config.setXrayBlockIds(Arrays.asList(value.split("[,\\s]+")));
			controller.settingsChanged(minecraft);
			listStatus = Component.translatable("menu.shaderzen.list_saved");
			listStatusColor = 0xFF55FF55;
		} catch (IllegalArgumentException exception) {
			listStatus = Component.translatable("menu.shaderzen.list_invalid");
			listStatusColor = 0xFFFF5555;
		}
	}

	private void addToggle(int x, int y, String feature, long flag, Consumer<Minecraft> toggle) {
		boolean enabled = (controller.flags() & flag) != 0;
		addRenderableWidget(Button.builder(featureLabel(feature, enabled), button -> {
			toggle.accept(minecraft);
			rebuildWidgets();
		}).bounds(x, y, Math.min(190, (width - 30) / 2), ROW_HEIGHT).build());
	}

	private void addRange(int x, int y, String setting, int min, int max, int value, IntConsumer onChange) {
		addRenderableWidget(new IntRangeSlider(
				x,
				y,
				Math.min(190, (width - 30) / 2),
				ROW_HEIGHT,
				setting,
				min,
				max,
				value,
				onChange
		));
	}

	private void addValue(int x, int y, String setting, Supplier<String> value, Runnable cycle) {
		Component label = Component.translatable(
				"menu.shaderzen.value",
				Component.translatable("value.shaderzen." + setting),
				value.get()
		);
		addRenderableWidget(Button.builder(label, button -> {
			cycle.run();
			rebuildWidgets();
		}).bounds(x, y, Math.min(190, (width - 30) / 2), ROW_HEIGHT).build());
	}

	private void addButton(int x, int y, int width, String translation, Runnable action) {
		addRenderableWidget(Button.builder(Component.translatable(translation), button -> action.run())
				.bounds(x, y, width, ROW_HEIGHT)
				.build());
	}

	private void setPage(int newPage) {
		page = newPage;
		listStatus = null;
		rebuildWidgets();
	}

	private static Component featureLabel(String feature, boolean enabled) {
		return Component.translatable(
				"menu.shaderzen.feature_state",
				Component.translatable("feature.shaderzen." + feature),
				Component.translatable(enabled ? "menu.shaderzen.on" : "menu.shaderzen.off")
		);
	}

	private static String format(float value, int decimals) {
		return String.format(Locale.ROOT, "%." + decimals + "f", value);
	}
}
