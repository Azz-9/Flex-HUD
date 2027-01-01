package me.azz_9.flex_hud.module.hud;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_hud.testing.FakeMinecraft;
import me.azz_9.flex_lib.config.ConfigGroup;

/** Where a box of the HUD is, in a window of 640x360. */
class MovableBoxTest {

	private static final float DELTA = 0.001f;

	private ConfigGroup config;
	private int boxCount;

	@BeforeEach
	void openAWindow() {
		FakeMinecraft.install(640, 360);
		config = FlexHudConfig.FILE.group("test_box");
	}

	@AfterEach
	void removeConfig() {
		config.remove();
	}

	@ParameterizedTest
	@CsvSource({
			// a box of 100x20
			"START,  10,  1,   10,  10",
			"CENTER, 10,  1,   280, 180",
			"END,    -10, 1,   530, 330",
			// the anchor stays in place when the scale changes
			"START,  10,  0.5, 10,  10",
			"CENTER, 10,  0.5, 305, 185",
			"END,    -10, 0.5, 580, 340",
			"CENTER, 10,  3,   180, 160",
			"END,    -10, 3,   330, 290",
			// kept inside the window
			"START,  -10, 1,   0,   0",
			"START,  999, 1,   540, 340",
			"CENTER, 999, 1,   540, 340",
			"END,    10,  1,   540, 340",
			// larger than the window in one direction
			"END,    -10, 7,   0,   210"
	})
	void theAnchorPlacesTheBox(AnchorPosition anchor, double offset, float scale, float x, float y) {
		VanillaBox box = box(offset, anchor, scale);

		assertEquals(x, box.getX(), DELTA);
		assertEquals(y, box.getY(), DELTA);
	}

	@Test
	void theBoxFollowsTheSizeOfTheWindow() {
		VanillaBox center = box(10, AnchorPosition.CENTER, 1);
		VanillaBox end = box(-10, AnchorPosition.END, 1);
		FakeMinecraft.install(320, 240);

		assertEquals(120, center.getX(), DELTA);
		assertEquals(120, center.getY(), DELTA);
		assertEquals(210, end.getX(), DELTA);
		assertEquals(210, end.getY(), DELTA);
	}

	/** Half a pixel goes to the right and down. */
	@Test
	void thePositionIsRounded() {
		VanillaBox box = box(0, AnchorPosition.CENTER, 1);
		box.setSize(101, 21);

		assertEquals(269.5f, box.getX(), DELTA);
		assertEquals(270, box.getRoundedX());
		assertEquals(170, box.getRoundedY());
	}

	@ParameterizedTest
	@CsvSource({"START, 200, 100", "CENTER, -70, -70", "END, -340, -240"})
	void movingTheBoxKeepsAFixedAnchor(AnchorMode mode, double offsetX, double offsetY) {
		VanillaBox box = box(0, AnchorPosition.START, 1);
		box.setX(200, mode);
		box.setY(100, mode);

		assertEquals(mode.toAnchorPosition(), box.getAnchorX());
		assertEquals(mode.toAnchorPosition(), box.getAnchorY());
		assertEquals(offsetX, box.getOffsetX(), DELTA);
		assertEquals(offsetY, box.getOffsetY(), DELTA);
		assertEquals(200, box.getX(), DELTA);
		assertEquals(100, box.getY(), DELTA);
	}

	/** By the center of the box: the first quarter of the window, the last one, or between them, limits included. */
	@ParameterizedTest
	@CsvSource({
			"0,   0,   START,  START",
			"109, 79,  START,  START",
			"110, 80,  CENTER, CENTER",
			"430, 260, CENTER, CENTER",
			"431, 261, END,    END"
	})
	void theAutomaticAnchorIsTheClosestOne(double x, double y, AnchorPosition anchorX, AnchorPosition anchorY) {
		VanillaBox box = box(0, AnchorPosition.START, 1);
		box.setX(x, AnchorMode.AUTO);
		box.setY(y, AnchorMode.AUTO);

		assertEquals(anchorX, box.getAnchorX());
		assertEquals(anchorY, box.getAnchorY());
		assertEquals(x, box.getX(), DELTA);
		assertEquals(y, box.getY(), DELTA);
	}

	@ParameterizedTest
	@CsvSource({
			// the width is the limit of a box of 100x20: 640 / 100
			"START,  0,    6.4",
			"START,  40,   6",
			"CENTER, 0,    6.4",
			"CENTER, 40,   5.6",
			"END,    0,    6.4",
			"END,    -40,  6",
	})
	void theBoxCanGrowUntilTheWindow(AnchorPosition anchor, double offset, float scale) {
		assertEquals(scale, box(offset, anchor, 1).computeMaxScale(), DELTA);
	}

	@Test
	void theHeightLimitsTheScaleToo() {
		VanillaBox box = box(0, AnchorPosition.START, 1);
		box.setSize(100, 180);

		assertEquals(2, box.computeMaxScale(), DELTA);
	}

	/** One more of 100x20. */
	private VanillaBox box(double offset, AnchorPosition anchor, float scale) {
		VanillaBox box = new VanillaBox(config, "-" + boxCount++, new HudPlacement(offset, offset, anchor, anchor, scale));
		box.setSize(100, 20);
		return box;
	}
}
