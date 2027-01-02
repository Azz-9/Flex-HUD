package me.azz_9.flex_hud.client.modules.customModules;

import static me.azz_9.flex_hud.Constants.MOD_ID;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import me.azz_9.flex_hud.FlexHudLogger;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.client.profiles.Profiles;
import me.azz_9.flex_lib.config.ConfigEntry;
import me.azz_9.flex_lib.config.ConfigFolder;
import me.azz_9.flex_lib.config.ModConfig;

/** The modules made by the player in the active profile: one file for each, named after its id. Their options are in its config. */
public final class CustomModuleFiles {
	private static ConfigFolder folder = ConfigFolder.at(MOD_ID, Profiles.active().customModulesDirectory());
	/** Those that were read or written in this folder. */
	private static final Map<String, ModuleFile> FILES = new HashMap<>();
	/** The files that did not give a module: they are left where they are, for the player to repair. */
	private static final Set<String> SKIPPED = new HashSet<>();

	private CustomModuleFiles() {
	}

	/** Registers the modules that are in {@code directory}, where they are saved from now on. Those of before must be unregistered. */
	public static void load(Path directory) {
		folder = ConfigFolder.at(MOD_ID, directory);
		FILES.clear();
		SKIPPED.clear();
		for (String fileName : folder.names()) {
			try {
				load(fileName);
			} catch (IOException | RuntimeException e) {
				FlexHudLogger.error("Skipping custom module {}: {}", fileName, e.toString());
				SKIPPED.add(fileName);
			}
		}
	}

	private static void load(String fileName) throws IOException {
		ModuleFile file = file(fileName);
		file.config().load();
		String name = file.name().value();
		if (name.isBlank()) throw new IllegalArgumentException("the name is missing");
		CustomModuleRegistry.register(CustomModule.fromText(name, file.text().value()));
	}

	/**
	 * Writes the modules, then deletes the files of those that were deleted or renamed.
	 *
	 * @return false when a file could not be written. A module whose name cannot be the one of a file does not count: it
	 * will never be saved.
	 */
	public static boolean save() {
		Set<String> kept = new HashSet<>(SKIPPED);
		boolean saved = true;
		boolean written = true;
		for (CustomModule module : Modules.getCustomModules()) {
			kept.add(module.getID());
			try {
				ModuleFile file = file(module.getID());
				file.name().setValue(module.getName().getString());
				file.text().setValue(module.getText());
				written &= file.config().trySave();
			} catch (RuntimeException e) {
				// the name of the module cannot be the name of a file
				FlexHudLogger.error("Failed to save custom module {}: {}", module.getID(), e.toString());
				saved = false;
			}
		}

		// what could not be written may still be under its old name
		if (!saved || !written) return written;
		for (String fileName : List.copyOf(FILES.keySet())) {
			if (!kept.contains(fileName)) delete(fileName);
		}
		return true;
	}

	private static void delete(String fileName) {
		try {
			folder.delete(fileName);
			FILES.remove(fileName);
		} catch (IOException e) {
			FlexHudLogger.error("Failed to delete the file of custom module {}: {}", fileName, e.toString());
		}
	}

	private static ModuleFile file(String fileName) {
		return FILES.computeIfAbsent(fileName, key -> {
			ModConfig config = folder.file(key);
			return new ModuleFile(config, config.stringEntry("name", ""), config.stringEntry("text", ""));
		});
	}

	private record ModuleFile(ModConfig config, ConfigEntry<String> name, ConfigEntry<String> text) {
	}
}
