package me.azz_9.flex_hud.screen.crosshair;

import net.minecraft.client.gui.GuiGraphicsExtractor;

import org.joml.Vector2f;

import java.util.Arrays;
import java.util.function.Consumer;
import java.util.function.IntSupplier;

import me.azz_9.flex_hud.client.gui.render.QuadBatch;
import me.azz_9.flex_hud.module.vanilla.CrosshairTexture;
import me.azz_9.flex_lib.client.FlexColors;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.component.ScreenGeometry;
import me.azz_9.flex_lib.client.event.Event;
import me.azz_9.flex_lib.client.event.mouse.DragEvent;
import me.azz_9.flex_lib.client.event.mouse.MouseDownEvent;
import me.azz_9.flex_lib.client.event.mouse.MouseEvent;
import me.azz_9.flex_lib.client.event.mouse.MouseMoveEvent;
import me.azz_9.flex_lib.client.event.mouse.MouseUpEvent;
import me.azz_9.flex_lib.client.graphics.FlexGraphics;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.Cursor;

/** The crosshair in large: the left button draws its pixels, and the right one erases them. */
final class CrosshairCanvas extends FlexElement {

	private static final int LINE_COLOR = 0xffdfdfdf;
	private static final int LINE_COLOR_HOVERED = 0xffdf1515;
	private static final int EMPTY_COLOR = 0xff3a3a3a;
	/** In the row and in the column of the center. */
	private static final int EMPTY_COLOR_CENTER = 0xff424242;
	private static final int NONE = -1;

	private final CrosshairOption option;
	private final IntSupplier brush;
	private final Consumer<CrosshairOption.Change> onStroke;
	private final QuadBatch shapes = new QuadBatch();

	private int pixelSize = 1;
	private int hoveredX = NONE;
	private int hoveredY = NONE;
	/** The button of the mouse that draws, or {@link #NONE}. */
	private int button = NONE;
	private int strokeColor;
	private int[][] beforeStroke = CrosshairTexture.empty();

	/**
	 * @param brush    the color to draw with
	 * @param onStroke called when a button that changed something is released
	 */
	CrosshairCanvas(CrosshairOption option, IntSupplier brush, Consumer<CrosshairOption.Change> onStroke) {
		this.option = option;
		this.brush = brush;
		this.onStroke = onStroke;
		declaredStyle()
				.set(StyleProperties.FLEX_SHRINK, 0f)
				.set(StyleProperties.CURSOR, Cursor.POINTER);
	}

	void setPixelSize(int newPixelSize) {
		pixelSize = newPixelSize;
		declaredStyle()
				.set(StyleProperties.WIDTH, Length.px(CrosshairTexture.SIZE * pixelSize))
				.set(StyleProperties.HEIGHT, Length.px(CrosshairTexture.SIZE * pixelSize));
	}

	@Override
	public void defaultAction(Event event) {
		super.defaultAction(event);
		switch (event) {
			case MouseDownEvent press when button == NONE && (press.leftClick() || press.rightClick()) -> {
				button = press.button();
				strokeColor = press.leftClick() ? brush.getAsInt() : FlexColors.TRANSPARENT;
				beforeStroke = option.workingValue();
				press.setPointerCapture();
				hover(press);
				drawPixel();
			}
			case MouseMoveEvent move -> hover(move);
			case DragEvent drag when button != NONE -> drawPixel();
			case MouseUpEvent release when release.button() == button -> {
				button = NONE;
				release.releasePointerCapture();
				if (!Arrays.deepEquals(beforeStroke, option.workingValue())) {
					onStroke.accept(new CrosshairOption.Change(option, beforeStroke, option.workingValue()));
				}
			}
			default -> {
			}
		}
	}

	private void hover(MouseEvent mouse) {
		Vector2f point = ScreenGeometry.toLocal(this, mouse.mouseX(), mouse.mouseY());
		hoveredX = pixelAt(point.x - contentBox().x());
		hoveredY = pixelAt(point.y - contentBox().y());
	}

	private int pixelAt(float position) {
		int pixel = (int) Math.floor(position / pixelSize);
		return pixel >= 0 && pixel < CrosshairTexture.SIZE ? pixel : NONE;
	}

	private void drawPixel() {
		if (hoveredX == NONE || hoveredY == NONE) return;
		// the previous one is kept to undo
		int[][] texture = CrosshairTexture.copyOf(option.workingValue());
		texture[hoveredY][hoveredX] = strokeColor;
		option.setWorkingValue(texture);
	}

	@Override
	public void render(GuiGraphicsExtractor graphics, float opacity) {
		super.render(graphics, opacity);
		int left = contentBox().roundedX();
		int top = contentBox().roundedY();

		// under the pixels, that hide it
		int dotMargin = pixelSize / 4;
		for (int y = 0; y < CrosshairTexture.SIZE; y++) {
			for (int x = 0; x < CrosshairTexture.SIZE; x++) {
				boolean center = x == CrosshairTexture.SIZE / 2 || y == CrosshairTexture.SIZE / 2;
				int pixelLeft = left + x * pixelSize;
				int pixelTop = top + y * pixelSize;
				shapes.rect(pixelLeft + dotMargin, pixelTop + dotMargin, pixelLeft + pixelSize - dotMargin, pixelTop + pixelSize - dotMargin,
						center ? EMPTY_COLOR_CENTER : EMPTY_COLOR, false, 0, 0);
			}
		}
		CrosshairTexture.draw(shapes, option.workingValue(), left, top, pixelSize, opacity);

		// each pixel has its outline: the lines between two of them are twice as thick
		int size = CrosshairTexture.SIZE * pixelSize;
		for (int i = 0; i < CrosshairTexture.SIZE; i++) {
			for (int line : new int[]{i * pixelSize, (i + 1) * pixelSize - 1}) {
				shapes.rect(left + line, top, left + line + 1, top + size, LINE_COLOR, false, 0, 0);
				shapes.rect(left, top + line, left + size, top + line + 1, LINE_COLOR, false, 0, 0);
			}
		}
		shapes.submitShapes(graphics);

		if ((isHovered() || button != NONE) && hoveredX != NONE && hoveredY != NONE) {
			FlexGraphics.outline(graphics, left + hoveredX * pixelSize, top + hoveredY * pixelSize, pixelSize, pixelSize, LINE_COLOR_HOVERED);
		}
	}
}
