package me.azz_9.flex_hud.module.hud.text;

import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.START;

import me.azz_9.flex_hud.client.modules.TickableModule;
import me.azz_9.flex_hud.client.tickables.ReachTickable;
import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.LineHudModule;
import me.azz_9.flex_lib.client.config.options.IntSliderOption;
import me.azz_9.flex_lib.config.ConfigEntry;

/** How far the last entity that was hit was. */
public final class Reach extends LineHudModule implements TickableModule {

	private final ConfigEntry<Integer> digits = config().intEntry("digits", 2, 0, 16);

	private String reach = "";

	public Reach() {
		super("reach", HudPlacement.at(2, 120, START, START));
	}

	@Override
	public void tick() {
		reach = String.format("%." + digits.value() + "f", ReachTickable.getReach())
				+ " " + translate("flex_hud.reach.hud.unit");
	}

	@Override
	protected String text(HudContext context) {
		return reach;
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		super.addOptions(options);
		options.add(IntSliderOption.builder(digits).label(label("number_of_digits")));
	}
}
