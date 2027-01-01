package me.azz_9.flex_hud.client.modules.customModules;

import static me.azz_9.flex_hud.Constants.MOD_ID;

import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import me.azz_9.flex_hud.FlexHudLogger;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_lib.config.ConfigEntry;
import me.azz_9.flex_lib.config.ConfigFolder;
import me.azz_9.flex_lib.config.ModConfig;

/** The modules made by the player: one file for each, named after its id. Their options are in the config of the mod. */
public final class CustomModuleFiles {
	private static final ConfigFolder FOLDER = ConfigFolder.create(MOD_ID, MOD_ID + "/custom_modules");
	private static final Map<String, ModuleFile> FILES = new HashMap<>();
	/** The files that did not give a module: they are left where they are, for the player to repair. */
	private static final Set<String> SKIPPED = new HashSet<>();

	private CustomModuleFiles() {
	}

	/** Registers the modules that are in the folder. */
	public static void load() {
		SKIPPED.clear();
		for (String fileName : FOLDER.names()) {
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

	/** Writes the modules, then deletes the files of those that were deleted or renamed. */
	public static void save() {
		Set<String> kept = new HashSet<>(SKIPPED);
		boolean saved = true;
		for (CustomModule module : Modules.getCustomModules()) {
			kept.add(module.getID());
			try {
				ModuleFile file = file(module.getID());
				file.name().setValue(module.getName().getString());
				file.text().setValue(module.getText());
				saved &= file.config().trySave();
			} catch (RuntimeException e) {
				// the name of the module cannot be the name of a file
				FlexHudLogger.error("Failed to save custom module {}: {}", module.getID(), e.toString());
				saved = false;
			}
		}

		// what could not be written may still be under its old name
		if (!saved) return;
		FOLDER.prune(kept);
		FILES.keySet().retainAll(kept);
	}

	private static ModuleFile file(String fileName) {
		return FILES.computeIfAbsent(fileName, key -> {
			ModConfig config = FOLDER.file(key);
			return new ModuleFile(config, config.stringEntry("name", ""), config.stringEntry("text", ""));
		});
	}

	private record ModuleFile(ModConfig config, ConfigEntry<String> name, ConfigEntry<String> text) {
	}
}
