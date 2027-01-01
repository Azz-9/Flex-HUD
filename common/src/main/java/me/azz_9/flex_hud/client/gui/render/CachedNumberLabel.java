package me.azz_9.flex_hud.client.gui.render;

import net.minecraft.network.chat.Component;

import org.jspecify.annotations.Nullable;


/**
 * A decimal number that is only formatted again when its displayed text changes.
 */
public final class CachedNumberLabel {
	private @Nullable CachedLabel label;
	private long roundedValue;
	private boolean negative;
	private int decimals;

	public CachedLabel get(float value, int decimals) {
		long roundedValue = Math.round(Math.abs((double) value) * Math.pow(10, decimals));
		// a value too small to be seen has no sign: "0", not "-0"
		boolean negative = value < 0 && roundedValue != 0;

		if (label == null || roundedValue != this.roundedValue || negative != this.negative || decimals != this.decimals) {
			this.roundedValue = roundedValue;
			this.negative = negative;
			this.decimals = decimals;
			String format = "%." + decimals + "f";
			label = new CachedLabel(Component.literal(String.format(format, roundedValue == 0 ? 0 : value)));
		}
		return label;
	}
}
