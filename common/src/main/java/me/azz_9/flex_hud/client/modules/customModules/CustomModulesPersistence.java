package me.azz_9.flex_hud.client.modules.customModules;

import static me.azz_9.flex_hud.Constants.MOD_ID;

import com.google.gson.JsonObject;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;

import me.azz_9.flex_hud.FlexHudLogger;
import me.azz_9.flex_hud.client.config.ConfigFiles;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.platform.Services;

public class CustomModulesPersistence {
	private static final Path CUSTOM_MODULES_FOLDER = Services.PLATFORM.getConfigDir().resolve(MOD_ID).resolve("custom_modules");

	public static void saveConfig() {
		try {
			Files.createDirectories(CUSTOM_MODULES_FOLDER);

			Set<String> expectedFiles = new HashSet<>();
			for (CustomModule module : Modules.getCustomModules()) {
				String fileName = module.getID() + ".json";
				expectedFiles.add(fileName);

				JsonObject root = new JsonObject();
				root.addProperty("name", module.getName().getString());
				root.addProperty("text", module.getText());

				ConfigFiles.write(CUSTOM_MODULES_FOLDER.resolve(fileName), root);
			}

			try (Stream<Path> files = Files.list(CUSTOM_MODULES_FOLDER)) {
				files.filter(Files::isRegularFile)
						.filter(path -> path.getFileName().toString().endsWith(".json"))
						.filter(path -> !expectedFiles.contains(path.getFileName().toString()))
						.forEach(path -> {
							try {
								ConfigFiles.delete(path);
							} catch (Exception e) {
								FlexHudLogger.error("Failed to delete custom module file {}: {}", path.getFileName(), e.getMessage());
							}
						});
			}
		} catch (Exception e) {
			FlexHudLogger.error("Failed to save custom modules: {}", e.getMessage());
		}
	}

	public static void loadConfig() {
		if (!Files.exists(CUSTOM_MODULES_FOLDER)) {
			return;
		}
		FlexHudLogger.info("Loading custom modules from files...");

		try (Stream<Path> files = Files.list(CUSTOM_MODULES_FOLDER)) {
			files.filter(Files::isRegularFile)
					.filter(path -> path.getFileName().toString().endsWith(".json"))
					.sorted()
					.forEach(CustomModulesPersistence::loadModule);
		} catch (Exception e) {
			FlexHudLogger.error("Failed to load custom modules: {}", e.getMessage());
		}
	}

	private static void loadModule(Path file) {
		try {
			JsonObject root = ConfigFiles.read(file);
			if (!root.has("name") || !root.has("text")) {
				throw new IllegalArgumentException("the name or the text is missing");
			}

			String name = root.get("name").getAsString();
			String text = root.get("text").getAsString();
			if (name.isBlank()) {
				throw new IllegalArgumentException("the name is blank");
			}

			CustomModuleRegistry.register(CustomModule.fromText(name, text));
		} catch (Exception e) {
			FlexHudLogger.error("Skipping custom module {}: {}", file.getFileName(), e.toString());
			// the next save deletes the files that are not those of a loaded module
			ConfigFiles.keepCopy(file);
		}
	}
}
