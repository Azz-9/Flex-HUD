package me.azz_9.flex_hud.client.gui.render;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;

/** Tells when a text that was measured has to be measured again. */
public final class FontState {

	private static int reloadCount;

	private FontState() {
	}

	/** Another number each time the width of the glyphs, or the language, may have changed. */
	public static int current() {
		// these two options change the glyph widths without reloading the resources
		return reloadCount << 2
				| (MINECRAFT.options.forceUnicodeFont().get() ? 1 : 0)
				| (MINECRAFT.options.japaneseGlyphVariants().get() ? 2 : 0);
	}

	public static void onResourceReload() {
		reloadCount++;
	}
}
