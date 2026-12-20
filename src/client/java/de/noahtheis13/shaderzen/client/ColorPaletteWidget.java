package de.noahtheis13.shaderzen.client;

import java.util.function.IntConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

final class ColorPaletteWidget extends AbstractButton {
	private final Font font;
	private final int[] colors;
	private final int selectedIndex;
	private final IntConsumer onSelect;
	private final int labelWidth;
	private final int swatchWidth;

	ColorPaletteWidget(
			Font font,
			int x,
			int y,
			int width,
			int height,
			Component label,
			int[] colors,
			int selectedIndex,
			IntConsumer onSelect
	) {
		super(x, y, width, height, label);
		this.font = font;
		this.colors = colors;
		this.selectedIndex = selectedIndex;
		this.onSelect = onSelect;
		this.labelWidth = Math.max(48, width / 3);
		int areaWidth = Math.max(1, width - labelWidth - 8);
		this.swatchWidth = ColorPaletteMath.swatchWidth(areaWidth, colors.length);
	}

	private int areaX() {
		return getX() + labelWidth + 8;
	}

	@Override
	public void onPress(InputWithModifiers input) {
		// Die Farbauswahl erfolgt in onClick über die Mausposition.
	}

	@Override
	public void onClick(MouseButtonEvent event, boolean doubleClick) {
		int index = ColorPaletteMath.indexAt(event.x(), areaX(), colors.length, swatchWidth);
		if (index >= 0) {
			playDownSound(Minecraft.getInstance().getSoundManager());
			onSelect.accept(index);
		}
	}

	@Override
	public void updateWidgetNarration(NarrationElementOutput narration) {
		defaultButtonNarrationText(narration);
	}

	@Override
	protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		int x = getX();
		int y = getY();
		int height = getHeight();
		String label = font.plainSubstrByWidth(getMessage().getString(), Math.max(1, labelWidth - 4));
		int textY = y + (height - font.lineHeight) / 2;
		graphics.text(font, label, x, textY, UiTheme.TEXT);
		int swatchHeight = Math.max(6, height - 8);
		int swatchY = y + (height - swatchHeight) / 2;
		for (int index = 0; index < colors.length; index++) {
			int swatchX = ColorPaletteMath.swatchX(areaX(), index, swatchWidth);
			UiDraw.roundedRect(graphics, swatchX, swatchY, swatchWidth, swatchHeight, 4, colors[index]);
			boolean hovered = mouseX >= swatchX && mouseX < swatchX + swatchWidth
					&& mouseY >= swatchY && mouseY < swatchY + swatchHeight;
			int border = index == selectedIndex
					? 0xFFFFFFFF
					: hovered ? UiTheme.ACCENT_BRIGHT : 0x80000000;
			int thickness = index == selectedIndex ? 2 : 1;
			UiDraw.roundedOutline(graphics, swatchX, swatchY, swatchWidth, swatchHeight, 4, thickness, border);
		}
	}
}
