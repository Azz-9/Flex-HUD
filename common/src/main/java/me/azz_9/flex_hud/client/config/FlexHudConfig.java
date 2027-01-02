package me.azz_9.flex_hud.client.config;

import static me.azz_9.flex_hud.Constants.MOD_ID;

import com.mojang.serialization.Codec;

import net.minecraft.util.ARGB;

import me.azz_9.flex_hud.client.profiles.Profiles;
import me.azz_9.flex_lib.config.ConfigEntry;
import me.azz_9.flex_lib.config.ConfigGroup;
import me.azz_9.flex_lib.config.ModConfig;

/**
 * The config file of the active profile: one group per module, that declares its options in it. The profiles make it read
 * another file, see {@link me.azz_9.flex_hud.client.profiles.Profiles}.
 */
public final class FlexHudConfig {
	public static final ModConfig FILE = ModConfig.at(MOD_ID, Profiles.active().configFile())
		.migrate(ConfigMigrations::convertOldFormat)
		.migrate(ConfigMigrations::renameOldKeys);

	private static final Codec<Integer> OPAQUE_COLOR = Codec.INT.xmap(ARGB::opaque, argb -> argb & 0xffffff);

	private FlexHudConfig() {
	}

	/** With what the profiles share. */
	public static void save() {
		FILE.trySave();
		GlobalConfig.save();
	}

	/** An opaque color: ARGB in the game, but still without its alpha in the file, that older versions can then read. */
	public static ConfigEntry<Integer> colorEntry(ConfigGroup group, String key, int defaultColor) {
		return group.entry(key, OPAQUE_COLOR, defaultColor);
	}
}
