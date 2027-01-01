package me.azz_9.flex_hud.module.hud;

import net.minecraft.util.ARGB;

import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_lib.client.FlexColors;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.client.config.options.ColorOption;
import me.azz_9.flex_lib.config.ConfigEntry;
import me.azz_9.flex_lib.config.ConfigGroup;

/** What the player chose to see behind a module. */
public final class BackgroundLook {

	/** How far it goes around what it is behind. */
	public static final int PADDING = 2;

	private static final float ALPHA = 0.5f;
	private static final int DEFAULT_COLOR = 0xff313131;

	private final ConfigEntry<Boolean> shown;
	private final ConfigEntry<Integer> color;

	public BackgroundLook(ConfigGroup config, boolean shownByDefault) {
		this(config, shownByDefault, DEFAULT_COLOR);
	}

	public BackgroundLook(ConfigGroup config, boolean shownByDefault, int defaultColor) {
		shown = config.boolEntry("drawBackground", shownByDefault);
		color = FlexHudConfig.colorEntry(config, "backgroundColor", defaultColor);
	}

	/** {@link FlexColors#TRANSPARENT} when the player does not want it. */
	public int color() {
		return color(ALPHA);
	}

	public int color(float alpha) {
		return shown.value() ? ARGB.color(ARGB.as8BitChannel(alpha), color.value()) : FlexColors.TRANSPARENT;
	}

	public void addOptions(ModuleOptions options) {
		BooleanOption shownOption = options.add(BooleanOption.builder(shown).label("flex_hud.global.config.show_background"));
		options.add(ColorOption.builder(color).label("flex_hud.global.config.background_color").dependsOn(shownOption));
	}
}
