package me.azz_9.flex_hud.client.config.option;

import com.demonwav.mcdev.annotations.Translatable;

import me.azz_9.flex_lib.config.ConfigEntry;
import me.azz_9.flex_lib.config.ConfigGroup;

public class ConfigDouble extends AbstractConfigObject<Double> {

	public ConfigDouble(Double defaultValue, @Translatable String configTextTranslationKey) {
		super(defaultValue, configTextTranslationKey);
	}

	public ConfigDouble(Double defaultValue) {
		super(defaultValue);
	}

	@Override
	protected ConfigEntry<Double> createEntry(ConfigGroup group, String key, Double defaultValue) {
		return group.doubleEntry(key, defaultValue);
	}
}
