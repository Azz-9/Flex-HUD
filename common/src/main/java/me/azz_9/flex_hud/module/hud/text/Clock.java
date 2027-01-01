package me.azz_9.flex_hud.module.hud.text;

import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.END;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.START;

import java.time.LocalTime;

import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;

/** The time of the computer. */
public final class Clock extends TimeHudModule {

	public Clock() {
		super("clock", HudPlacement.at(-204, 2, END, START), "hh:mm:ss");
	}

	@Override
	LocalTime time(HudContext context) {
		return LocalTime.now();
	}
}
