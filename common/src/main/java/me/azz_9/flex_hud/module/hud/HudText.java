package me.azz_9.flex_hud.module.hud;

import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexText;

/** One of the texts of a module, for those that have several. It has the color of the module until it is given another one. */
public class HudText extends Div {

	private final FlexText text = addTextLiteral("");
	private String shown = "";

	private final AppliedColor color = new AppliedColor(declaredStyle());

	/** To call at each frame: nothing is done when it is the same text. */
	public final void setText(String newText) {
		if (newText.equals(shown)) return;
		shown = newText;
		text.setTextLiteral(newText);
	}

	/** To call at each frame too. See {@link TextHudModule#setColor}, that knows whether the player wants a shadow. */
	final void setColor(int argb, boolean withShadow) {
		color.set(argb, withShadow);
	}
}
