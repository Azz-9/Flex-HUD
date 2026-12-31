package me.Azz_9.flex_hud.client.config;

import static me.Azz_9.flex_hud.Constants.MOD_ID;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import me.Azz_9.flex_hud.FlexHudLogger;
import me.Azz_9.flex_hud.client.config.option.AbstractConfigObject;
import me.Azz_9.flex_hud.platform.Services;

public class ConfigLoader {
	private static final Path CONFIG_FILE = Services.PLATFORM.getConfigDir().resolve(MOD_ID).resolve(MOD_ID + ".json");
	private static final Path OLD_CONFIG_FILE = Services.PLATFORM.getConfigDir().resolve(MOD_ID + ".json");

	public static void loadConfig() {

		if (Files.exists(CONFIG_FILE)) {
			FlexHudLogger.info("Loading config from new location...");
			loadFromFile();
			return;
		}

		if (Files.exists(OLD_CONFIG_FILE)) {
			FlexHudLogger.info("Old config location detected, migrating...");

			try {
				JsonObject root = ConfigFiles.read(OLD_CONFIG_FILE);

				// vérifier ancien format
				if (containsOldFormat(root)) {
					FlexHudLogger.info("Detected old config format, converting...");
					root = convertOldFormat(root);
					FlexHudLogger.info("Old format converted!");
				}

				// suppression de l'ancien fichier, seulement une fois le nouveau écrit
				if (saveMigratedConfig(root)) {
					Files.deleteIfExists(OLD_CONFIG_FILE);
					FlexHudLogger.info("Old config file deleted after migration.");
				}

				// appliquer config
				applyConfig(root);

				return;

			} catch (Exception e) {
				FlexHudLogger.error("Failed to migrate old config: {}", e.toString());
			}
		}

		FlexHudLogger.info("No config found, creating default config...");
		saveConfig();
	}

	private static void loadFromFile() {
		try {
			JsonObject root = ConfigFiles.read(CONFIG_FILE);

			// detect old format
			if (containsOldFormat(root)) {
				FlexHudLogger.info("Detected old config format, migrating...");
				root = convertOldFormat(root);
				saveMigratedConfig(root);
				FlexHudLogger.info("Old format converted!");
			}

			applyConfig(root);

		} catch (Exception e) {
			FlexHudLogger.error("Failed to load config: {}, using default", e.toString());
			// the next save replaces the file
			ConfigFiles.keepCopy(CONFIG_FILE);
		}
	}

	private static boolean saveMigratedConfig(JsonObject root) {
		try {
			ConfigFiles.write(CONFIG_FILE, root);
			FlexHudLogger.info("Config successfully saved to new location!");
			return true;
		} catch (IOException e) {
			FlexHudLogger.error("Failed to save migrated config: {}", e.toString());
			return false;
		}
	}

	public static void saveConfig() {
		FlexHudLogger.info("Saving config...");
		JsonObject root = new JsonObject();

		for (String moduleName : ConfigRegistry.getModuleNames()) {
			JsonObject moduleJson = new JsonObject();

			Map<String, AbstractConfigObject<?>> module = ConfigRegistry.getModule(moduleName);
			if (module == null) continue;

			for (Map.Entry<String, AbstractConfigObject<?>> entry : module.entrySet()) {
				moduleJson.add(entry.getKey(), entry.getValue().toJsonValue());
			}

			root.add(moduleName, moduleJson);
		}

		try {
			ConfigFiles.write(CONFIG_FILE, root);
			FlexHudLogger.info("Config saved!");
		} catch (Exception e) {
			FlexHudLogger.error("Failed to save config: {}", e.toString());
		}
	}

	private static void applyConfig(JsonObject root) {
		ConfigMigrations.renameOldKeys(root);

		// the next save replaces the values that could not be read
		if (!ConfigRegistry.applyValues(root) && Files.exists(CONFIG_FILE)) ConfigFiles.keepCopy(CONFIG_FILE);
	}


	// old format :

	/**
	 * Vérifie récursivement si le JSON contient au moins une clé "configTextTranslationKey"
	 */
	private static boolean containsOldFormat(JsonObject obj) {
		for (Map.Entry<String, JsonElement> entry : obj.entrySet()) {
			JsonElement element = entry.getValue();
			if (element.isJsonObject()) {
				JsonObject sub = element.getAsJsonObject();
				if (sub.has("configTextTranslationKey")) {
					return true; // found -> old format
				}
				if (containsOldFormat(sub)) {
					return true;
				}
			}
		}
		return false;
	}

	private static JsonObject convertOldFormat(JsonObject oldRoot) {
		JsonObject newRoot = new JsonObject();

		for (Map.Entry<String, JsonElement> moduleEntry : oldRoot.entrySet()) {
			String moduleName = moduleEntry.getKey();
			JsonElement moduleElement = moduleEntry.getValue();

			if (moduleElement.isJsonObject()) {
				JsonObject oldModule = moduleElement.getAsJsonObject();
				JsonObject newModule = new JsonObject();

				for (Map.Entry<String, JsonElement> configEntry : oldModule.entrySet()) {
					JsonElement valueElem = configEntry.getValue();
					if (valueElem.isJsonObject()) {
						JsonObject inner = valueElem.getAsJsonObject();
						if (inner.has("value")) {
							newModule.add(configEntry.getKey(), inner.get("value"));
						}
					} else {
						newModule.add(configEntry.getKey(), valueElem);
					}
				}

				newRoot.add(moduleName.replaceAll("([A-Z])", "_$1").toLowerCase(), newModule);
			} else {
				JsonObject global = newRoot.has("global")
						? newRoot.getAsJsonObject("global")
						: new JsonObject();

				global.add(moduleName, moduleElement);
				newRoot.add("global", global);
			}
		}

		return newRoot;
	}
}
