package me.azz_9.flex_hud.client.config;

import static me.azz_9.flex_hud.Constants.MOD_ID;

import com.mojang.serialization.Codec;

import net.minecraft.util.ARGB;

import me.azz_9.flex_lib.config.ConfigEntry;
import me.azz_9.flex_lib.config.ConfigGroup;
import me.azz_9.flex_lib.config.ModConfig;

/**
 * The config file of the mod: one group per module, that declares its options in it.
 */
public final class FlexHudConfig {
	public static final ModConfig FILE = ModConfig.create(MOD_ID, MOD_ID + "/" + MOD_ID + ".json")
			.legacyFile(MOD_ID + ".json")
			.migrate(ConfigMigrations::convertOldFormat)
			.migrate(ConfigMigrations::renameOldKeys);

	private static final Codec<Integer> OPAQUE_COLOR = Codec.INT.xmap(ARGB::opaque, argb -> argb & 0xffffff);

	private FlexHudConfig() {
	}

	/** Gives every option its saved value. */
	public static void load() {
		FILE.tryLoad();
	}

	public static void save() {
		FILE.trySave();
	}

	/** An opaque color: ARGB in the game, but still without its alpha in the file, that older versions can then read. */
	public static ConfigEntry<Integer> colorEntry(ConfigGroup group, String key, int defaultColor) {
		return group.entry(key, OPAQUE_COLOR, defaultColor);
	}
}
