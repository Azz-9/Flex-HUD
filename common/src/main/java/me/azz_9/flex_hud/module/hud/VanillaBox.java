package me.azz_9.flex_hud.module.hud;

import me.azz_9.flex_lib.config.ConfigGroup;

/** A box around something the game draws: it has the size it was given last. */
public final class VanillaBox extends MovableBox {

	private int width;
	private int height;

	VanillaBox(ConfigGroup config, String keySuffix, HudPlacement defaultPlacement) {
		super(config, keySuffix, defaultPlacement);
	}

	public void setSize(int newWidth, int newHeight) {
		width = newWidth;
		height = newHeight;
	}

	@Override
	public int getWidth() {
		return width;
	}

	@Override
	public int getHeight() {
		return height;
	}
}
