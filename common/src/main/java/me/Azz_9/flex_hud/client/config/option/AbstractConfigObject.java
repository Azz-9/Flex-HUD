package me.Azz_9.flex_hud.client.config.option;

import com.demonwav.mcdev.annotations.Translatable;
import com.google.gson.JsonElement;

import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

public abstract class AbstractConfigObject<T> {
	private T value;
	private T defaultValue;
	private @Nullable String configTextTranslationKey;
	private @Nullable Consumer<T> onChange = null;

	public AbstractConfigObject(final T defaultValue, final @Nullable @Translatable String configTextTranslationKey) {
		this.defaultValue = defaultValue;
		this.configTextTranslationKey = configTextTranslationKey;
		this.value = defaultValue;
	}

	public AbstractConfigObject(final T defaultValue) {
		this(defaultValue, null);
	}

	public T getDefaultValue() {
		return defaultValue;
	}

	public T getValue() {
		return value;
	}

	public void setValue(final T value) {
		if (onChange != null && !this.value.equals(value)) onChange.accept(value);
		this.value = value;
	}

	public void setDefaultValue(final T defaultValue) {
		this.defaultValue = defaultValue;
	}

	public @Nullable String getConfigTextTranslationKey() {
		return configTextTranslationKey;
	}

	public void setConfigTextTranslationKey(final @Nullable @Translatable String configTextTranslationKey) {
		this.configTextTranslationKey = configTextTranslationKey;
	}

	public void setToDefault() {
		setValue(defaultValue);
	}

	public void setOnChange(final @Nullable Consumer<T> onChange) {
		this.onChange = onChange;
	}

	public void applyFromJsonElement(final @Nullable JsonElement element) {
		if (element == null || element.isJsonNull()) return;
		setValue(parseValue(element));
	}

	protected abstract T parseValue(JsonElement element);

	public abstract JsonElement toJsonValue();
}
