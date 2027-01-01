package me.azz_9.flex_hud.screen.layout;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.network.chat.Component;

import org.jspecify.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

import me.azz_9.flex_hud.client.gui.Colors;
import me.azz_9.flex_hud.client.gui.undoManager.Action;
import me.azz_9.flex_hud.client.modules.hud.MovableHud;
import me.azz_9.flex_hud.module.hud.AnchorPosition;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.MovableBox;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FocusPolicy;
import me.azz_9.flex_lib.client.config.TrackableChanges;
import me.azz_9.flex_lib.client.event.Event;
import me.azz_9.flex_lib.client.event.keyboard.KeyDownEvent;
import me.azz_9.flex_lib.client.event.keyboard.KeyEvent;
import me.azz_9.flex_lib.client.event.keyboard.KeyUpEvent;
import me.azz_9.flex_lib.client.event.mouse.DragEvent;
import me.azz_9.flex_lib.client.event.mouse.MouseDownEvent;
import me.azz_9.flex_lib.client.event.mouse.MouseUpEvent;
import me.azz_9.flex_lib.client.style.PseudoState;
import me.azz_9.flex_lib.client.style.Sides;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Dimension;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.Border;
import me.azz_9.flex_lib.client.style.property.Cursor;
import me.azz_9.flex_lib.client.style.property.LineStyle;
import me.azz_9.flex_lib.client.style.property.Position;
import me.azz_9.flex_lib.client.style.property.Transform;

/** What the player grabs to move a box of the HUD, with a handle to resize it. The arrow keys move the focused one. */
final class LayoutBox extends Div {

	private static final int COLOR = 0x4f88888c;
	private static final int BORDER_WIDTH = 1;
	private static final int BORDER_COLOR = 0x7fa8a8ac;
	private static final int BORDER_COLOR_HIGHLIGHTED = 0x7ff8f8fc;

	/** Of the scale, while Shift is held. */
	private static final float SCALE_STEP = 0.25f;

	/** What the player is doing with the box. */
	private enum Gesture {
		DRAG,
		RESIZE,
		ARROW_KEYS
	}

	private final EditLayoutScreen screen;
	private final MovableHud module;
	private final MovableBox box;
	private final Handle handle = new Handle();

	private @Nullable Gesture gesture;
	private HudPlacement beforeGesture;
	/** From the corner of the box, or from the handle, to the pointer that holds it. */
	private float grabX;
	private float grabY;
	private final Set<Integer> heldArrows = new HashSet<>();

	LayoutBox(EditLayoutScreen screen, MovableHud module, MovableBox box) {
		this.screen = screen;
		this.module = module;
		this.box = box;
		this.beforeGesture = box.placement();

		setFocusPolicy(FocusPolicy.ALL);
		declaredStyle()
				.set(StyleProperties.POSITION, Position.ABSOLUTE)
				.set(StyleProperties.BACKGROUND_COLOR, COLOR)
				.set(StyleProperties.BORDER, border(BORDER_COLOR))
				.set(StyleProperties.CURSOR, Cursor.MOVE);
		declaredStyle().on(PseudoState.HOVER).set(StyleProperties.BORDER, border(BORDER_COLOR_HIGHLIGHTED));
		declaredStyle().on(PseudoState.FOCUS).set(StyleProperties.BORDER, border(BORDER_COLOR_HIGHLIGHTED));
		add(handle);
		follow();
	}

	private static Sides<Border> border(int color) {
		return Sides.of(Border.of(Length.px(BORDER_WIDTH), LineStyle.SOLID, color));
	}

	MovableBox box() {
		return box;
	}

	boolean isChanging() {
		return gesture != null;
	}

	/** Goes where the box of the HUD is. */
	void follow() {
		int width = (int) Math.ceil(box.getScaledWidth());
		int height = (int) Math.ceil(box.getScaledHeight());
		declaredStyle()
				.set(StyleProperties.LEFT, Length.px(box.getRoundedX()))
				.set(StyleProperties.TOP, Length.px(box.getRoundedY()))
				.set(StyleProperties.WIDTH, Length.px(width))
				.set(StyleProperties.HEIGHT, Length.px(height))
				// a large box does not hide those that it contains
				.set(StyleProperties.Z_INDEX, -width * height);
		// not while it is held: it would jump to another corner
		if (gesture != Gesture.RESIZE) handle.chooseCorner(width, height);
		handle.follow(width, height);
	}

	// ---------------------------------------------------------------- changes

	void moveTo(double x, double y) {
		box.setX(AxisSnap.clamp(x, box.getScaledWidth(), screen.width), module.getAnchorModeX());
		box.setY(AxisSnap.clamp(y, box.getScaledHeight(), screen.height), module.getAnchorModeY());
		onChange();
	}

	private void place(HudPlacement placement) {
		box.setPlacement(placement);
		onChange();
	}

	private void onChange() {
		follow();
		screen.onChange();
	}

	private void begin(Gesture newGesture) {
		// its end never came, or the mouse takes over the keys
		end();
		gesture = newGesture;
		beforeGesture = box.placement();
	}

	private void end() {
		if (gesture == null) return;
		gesture = null;
		heldArrows.clear();
		follow();
		screen.onChangeEnd(box.looksLike(beforeGesture) ? null : new Change(this, beforeGesture, box.placement()));
	}

	/** Something that the player did with a box, and can undo. */
	record Change(LayoutBox box, HudPlacement before, HudPlacement after) implements Action {

		@Override
		public void redo() {
			box.place(after);
		}

		@Override
		public void undo() {
			box.place(before);
		}
	}

	/** To put the box back where it was when the screen was opened. */
	TrackableChanges changes() {
		return new TrackableChanges() {
			private HudPlacement saved = box.placement();

			@Override
			public boolean hasChanged() {
				return !box.looksLike(saved);
			}

			@Override
			public void revertChanges() {
				box.setPlacement(saved);
			}

			@Override
			public void commitChanges() {
				saved = box.placement();
			}
		};
	}

	// ---------------------------------------------------------------- input

	@Override
	public void defaultAction(Event event) {
		super.defaultAction(event);
		switch (event) {
			case MouseDownEvent press when press.leftClick() -> {
				begin(Gesture.DRAG);
				press.setPointerCapture();
				grabX = press.mouseX() - box.getRoundedX();
				grabY = press.mouseY() - box.getRoundedY();
			}
			case DragEvent drag when gesture == Gesture.DRAG -> screen.drag(this, drag.mouseX() - grabX, drag.mouseY() - grabY);
			case MouseUpEvent release when release.leftClick() && gesture == Gesture.DRAG -> end();
			case KeyDownEvent key when isArrow(key) && (gesture == null || gesture == Gesture.ARROW_KEYS) -> {
				if (gesture == null) begin(Gesture.ARROW_KEYS);
				heldArrows.add(key.keyCode());
				moveTo(
						box.getRoundedX() + heldDirection(InputConstants.KEY_LEFT, InputConstants.KEY_RIGHT),
						box.getRoundedY() + heldDirection(InputConstants.KEY_UP, InputConstants.KEY_DOWN)
				);
			}
			case KeyUpEvent key when gesture == Gesture.ARROW_KEYS -> {
				heldArrows.remove(key.keyCode());
				if (heldArrows.isEmpty()) end();
			}
			default -> {
			}
		}
	}

	private static boolean isArrow(KeyEvent key) {
		return key.isLeftArrow() || key.isRightArrow() || key.isUpArrow() || key.isDownArrow();
	}

	private int heldDirection(int backwards, int forwards) {
		return (heldArrows.contains(forwards) ? 1 : 0) - (heldArrows.contains(backwards) ? 1 : 0);
	}

	/** The release of the keys goes to the element that has the focus then. */
	@Override
	protected void onFocusChanged(boolean focused) {
		super.onFocusChanged(focused);
		if (!focused && gesture == Gesture.ARROW_KEYS) end();
	}

	@Override
	protected Component ownName() {
		return module.getName();
	}

	// ---------------------------------------------------------------- handle

	/** At the corner that moves when the scale changes. */
	private final class Handle extends Div {

		private static final int SIZE = 4;
		private static final int COLOR = 0xfff8f8fc;
		private static final int VALUE_GAP = 2;
		private static final float VALUE_SCALE = 0.75f;

		private final Div value = new Div();
		private float shownScale;
		private boolean right;
		private boolean bottom;

		private Handle() {
			declaredStyle()
					.set(StyleProperties.POSITION, Position.ABSOLUTE)
					.set(StyleProperties.WIDTH, Length.px(SIZE))
					.set(StyleProperties.HEIGHT, Length.px(SIZE))
					.set(StyleProperties.BACKGROUND_COLOR, COLOR);
			value.declaredStyle()
					.set(StyleProperties.POSITION, Position.ABSOLUTE)
					.set(StyleProperties.TOP, Length.zero())
					.set(StyleProperties.MINECRAFT_COLOR, Colors.WHITE)
					.set(StyleProperties.POINTER_EVENTS, false);
			add(value);
		}

		private void chooseCorner(int width, int height) {
			right = isAtEnd(box.getAnchorX(), box.getRoundedX() + width / 2.0, screen.width);
			bottom = isAtEnd(box.getAnchorY(), box.getRoundedY() + height / 2.0, screen.height);
		}

		/** Opposite to the anchor, or else towards the center of the window, where there is some space to grow. */
		private static boolean isAtEnd(AnchorPosition anchor, double center, int windowSize) {
			return switch (anchor) {
				case START -> true;
				case CENTER -> center < windowSize / 2.0;
				case END -> false;
			};
		}

		private double cornerX() {
			return box.getX() + (right ? box.getScaledWidth() : 0);
		}

		private double cornerY() {
			return box.getY() + (bottom ? box.getScaledHeight() : 0);
		}

		private void follow(int width, int height) {
			declaredStyle()
					.set(StyleProperties.LEFT, Length.px((right ? width : 0) - SIZE / 2 - BORDER_WIDTH))
					.set(StyleProperties.TOP, Length.px((bottom ? height : 0) - SIZE / 2 - BORDER_WIDTH))
					.set(StyleProperties.CURSOR, right == bottom ? Cursor.NWSE_RESIZE : Cursor.NESW_RESIZE);

			boolean valueShown = gesture == Gesture.RESIZE && MINECRAFT.hasShiftDown();
			value.declaredStyle().set(StyleProperties.VISIBLE, valueShown);
			if (valueShown) showValue();
		}

		private void showValue() {
			if (shownScale != box.getScale()) {
				shownScale = box.getScale();
				value.removeAll();
				value.addTextLiteral("×" + shownScale);
			}
			Dimension distance = Length.px(SIZE + VALUE_GAP);
			value.declaredStyle()
					.set(StyleProperties.LEFT, right ? distance : Dimension.auto())
					.set(StyleProperties.RIGHT, right ? Dimension.auto() : distance)
					.set(StyleProperties.TRANSFORM, Transform.builder().scale(VALUE_SCALE).origin(Length.percent(right ? 0 : 100), Length.zero()).build());
		}

		@Override
		public void defaultAction(Event event) {
			super.defaultAction(event);
			switch (event) {
				case MouseDownEvent press when press.leftClick() -> {
					begin(Gesture.RESIZE);
					press.setPointerCapture();
					grabX = (float) (press.mouseX() - cornerX());
					grabY = (float) (press.mouseY() - cornerY());
				}
				case DragEvent drag when gesture == Gesture.RESIZE -> resizeTo(drag.mouseX() - grabX, drag.mouseY() - grabY);
				case MouseUpEvent release when release.leftClick() && gesture == Gesture.RESIZE -> end();
				default -> {
				}
			}
		}

		/** Puts the corner as close to this point as the proportions of the box allow. */
		private void resizeTo(double x, double y) {
			// how far the corner goes when the scale increases by 1
			double stepX = growth(box.getAnchorX(), right) * box.getWidth();
			double stepY = growth(box.getAnchorY(), bottom) * box.getHeight();
			double squaredStep = stepX * stepX + stepY * stepY;
			if (squaredStep == 0) return;

			double change = ((x - cornerX()) * stepX + (y - cornerY()) * stepY) / squaredStep;
			float scale = (float) Math.clamp(box.getScale() + change, MovableBox.MIN_SCALE, MovableBox.MAX_SCALE);
			float maxScale = box.computeMaxScale();
			if (MINECRAFT.hasShiftDown()) {
				scale = Math.round(scale / SCALE_STEP) * SCALE_STEP;
				maxScale = (float) Math.floor(maxScale / SCALE_STEP) * SCALE_STEP;
			}
			box.setScale(Math.min(scale, maxScale));
			onChange();
		}

		/** A box that is measured from its center grows on both sides. */
		private static double growth(AnchorPosition anchor, boolean atEnd) {
			double growth = anchor == AnchorPosition.CENTER ? 0.5 : 1;
			return atEnd ? growth : -growth;
		}
	}
}
