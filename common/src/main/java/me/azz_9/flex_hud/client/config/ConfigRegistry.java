package me.azz_9.flex_hud.client.config;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

import me.azz_9.flex_hud.client.config.option.AbstractConfigObject;
import me.azz_9.flex_lib.config.ConfigGroup;

/**
 * Links the options of the modules to {@link FlexHudConfig}, until each module declares its own config entries.
 *
 * <p>An option is only bound to the file when the file is needed: a module can still change its default value, or take
 * it out, after the constructor of its superclass registered it.</p>
 */
public final class ConfigRegistry {
	private static final Map<String, Map<String, AbstractConfigObject<?>>> MODULES = new LinkedHashMap<>();

	private ConfigRegistry() {
	}

	public static void register(String moduleName, String key, AbstractConfigObject<?> configObject) {
		MODULES.computeIfAbsent(moduleName, k -> new LinkedHashMap<>()).put(key, configObject);
	}

	/** Takes out an option that is not bound yet. */
	public static void unregister(String moduleName, String key) {
		Map<String, AbstractConfigObject<?>> module = MODULES.get(moduleName);
		if (module == null) return;
		AbstractConfigObject<?> removed = module.remove(key);
		if (removed != null && removed.isBound()) {
			throw new IllegalStateException(moduleName + "." + key + " is already in the config file");
		}
	}

	/** Takes the module, and what was saved for it, out of the config. */
	public static void unregisterModule(String moduleName) {
		MODULES.remove(moduleName);
		ConfigGroup group = FlexHudConfig.FILE.groups().get(moduleName);
		if (group != null) group.remove();
	}

	public static void renameModule(String oldModuleName, String newModuleName) {
		if (oldModuleName.equals(newModuleName)) return;

		bindAll();
		Map<String, AbstractConfigObject<?>> module = MODULES.get(oldModuleName);
		if (module == null) return;

		FlexHudConfig.FILE.group(oldModuleName).rename(newModuleName);
		MODULES.remove(oldModuleName);
		MODULES.put(newModuleName, module);
	}

	public static boolean isRegistered(String moduleName, String key) {
		Map<String, AbstractConfigObject<?>> module = MODULES.get(moduleName);
		return module != null && module.containsKey(key);
	}

	/** Binds the options registered since the last time. They take their saved value, if the file was already read. */
	public static void bindAll() {
		MODULES.forEach((moduleName, options) -> options.forEach((key, option) -> {
			if (!option.isBound()) option.bind(FlexHudConfig.FILE.group(moduleName), key);
		}));
	}

	static void refreshAll() {
		forEachOption(AbstractConfigObject::refresh);
	}

	static void resetAll() {
		forEachOption(AbstractConfigObject::setToDefault);
	}

	private static void forEachOption(Consumer<AbstractConfigObject<?>> action) {
		MODULES.values().forEach(options -> options.values().forEach(action));
	}
}
