package me.azz_9.flex_hud.module.hud.text;

import com.mojang.serialization.Codec;

import net.minecraft.network.chat.Component;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.LineHudModule;
import me.azz_9.flex_hud.utils.ClockUtils;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.client.config.options.StringOption;
import me.azz_9.flex_lib.config.ConfigEntry;

/** A time of the day, written as the player asked. */
abstract class TimeHudModule extends LineHudModule {

	private final ConfigEntry<String> textFormat;
	private final ConfigEntry<Boolean> twentyFourHours = config().boolEntry("isTwentyFourHourFormat", ClockUtils.is24HourFormat(Locale.getDefault()));

	/** What the text was made from. */
	private int shownSecond = -1;
	private String shownFormat = "";
	private boolean shownTwentyFourHours;
	private String text = "";

	TimeHudModule(String id, HudPlacement defaultPlacement, String defaultFormat) {
		super(id, defaultPlacement);
		textFormat = config().builder("textFormat", Codec.STRING, defaultFormat)
				.sanitizer(format -> ClockUtils.isTimeFormat(format) ? format : defaultFormat)
				.build();
	}

	abstract LocalTime time(HudContext context);

	@Override
	protected final String text(HudContext context) {
		LocalTime time = time(context);
		if (time.toSecondOfDay() != shownSecond || twentyFourHours.value() != shownTwentyFourHours || !textFormat.value().equals(shownFormat)) {
			shownSecond = time.toSecondOfDay();
			shownFormat = textFormat.value();
			shownTwentyFourHours = twentyFourHours.value();
			text = ClockUtils.format(time.truncatedTo(ChronoUnit.SECONDS), shownFormat, shownTwentyFourHours);
		}
		return text;
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		super.addOptions(options);
		options.add(BooleanOption.builder(twentyFourHours).label(label("24-hour_format")));
		options.add(StringOption.builder(textFormat)
				.label("flex_hud.clock.config.text_format")
				.tooltip("flex_hud.clock.config.text_format.tooltip")
				.validate(ClockUtils::isTimeFormat, Component.translatable("flex_hud.clock.config.text_format.invalid")));
	}
}
