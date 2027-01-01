package me.azz_9.flex_hud.module.hud;

import java.util.List;

import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_lib.client.FlexColors;

/** A module whose background is chosen by the player. */
public abstract class BackgroundHudModule extends HudModule {

	private final BackgroundLook background;

	protected BackgroundHudModule(String id, HudPlacement defaultPlacement) {
		this(id, List.of(defaultPlacement), false, false);
	}

	BackgroundHudModule(String id, List<HudPlacement> defaultPlacements, boolean enabledByDefault, boolean backgroundByDefault) {
		super(id, defaultPlacements, enabledByDefault);
		background = new BackgroundLook(config(), backgroundByDefault);
	}

	/** {@link FlexColors#TRANSPARENT} when the player does not want it. */
	protected final int background() {
		return background.color();
	}

	@Override
	protected void applyLook(HudBox box, HudContext context) {
		box.setBackground(background());
	}

	protected void addBackgroundOptions(ModuleOptions options) {
		background.addOptions(options);
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		addBackgroundOptions(options);
		super.addOptions(options);
	}
}
