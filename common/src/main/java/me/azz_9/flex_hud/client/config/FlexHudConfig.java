package me.azz_9.flex_hud.client.config;

import static me.azz_9.flex_hud.Constants.MOD_ID;

import me.azz_9.flex_lib.config.ModConfig;

/** The config file of the mod: one group per module, see {@link ConfigRegistry} for the options in them. */
public final class FlexHudConfig {
	static final ModConfig FILE = ModConfig.create(MOD_ID, MOD_ID + "/" + MOD_ID + ".json")
			.legacyFile(MOD_ID + ".json")
			.migrate(ConfigMigrations::convertOldFormat)
			.migrate(ConfigMigrations::renameOldKeys);

	private FlexHudConfig() {
	}

	/** Gives every option its saved value. */
	public static void load() {
		ConfigRegistry.bindAll();
		FILE.tryLoad();
		ConfigRegistry.refreshAll();
	}

	public static void save() {
		ConfigRegistry.bindAll();
		FILE.trySave();
	}
}
