package me.azz_9.flex_hud.module.other;

import java.time.LocalTime;

import me.azz_9.flex_hud.module.Module;
import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.client.config.options.IntSliderOption;
import me.azz_9.flex_lib.config.ConfigEntry;

/** Shows the time the player chose instead of the one of the world. ClientClockManagerMixin gives it to the game. */
public final class TimeChanger extends Module {

	private static final int TICKS_PER_HOUR = 1000;
	private static final int TICKS_PER_DAY = 24 * TICKS_PER_HOUR;
	private static final int NOON = 6 * TICKS_PER_HOUR;
	/** What to add to an hour of the clock: the day of the game starts at 6 in the morning. */
	private static final int HOURS_BEFORE_DAWN = 18;

	private final ConfigEntry<Integer> selectedTime = config().intEntry("selectedTime", NOON, 0, TICKS_PER_DAY);
	private final ConfigEntry<Boolean> useRealTime = config().boolEntry("useRealTime", false);

	public TimeChanger() {
		super("time_changer", false);
	}

	/** In ticks since the start of the day. */
	public long time() {
		return useRealTime.value() ? toTicks(LocalTime.now()) : selectedTime.value();
	}

	static long toTicks(LocalTime time) {
		return (time.getHour() + HOURS_BEFORE_DAWN) % 24 * TICKS_PER_HOUR + time.getMinute() * TICKS_PER_HOUR / 60;
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		options.onChange(Sky::refresh);
		BooleanOption realTimeOption = options.add(BooleanOption.builder(useRealTime).label(label("use_real_time")));
		options.add(IntSliderOption.builder(selectedTime).step(TICKS_PER_HOUR).label(label("selected_time")).dependsOn(realTimeOption, false));
	}
}
