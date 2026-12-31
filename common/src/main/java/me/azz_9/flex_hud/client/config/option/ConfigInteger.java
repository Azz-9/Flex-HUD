package me.azz_9.flex_hud.client.config.option;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import org.jspecify.annotations.Nullable;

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
	protected Integer parseValue(JsonElement element) {
		if (element == null || element.isJsonNull()) return getDefaultValue();
		return element.getAsInt();
	}

	@Override
	public JsonElement toJsonValue() {
		return new JsonPrimitive(getValue());
	}

	public int getMin() {
		return MIN;
	}

	public int getMax() {
		return MAX;
	}
}
