package me.Azz_9.flex_hud.client.modules.hud;

/**
 * Placement of angles on a strip showing 180 degrees around the current one, fading out towards both
 * ends. The length is the width of a horizontal strip or the height of a vertical one.
 */
public final class AngleStrip {
	// angles further than this from the current one are not drawn
	private static final float MAX_DIFFERENCE = 120;

	private AngleStrip() {
	}

	/**
	 * @return the shortest signed difference between the two angles, in degrees
	 */
	public static float difference(float angle, float current) {
		return (angle - current + 540) % 360 - 180;
	}

	public static boolean isVisible(float difference) {
		return Math.abs(difference) <= MAX_DIFFERENCE;
	}

	/**
	 * @return the position along the strip of an angle, from the difference with the current one
	 */
	public static float position(float difference, int length) {
		return length / 2.0f + difference * (length / 180.0f);
	}

	/**
	 * @return the opacity at this position: opaque in the middle half, fading out on both sides. Never below 4,
	 * which the font would draw as opaque
	 */
	public static int alpha(float position, int length) {
		double distanceFromCenter = Math.abs(position - length / 2.0);

		if (distanceFromCenter <= length / 4.0) {
			return 0xff;
		}
		return Math.max(0xff - (int) ((distanceFromCenter - length / 4.0) / (length / 4.0) * 0xff), 4);
	}
}
