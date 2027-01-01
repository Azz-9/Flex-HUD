package me.azz_9.flex_hud.client.gui.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

import net.minecraft.network.chat.Component;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import me.azz_9.flex_hud.testing.FakeMinecraft;

class CachedNumberLabelTest {

	private final CachedNumberLabel label = new CachedNumberLabel();

	@BeforeEach
	void openWindow() {
		FakeMinecraft.install(640, 360);
	}

	@ParameterizedTest
	@CsvSource({
			"-0.0, 0, 0",
			"-0.3, 0, 0",
			"-0.04, 1, 0.0",
			"-0.3, 1, -0.3",
			"-0.6, 0, -1",
			"12.34, 1, 12.3"
	})
	void aNumberThatIsRoundedToZeroHasNoSign(float value, int decimals, String expected) {
		assertEquals(new CachedLabel(Component.literal(expected)).width(), label.get(value, decimals).width());
	}

	@Test
	void theLabelIsKeptUntilItsTextChanges() {
		CachedLabel zero = label.get(0, 0);

		assertSame(zero, label.get(-0.3f, 0));
		assertNotSame(zero, label.get(-0.6f, 0));
	}
}
