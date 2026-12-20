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
		require(CheatController.canAutoClick(true, false), "Allow AutoClick for living players");
		require(!CheatController.canAutoClick(false, false), "Pause AutoClick while dead");
		require(!CheatController.canAutoClick(true, true), "Pause AutoClick for spectators");
		require(!CheatController.canAutoClick(false, true), "Pause AutoClick for dead spectators");
		require(CheatController.canAutoClick(false, true, false, false), "Allow AutoClick timer and execution");
		require(!CheatController.canAutoClick(true, true, false, false), "Pause AutoClick timer with a screen");
		require(!CheatController.canAutoClick(false, false, false, false), "Pause AutoClick timer while dead");
		require(!CheatController.canAutoClick(false, true, true, false), "Pause AutoClick timer for spectators");
		require(!CheatController.canAutoClick(false, true, false, true), "Pause AutoClick timer during Kill Aura");
		require(ShaderZenMenuScreen.parseRgb("#12aBcF") == 0x12ABCf, "Parse custom ESP color");
		require(ShaderZenMenuScreen.parseRgb("FFFFFF") == 0xFFFFFF, "Parse color without hash");
		require(ShaderZenMenuScreen.parseRgb("000000") == 0, "Parse black ESP color");
		rejectRgb("#FFF");
		rejectRgb("GG0000");
		rejectRgb("+FFFFF");
		rejectRgb("1234567");
		rejectRgb(null);
		System.out.println("Menu input smoke test passed.");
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
