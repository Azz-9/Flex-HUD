package me.azz_9.flex_hud.screen.custom;

import com.demonwav.mcdev.annotations.Translatable;

import net.minecraft.network.chat.Component;

import me.azz_9.flex_hud.client.gui.Colors;
import me.azz_9.flex_lib.client.component.FlexClickableDiv;
import me.azz_9.flex_lib.client.component.FlexText;
import me.azz_9.flex_lib.client.style.PseudoState;
import me.azz_9.flex_lib.client.style.Sides;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.Transition;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.AlignItems;
import me.azz_9.flex_lib.client.style.property.Border;
import me.azz_9.flex_lib.client.style.property.Cursor;
import me.azz_9.flex_lib.client.style.property.Display;
import me.azz_9.flex_lib.client.style.property.JustifyContent;
import me.azz_9.flex_lib.client.style.property.LineStyle;

/** A small button of the popups of the editor. */
final class EditorButton extends FlexClickableDiv {

	private static final int HEIGHT = 16;
	private static final int PADDING = 5;
	static final int COLOR = 0xff2c3138;
	private static final int COLOR_HOVERED = 0xff404651;

	private final Runnable action;
	private final FlexText label;

	/** The action comes after the focus has moved to the button: it may send it elsewhere. */
	EditorButton(Component label, Runnable action) {
		this.action = action;
		this.label = addTextLiteral(label.getString());
		declaredStyle()
				.set(StyleProperties.DISPLAY, Display.FLEX)
				.set(StyleProperties.ALIGN_ITEMS, AlignItems.CENTER)
				.set(StyleProperties.JUSTIFY_CONTENT, JustifyContent.CENTER)
				.set(StyleProperties.FLEX_SHRINK, 0f)
				.set(StyleProperties.HEIGHT, Length.px(HEIGHT))
				.set(StyleProperties.PADDING, Sides.of(Length.zero(), Length.px(PADDING)))
				.set(StyleProperties.BORDER, Sides.of(Border.of(Length.px(1), LineStyle.SOLID, EditorTheme.BORDER)))
				.set(StyleProperties.CURSOR, Cursor.POINTER)
				.transition(
					new Transition<>(StyleProperties.BORDER_TOP_COLOR, 200),
					new Transition<>(StyleProperties.BORDER_RIGHT_COLOR, 200),
					new Transition<>(StyleProperties.BORDER_BOTTOM_COLOR, 200),
					new Transition<>(StyleProperties.BORDER_LEFT_COLOR, 200),
					new Transition<>(StyleProperties.BACKGROUND_COLOR, 200)
				);
		setColor(COLOR);
		declaredStyle().on(PseudoState.HOVER).set(StyleProperties.BACKGROUND_COLOR, COLOR_HOVERED);
		declaredStyle().on(PseudoState.FOCUS_VISIBLE).set(StyleProperties.BORDER_COLOR, Sides.of(Colors.WHITE));
	}

	EditorButton(@Translatable String label, Runnable action) {
		this(Component.translatable(label), action);
	}

	/** Of a fixed width, whatever its label. */
	EditorButton withSize(int width, int height) {
		declaredStyle()
				.set(StyleProperties.WIDTH, Length.px(width))
				.set(StyleProperties.HEIGHT, Length.px(height))
				.set(StyleProperties.PADDING, Sides.of(Length.zero()));
		return this;
	}

	void setLabel(String text) {
		label.setTextLiteral(text);
	}

	/** Without the pointer on it. */
	void setColor(int color) {
		declaredStyle().set(StyleProperties.BACKGROUND_COLOR, color);
	}

	@Override
	protected void activate() {
		super.activate();
		action.run();
	}
}
