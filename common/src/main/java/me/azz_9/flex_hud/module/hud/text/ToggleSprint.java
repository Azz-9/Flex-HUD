package me.azz_9.flex_hud.module.hud.text;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.END;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.START;

import net.minecraft.client.player.LocalPlayer;

import me.azz_9.flex_hud.module.hud.HudPlacement;

public final class ToggleSprint extends ToggleHudModule {

	public ToggleSprint() {
		super("toggle_sprint", HudPlacement.at(-60, 12, END, START), "Sprinting");
	}

	@Override
	String state(LocalPlayer player) {
		String state = keyState(MINECRAFT.options.keySprint, MINECRAFT.options.toggleSprint().get());
		// without the key: by pressing forward twice
		return state.isEmpty() && player.isSprinting() ? "Vanilla" : state;
	}
}
