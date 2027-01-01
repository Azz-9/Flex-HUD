package me.azz_9.flex_hud.client.gui;

import net.minecraft.util.ARGB;

public final class Colors {

	public static final int WHITE = 0xFFFFFFFF;
	public static final int BLACK = 0xFF000000;
	public static final int BLACK_SEMI_TRANSPARENT = ARGB.color(0x7F, BLACK);
	public static final int BLACK_TRANSPARENT = ARGB.color(0xA0, BLACK);
	public static final int GRAY = 0xFF4E4E4E;
	public static final int RED = 0xFFFF5555;
	public static final int GREEN = 0xFF55FF55;

	private Colors() {
	}

	/** The same color, but as bright as {@code brightness}, from 0 to 1. The next versions of the game have it in {@link ARGB}. */
	public static int setBrightness(int color, float brightness) {
		float value = brightness * 255;
		int max = Math.max(ARGB.red(color), Math.max(ARGB.green(color), ARGB.blue(color)));
		if (max == 0) return ARGB.color(ARGB.alpha(color), Math.round(value), Math.round(value), Math.round(value));

		float factor = value / max;
		return ARGB.color(
			ARGB.alpha(color),
			Math.round(ARGB.red(color) * factor), Math.round(ARGB.green(color) * factor), Math.round(ARGB.blue(color) * factor)
		);
	}
}
