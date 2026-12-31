package me.azz_9.flex_hud.module.hud.text;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.START;

import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.LineHudModule;

public final class Fps extends LineHudModule {

	public Fps() {
		super("fps", HudPlacement.at(2, 2, START, START));
	}

	@Override
	protected String text(HudContext context) {
		return (context.preview() ? 100 : MINECRAFT.getFps()) + " FPS";
	}
}
