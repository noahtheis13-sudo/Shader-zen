package de.noahtheis13.shaderzen.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.input.KeyEvent;

public final class MenuInputSmoke {
	private MenuInputSmoke() {
	}

	public static void main(String[] args) {
		KeyEvent f6 = keyEvent(InputConstants.KEY_F6);
		KeyEvent f7 = keyEvent(InputConstants.KEY_F7);
		KeyEvent m = keyEvent(InputConstants.KEY_M);
		KeyMapping menuKey = new KeyMapping(
				"rustperf.test.menu",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_F6,
				KeyMapping.Category.MISC
		);
		KeyMapping masterKey = new KeyMapping(
				"rustperf.test.master",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_M,
				KeyMapping.Category.MISC
		);

		require(ShaderZenMenuScreen.matchesMenuKey(menuKey, f6), "Default menu key");
		require(!ShaderZenMenuScreen.matchesMenuKey(menuKey, f7), "Reject unrelated menu key");
		require(ShaderZenMenuScreen.matchesMasterKey(masterKey, m, false), "Default master key");
		require(!ShaderZenMenuScreen.matchesMasterKey(masterKey, m, true), "Preserve text input");

		menuKey.setKey(InputConstants.getKey(f7));
		masterKey.setKey(InputConstants.getKey(f6));
		require(ShaderZenMenuScreen.matchesMenuKey(menuKey, f7), "Rebound menu key");
		require(!ShaderZenMenuScreen.matchesMenuKey(menuKey, f6), "Old menu key no longer matches");
		require(ShaderZenMenuScreen.matchesMasterKey(masterKey, f6, false), "Rebound master key");
		require(!ShaderZenMenuScreen.matchesMasterKey(masterKey, m, false), "Old master key no longer matches");

		menuKey.setKey(InputConstants.UNKNOWN);
		require(!ShaderZenMenuScreen.matchesMenuKey(menuKey, f7), "Unbound menu key");
		require(ShaderZenMenuScreen.clampScrollOffset(-10, 500, 100) == 0, "Clamp negative scroll");
		require(ShaderZenMenuScreen.clampScrollOffset(50, 500, 100) == 50, "Preserve valid scroll");
		require(ShaderZenMenuScreen.clampScrollOffset(999, 500, 100) == 400, "Clamp maximum scroll");
		require(ShaderZenMenuScreen.clampScrollOffset(999, 50, 100) == 0, "Clamp short content");
		require(ShaderZenMenuScreen.clampScrollOffset(Double.POSITIVE_INFINITY, 500, 100) == 400,
				"Clamp infinite scroll");
		require(ShaderZenMenuScreen.contentTopOffset(240) == 60, "Compact header on short screens");
		require(ShaderZenMenuScreen.footerBottomOffset(240) == 30, "Compact footer on short screens");
		require(ShaderZenMenuScreen.pageHeadingHeight(240) == 24, "Compact page heading on short screens");
		require(ShaderZenMenuScreen.contentTopOffset(500) == 70, "Regular header on tall screens");
		require(ShaderZenMenuScreen.footerBottomOffset(500) == 36, "Regular footer on tall screens");
		require(ShaderZenMenuScreen.pageHeadingHeight(500) == 32, "Regular page heading on tall screens");
		require(ShaderZenMenuScreen.isValidPage("features"), "Features page");
		require(ShaderZenMenuScreen.isValidPage("esp"), "ESP page");
		require(ShaderZenMenuScreen.isValidPage("blocks"), "XRay page");
		require(ShaderZenMenuScreen.isValidPage("extras"), "Extras page");
		require(ShaderZenMenuScreen.isValidPage("combat"), "Combat page");
		require(!ShaderZenMenuScreen.isValidPage("values"), "Remove redundant values page");
		require(CheatController.canAutoClick(true, false), "Allow AutoClick for living players");
		require(!CheatController.canAutoClick(false, false), "Pause AutoClick while dead");
		require(!CheatController.canAutoClick(true, true), "Pause AutoClick for spectators");
		require(!CheatController.canAutoClick(false, true), "Pause AutoClick for dead spectators");
		require(CheatController.canAutoClick(false, true, false, false), "Allow AutoClick timer and execution");
		require(!CheatController.canAutoClick(true, true, false, false), "Pause AutoClick timer with a screen");
		require(!CheatController.canAutoClick(false, false, false, false), "Pause AutoClick timer while dead");
		require(!CheatController.canAutoClick(false, true, true, false), "Pause AutoClick timer for spectators");
		require(!CheatController.canAutoClick(false, true, false, true), "Pause AutoClick timer during Kill Aura");
		String[] features = {
			"fly", "speed", "fullbright", "freecam", "noclip", "xray", "reach", "no_fall", "fast_break",
			"auto_sprint", "high_jump", "step", "fake_lag", "entity_esp", "block_esp", "auto_click",
			"auto_crit", "auto_breach_swap", "auto_mace", "auto_eat", "auto_totem", "no_fog", "auto_gap",
			"inv_move", "hitbox_size", "auto_attack", "auto_craft", "anti_hunger", "auto_respawn",
			"anti_afk", "auto_stun_slam", "aim_assist"
		};
		for (String feature : features) {
			require(ShaderZenMenuScreen.detailRows(feature) >= 1, "Missing cheat detail: " + feature);
		}
		require(ShaderZenMenuScreen.detailRows("fly") == 1, "Simple cheat detail has its toggle");
		require(ShaderZenMenuScreen.detailRows("auto_crit") == 1, "AutoCrit detail has its toggle");
		require(ShaderZenMenuScreen.detailRows("speed") == 2, "Speed detail includes its multiplier");
		require(ShaderZenMenuScreen.detailRows("freecam") == 8,
				"Freecam detail includes sprint, mouse sensitivity, settings and camera reset");
		require(ShaderZenMenuScreen.detailRows("fake_lag") == 2, "FakeLag detail includes its slider");
		require(ShaderZenMenuScreen.detailRows("auto_click") == 2, "AutoClick detail includes its CPS slider");
		require(ShaderZenMenuScreen.detailRows("auto_respawn") == 2,
				"AutoRespawn detail includes its interval slider");
		require(ShaderZenMenuScreen.detailRows("anti_afk") == 2, "AntiAFK detail includes its interval slider");
		require(ShaderZenMenuScreen.detailRows("auto_attack") == 3, "Kill Aura detail includes range and CPS");
		require(ShaderZenMenuScreen.detailRows("aim_assist") == 6,
				"Aim Assist detail includes range, strength, FOV, maximum step and target margin");
		require(ShaderZenMenuScreen.detailRows("auto_gap") == 3,
				"AutoGap detail includes health and cooldown sliders");
		require(ShaderZenMenuScreen.detailRows("hitbox_size") == 3, "Hitbox detail includes height and width");
		require(ShaderZenMenuScreen.detailRows("entity_esp") == 29,
				"Entity ESP detail includes targets, extended rendering and override reset");
		require(ShaderZenMenuScreen.detailRows("block_esp") == 29,
				"Block ESP detail includes targets, extended rendering and override reset");
		require(ShaderZenMenuScreen.detailRows("xray") == 4,
				"XRay detail includes its block list and clipboard format");
		require(ShaderZenMenuScreen.detailRows("auto_craft") == 8,
				"AutoCraft detail includes interval, recipe, transfer, reset, history and history clear");
		require(ShaderZenMenuScreen.parseRgb("#12aBcF") == 0x12ABCf, "Parse custom ESP color");
		require(ShaderZenMenuScreen.parseRgb("FFFFFF") == 0xFFFFFF, "Parse color without hash");
		require(ShaderZenMenuScreen.parseRgb("000000") == 0, "Parse black ESP color");
		rejectRgb("#FFF");
		rejectRgb("GG0000");
		rejectRgb("+FFFFF");
		rejectRgb("1234567");
		rejectRgb(null);
		require(ShaderZenMenuScreen.parseEspRange(" 64 ") == 64, "Parse override ESP range");
		require(ShaderZenMenuScreen.parseEspRange("1") == 1, "Minimum override ESP range");
		require(ShaderZenMenuScreen.parseEspRange("1000") == 1000, "Maximum override ESP range");
		rejectRange(null);
		rejectRange("");
		rejectRange("abc");
		rejectRange("1.5");
		rejectRange("0");
		rejectRange("1001");
		require(CheatConfig.normalizeIdentifier(" example:custom_block ").equals("example:custom_block"),
				"Normalize custom ESP identifier");
		require(ShaderZenMenuScreen.espTargetStatusKey(true, true).equals("menu.shaderzen.esp_added"),
				"Manual ESP add status");
		require(ShaderZenMenuScreen.espTargetStatusKey(true, false).equals("menu.shaderzen.esp_duplicate"),
				"Duplicate manual ESP status");
		require(ShaderZenMenuScreen.espTargetStatusKey(false, true).equals("menu.shaderzen.esp_removed"),
				"Manual ESP remove status");
		require(ShaderZenMenuScreen.espTargetStatusKey(false, false).equals("menu.shaderzen.esp_not_present"),
				"Missing manual ESP status");
		rejectIdentifier(null);
		rejectIdentifier(" ");
		rejectIdentifier("not a valid id");
		System.out.println("Menu input smoke test passed.");
	}

	private static void rejectRange(String value) {
		boolean rejected = false;
		try {
			ShaderZenMenuScreen.parseEspRange(value);
		} catch (IllegalArgumentException exception) {
			rejected = true;
		}
		require(rejected, "Reject invalid ESP range: " + value);
	}

	private static void rejectIdentifier(String value) {
		boolean rejected = false;
		try {
			CheatConfig.normalizeIdentifier(value);
		} catch (IllegalArgumentException exception) {
			rejected = true;
		}
		require(rejected, "Reject invalid ESP identifier: " + value);
	}

	private static void rejectRgb(String value) {
		boolean rejected = false;
		try {
			ShaderZenMenuScreen.parseRgb(value);
		} catch (IllegalArgumentException exception) {
			rejected = true;
		}
		require(rejected, "Reject invalid RGB color: " + value);
	}

	private static KeyEvent keyEvent(int key) {
		return new KeyEvent(key, key, 0);
	}

	private static void require(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
