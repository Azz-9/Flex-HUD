package me.azz_9.flex_hud.module.hud;

import me.azz_9.flex_lib.client.FlexColors;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexText;
import me.azz_9.flex_lib.client.style.Style;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.property.TextShadow;

/** One of the texts of a module, for those that have several. It has the color of the module until it is given another one. */
public class HudText extends Div {

	private static final TextShadow NO_SHADOW = new TextShadow(0, 0, FlexColors.TRANSPARENT);

	private final FlexText text = addTextLiteral("");
	private String shown = "";

	private int color;
	private boolean shadow;
	private boolean colored;

	/** To call at each frame: nothing is done when it is the same text. */
	public final void setText(String newText) {
		if (newText.equals(shown)) return;
		shown = newText;
		text.setTextLiteral(newText);
	}

	/** To call at each frame too. See {@link TextHudModule#setColor}, that knows whether the player wants a shadow. */
	final void setColor(int argb, boolean withShadow) {
		if (colored && argb == color && withShadow == shadow) return;
		colored = true;
		color = argb;
		shadow = withShadow;
		applyColor(declaredStyle(), argb, withShadow);
	}

	static void applyColor(Style style, int argb, boolean withShadow) {
		if (withShadow) {
			style.set(StyleProperties.MINECRAFT_COLOR, argb);
		} else {
			style.set(StyleProperties.COLOR, argb);
			style.set(StyleProperties.TEXT_SHADOW, NO_SHADOW);
		}
	}
}
