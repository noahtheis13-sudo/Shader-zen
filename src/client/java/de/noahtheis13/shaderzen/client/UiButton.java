package de.noahtheis13.shaderzen.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

final class UiButton extends AbstractButton {
	enum Style {
		NAV,
		TOGGLE,
		VALUE,
		PRIMARY,
		DANGER,
		GHOST
	}

	private final Font font;
	private final Component trailing;
	private final Style style;
	private final boolean selected;
	private final Runnable action;
	private final Integer trailingColorOverride;

	UiButton(
			Font font,
			int x,
			int y,
			int width,
			int height,
			Component label,
			Component trailing,
			Style style,
			boolean selected,
			Runnable action
	) {
		this(font, x, y, width, height, label, trailing, style, selected, action, null);
	}

	UiButton(
			Font font,
			int x,
			int y,
			int width,
			int height,
			Component label,
			Component trailing,
			Style style,
			boolean selected,
			Runnable action,
			Integer trailingColorOverride
	) {
		super(x, y, width, height, label);
		this.font = font;
		this.trailing = trailing;
		this.style = style;
		this.selected = selected;
		this.action = action;
		this.trailingColorOverride = trailingColorOverride;
	}

	@Override
	public void onPress(InputWithModifiers input) {
		action.run();
	}

	@Override
	public void updateWidgetNarration(NarrationElementOutput narration) {
		defaultButtonNarrationText(narration);
	}

	@Override
	protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		int x = getX();
		int y = getY();
		int width = getWidth();
		int height = getHeight();
		boolean hovered = isHoveredOrFocused();
		int background = background(hovered);
		int border = border(hovered);
		int accent = accent();
		graphics.fill(x + 2, y + 3, x + width + 2, y + height + 3, UiTheme.SHADOW);
		graphics.fill(x, y, x + width, y + height, background);
		graphics.outline(x, y, x + width, y + height, border);
		if ((style == Style.NAV && selected) || (style == Style.TOGGLE && selected)) {
			graphics.fill(x, y, x + 3, y + height, accent);
		}
		int textY = y + (height - font.lineHeight) / 2;
		int trailingWidth = trailing == null ? 0 : font.width(trailing);
		int labelPadding = style == Style.TOGGLE && trailing == null ? 8 : 20;
		int labelWidth = Math.max(1, width - labelPadding - trailingWidth - (trailing == null ? 0 : 8));
		String label = font.plainSubstrByWidth(getMessage().getString(), labelWidth);
		if (style == Style.TOGGLE && trailing == null) {
			graphics.centeredText(font, label, x + width / 2, textY, textColor());
		} else {
			graphics.text(font, label, x + 10, textY, textColor());
		}
		if (trailing != null) {
			graphics.text(font, trailing, x + width - 10 - trailingWidth, textY, trailingColor());
		}
	}

	private int background(boolean hovered) {
		if (!active) {
			return UiTheme.BUTTON;
		}
		if (style == Style.DANGER) {
			return hovered ? 0xFF7F1D1D : 0xFF451A1D;
		}
		if (style == Style.PRIMARY) {
			return hovered ? 0xFF6D28D9 : 0xFF4C1D95;
		}
		if (style == Style.NAV && selected) {
			return hovered ? UiTheme.BUTTON_HOVER : UiTheme.BUTTON_SELECTED;
		}
		if (style == Style.TOGGLE && selected) {
			return hovered ? 0xFF164E4A : 0xFF123B3D;
		}
		return hovered ? UiTheme.BUTTON_HOVER : UiTheme.BUTTON;
	}

	private int border(boolean hovered) {
		if (style == Style.DANGER) {
			return UiTheme.RED;
		}
		if (style == Style.PRIMARY || (style == Style.NAV && selected)) {
			return UiTheme.ACCENT;
		}
		if (style == Style.TOGGLE && selected) {
			return UiTheme.GREEN;
		}
		return hovered ? UiTheme.ACCENT_BRIGHT : UiTheme.BORDER;
	}

	private int accent() {
		if (style == Style.DANGER) {
			return UiTheme.RED;
		}
		if (style == Style.TOGGLE && selected) {
			return UiTheme.GREEN;
		}
		return UiTheme.ACCENT;
	}

	private int textColor() {
		if (!active) {
			return UiTheme.DIM;
		}
		if (style == Style.DANGER) {
			return 0xFFFECACA;
		}
		return UiTheme.TEXT;
	}

	private int trailingColor() {
		if (trailingColorOverride != null) {
			return trailingColorOverride;
		}
		if (style == Style.TOGGLE) {
			return selected ? UiTheme.GREEN : UiTheme.MUTED;
		}
		if (style == Style.DANGER) {
			return UiTheme.RED;
		}
		if (style == Style.VALUE) {
			return UiTheme.CYAN;
		}
		return UiTheme.ACCENT_BRIGHT;
	}
}
