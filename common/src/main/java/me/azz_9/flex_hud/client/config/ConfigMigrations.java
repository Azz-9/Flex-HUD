package me.azz_9.flex_hud.client.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.List;

/**
 * Keeps the values saved by the previous versions of the mod under a config key that has been renamed since.
 */
final class ConfigMigrations {
	private static final List<RenamedKey> RENAMED_KEYS = List.of(
			// renamed in 1.4
			new RenamedKey("coordinates", "directionAbreviation", "directionAbbreviation")
	);

	private ConfigMigrations() {
	}

	static void renameOldKeys(JsonObject root) {
		for (RenamedKey renamedKey : RENAMED_KEYS) {
			if (!(root.get(renamedKey.module()) instanceof JsonObject module)) continue;

			JsonElement value = module.remove(renamedKey.oldKey());
			// a value already saved under the new key is more recent
			if (value != null && !module.has(renamedKey.newKey())) {
				module.add(renamedKey.newKey(), value);
			}
		}
	}

	private record RenamedKey(String module, String oldKey, String newKey) {
	}
}
