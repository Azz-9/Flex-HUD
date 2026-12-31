package me.Azz_9.flex_hud.client.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import me.Azz_9.flex_hud.FlexHudLogger;
import me.Azz_9.flex_hud.client.config.option.AbstractConfigObject;

public class ConfigRegistry {
	private static final Map<String, Map<String, AbstractConfigObject<?>>> MODULES = new HashMap<>();

	public static void register(String moduleName, String key, AbstractConfigObject<?> configObject) {
		MODULES.computeIfAbsent(moduleName, k -> new HashMap<>()).put(key, configObject);
	}

	public static void unregister(String moduleName, String key) {
		Map<String, AbstractConfigObject<?>> module = MODULES.get(moduleName);
		if (module != null) module.remove(key);
	}

	public static void unregisterModule(String moduleName) {
		MODULES.remove(moduleName);
	}

	public static void renameModule(String oldModuleName, String newModuleName) {
		if (oldModuleName.equals(newModuleName)) {
			return;
		}

		Map<String, AbstractConfigObject<?>> module = MODULES.remove(oldModuleName);
		if (module != null) {
			MODULES.put(newModuleName, module);
		}
	}

	public static @Nullable Map<String, AbstractConfigObject<?>> getModule(String moduleName) {
		return MODULES.get(moduleName);
	}

	public static Set<String> getModuleNames() {
		return MODULES.keySet();
	}

	public static boolean isRegistered(String moduleName, String key) {
		Map<String, AbstractConfigObject<?>> module = MODULES.get(moduleName);
		return module != null && module.containsKey(key);
	}

	/**
	 * Gives the options their saved values. One that cannot be read is skipped, and the others are still applied.
	 *
	 * @return whether every value could be read
	 */
	static boolean applyValues(JsonObject root) {
		boolean allRead = true;

		for (Map.Entry<String, Map<String, AbstractConfigObject<?>>> module : MODULES.entrySet()) {
			JsonElement saved = root.get(module.getKey());
			if (saved == null || saved.isJsonNull()) continue;

			if (!(saved instanceof JsonObject values)) {
				FlexHudLogger.warn("The config of {} is not an object, using the default one", module.getKey());
				allRead = false;
				continue;
			}

			for (Map.Entry<String, JsonElement> entry : values.entrySet()) {
				AbstractConfigObject<?> configObject = module.getValue().get(entry.getKey());
				if (configObject == null) continue;

				try {
					configObject.applyFromJsonElement(entry.getValue());
				} catch (RuntimeException e) {
					FlexHudLogger.warn("Invalid value for {} in {}: {}", entry.getKey(), module.getKey(), entry.getValue());
					allRead = false;
				}
			}
		}

		return allRead;
	}
}
