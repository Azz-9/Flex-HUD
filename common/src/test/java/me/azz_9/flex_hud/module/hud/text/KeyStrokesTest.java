package me.azz_9.flex_hud.module.hud.text;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class KeyStrokesTest {

	@Test
	void aKeyLightsUpFasterThanItGoesOut() {
		KeyStrokes.Fade fade = new KeyStrokes.Fade();
		assertEquals(0, fade.update(false, 1000));
		assertEquals(0, fade.update(true, 1000));
		assertEquals(0.5f, fade.update(true, 1050));
		assertEquals(1, fade.update(true, 5000));
		assertEquals(1, fade.update(false, 5000));
		assertEquals(0.5f, fade.update(false, 5200));
		assertEquals(0, fade.update(false, 5400));
	}
}
