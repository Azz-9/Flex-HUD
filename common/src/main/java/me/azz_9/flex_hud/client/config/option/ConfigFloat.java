package me.azz_9.flex_hud.client.config.option;

import com.demonwav.mcdev.annotations.Translatable;

import me.azz_9.flex_lib.config.ConfigEntry;
import me.azz_9.flex_lib.config.ConfigGroup;

public class ConfigFloat extends AbstractConfigObject<Float> {

	public ConfigFloat(Float defaultValue, @Translatable String configTextTranslationKey) {
		super(defaultValue, configTextTranslationKey);
	}

	public ConfigFloat(Float defaultValue) {
		super(defaultValue);
	}

	@Override
	protected ConfigEntry<Float> createEntry(ConfigGroup group, String key, Float defaultValue) {
		return group.floatEntry(key, defaultValue);
	}
}
