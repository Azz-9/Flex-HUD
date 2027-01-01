package me.azz_9.flex_hud.module.hud;

/** Makes a module fade away when what it shows has not moved for a while, and come back as soon as it does. */
public final class IdleFade {

	private static final long DELAY = 2000;
	private static final long FADE_OUT = 2000;
	private static final float FADE_IN = 100;

	private boolean hidden = true;
	private long shownSince;

	/**
	 * The opacity at {@code now}, to ask at each frame.
	 *
	 * @param lastActivity when it moved for the last time. In milliseconds, like {@code now}
	 */
	public float opacity(long now, long lastActivity) {
		long fading = now - lastActivity - DELAY;
		if (fading > 0) {
			hidden = fading >= FADE_OUT;
			return hidden ? 0 : 1 - fading / (float) FADE_OUT;
		}

		if (hidden) {
			hidden = false;
			shownSince = now;
		}
		return Math.min(1, (now - shownSince) / FADE_IN);
	}
}
