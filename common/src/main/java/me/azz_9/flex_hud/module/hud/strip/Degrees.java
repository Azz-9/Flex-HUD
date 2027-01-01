package me.azz_9.flex_hud.module.hud.strip;

import com.demonwav.mcdev.annotations.Translatable;

import me.azz_9.flex_hud.client.gui.render.CachedLabel;
import me.azz_9.flex_hud.client.gui.render.CachedNumberLabel;
import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.client.config.options.IntFieldOption;
import me.azz_9.flex_lib.config.ConfigEntry;
import me.azz_9.flex_lib.config.ConfigGroup;

/** The angle in the middle of a strip, written in degrees if the player wants it. */
final class Degrees {

	static final float SCALE = 0.75f;

	private final ConfigEntry<Boolean> shown;
	private final ConfigEntry<Integer> decimals;
	private final CachedNumberLabel label = new CachedNumberLabel();

	Degrees(ConfigGroup config) {
		shown = config.boolEntry("showDegrees", false);
		decimals = config.intEntry("degreesDecimals", 0, 0, 14);
	}

	boolean isShown() {
		return shown.value();
	}

	/** To draw at {@link #SCALE}. */
	CachedLabel label(float degrees) {
		return label.get(degrees, decimals.value());
	}

	void addOptions(ModuleOptions options, @Translatable String shownLabel, @Translatable String decimalsLabel) {
		BooleanOption shownOption = options.add(BooleanOption.builder(shown).label(shownLabel));
		options.add(IntFieldOption.builder(decimals).label(decimalsLabel).dependsOn(shownOption));
	}
}
