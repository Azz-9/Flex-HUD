package me.azz_9.flex_hud.client.config;

import static me.azz_9.flex_hud.Constants.MOD_ID;

import java.nio.file.Path;

import me.azz_9.flex_lib.config.ConfigEntry;
import me.azz_9.flex_lib.config.ModConfig;

/** What does not depend on the profile. */
public final class GlobalConfig {
	private static final ModConfig FILE = ModConfig.create(MOD_ID, MOD_ID + "/global.json");

	/** Whether the whole mod is on. */
	public static final ConfigEntry<Boolean> ENABLED = FILE.boolEntry("enabled", true);
	/** In the list of the modules. */
	public static final ConfigEntry<Integer> NUMBER_OF_COLUMNS = FILE.intEntry("numberOfColumns", 2);
	/** The id of a profile, that may not exist any more. */
	public static final ConfigEntry<String> ACTIVE_PROFILE = FILE.stringEntry("activeProfile", "default");

	private GlobalConfig() {
	}

	public static void load() {
		FILE.tryLoad();
	}

	public static void save() {
		FILE.trySave();
	}

	/** The folder of the mod, in the one of the configs of the game. */
	public static Path directory() {
		return FILE.file().resolveSibling("");
	}
}
