package me.azz_9.flex_hud.module.hud;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class IdleFadeTest {

	private static final long START = 1_000_000;

	private final IdleFade fade = new IdleFade();

	@Test
	void nothingIsShownBeforeTheFirstMove() {
		assertEquals(0, fade.opacity(START, 0));
	}

	@Test
	void itAppearsThenFadesAway() {
		assertEquals(0, fade.opacity(START, START));
		assertEquals(0.5f, fade.opacity(START + 50, START));
		assertEquals(1, fade.opacity(START + 100, START));
		assertEquals(1, fade.opacity(START + 2000, START));
		assertEquals(0.5f, fade.opacity(START + 3000, START));
		assertEquals(0, fade.opacity(START + 4000, START));
		assertEquals(0, fade.opacity(START + 9000, START));
	}

	@Test
	void aMoveBringsItBack() {
		fade.opacity(START, START);
		assertEquals(0.5f, fade.opacity(START + 3000, START));
		// it did not disappear: no need to appear again
		assertEquals(1, fade.opacity(START + 3010, START + 3010));

		assertEquals(0, fade.opacity(START + 9000, START + 3010));
		assertEquals(0, fade.opacity(START + 9010, START + 9010));
		assertEquals(0.5f, fade.opacity(START + 9060, START + 9010));
	}
}
