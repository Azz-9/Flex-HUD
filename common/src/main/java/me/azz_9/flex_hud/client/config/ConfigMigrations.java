package me.azz_9.flex_hud.client.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Keeps the values saved by the previous versions of the mod. */
public final class ConfigMigrations {

	private static final List<RenamedKey> RENAMED_KEYS = List.of(
		// one position per piece of armor since 1.3
		new RenamedKey("armor_status", "offsetX", "offsetX-0"),
		new RenamedKey("armor_status", "offsetY", "offsetY-0"),
		new RenamedKey("armor_status", "anchorX", "anchorX-0"),
		new RenamedKey("armor_status", "anchorY", "anchorY-0"),
		new RenamedKey("armor_status", "scale", "scale-0"),
		// renamed in 1.4
		new RenamedKey("coordinates", "directionAbreviation", "directionAbbreviation")
	);

	private ConfigMigrations() {
	}

	static JsonObject renameOldKeys(JsonObject root) {
		for (RenamedKey renamedKey : RENAMED_KEYS) {
			if (root.get(renamedKey.module()) instanceof JsonObject module) {
				rename(module, renamedKey.oldKey(), renamedKey.newKey());
			}
		}
		return root;
	}

	private static void rename(JsonObject module, String oldKey, String newKey) {
		JsonElement value = module.remove(oldKey);
		// a value already saved under the new key is more recent
		if (value != null && !module.has(newKey)) module.add(newKey, value);
	}

	/**
	 * Converts the first format of the file, where an option was an object with its value, its default value and its
	 * translation key, and where the modules were in camelCase. Returns null if the file is not in this format.
	 */
	public static @Nullable JsonObject convertOldFormat(JsonObject oldRoot) {
		if (!hasTranslationKeys(oldRoot)) return null;

		JsonObject newRoot = new JsonObject();
		JsonObject global = new JsonObject();
		for (Map.Entry<String, JsonElement> entry : oldRoot.entrySet()) {
			if (entry.getValue() instanceof JsonObject oldModule) {
				String name = entry.getKey().replaceAll("([A-Z])", "_$1").toLowerCase(Locale.ROOT);
				newRoot.add(name, convertOldModule(oldModule));
			} else {
				global.add(entry.getKey(), entry.getValue());
			}
		}
		rename(global, "isEnabled", "enabled");
		newRoot.add("global", global);
		return newRoot;
	}

	private static JsonObject convertOldModule(JsonObject oldModule) {
		JsonObject module = new JsonObject();
		for (Map.Entry<String, JsonElement> entry : oldModule.entrySet()) {
			if (!(entry.getValue() instanceof JsonObject option)) {
				module.add(entry.getKey(), entry.getValue());
			} else if (option.has("value")) {
				module.add(entry.getKey(), option.get("value"));
			}
		}
		rename(module, "chromaColor", "chroma_color");
		return module;
	}

	private static boolean hasTranslationKeys(JsonObject object) {
		for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
			if (entry.getKey().equals("configTextTranslationKey")) return true;
			if (entry.getValue() instanceof JsonObject child && hasTranslationKeys(child)) return true;
		}
		return false;
	}

	private record RenamedKey(String module, String oldKey, String newKey) {
	}
}
