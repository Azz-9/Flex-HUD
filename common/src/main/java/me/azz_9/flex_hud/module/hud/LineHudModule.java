package me.azz_9.flex_hud.module.hud;

import me.azz_9.flex_lib.client.component.FlexText;

/** A module made of one line of text. */
public abstract class LineHudModule extends TextHudModule {

	private final FlexText line = box().content().addTextLiteral("");
	private String shown = "";

	protected LineHudModule(String id, HudPlacement defaultPlacement) {
		super(id, defaultPlacement);
	}

	protected LineHudModule(String id, HudPlacement defaultPlacement, int defaultColor) {
		super(id, defaultPlacement, defaultColor, false);
	}

	/** The text of this frame. Nothing is shown when it is empty. */
	protected abstract String text(HudContext context);

	@Override
	protected final void update(HudContext context) {
		String text = text(context);
		if (text.equals(shown)) return;
		shown = text;
		line.setTextLiteral(text);
	}
}
