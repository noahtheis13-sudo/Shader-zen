package de.noahtheis13.shaderzen.client;

import de.noahtheis13.shaderzen.client.rust.NativeCheatState;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public final class CheatHud implements HudElement {
	private final CheatController controller;
	private final CheatConfig config;

	public CheatHud(CheatController controller, CheatConfig config) {
		this.controller = controller;
		this.config = config;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		if (!config.hudEnabled()) {
			return;
		}
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null || minecraft.gui.screen() != null) {
			return;
		}
		long flags = controller.flags();
		if ((flags & CheatController.ENABLED_FEATURES) == 0) {
			return;
		}

		List<HudLine> lines = new ArrayList<>();
		if (config.hudShowTitle()) {
			lines.add(new HudLine(titleText(false, 0), 0xFF55FFFF));
		}
		if ((flags & NativeCheatState.FLY_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable("hud.shaderzen.fly"), 0xFF55FF55));
		}
		if ((flags & NativeCheatState.SPEED_ENABLED) != 0) {
			String multiplier = String.format(Locale.ROOT, "%.1f", controller.speedMultiplier());
			lines.add(new HudLine(Component.translatable("hud.shaderzen.speed", multiplier), 0xFFFFFF55));
		}
		if ((flags & NativeCheatState.FULLBRIGHT_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable("hud.shaderzen.fullbright"), 0xFFFFFFFF));
		}
		if ((flags & NativeCheatState.FREECAM_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable(
					"hud.shaderzen.freecam",
					config.freecamSpeed(),
					config.freecamDistance()
			), 0xFF55FFFF));
		}
		if ((flags & NativeCheatState.NO_FOG_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable("hud.shaderzen.no_fog"), 0xFF55FFFF));
		}
		if ((flags & NativeCheatState.AUTO_RESPAWN_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable("hud.shaderzen.auto_respawn"), 0xFF55FF55));
		}
		if ((flags & NativeCheatState.ANTI_AFK_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable("hud.shaderzen.anti_afk"), 0xFF55AAFF));
		}
		if ((flags & NativeCheatState.NOCLIP_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable("hud.shaderzen.noclip"), 0xFF55FFFF));
		}
		if ((flags & NativeCheatState.XRAY_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable("hud.shaderzen.xray"), 0xFFFF55FF));
		}
		if ((flags & NativeCheatState.REACH_ENABLED) != 0) {
			String multiplier = String.format(Locale.ROOT, "%.2f", config.reachMultiplier());
			lines.add(new HudLine(Component.translatable("hud.shaderzen.reach", multiplier), 0xFFFFAA55));
		}
		if ((flags & NativeCheatState.NO_FALL_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable("hud.shaderzen.no_fall"), 0xFF55AAFF));
		}
		if ((flags & NativeCheatState.FAST_BREAK_ENABLED) != 0) {
			String multiplier = String.format(Locale.ROOT, "%.1f", config.fastBreakMultiplier());
			lines.add(new HudLine(Component.translatable("hud.shaderzen.fast_break", multiplier), 0xFFFFAA00));
		}
		if ((flags & NativeCheatState.AUTO_SPRINT_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable("hud.shaderzen.auto_sprint"), 0xFF55FF55));
		}
		if ((flags & NativeCheatState.HIGH_JUMP_ENABLED) != 0) {
			String multiplier = String.format(Locale.ROOT, "%.1f", config.highJumpMultiplier());
			lines.add(new HudLine(Component.translatable("hud.shaderzen.high_jump", multiplier), 0xFFFFFF55));
		}
		if ((flags & NativeCheatState.STEP_ENABLED) != 0) {
			String height = String.format(Locale.ROOT, "%.1f", config.stepHeightBlocks());
			lines.add(new HudLine(Component.translatable("hud.shaderzen.step", height), 0xFFFFAA55));
		}
		if ((flags & NativeCheatState.FAKE_LAG_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable(
					"hud.shaderzen.fake_lag",
					Integer.toString(config.fakeLagTicks())
			), 0xFFFFAA55));
		}
		if ((flags & NativeCheatState.ENTITY_ESP_ENABLED) != 0) {
			String range = String.format(Locale.ROOT, "%.0f", config.entityEspRange());
			lines.add(new HudLine(Component.translatable("hud.shaderzen.entity_esp", range), 0xFF55FFFF));
		}
		if ((flags & NativeCheatState.BLOCK_ESP_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable(
					"hud.shaderzen.block_esp",
					Integer.toString(config.blockEspRange())
			), 0xFFFFFF55));
		}
		if ((flags & NativeCheatState.AUTO_CLICK_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable(
					"hud.shaderzen.auto_click",
					Integer.toString(config.autoClickCps())
			), 0xFFFF5555));
		}
		if ((flags & NativeCheatState.AUTO_CRIT_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable("hud.shaderzen.auto_crit"), 0xFFFFFF55));
		}
		if ((flags & NativeCheatState.AUTO_BREACH_SWAP_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable("hud.shaderzen.auto_breach_swap"), 0xFFFFAA55));
		}
		if ((flags & NativeCheatState.AUTO_MACE_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable("hud.shaderzen.auto_mace"), 0xFFFFAA55));
		}
		if ((flags & NativeCheatState.AUTO_EAT_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable(
					"hud.shaderzen.auto_eat",
					Integer.toString(config.autoEatFoodLevel())
			), 0xFF55FF55));
		}
		if ((flags & NativeCheatState.AUTO_GAP_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable(
					"hud.shaderzen.auto_gap",
					Integer.toString(config.autoGapHealth())
			), 0xFFFFAA55));
		}
		if ((flags & NativeCheatState.ANTI_HUNGER_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable("hud.shaderzen.anti_hunger"), 0xFF55FF55));
		}
		if ((flags & NativeCheatState.AUTO_TOTEM_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable(
					"hud.shaderzen.auto_totem",
					format(config.autoTotemHealth())
			), 0xFFFF55FF));
		}
		if ((flags & NativeCheatState.INV_MOVE_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable("hud.shaderzen.inv_move"), 0xFF55AAAA));
		}
		if ((flags & NativeCheatState.HITBOX_SIZE_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable(
					"hud.shaderzen.hitbox_size",
					String.format(Locale.ROOT, "%.2f", config.hitboxHeightScale()),
					String.format(Locale.ROOT, "%.2f", config.hitboxWidthScale())
			), 0xFFAA55FF));
		}
		if ((flags & NativeCheatState.AUTO_ATTACK_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable(
					"hud.shaderzen.auto_attack",
					format(config.autoAttackRange()),
					Integer.toString(config.autoAttackCps())
			), 0xFFFF5555));
		}
		if ((flags & NativeCheatState.AUTO_CRAFT_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable(
					"hud.shaderzen.auto_craft",
					config.autoCraftRecipe(),
					Integer.toString(config.autoCraftIntervalTicks())
			), 0xFF55AAFF));
		}
		if ((flags & NativeCheatState.AUTO_STUN_SLAM_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable("hud.shaderzen.auto_stun_slam"), 0xFFFFAA55));
		}
		if ((flags & NativeCheatState.AIM_ASSIST_ENABLED) != 0) {
			lines.add(new HudLine(Component.translatable(
					"hud.shaderzen.aim_assist",
					format(config.aimAssistRange()),
					String.format(Locale.ROOT, "%.0f", config.aimAssistStrength() * 100.0F)
			), 0xFF55FFFF));
		}
		if (config.hudShowTitle()) {
			lines.set(0, new HudLine(titleText(config.hudShowTitleCount(), lines.size() - 1), 0xFF55FFFF));
		}
		if (config.hudSortAlphabetically()) {
			sortFeatureLines(lines, config.hudShowTitle(), config.hudSortDescending());
		}
		if (config.hudShowPanic()) {
			lines.add(new HudLine(Component.translatable("hud.shaderzen.panic"), 0xFFAAAAAA));
		}
		int omittedLines = omittedLineCount(lines.size(), config.hudMaxLines());
		if (omittedLines > 0) {
			int retainedLines = Math.max(0, config.hudMaxLines() - 1);
			lines = new ArrayList<>(lines.subList(0, retainedLines));
			lines.add(new HudLine(Component.translatable("hud.shaderzen.more", omittedLines), 0xFFAAAAAA));
		}

		int width = lines.stream().mapToInt(line -> minecraft.font.width(line.text())).max().orElse(0);
		int height = HudLayout.contentHeight(lines.size(), minecraft.font.lineHeight, config.hudLineSpacing());
		int padding = config.hudPadding();
		int boxWidth = width + 2 * padding;
		int boxHeight = height + 2 * padding;
		int boxX = HudLayout.boxX(
				config.hudPosition(),
				minecraft.getWindow().getGuiScaledWidth(),
				boxWidth
		);
		int boxY = HudLayout.boxY(
				config.hudPosition(),
				minecraft.getWindow().getGuiScaledHeight(),
				boxHeight
		);
		if (config.hudBackgroundEnabled()) {
			graphics.fill(
					boxX,
					boxY,
					boxX + boxWidth,
					boxY + boxHeight,
					HudLayout.backgroundColor(config.hudBackgroundOpacity())
			);
		}
		int y = boxY + padding;
		for (HudLine line : lines) {
			graphics.text(
					minecraft.font,
					line.text(),
					boxX + padding,
					y,
					line.color(),
					config.hudTextShadow()
			);
			y += minecraft.font.lineHeight + config.hudLineSpacing();
		}
	}

	static void sortFeatureLines(List<HudLine> lines, boolean hasTitle) {
		sortFeatureLines(lines, hasTitle, false);
	}

	static void sortFeatureLines(List<HudLine> lines, boolean hasTitle, boolean descending) {
		int start = hasTitle ? 1 : 0;
		if (start > lines.size() || lines.size() - start < 2) {
			return;
		}
		List<HudLine> sorted = new ArrayList<>(lines.subList(start, lines.size()));
		sorted.sort((first, second) -> {
			int comparison = String.CASE_INSENSITIVE_ORDER.compare(
					first.text().getString(),
					second.text().getString()
			);
			if (comparison == 0) {
				comparison = first.text().getString().compareTo(second.text().getString());
			}
			return descending ? -comparison : comparison;
		});
		for (int index = 0; index < sorted.size(); index++) {
			lines.set(start + index, sorted.get(index));
		}
	}

	static Component titleText(boolean showCount, int featureCount) {
		return showCount
				? Component.translatable("hud.shaderzen.title_count", Math.max(0, featureCount))
				: Component.translatable("hud.shaderzen.title");
	}

	static int omittedLineCount(int totalLines, int maxLines) {
		if (totalLines <= 0 || maxLines <= 0 || totalLines <= maxLines) {
			return 0;
		}
		return totalLines - Math.max(0, maxLines - 1);
	}

	static int limitedLineCount(int totalLines, int maxLines) {
		int omittedLines = omittedLineCount(totalLines, maxLines);
		return omittedLines == 0 ? Math.max(0, totalLines) : totalLines - omittedLines + 1;
	}

	private static String format(float value) {
		return String.format(Locale.ROOT, "%.0f", value);
	}

	record HudLine(Component text, int color) {
	}
}
