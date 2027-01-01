package me.azz_9.flex_hud.client.gui.components;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.cursor.CursorType;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import me.azz_9.flex_hud.client.gui.Colors;
import me.azz_9.flex_hud.client.gui.Cursors;
import me.azz_9.flex_hud.client.gui.screens.EditLayoutScreen;
import me.azz_9.flex_hud.client.gui.undoManager.MoveAction;
import me.azz_9.flex_hud.client.gui.undoManager.ScaleAction;
import me.azz_9.flex_hud.client.modules.hud.MovableModule;
import me.azz_9.flex_hud.module.hud.AnchorMode;
import me.azz_9.flex_hud.module.hud.AnchorPosition;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.screen.layout.AxisSnap;

public class MovableWidget extends AbstractWidget.WithInactiveMessage implements TrackableChange {
	private final EditLayoutScreen PARENT;
	private final MovableModule HUD_ELEMENT;
	private double offsetX, offsetY;
	private boolean isMoving;
	private int onKeyPressX;
	private int onKeyPressY;

	private final Set<Integer> pressedKeys = new HashSet<>();

	private static final float SCALE_EPSILON = 0.0001f;
	private final float INITIAL_SCALE;
	private final double INITIAL_OFFSET_X, INITIAL_OFFSET_Y;
	private final AnchorPosition INITIAL_ANCHOR_X, INITIAL_ANCHOR_Y;

	// snap
	private @Nullable Integer snapLineX;
	private @Nullable Integer snapLineY;

	// scale
	public static final float MAX_SCALE = 3.0f;
	public static final float MIN_SCALE = 0.5f;
	private final int HANDLE_SIZE = 4;
	private int handleX = getX() - HANDLE_SIZE / 2;
	private int handleY = getY() - HANDLE_SIZE / 2;
	@SuppressWarnings("NullAway.Init") // set by updateScaleHandle()
	private HandlePosition handlePosition;
	private boolean isDraggingScaleHandle = false;
	private int onClickRight;
	private int onClickBottom;
	private int onClickX;
	private int onClickY;
	private float onClickScale;
	private boolean shouldDrawScaleValue = false;
	private final float STEP = 0.25f;

	private final AnchorMode anchorModeX, anchorModeY;

	public MovableWidget(MovableModule hudElement, AnchorMode anchorModeX, AnchorMode anchorModeY, EditLayoutScreen parent) {
		super(
				hudElement.getRoundedX(),
				hudElement.getRoundedY(),
				hudElement.getWidth(), hudElement.getHeight(), Component.empty()
		);
		this.PARENT = parent;
		this.HUD_ELEMENT = hudElement;
		this.INITIAL_SCALE = hudElement.getScale();
		this.INITIAL_OFFSET_X = hudElement.getOffsetX();
		this.INITIAL_OFFSET_Y = hudElement.getOffsetY();
		this.INITIAL_ANCHOR_X = hudElement.getAnchorX();
		this.INITIAL_ANCHOR_Y = hudElement.getAnchorY();
		this.anchorModeX = anchorModeX;
		this.anchorModeY = anchorModeY;

		updateScaleHandle();
	}

	@Override
	protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
		this.isHovered = (graphics.mouseX() >= getX() && graphics.mouseY() >= getY() && graphics.mouseX() <= getRight() && graphics.mouseY() <= getBottom()) || isScaleHandleHovered(graphics.mouseX(), graphics.mouseY());
		if (graphics.pendingCursor == CursorType.DEFAULT) {
			if (this.isScaleHandleHovered(graphics.mouseX(), graphics.mouseY()) || isDraggingScaleHandle) {
				graphics.requestCursor(
						switch (handlePosition) {
							case BOTTOM_RIGHT, TOP_LEFT -> Cursors.RESIZE_NWSE;
							case BOTTOM_LEFT, TOP_RIGHT -> Cursors.RESIZE_NESW;
						}
				);
			} else if (this.isHovered()) {
				graphics.requestCursor(Cursors.RESIZE_ALL);
			}
		}

		graphics.fill(getX(), getY(), getRight(), getBottom(), 0x4f88888c);
		int color;
		if (this.isHovered() || this.isFocused()) {
			color = 0x7ff8f8fc;
		} else {
			color = 0x7fa8a8ac;
		}

		graphics.outline(getX(), getY(), getWidth(), getHeight(), color);

		if (snapLineY != null) {
			graphics.horizontalLine(0, graphics.guiWidth(), snapLineY, 0x7fff0000);
		}
		if (snapLineX != null) {
			graphics.verticalLine(snapLineX, 0, graphics.guiHeight(), 0x7fff0000);
		}

		renderScaleHandler(graphics);
	}

	public void renderScaleHandler(GuiGraphicsExtractor graphics) {
		graphics.fill(handleX, handleY, handleX + HANDLE_SIZE, handleY + HANDLE_SIZE, 0xffF8F8FC);

		if (shouldDrawScaleValue) {
			String text = "×" + HUD_ELEMENT.getScale();
			int valueX;
			if (handlePosition == HandlePosition.TOP_RIGHT || handlePosition == HandlePosition.BOTTOM_RIGHT) {
				// text to the right of the handle
				valueX = handleX + HANDLE_SIZE + HANDLE_SIZE / 2;
			} else {
				// text to the left of the handle
				valueX = handleX + HANDLE_SIZE - MINECRAFT.font.width(text);
			}
			int valueY = handleY;

			Matrix3x2fStack matrices = graphics.pose();
			matrices.pushMatrix();
			matrices.translate(valueX, valueY);
			matrices.scale(0.75f);

			graphics.text(MINECRAFT.font, text, 0, 0, Colors.WHITE, true);

			matrices.popMatrix();
		}
	}

	public void updateScaleHandle() {
		double screenCenterX = MINECRAFT.getWindow().getGuiScaledWidth() / 2.0;
		double screenCenterY = MINECRAFT.getWindow().getGuiScaledHeight() / 2.0;
		double centerX = getX() + getWidth() / 2.0;
		double centerY = getY() + getHeight() / 2.0;

		if (centerX < screenCenterX) {
			if (centerY < screenCenterY) {
				handlePosition = HandlePosition.BOTTOM_RIGHT;
			} else {
				handlePosition = HandlePosition.TOP_RIGHT;
			}
		} else {
			if (centerY < screenCenterY) {
				handlePosition = HandlePosition.BOTTOM_LEFT;
			} else {
				handlePosition = HandlePosition.TOP_LEFT;
			}
		}

		refreshScaleHandleCoords();
	}

	public void refreshScaleHandleCoords() {
		switch (handlePosition) {
			case TOP_LEFT -> {
				handleX = getX() - HANDLE_SIZE / 2;
				handleY = getY() - HANDLE_SIZE / 2;
			}
			case TOP_RIGHT -> {
				handleX = getRight() - HANDLE_SIZE / 2;
				handleY = getY() - HANDLE_SIZE / 2;
			}
			case BOTTOM_LEFT -> {
				handleX = getX() - HANDLE_SIZE / 2;
				handleY = getBottom() - HANDLE_SIZE / 2;
			}
			case BOTTOM_RIGHT -> {
				handleX = getRight() - HANDLE_SIZE / 2;
				handleY = getBottom() - HANDLE_SIZE / 2;
			}
		}
	}

	public void updateDimensionAndPosition() {
		setRectangle(
				(int) Math.ceil(HUD_ELEMENT.getScaledWidth()), (int) Math.ceil(HUD_ELEMENT.getScaledHeight()),
				HUD_ELEMENT.getRoundedX(), HUD_ELEMENT.getRoundedY()
		);
	}

	@Override
	public void onClick(MouseButtonEvent click, boolean bl) {
		if (isScaleHandleHovered(click.x(), click.y())) {
			isDraggingScaleHandle = true;
			onClickRight = HUD_ELEMENT.getWidth() + getX();
			onClickBottom = HUD_ELEMENT.getHeight() + getY();
		} else {
			offsetX = click.x() - getX();
			offsetY = click.y() - getY();
		}
		onClickX = HUD_ELEMENT.getRoundedX();
		onClickY = HUD_ELEMENT.getRoundedY();
		onClickScale = HUD_ELEMENT.getScale();
	}

	@Override
	protected void onDrag(MouseButtonEvent click, double d, double e) {
		if (!isDraggingScaleHandle) {
			isMoving = true;
			double x = click.x() - offsetX;
			double y = click.y() - offsetY;
			snapElement(x, y);
		} else {
			double oppositeCornerX;
			double oppositeCornerY;

			// Vecteur direction de la droite
			double dx;
			double dy;
			switch (handlePosition) {
				case TOP_LEFT -> {
					dx = onClickX - onClickRight;
					dy = onClickY - onClickBottom;
					oppositeCornerX = getX() + HUD_ELEMENT.getScaledWidth();
					oppositeCornerY = getY() + HUD_ELEMENT.getScaledHeight();
				}
				case TOP_RIGHT -> {
					dx = onClickRight - onClickX;
					dy = onClickY - onClickBottom;
					oppositeCornerX = getX();
					oppositeCornerY = getY() + HUD_ELEMENT.getScaledHeight();
				}
				case BOTTOM_LEFT -> {
					dx = onClickX - onClickRight;
					dy = onClickBottom - onClickY;
					oppositeCornerX = getX() + HUD_ELEMENT.getScaledWidth();
					oppositeCornerY = getY();
				}
				default -> {
					dx = onClickRight - onClickX;
					dy = onClickBottom - onClickY;
					oppositeCornerX = getX();
					oppositeCornerY = getY();
				}
			}

			// Calcul du paramètre t (projection du point de la souris sur la droite)
			double denom = dx * dx + dy * dy;
			double t = (denom == 0) ? 0 : ((click.x() - oppositeCornerX) * dx + (click.y() - oppositeCornerY) * dy) / denom;

			// Clamping de t pour rester dans les limites du segment
			t = Math.clamp(t, MIN_SCALE, MAX_SCALE);

			// Coordonnées du point projeté sur le segment
			double closestX = oppositeCornerX + t * dx;
			double closestY = oppositeCornerY + t * dy;

			// Calcul de l'échelle en fonction de la distance projetée
			float newScale = (float) (Math.sqrt(Math.pow((closestX - oppositeCornerX), 2) + Math.pow((closestY - oppositeCornerY), 2))
					/ Math.sqrt(dx * dx + dy * dy));

			// Arrondi à STEP près si Maj est enfoncé
			if (MINECRAFT.hasShiftDown()) {
				newScale = Math.round(newScale / STEP) * STEP;
				shouldDrawScaleValue = true;
			}

			setScale(newScale);
		}
	}

	@Override
	public void onRelease(MouseButtonEvent click) {
		if (isDraggingScaleHandle) {
			updateScaleHandle();

			PARENT.undoManager.addAction(new ScaleAction(this, onClickScale, HUD_ELEMENT.getScale()));

			isDraggingScaleHandle = false;
			shouldDrawScaleValue = false;
		} else if (isMoving && (onClickX != getX() || onClickY != getY())) {
			PARENT.undoManager.addAction(new MoveAction(this, onClickX, onClickY, getX(), getY()));

			isMoving = false;
		}

		snapLineX = null;
		snapLineY = null;
	}

	@Override
	public boolean keyPressed(KeyEvent input) {
		if (isDraggingScaleHandle) {
			return true; // so pressing a key won't do anything
		}
		if (this.isFocused() && isArrowKey(input)) {
			if (pressedKeys.isEmpty()) {
				onKeyPressX = getX();
				onKeyPressY = getY();
			}
			pressedKeys.add(input.keycode());
			if (pressedKeys.contains(InputConstants.KEYCODE_UP)) {
				moveTo(getX(), getY() - 1);
			}
			if (pressedKeys.contains(InputConstants.KEYCODE_DOWN)) {
				moveTo(getX(), getY() + 1);
			}
			if (pressedKeys.contains(InputConstants.KEYCODE_LEFT)) {
				moveTo(getX() - 1, getY());
			}
			if (pressedKeys.contains(InputConstants.KEYCODE_RIGHT)) {
				moveTo(getX() + 1, getY());
			}
			updateScaleHandle();
			return true;
		}
		return false;
	}

	private boolean isArrowKey(KeyEvent input) {
		return input.isUp() || input.isDown() || input.isLeft() || input.isRight();
	}

	@Override
	public boolean keyReleased(KeyEvent input) {
		shouldDrawScaleValue = false;

		if (isArrowKey(input)) {
			pressedKeys.remove(input.keycode());
			if (pressedKeys.isEmpty() && (onKeyPressX != getX() || onKeyPressY != getY())) {
				PARENT.undoManager.addAction(new MoveAction(this, onKeyPressX, onKeyPressY, getX(), getY()));
			}
		}

		return false;
	}

	private void snapElement(double x, double y) {
		AxisSnap.Targets targets = AxisSnap.Targets.WINDOW_AND_BOXES;
		if (MINECRAFT.hasControlDown()) targets = AxisSnap.Targets.WINDOW;
		if (MINECRAFT.hasShiftDown()) targets = AxisSnap.Targets.NONE;

		List<MovableWidget> others = PARENT.getMovableWidgets().stream().filter(widget -> widget != this).toList();
		AxisSnap snapX = AxisSnap.of(x, HUD_ELEMENT.getScaledWidth(), MINECRAFT.getWindow().getGuiScaledWidth(), targets,
				others.stream().map(widget -> new AxisSnap.Span(widget.getX(), widget.getRight())).toList());
		AxisSnap snapY = AxisSnap.of(y, HUD_ELEMENT.getScaledHeight(), MINECRAFT.getWindow().getGuiScaledHeight(), targets,
				others.stream().map(widget -> new AxisSnap.Span(widget.getY(), widget.getBottom())).toList());

		snapLineX = snapX.guide();
		snapLineY = snapY.guide();
		moveTo(snapX.position(), snapY.position());
	}

	public void moveTo(double x, double y) {
		x = Math.clamp(x, 0, MINECRAFT.getWindow().getGuiScaledWidth() - this.getWidth());
		y = Math.clamp(y, 0, MINECRAFT.getWindow().getGuiScaledHeight() - this.getHeight());

		HUD_ELEMENT.setX(x, anchorModeX);
		HUD_ELEMENT.setY(y, anchorModeY);
		this.setPosition(HUD_ELEMENT.getRoundedX(), HUD_ELEMENT.getRoundedY());
		updateScaleHandle();
	}

	public void setScale(float scale) {
		scale = Math.clamp(scale, MIN_SCALE, MAX_SCALE);

		if (scale != HUD_ELEMENT.getScale()) {

			float maxScale = HUD_ELEMENT.computeMaxScale();

			if (scale > maxScale) {
				if (shouldDrawScaleValue) { // is snapping
					scale = (float) (Math.floor(maxScale / STEP) * STEP);
				} else {
					scale = maxScale;
				}
			}

			HUD_ELEMENT.setScale(scale);
			updateDimensionAndPosition();
			refreshScaleHandleCoords();
		}
	}

	private boolean isScaleHandleHovered(double mouseX, double mouseY) {
		return mouseX >= handleX && mouseX < handleX + HANDLE_SIZE && mouseY >= handleY && mouseY < handleY + HANDLE_SIZE;
	}

	@Override
	public boolean isMouseOver(double mouseX, double mouseY) {
		return this.active && this.visible && this.isHovered;
	}

	@Override
	public boolean hasChanged() {
		return getInitialRoundedX() != HUD_ELEMENT.getRoundedX() ||
				getInitialRoundedY() != HUD_ELEMENT.getRoundedY() ||
				Math.abs(INITIAL_SCALE - HUD_ELEMENT.getScale()) > SCALE_EPSILON; // scale
	}

	private int getInitialRoundedX() {
		return Math.round(HudPlacement.clampedPosition(
				INITIAL_OFFSET_X,
				INITIAL_ANCHOR_X,
				HUD_ELEMENT.getWidth() * INITIAL_SCALE,
				MINECRAFT.getWindow().getGuiScaledWidth()
		));
	}

	private int getInitialRoundedY() {
		return Math.round(HudPlacement.clampedPosition(
				INITIAL_OFFSET_Y,
				INITIAL_ANCHOR_Y,
				HUD_ELEMENT.getHeight() * INITIAL_SCALE,
				MINECRAFT.getWindow().getGuiScaledHeight()
		));
	}

	@Override
	public void revertChanges() {
		HUD_ELEMENT.setPos(INITIAL_OFFSET_X, INITIAL_OFFSET_Y, INITIAL_ANCHOR_X, INITIAL_ANCHOR_Y);
		HUD_ELEMENT.setScale(INITIAL_SCALE);
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput output) {
	}

	private enum HandlePosition {
		TOP_LEFT,
		TOP_RIGHT,
		BOTTOM_LEFT,
		BOTTOM_RIGHT
	}
}
