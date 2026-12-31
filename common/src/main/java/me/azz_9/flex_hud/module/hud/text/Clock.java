package me.azz_9.flex_hud.module.hud.text;

import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.END;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.START;

import com.mojang.serialization.Codec;

import net.minecraft.network.chat.Component;

import java.time.LocalTime;
import java.util.Locale;

import me.azz_9.flex_hud.client.modules.TickableModule;
import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.LineHudModule;
import me.azz_9.flex_hud.utils.ClockUtils;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.client.config.options.StringOption;
import me.azz_9.flex_lib.config.ConfigEntry;

/** The time of the computer. */
public final class Clock extends LineHudModule implements TickableModule {

	private static final String DEFAULT_FORMAT = "hh:mm:ss";

	private final ConfigEntry<String> textFormat = config().builder("textFormat", Codec.STRING, DEFAULT_FORMAT)
			.sanitizer(format -> ClockUtils.isTimeFormat(format) ? format : DEFAULT_FORMAT)
			.build();
	private final ConfigEntry<Boolean> twentyFourHours = config().boolEntry("isTwentyFourHourFormat", ClockUtils.is24HourFormat(Locale.getDefault()));

	private String time = "";

	public Clock() {
		super("clock", HudPlacement.at(-204, 2, END, START));
	}

	@Override
	public void tick() {
		time = ClockUtils.format(LocalTime.now(), textFormat.value(), twentyFourHours.value());
	}

	@Override
	protected String text(HudContext context) {
		return time;
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		super.addOptions(options);
		options.add(BooleanOption.builder(twentyFourHours).label(label("24-hour_format")));
		options.add(StringOption.builder(textFormat)
				.label(label("text_format"))
				.tooltip("flex_hud.clock.config.text_format.tooltip")
				.validate(ClockUtils::isTimeFormat, Component.translatable("flex_hud.clock.config.text_format.invalid")));
	}
}
