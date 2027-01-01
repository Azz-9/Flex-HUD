package me.azz_9.flex_hud.screen;

import me.azz_9.flex_hud.client.gui.Colors;
import me.azz_9.flex_lib.client.component.FlexClickableDiv;
import me.azz_9.flex_lib.client.style.PseudoState;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.BoxShadow;
import me.azz_9.flex_lib.client.style.property.Cursor;

/** A small button that edits an option of a module: a press on the label of the option presses it too. */
public abstract class RowButton extends FlexClickableDiv {

	public static final int SIZE = 20;

	private static final float DISABLED_OPACITY = 0.35f;

	protected RowButton() {
		applyStyle(this);
	}

	static void applyStyle(FlexClickableDiv button) {
		button.declaredStyle()
				.set(StyleProperties.WIDTH, Length.px(SIZE))
				.set(StyleProperties.HEIGHT, Length.px(SIZE))
				.set(StyleProperties.FLEX_SHRINK, 0f)
				.set(StyleProperties.CURSOR, Cursor.POINTER);
		button.declaredStyle().on(PseudoState.FOCUS_VISIBLE).set(StyleProperties.BOX_SHADOW, new BoxShadow(0, 0, 0, 1, Colors.WHITE));
		button.declaredStyle().on(PseudoState.DISABLED)
				.set(StyleProperties.CURSOR, Cursor.NOT_ALLOWED)
				.set(StyleProperties.OPACITY, DISABLED_OPACITY);
	}

	final void press() {
		activate();
	}
}
