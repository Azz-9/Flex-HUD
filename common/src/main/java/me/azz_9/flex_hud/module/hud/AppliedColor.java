package me.azz_9.flex_hud.module.hud;

import me.azz_9.flex_lib.client.FlexColors;
import me.azz_9.flex_lib.client.style.Style;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.property.TextShadow;

/** The color of the texts of an element. It is given at each frame: what it leads to is only worked out when it changes. */
final class AppliedColor {

	private static final TextShadow NO_SHADOW = new TextShadow(0, 0, FlexColors.TRANSPARENT);

	private final Style style;
	private boolean applied;
	private int color;
	private boolean shadow;

	AppliedColor(Style style) {
		this.style = style;
	}

	void set(int argb, boolean withShadow) {
		if (applied && argb == color && withShadow == shadow) return;
		applied = true;
		color = argb;
		shadow = withShadow;
		if (withShadow) {
			style.set(StyleProperties.MINECRAFT_COLOR, argb);
		} else {
			style.set(StyleProperties.COLOR, argb);
			style.set(StyleProperties.TEXT_SHADOW, NO_SHADOW);
		}
	}
}
