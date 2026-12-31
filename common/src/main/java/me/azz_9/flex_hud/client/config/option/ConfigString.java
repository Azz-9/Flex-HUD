package me.azz_9.flex_hud.client.config.option;

import com.demonwav.mcdev.annotations.Translatable;

import me.azz_9.flex_lib.config.ConfigEntry;
import me.azz_9.flex_lib.config.ConfigGroup;

public class ConfigString extends AbstractConfigObject<String> {

	public ConfigString(String defaultValue, @Translatable String configTextTranslationKey) {
		super(defaultValue, configTextTranslationKey);
	}

	public ConfigString(String defaultValue) {
		super(defaultValue);
	}

	@Override
	protected ConfigEntry<String> createEntry(ConfigGroup group, String key, String defaultValue) {
		return group.stringEntry(key, defaultValue);
	}
}
