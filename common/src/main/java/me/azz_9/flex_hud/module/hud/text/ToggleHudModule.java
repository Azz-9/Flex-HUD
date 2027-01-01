package me.azz_9.flex_hud.module.hud.text;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.player.LocalPlayer;

import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.LineHudModule;

/** Tells whether the player does something because they hold its key, or because the key was toggled. */
abstract class ToggleHudModule extends LineHudModule {

	private final String action;

	/** @param action what the player does, as shown */
	ToggleHudModule(String id, HudPlacement defaultPlacement, String action) {
		super(id, defaultPlacement);
		this.action = action;
	}

	@Override
	protected boolean isShown(HudContext context) {
		return super.isShown(context) && (context.preview() || MINECRAFT.player != null);
	}

	@Override
	protected final String text(HudContext context) {
		LocalPlayer player = MINECRAFT.player;
		String state = context.preview() || player == null ? "Toggled" : state(player);
		return state.isEmpty() ? "" : action + " (" + state + ")";
	}

	/** Empty when the player does not do it. */
	abstract String state(LocalPlayer player);

	/** @param toggles whether the player chose, in the options of the game, that the key toggles */
	static String keyState(KeyMapping key, boolean toggles) {
		if (toggles && InputConstants.isKeyDown(MINECRAFT.getWindow().getWindow(), key.key.getValue())) return "Held";
		if (!key.isDown()) return "";
		return toggles ? "Toggled" : "Held";
	}
}
