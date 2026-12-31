package me.azz_9.flex_hud.module.hud.text;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.END;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.START;

import net.minecraft.client.player.LocalPlayer;

import me.azz_9.flex_hud.module.hud.HudPlacement;

public final class ToggleSneak extends ToggleHudModule {

	public ToggleSneak() {
		super("toggle_sneak", HudPlacement.at(-60, 22, END, START), "Sneaking");
	}

	@Override
	String state(LocalPlayer player) {
		return keyState(MINECRAFT.options.keyShift, MINECRAFT.options.toggleCrouch().get());
	}
}
