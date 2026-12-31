package me.azz_9.flex_hud.client.config.option;

import org.jspecify.annotations.Nullable;

import me.azz_9.flex_lib.config.ConfigEntry;
import me.azz_9.flex_lib.config.ConfigGroup;

public class ConfigInteger extends AbstractConfigObject<Integer> {
	private final int MIN;
	private final int MAX;

	public ConfigInteger(Integer defaultValue, @Nullable String configTextTranslationKey, @Nullable Integer min, @Nullable Integer max) {
		super(defaultValue, configTextTranslationKey);
		this.MIN = (min == null ? 0 : min);
		this.MAX = (max == null ? Integer.MAX_VALUE : max);
	}

	public ConfigInteger(Integer defaultValue, @Nullable String configTextTranslationKey) {
		this(defaultValue, configTextTranslationKey, 0, Integer.MAX_VALUE);
	}

	public ConfigInteger(Integer defaultValue, @Nullable Integer min, @Nullable Integer max) {
		this(defaultValue, null, min, max);
	}

	public ConfigInteger(Integer defaultValue) {
		this(defaultValue, null);
	}

	@Override
	protected ConfigEntry<Integer> createEntry(ConfigGroup group, String key, Integer defaultValue) {
		// without a maximum it is a color, for instance: what the player saved is not changed
		return MAX == Integer.MAX_VALUE ? group.intEntry(key, defaultValue) : group.intEntry(key, defaultValue, MIN, MAX);
	}

	public int getMin() {
		return MIN;
	}

	public int getMax() {
		return MAX;
	}
}
