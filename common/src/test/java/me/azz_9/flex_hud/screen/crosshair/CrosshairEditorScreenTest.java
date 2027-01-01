package me.azz_9.flex_hud.screen.crosshair;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.server.Bootstrap;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.module.vanilla.CrosshairTexture;
import me.azz_9.flex_hud.testing.FakeMinecraft;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexNode;
import me.azz_9.flex_lib.client.component.ScreenGeometry;
import me.azz_9.flex_lib.client.geometry.Rect;
import me.azz_9.flex_lib.config.ConfigEntry;

class CrosshairEditorScreenTest {

	private static final int WHITE = 0xffffffff;
	private static final int EMPTY = 0;
	private static final int UNDO = InputConstants.KEY_Z;
	private static final int REDO = InputConstants.KEY_Y;

	private CrosshairOption option;
	private CrosshairEditorScreen screen;
	private Rect canvas;

	/** The sound of the buttons is in a registry. */
	@BeforeAll
	static void loadRegistries() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@BeforeEach
	@SuppressWarnings("unchecked")
	void openEditor() {
		FakeMinecraft.install(640, 360);
		Modules.getInstance(false);
		ConfigEntry<int[][]> entry = (ConfigEntry<int[][]>) FlexHudConfig.FILE.group("crosshair").entries().get("pixels");
		option = CrosshairOption.builder(entry).buildLive();
		screen = new CrosshairEditorScreen(option, null);
		screen.init(Minecraft.getInstance(), 640, 360);
		canvas = findCanvas();
	}

	@AfterEach
	void restoreTheDefaultValue() {
		option.resetToDefault();
	}

	private Rect findCanvas() {
		CrosshairCanvas found = find(screen.root());
		assertNotNull(found);
		return ScreenGeometry.boundsOnScreen(found);
	}

	private static @Nullable CrosshairCanvas find(Div parent) {
		for (FlexNode child : parent.children()) {
			if (child instanceof CrosshairCanvas canvas) return canvas;
			CrosshairCanvas inside = child instanceof Div div ? find(div) : null;
			if (inside != null) return inside;
		}
		return null;
	}

	/** In the middle of a pixel. */
	private MouseButtonEvent at(int x, int y, int button) {
		float pixelSize = (canvas.right() - canvas.left()) / CrosshairTexture.SIZE;
		return new MouseButtonEvent(canvas.left() + (x + 0.5) * pixelSize, canvas.top() + (y + 0.5) * pixelSize, new MouseButtonInfo(button, 0));
	}

	/** Presses the button on the first pixel, and releases it on the last one. Each is an x then a y. */
	private void stroke(int button, int[]... pixels) {
		MouseButtonEvent press = at(pixels[0][0], pixels[0][1], button);
		screen.mouseMoved(press.x(), press.y());
		screen.mouseClicked(press, false);
		MouseButtonEvent last = press;
		for (int[] pixel : pixels) {
			last = at(pixel[0], pixel[1], button);
			screen.mouseMoved(last.x(), last.y());
		}
		screen.mouseReleased(last);
	}

	private void press(int key) {
		screen.keyPressed(new KeyEvent(key, 0, InputConstants.MOD_CONTROL));
	}

	@Test
	void theLeftButtonDrawsAndTheRightOneErases() {
		stroke(InputConstants.MOUSE_BUTTON_LEFT, new int[]{0, 0}, new int[]{1, 0}, new int[]{1, 1});
		int[][] texture = option.entry().value();
		assertEquals(WHITE, texture[0][0]);
		assertEquals(WHITE, texture[0][1]);
		assertEquals(WHITE, texture[1][1]);
		assertEquals(EMPTY, texture[1][0]);

		stroke(InputConstants.MOUSE_BUTTON_RIGHT, new int[]{7, 7});
		assertEquals(EMPTY, option.entry().value()[7][7]);
	}

	@Test
	void aWholeStrokeIsUndoneAtOnce() {
		int[][] before = option.workingValue();
		stroke(InputConstants.MOUSE_BUTTON_LEFT, new int[]{0, 0}, new int[]{1, 0}, new int[]{2, 0});
		int[][] after = option.workingValue();

		press(UNDO);
		assertArrayEquals(before, option.entry().value());
		press(REDO);
		assertArrayEquals(after, option.entry().value());
	}

	/** Otherwise the next undo would seem to do nothing. */
	@Test
	void aStrokeThatChangesNothingIsNotUndone() {
		int[][] before = option.workingValue();
		stroke(InputConstants.MOUSE_BUTTON_LEFT, new int[]{0, 0});
		stroke(InputConstants.MOUSE_BUTTON_LEFT, new int[]{0, 0});

		press(UNDO);

		assertArrayEquals(before, option.entry().value());
	}

	@Test
	void nothingIsDrawnOutOfTheCanvas() {
		int[][] before = option.workingValue();
		screen.mouseClicked(new MouseButtonEvent(canvas.left() - 2, canvas.top() + 10, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0)), false);

		assertArrayEquals(before, option.workingValue());
	}

	@Test
	void theCanvasFollowsTheSizeOfTheWindow() {
		assertEquals(15 * 17, canvas.bottom() - canvas.top());

		screen.resize(Minecraft.getInstance(), 400, 250);
		screen.root().updateFrame();

		Rect smaller = findCanvas();
		assertEquals(15 * 10, smaller.bottom() - smaller.top());
		assertEquals(15 * 10, smaller.right() - smaller.left());
	}
}
