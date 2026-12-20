package de.noahtheis13.shaderzen.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

final class UiEditBox extends EditBox {
	private static final int HORIZONTAL_PADDING = 8;
	private static final int VERTICAL_PADDING = 7;

	UiEditBox(Font font, int x, int y, int width, int height, Component message) {
		super(
				font,
				x + HORIZONTAL_PADDING,
				y + VERTICAL_PADDING,
				Math.max(1, width - HORIZONTAL_PADDING * 2),
				Math.max(1, height - VERTICAL_PADDING * 2),
				message
		);
		setBordered(false);
	}

	@Override
	public void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		int x = getX() - HORIZONTAL_PADDING;
		int y = getY() - VERTICAL_PADDING;
		int width = getWidth() + HORIZONTAL_PADDING * 2;
		int height = getHeight() + VERTICAL_PADDING * 2;
		boolean focused = isFocused();
		UiDraw.roundedVerticalGradient(
				graphics,
				x,
				y,
				width,
				height,
				8,
				focused ? UiTheme.INPUT_FOCUSED_TOP : UiTheme.INPUT_TOP,
				focused ? UiTheme.INPUT_FOCUSED_BOTTOM : UiTheme.INPUT_BOTTOM
		);
		UiDraw.roundedOutline(
				graphics,
				x,
				y,
				width,
				height,
				8,
				1,
				focused ? UiTheme.ACCENT_BRIGHT : UiTheme.BORDER
		);
		super.extractWidgetRenderState(graphics, mouseX, mouseY, delta);
	}

	@Override
	public boolean isMouseOver(double mouseX, double mouseY) {
		return isActive() && isVisible()
				&& mouseX >= getX() - HORIZONTAL_PADDING
				&& mouseX < getX() + getWidth() + HORIZONTAL_PADDING
				&& mouseY >= getY() - VERTICAL_PADDING
				&& mouseY < getY() + getHeight() + VERTICAL_PADDING;
	}
}
