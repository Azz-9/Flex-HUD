package me.azz_9.flex_hud.screen.layout;

import org.jspecify.annotations.Nullable;

import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.StyleProperty;
import me.azz_9.flex_lib.client.style.length.Dimension;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.Position;

/** A line across the window, where a box is aligned with something. */
final class Guide extends Div {

	private static final int COLOR = 0x7fff0000;

	private final StyleProperty<Dimension> side;

	private Guide(StyleProperty<Dimension> side, StyleProperty<Dimension> thickness, StyleProperty<Dimension> length) {
		this.side = side;
		declaredStyle()
				.set(StyleProperties.POSITION, Position.ABSOLUTE)
				.set(StyleProperties.TOP, Length.zero())
				.set(StyleProperties.LEFT, Length.zero())
				.set(thickness, Length.px(1))
				.set(length, Length.percent(100))
				.set(StyleProperties.BACKGROUND_COLOR, COLOR)
				.set(StyleProperties.POINTER_EVENTS, false)
				.set(StyleProperties.VISIBLE, false);
	}

	static Guide vertical() {
		return new Guide(StyleProperties.LEFT, StyleProperties.WIDTH, StyleProperties.HEIGHT);
	}

	static Guide horizontal() {
		return new Guide(StyleProperties.TOP, StyleProperties.HEIGHT, StyleProperties.WIDTH);
	}

	/** Null for nowhere. */
	void show(@Nullable Integer position) {
		declaredStyle().set(StyleProperties.VISIBLE, position != null);
		if (position != null) declaredStyle().set(side, Length.px(position));
	}
}
