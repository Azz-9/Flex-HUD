package me.azz_9.flex_hud.client.config.option;

import com.demonwav.mcdev.annotations.Translatable;

import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

import me.azz_9.flex_lib.config.ConfigEntry;
import me.azz_9.flex_lib.config.ConfigGroup;

/**
 * An option as the screens of the mod know it, over a {@link ConfigEntry} of Flex Lib. Temporary: a module on the new
 * screens declares its entries itself.
 */
public abstract class AbstractConfigObject<T> {
	/** Where the value is saved. Null until the option is bound to the config file. */
	private @Nullable ConfigEntry<T> entry;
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

	/** Declares the option in the config file, and gives it its saved value if the file was already read. */
	public final void bind(final ConfigGroup group, final String key) {
		if (entry != null) throw new IllegalStateException(entry + " is already bound");
		ConfigEntry<T> created = createEntry(group, key, defaultValue);
		entry = created;
		created.addListener(this::update);
		update(created.value());
	}

	protected abstract ConfigEntry<T> createEntry(ConfigGroup group, String key, T defaultValue);

	public final boolean isBound() {
		return entry != null;
	}

	/** Takes the value of the entry after the file was read, which does not call the listeners. */
	public final void refresh() {
		if (entry != null) update(entry.value());
	}

	private void update(final T newValue) {
		boolean changed = !sameValue(value, newValue);
		value = newValue;
		if (changed && onChange != null) onChange.accept(newValue);
	}

	protected boolean sameValue(final T a, final T b) {
		return a.equals(b);
	}

	public T getDefaultValue() {
		return defaultValue;
	}

	public T getValue() {
		return value;
	}

	public void setValue(final T value) {
		if (entry != null) entry.setValue(value);
		else update(value);
	}

	/** Only before the option is bound to the config file. */
	public void setDefaultValue(final T defaultValue) {
		if (entry != null) throw new IllegalStateException(entry + " already has its default value");
		this.defaultValue = defaultValue;
	}

	public @Nullable String getConfigTextTranslationKey() {
		return configTextTranslationKey;
	}

	public void setConfigTextTranslationKey(final @Nullable @Translatable String configTextTranslationKey) {
		this.configTextTranslationKey = configTextTranslationKey;
	}

	public void setToDefault() {
		setValue(getDefaultValue());
	}

	/** Called with the new value once the option has it. */
	public void setOnChange(final @Nullable Consumer<T> onChange) {
		this.onChange = onChange;
	}
}
