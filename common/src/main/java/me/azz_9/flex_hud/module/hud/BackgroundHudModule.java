package me.azz_9.flex_hud.module.hud;

import net.minecraft.util.ARGB;

import java.util.List;

import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_lib.client.FlexColors;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.client.config.options.ColorOption;
import me.azz_9.flex_lib.config.ConfigEntry;

/** A module whose background is chosen by the player. */
public abstract class BackgroundHudModule extends HudModule {

	private static final float BACKGROUND_ALPHA = 0.5f;

	private final ConfigEntry<Boolean> drawBackground;
	private final ConfigEntry<Integer> backgroundColor = FlexHudConfig.colorEntry(config(), "backgroundColor", 0xff313131);

	protected BackgroundHudModule(String id, HudPlacement defaultPlacement) {
		this(id, List.of(defaultPlacement), false, false);
	}

	BackgroundHudModule(String id, List<HudPlacement> defaultPlacements, boolean enabledByDefault, boolean backgroundByDefault) {
		super(id, defaultPlacements, enabledByDefault);
		drawBackground = config().boolEntry("drawBackground", backgroundByDefault);
	}

	/** {@link FlexColors#TRANSPARENT} when the player does not want it. */
	protected final int background() {
		return drawBackground.value() ? ARGB.color(BACKGROUND_ALPHA, backgroundColor.value()) : FlexColors.TRANSPARENT;
	}

	@Override
	protected void applyLook(HudBox box, HudContext context) {
		box.setBackground(background());
	}

	protected void addBackgroundOptions(ModuleOptions options) {
		BooleanOption backgroundOption = options.add(BooleanOption.builder(drawBackground).label("flex_hud.global.config.show_background"));
		options.add(ColorOption.builder(backgroundColor).label("flex_hud.global.config.background_color").dependsOn(backgroundOption));
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		addBackgroundOptions(options);
		super.addOptions(options);
	}
}
