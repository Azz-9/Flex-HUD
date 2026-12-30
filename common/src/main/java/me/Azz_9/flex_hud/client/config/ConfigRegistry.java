package me.Azz_9.flex_hud.client.config;

import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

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
}
