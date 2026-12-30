package me.Azz_9.flex_hud.client.gui;

import net.minecraft.util.ARGB;

public final class Colors {

	public static final int WHITE = 0xFFFFFFFF;
	public static final int BLACK = 0xFF000000;
	public static final int BLACK_SEMI_TRANSPARENT = ARGB.color(0x7F, BLACK);
	public static final int BLACK_TRANSPARENT = ARGB.color(0xA0, BLACK);
	public static final int LIGHT_GRAY = 0xFF9C9C9C;
	public static final int GRAY = 0xFF4E4E4E;
	public static final int DARK_GRAY = 0xFF333333;
	public static final int RED = 0xFFFF5555;
	public static final int GREEN = 0xFF55FF55;

	private Colors() {
	}

	public static int multiplyAlpha(int color, float alpha) {
		if (color != 0 && alpha > 0.0F) {
			return alpha >= 1.0F ? color : ARGB.color(ARGB.alphaFloat(color) * alpha, color);
		} else {
			return 0;
		}
	}
}
