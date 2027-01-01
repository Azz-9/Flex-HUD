package me.azz_9.flex_hud.utils;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.DateTimeException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class ClockUtils {

	public static boolean is24HourFormat(Locale locale) {
		// the short time format of the locale
		DateFormat timeFormat = DateFormat.getTimeInstance(DateFormat.SHORT, locale);

		if (timeFormat instanceof SimpleDateFormat simpleDateFormat) {
			String pattern = simpleDateFormat.toPattern().toLowerCase(Locale.ROOT);

			// 'a' is AM/PM
			return !pattern.contains("a");
		}

		// nothing to read: most of the world
		return true;
	}

	/**
	 * Writes the time as the player asked: {@code hh}, {@code mm} and {@code ss} in {@code format} are the hours, the
	 * minutes and the seconds, whatever their case.
	 */
	public static String format(LocalTime time, String format, boolean twentyFourHours) {
		return time.format(DateTimeFormatter.ofPattern(pattern(format, twentyFourHours)));
	}

	private static String pattern(String format, boolean twentyFourHours) {
		String pattern = format.toLowerCase(Locale.ROOT);
		return twentyFourHours ? pattern.replace("hh", "HH").replace("h", "HH") : pattern + " a";
	}

	/** Whether {@link #format} can write a time with it. */
	public static boolean isTimeFormat(String format) {
		if (format.isBlank()) return false;
		try {
			format(LocalTime.NOON, format, true);
			format(LocalTime.NOON, format, false);
			return true;
		} catch (IllegalArgumentException | DateTimeException e) {
			return false;
		}
	}
}
