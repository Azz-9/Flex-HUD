package me.azz_9.flex_hud.client;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.Constants.DEBUG;
import static me.azz_9.flex_hud.Constants.MOD_ID;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.client.modules.hud.HudElement;
import me.azz_9.flex_hud.client.tickables.LivingEntityHeadClientAudit;
import me.azz_9.flex_hud.platform.Services;

/** Where the modules are drawn among what the game draws in its HUD. */
public final class HudLayers {

	private HudLayers() {
	}

	public static void register() {
		for (HudElement hudElement : Modules.getHudElements()) {
			Services.PLATFORM.registerHudElement(
				hudElement.getLayer(),
				ResourceLocation.fromNamespaceAndPath(MOD_ID, hudElement.getID()),
				(graphics, deltaTracker) -> render(hudElement, graphics, deltaTracker)
			);
		}

		// they come and go while the game runs: one layer for all of them
		Services.PLATFORM.registerHudElement(
			Services.PLATFORM.getChatLocation(),
			ResourceLocation.fromNamespaceAndPath(MOD_ID, "custom_modules"),
			(graphics, deltaTracker) -> {
				LivingEntityHeadClientAudit.runIfRequested(MINECRAFT);
				Modules.getCustomModules().forEach(module -> render(module, graphics, deltaTracker));
			}
		);
	}

	private static void render(HudElement hudElement, GuiGraphics graphics, DeltaTracker deltaTracker) {
		if (DEBUG) {
			hudElement.renderWithPerfTest(graphics, deltaTracker);
		} else {
			hudElement.render(graphics, deltaTracker);
		}
	}
}
