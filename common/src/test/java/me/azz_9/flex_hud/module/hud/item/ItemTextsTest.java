package me.azz_9.flex_hud.module.hud.item;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.network.chat.Component;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import me.azz_9.flex_hud.client.gui.render.FontState;
import me.azz_9.flex_hud.testing.FakeMinecraft;
import me.azz_9.flex_lib.client.screen.FlexOverlay;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.property.AlignItems;
import me.azz_9.flex_lib.client.style.property.Display;

class ItemTextsTest {

	@BeforeEach
	void installFont() {
		FakeMinecraft.install(640, 360);
	}

	@ParameterizedTest
	@CsvSource({"0, 00:00", "90, 01:30", "3599, 59:59", "3600, 01:00:00", "45296, 12:34:56"})
	void theHoursOfAnEffectAreWrittenWhenThereAreSome(int seconds, String expected) {
		assertEquals(expected, PotionEffect.format(seconds));
	}

	@ParameterizedTest
	@CsvSource({
			"0, false, false, DAY_CLEAR",
			"12749, true, false, DAY_RAIN",
			"12750, false, false, NIGHT_CLEAR",
			"47000, true, true, NIGHT_THUNDER",
			"47251, true, true, DAY_THUNDER"
	})
	void theIconOfTheWeatherIsNotTheSameAtNight(long time, boolean raining, boolean thundering, WeatherDisplay.Weather expected) {
		assertEquals(expected, WeatherDisplay.Weather.of(time, raining, thundering));
	}

	private static void assertSize(int width, int height, StyledText text) {
		text.measure();
		FlexOverlay overlay = new FlexOverlay();
		overlay.root().declaredStyle()
				.set(StyleProperties.DISPLAY, Display.FLEX)
				.set(StyleProperties.ALIGN_ITEMS, AlignItems.START);
		overlay.root().add(text);
		overlay.root().resize(640, 360);
		overlay.root().updateLayout();
		assertEquals(width, text.borderBox().width());
		assertEquals(height, text.borderBox().height());
		overlay.root().remove(text);
	}

	/** A module that is on when the game starts has its text before the font is loaded. */
	@Test
	void aTextIsMeasuredAgainWhenTheFontChanges() {
		FakeMinecraft game = FakeMinecraft.install(640, 360);
		StyledText description = new StyledText(60, 2);
		game.setCharWidth(8);
		description.setText(Component.literal("aaaa bbbb"));
		assertSize(4 * 8, 18, description);

		game.setCharWidth(FakeMinecraft.CHAR_WIDTH);
		FontState.onResourceReload();

		assertSize(9 * 6, 9, description);
	}

	@Test
	void aTitleThatIsTooLongIsCutBetweenTwoLetters() {
		StyledText title = new StyledText(60, 1);
		title.setText(Component.literal("a title"));
		assertSize(7 * 6, 9, title);
		// 7 letters and the three dots
		title.setText(Component.literal("a title too long"));
		assertSize(60, 9, title);
	}

	@Test
	void aDescriptionHasAFewLinesAtMost() {
		StyledText description = new StyledText(60, 2);
		description.setText(Component.literal("one line"));
		assertSize(8 * 6, 9, description);
		description.setText(Component.literal("the first, the second, the third"));
		assertSize(60, 18, description);
		description.setText(Component.empty());
		assertSize(0, 0, description);
	}
}
