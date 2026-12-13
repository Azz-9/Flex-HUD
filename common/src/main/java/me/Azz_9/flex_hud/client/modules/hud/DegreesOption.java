package me.Azz_9.flex_hud.client.modules.hud;

import org.jetbrains.annotations.NotNull;

import me.Azz_9.flex_hud.client.config.ConfigRegistry;
import me.Azz_9.flex_hud.client.config.option.ConfigBoolean;
import me.Azz_9.flex_hud.client.config.option.ConfigInteger;
import me.Azz_9.flex_hud.client.gui.render.CachedLabel;
import me.Azz_9.flex_hud.client.gui.render.CachedNumberLabel;

/**
 * The settings of a module that can display its angle in degrees, and the label showing it.
 */
public final class DegreesOption {
	public final ConfigBoolean show;
	public final ConfigInteger decimals;
	private final CachedNumberLabel label = new CachedNumberLabel();

	public DegreesOption(@NotNull String moduleId) {
		String translationPrefix = "flex_hud." + moduleId + ".config.";
		show = new ConfigBoolean(false, translationPrefix + "show_degrees");
		decimals = new ConfigInteger(0, translationPrefix + "degrees_decimals", 0, 14);

		ConfigRegistry.register(moduleId, "showDegrees", show);
		ConfigRegistry.register(moduleId, "degreesDecimals", decimals);
	}

	public boolean isShown() {
		return show.getValue();
	}

	public @NotNull CachedLabel label(float degrees) {
		return label.get(degrees, decimals.getValue());
	}
}
