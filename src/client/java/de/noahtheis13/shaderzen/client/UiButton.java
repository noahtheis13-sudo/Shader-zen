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
		int radius = Math.min(9, height / 2);
		UiDraw.roundedRect(graphics, x + 2, y + 3, width, height, radius, UiTheme.SHADOW);
		UiDraw.roundedVerticalGradient(
				graphics,
				x,
				y,
				width,
				height,
				radius,
				backgroundTop(hovered),
				backgroundBottom(hovered)
		);
		UiDraw.roundedOutline(graphics, x, y, width, height, radius, 1, border(hovered));
		if (active && style != Style.GHOST && width > 20 && height > 4) {
			graphics.fill(x + 10, y + 1, x + width - 10, y + 2, UiTheme.HIGHLIGHT);
		}
		if ((style == Style.NAV && selected) || (style == Style.TOGGLE && selected)) {
			UiDraw.roundedRect(graphics, x, y + 6, 3, Math.max(1, height - 12), 2, accent());
		}
		int textY = y + (height - font.lineHeight) / 2;
		int trailingWidth = trailing == null ? 0 : font.width(trailing);
		boolean compactToggle = style == Style.TOGGLE && trailing == null;
		if (compactToggle) {
			UiDraw.roundedRect(graphics, x + 9, textY + 1, 6, 6, 3, selected ? UiTheme.GREEN : UiTheme.DIM);
		}
		int leftPadding = compactToggle ? 22 : 12;
		int rightPadding = trailing == null ? 12 : 10;
		int labelWidth = Math.max(1, width - leftPadding - rightPadding - trailingWidth - (trailing == null ? 0 : 8));
		String label = font.plainSubstrByWidth(getMessage().getString(), labelWidth);
		if (compactToggle) {
			graphics.centeredText(font, label, x + width / 2 + 4, textY, textColor());
		} else {
			graphics.text(font, label, x + leftPadding, textY, textColor());
		}
		if (trailing != null) {
			graphics.text(font, trailing, x + width - 10 - trailingWidth, textY, trailingColor());
		}
	}

	private int backgroundTop(boolean hovered) {
		if (!active) {
			return UiTheme.BUTTON_TOP;
		}
		return switch (style) {
			case DANGER -> hovered ? UiTheme.DANGER_HOVER_TOP : UiTheme.DANGER_TOP;
			case PRIMARY -> hovered ? UiTheme.PRIMARY_HOVER_TOP : UiTheme.PRIMARY_TOP;
			case NAV -> selected
					? hovered ? UiTheme.BUTTON_HOVER_TOP : UiTheme.BUTTON_SELECTED
					: hovered ? UiTheme.BUTTON_HOVER_TOP : UiTheme.BUTTON_TOP;
			case TOGGLE -> selected
					? hovered ? UiTheme.TOGGLE_HOVER_TOP : UiTheme.TOGGLE_TOP
					: hovered ? UiTheme.BUTTON_HOVER_TOP : UiTheme.BUTTON_TOP;
			case GHOST -> hovered ? UiTheme.BUTTON_HOVER_TOP : 0x00000000;
			case VALUE -> hovered ? UiTheme.BUTTON_HOVER_TOP : UiTheme.BUTTON_TOP;
		};
	}

	private int backgroundBottom(boolean hovered) {
		if (!active) {
			return UiTheme.BUTTON_BOTTOM;
		}
		return switch (style) {
			case DANGER -> hovered ? UiTheme.DANGER_HOVER_BOTTOM : UiTheme.DANGER_BOTTOM;
			case PRIMARY -> hovered ? UiTheme.PRIMARY_HOVER_BOTTOM : UiTheme.PRIMARY_BOTTOM;
			case NAV -> selected
					? hovered ? UiTheme.BUTTON_HOVER_BOTTOM : UiTheme.BUTTON_SELECTED
					: hovered ? UiTheme.BUTTON_HOVER_BOTTOM : UiTheme.BUTTON_BOTTOM;
			case TOGGLE -> selected
					? hovered ? UiTheme.TOGGLE_HOVER_BOTTOM : UiTheme.TOGGLE_BOTTOM
					: hovered ? UiTheme.BUTTON_HOVER_BOTTOM : UiTheme.BUTTON_BOTTOM;
			case GHOST -> hovered ? UiTheme.BUTTON_HOVER_BOTTOM : 0x00000000;
			case VALUE -> hovered ? UiTheme.BUTTON_HOVER_BOTTOM : UiTheme.BUTTON_BOTTOM;
		};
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
		if (style == Style.GHOST && !hovered) {
			return 0x802B3D58;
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
