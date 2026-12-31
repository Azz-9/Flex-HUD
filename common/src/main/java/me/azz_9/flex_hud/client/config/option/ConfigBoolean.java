package me.azz_9.flex_hud.client.config.option;

import com.demonwav.mcdev.annotations.Translatable;

import me.azz_9.flex_lib.config.ConfigEntry;
import me.azz_9.flex_lib.config.ConfigGroup;

public class ConfigBoolean extends AbstractConfigObject<Boolean> {

	public ConfigBoolean(Boolean defaultValue, @Translatable String configTextTranslationKey) {
		super(defaultValue, configTextTranslationKey);
	}

	public ConfigBoolean(Boolean defaultValue) {
		super(defaultValue);
	}

	@Override
	protected ConfigEntry<Boolean> createEntry(ConfigGroup group, String key, Boolean defaultValue) {
		return group.boolEntry(key, defaultValue);
	}
}
