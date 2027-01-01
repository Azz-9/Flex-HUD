package me.azz_9.flex_hud.module.other;

import com.demonwav.mcdev.annotations.Translatable;

import me.azz_9.flex_hud.module.Module;
import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_lib.client.ITranslatable;
import me.azz_9.flex_lib.client.config.options.EnumOption;
import me.azz_9.flex_lib.config.ConfigEntry;

/** Shows the weather the player chose instead of the one of the world. ClientLevelMixin gives it to the game. */
public final class WeatherChanger extends Module {

	private final ConfigEntry<Weather> selectedWeather = config().enumEntry("selectedWeather", Weather.CLEAR);

	public WeatherChanger() {
		super("weather_changer", false);
	}

	public float rainLevel() {
		return selectedWeather.value() == Weather.CLEAR ? 0 : 1;
	}

	public float thunderLevel() {
		return selectedWeather.value() == Weather.THUNDER ? 1 : 0;
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		options.onChange(Sky::refresh);
		options.add(EnumOption.builder(selectedWeather).label(label("selected_weather")));
	}

	private enum Weather implements ITranslatable {
		CLEAR("flex_hud.enum.weather.clear"),
		RAIN("flex_hud.enum.weather.rain"),
		THUNDER("flex_hud.enum.weather.thunder");

		private final String translationKey;

		Weather(@Translatable String translationKey) {
			this.translationKey = translationKey;
		}

		@Override
		public String getTranslationKey() {
			return translationKey;
		}
	}
}
