package me.azz_9.flex_hud.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalTime;
import java.util.Locale;

class ClockUtilsTest {

	private static final LocalTime AFTERNOON = LocalTime.of(15, 4, 5);

	@ParameterizedTest
	@CsvSource({
			"hh:mm:ss, 15:04:05",
			"HH:MM,    15:04",
			"h-m,      15-4",
	})
	void theFormatIgnoresTheCase(String format, String expected) {
		assertEquals(expected, ClockUtils.format(AFTERNOON, format, true));
	}

	@Test
	void theHalfOfTheDayIsWrittenOnTwelveHours() {
		Locale previous = Locale.getDefault(Locale.Category.FORMAT);
		try {
			Locale.setDefault(Locale.Category.FORMAT, Locale.ENGLISH);
			assertEquals("03:04 PM", ClockUtils.format(AFTERNOON, "hh:mm", false));
		} finally {
			Locale.setDefault(Locale.Category.FORMAT, previous);
		}
	}

	@ParameterizedTest
	@CsvSource({
			"hh:mm:ss, true",
			"h 'h' mm, true",
			"'',       false",
			"'  ',     false",
			"hhh,      false",
			"hello,    false",
			// a time has no day
			"dd,       false",
			"hh 'mm,   false"
	})
	void onlyWhatCanWriteATimeIsAFormat(String format, boolean expected) {
		assertEquals(expected, ClockUtils.isTimeFormat(format));
	}
}
