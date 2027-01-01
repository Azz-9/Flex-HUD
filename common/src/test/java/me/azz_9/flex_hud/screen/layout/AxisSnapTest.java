package me.azz_9.flex_hud.screen.layout;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import me.azz_9.flex_hud.screen.layout.AxisSnap.Span;
import me.azz_9.flex_hud.screen.layout.AxisSnap.Targets;

/** A box of 100 in a window of 640, with another box from 200 to 260. */
class AxisSnapTest {

	private static final int WINDOW = 640;
	private static final int SIZE = 100;
	private static final List<Span> OTHERS = List.of(new Span(200, 260));

	private static AxisSnap snap(double position, Targets targets) {
		return AxisSnap.of(position, SIZE, WINDOW, targets, OTHERS);
	}

	@ParameterizedTest
	@CsvSource({
			// the center of the window
			"264, 270, 320",
			"279, 270, 320",
			"280, 280,",
			// its sides have no line
			"2,   0,",
			"3,   3,",
			"538, 540,",
			"537, 537,",
			// a side of the box on a side of the other one
			"202, 200, 200",
			"98,  100, 200",
			"162, 160, 260",
			"203, 203,",
			"50,  50,",
	})
	void theBoxGoesToWhatIsClose(double position, double snapped, Integer guide) {
		assertEquals(new AxisSnap(snapped, guide), snap(position, Targets.WINDOW_AND_BOXES));
	}

	/** 258 is at 12 of the center, but at 2 of the other box; 261 is at 9 of the center, and at 1 of it. */
	@ParameterizedTest
	@CsvSource({"258, 260, 260", "261, 260, 260", "266, 270, 320"})
	void theClosestTargetWins(double position, double snapped, Integer guide) {
		assertEquals(new AxisSnap(snapped, guide), snap(position, Targets.WINDOW_AND_BOXES));
	}

	@Test
	void theTargetsAreChosen() {
		assertEquals(new AxisSnap(202, null), snap(202, Targets.WINDOW));
		assertEquals(new AxisSnap(270, 320), snap(265, Targets.WINDOW));
		assertEquals(new AxisSnap(202, null), snap(202, Targets.NONE));
		assertEquals(new AxisSnap(265, null), snap(265, Targets.NONE));
	}

	@Test
	void theBoxStaysInTheWindow() {
		for (Targets targets : Targets.values()) {
			assertEquals(0, snap(-50, targets).position());
			assertEquals(540, snap(900, targets).position());
			// its last pixel too
			assertEquals(539, AxisSnap.of(900, 100.5, WINDOW, targets, List.of()).position());
			assertEquals(0, AxisSnap.of(50, 700, WINDOW, targets, List.of()).position(), "larger than the window");
		}
	}
}
