package me.azz_9.flex_hud.screen.layout;

import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Where a box that the player drags goes on one axis, once attracted by what is close to it.
 *
 * @param position where the box starts
 * @param guide    the line it is aligned with, or null when there is none to show
 */
public record AxisSnap(double position, @Nullable Integer guide) {

	/** How close a side of the box has to be. */
	private static final int SIDE_DISTANCE = 3;
	/** How close the center of the box has to be to the one of the window. */
	private static final int CENTER_DISTANCE = 10;

	/** What attracts the box. */
	public enum Targets {
		NONE,
		/** The center and the sides of the window. */
		WINDOW,
		/** The sides of the other boxes too. */
		WINDOW_AND_BOXES
	}

	/** Where another box is. */
	public record Span(double start, double end) {
	}

	/**
	 * The closest target wins, and the first one of those at the same distance: the center of the window, its sides, then
	 * the other boxes in their order.
	 *
	 * @param position where the box would start without snapping, even outside of the window
	 * @param size     the size of the box, already scaled
	 */
	public static AxisSnap of(double position, double size, int windowSize, Targets targets, List<Span> others) {
		double start = clamp(position, size, windowSize);
		if (targets == Targets.NONE) return new AxisSnap(start, null);

		Closest closest = new Closest(start);
		double center = windowSize / 2.0;
		closest.tryTarget(center - size / 2, (int) Math.round(center), CENTER_DISTANCE);
		closest.tryTarget(0, null, SIDE_DISTANCE);
		closest.tryTarget(windowSize - size, null, SIDE_DISTANCE);
		if (targets == Targets.WINDOW_AND_BOXES) {
			for (Span other : others) {
				closest.trySide(other.start, size);
				closest.trySide(other.end, size);
			}
		}
		return new AxisSnap(clamp(closest.position, size, windowSize), closest.guide);
	}

	/** Moves the box inside the window, its last pixel included. A box larger than the window starts with it. */
	static double clamp(double position, double size, int windowSize) {
		return Math.clamp(position, 0, Math.max(windowSize - Math.ceil(size), 0));
	}

	private static final class Closest {
		private final double start;
		private double distance = Double.POSITIVE_INFINITY;
		private double position;
		private @Nullable Integer guide;

		private Closest(double start) {
			this.start = start;
			this.position = start;
		}

		/** One side of the box, then the other, against the side of another one. */
		private void trySide(double side, double size) {
			int line = (int) Math.round(side);
			tryTarget(side, line, SIDE_DISTANCE);
			tryTarget(side - size, line, SIDE_DISTANCE);
		}

		private void tryTarget(double target, @Nullable Integer line, int maxDistance) {
			double newDistance = Math.abs(start - target);
			if (newDistance >= maxDistance || newDistance >= distance) return;
			distance = newDistance;
			position = target;
			guide = line;
		}
	}
}
