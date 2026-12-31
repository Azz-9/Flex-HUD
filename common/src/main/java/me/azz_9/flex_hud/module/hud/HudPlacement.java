package me.azz_9.flex_hud.module.hud;

import me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition;

/**
 * Where a box of the HUD is: the side of the window each axis is measured from, the distance to it, and the scale. The
 * static methods work on one axis, with sizes in GUI pixels, that of the box being already scaled.
 */
public record HudPlacement(double offsetX, double offsetY, AnchorPosition anchorX, AnchorPosition anchorY, float scale) {

	/** At scale 1. */
	public static HudPlacement at(double offsetX, double offsetY, AnchorPosition anchorX, AnchorPosition anchorY) {
		return new HudPlacement(offsetX, offsetY, anchorX, anchorY, 1);
	}

	/** Where the box starts, even outside of the window. */
	public static double position(double offset, AnchorPosition anchor, double size, int windowSize) {
		return offset + origin(anchor, size, windowSize);
	}

	/** Where the box starts, once moved inside the window. A box larger than the window starts with it. */
	public static float clampedPosition(double offset, AnchorPosition anchor, double size, int windowSize) {
		return (float) Math.clamp(position(offset, anchor, size, windowSize), 0, Math.max(windowSize - size, 0));
	}

	/** The offset that makes the box start at {@code position}. */
	public static double offsetOf(double position, AnchorPosition anchor, double size, int windowSize) {
		return position - origin(anchor, size, windowSize);
	}

	/** Where the box starts when it has no offset. */
	private static double origin(AnchorPosition anchor, double size, int windowSize) {
		return switch (anchor) {
			case START -> 0;
			case CENTER -> (windowSize - size) / 2;
			case END -> windowSize - size;
		};
	}

	/** By the center of the box: the first quarter of the window, the last one, or between them. */
	public static AnchorPosition closestAnchor(double position, double size, int windowSize) {
		double center = position + size / 2;
		if (center < windowSize * 0.25) return AnchorPosition.START;
		if (center > windowSize * 0.75) return AnchorPosition.END;
		return AnchorPosition.CENTER;
	}

	/** The scale at which a box of {@code unscaledSize} reaches the side of the window. */
	public static float maxScale(double offset, AnchorPosition anchor, int unscaledSize, int windowSize) {
		return switch (anchor) {
			case START -> (float) (windowSize - Math.round(offset)) / unscaledSize;
			case CENTER -> (float) ((windowSize / 2.0 - Math.abs(offset)) / (unscaledSize / 2.0));
			case END -> (float) (windowSize + Math.round(offset)) / unscaledSize;
		};
	}
}
