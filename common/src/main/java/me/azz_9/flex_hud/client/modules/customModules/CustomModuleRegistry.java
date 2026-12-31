package me.azz_9.flex_hud.client.modules.customModules;


import java.util.HashSet;
import java.util.Set;

import me.azz_9.flex_hud.client.config.ConfigRegistry;
import me.azz_9.flex_hud.client.modules.Modules;

public class CustomModuleRegistry {

	/** What the name of a file cannot have, on Windows at least. */
	private static final String FORBIDDEN_CHARACTERS = "\\/:*?\"<>|";
	private static final Set<String> registered = new HashSet<>();

	public static void register(CustomModule module) throws IllegalStateException {
		checkNotRegistered(module.getID());
		// its options take the values they have in the config
		ConfigRegistry.bindAll();
		Modules.addCustomModule(module);
		registered.add(module.getID());
	}

	public static void unregister(CustomModule module) {
		Modules.removeCustomModule(module);
		registered.remove(module.getID());
		ConfigRegistry.unregisterModule(module.getID());
		module.unload();
	}

	public static void update(CustomModule module, String name, String text) throws IllegalStateException {
		String oldId = module.getID();
		String newId = nameToId(name);
		if (!oldId.equals(newId)) checkNotRegistered(newId);

		registered.remove(oldId);
		module.update(name, text);
		registered.add(module.getID());
	}

	static void checkNotRegistered(String id) {
		if (registered.contains(id)) throw new IllegalStateException("CustomModule already registered: " + id);
	}

	public static boolean isRegistered(String id) {
		return registered.contains(id);
	}

	/** Whether a module can have this name, that is also the one of its file. */
	public static boolean isValidName(String name) {
		return name.chars().noneMatch(character -> character < ' ' || FORBIDDEN_CHARACTERS.indexOf(character) >= 0);
	}

	public static String nameToId(String name) {
		return "custom_module-" + name.toLowerCase().replace(' ', '_');
	}
}
