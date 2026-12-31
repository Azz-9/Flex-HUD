package me.azz_9.flex_hud.module.hud.text;

import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.START;

import me.azz_9.flex_hud.client.tickables.MemoryUsageTickable;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.LineHudModule;

/** The share of the memory given to the game that it uses. */
public final class MemoryUsage extends LineHudModule {

	public MemoryUsage() {
		super("memory_usage", HudPlacement.at(75, 2, START, START));
	}

	@Override
	protected String text(HudContext context) {
		return "Mem: " + (int) MemoryUsageTickable.getUsedMemoryPercentage() + "%";
	}
}
