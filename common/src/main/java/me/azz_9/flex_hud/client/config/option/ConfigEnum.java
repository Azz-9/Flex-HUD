package me.azz_9.flex_hud.client.config.option;

import me.azz_9.flex_lib.config.ConfigEntry;
import me.azz_9.flex_lib.config.ConfigGroup;

public class ConfigEnum<E extends Enum<E>> extends AbstractConfigObject<E> {

	public ConfigEnum(Class<E> enumClass, E defaultValue, String configTextTranslationKey) {
		super(defaultValue, configTextTranslationKey);
	}

	public ConfigEnum(Class<E> enumClass, E defaultValue) {
		super(defaultValue);
	}

	@Override
	protected ConfigEntry<E> createEntry(ConfigGroup group, String key, E defaultValue) {
		return group.enumEntry(key, defaultValue);
	}
}
