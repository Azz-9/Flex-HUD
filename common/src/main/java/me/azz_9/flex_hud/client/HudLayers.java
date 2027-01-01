package me.azz_9.flex_hud.client;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.Constants.DEBUG;
import static me.azz_9.flex_hud.Constants.MOD_ID;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.client.modules.hud.HudElement;
import me.azz_9.flex_hud.client.tickables.LivingEntityHeadClientAudit;
import me.azz_9.flex_hud.platform.Services;

/** Where the modules are drawn among what the game draws in its HUD. */
public final class HudLayers {

	private HudLayers() {
	}

	public static void register() {
		// A single layer for all the modules: each one moves what is after it 200 closer (LayeredDraw.Z_SEPARATION), out of
		// the about 10000 of depth of the GUI. With one per module, the last layers, as the overlay of Jade, were out of it.
		// The custom modules come and go while the game runs: they are not in this list
		List<HudElement> hudElements = List.copyOf(Modules.getHudElements());
		Services.PLATFORM.registerHudElement(
			Services.PLATFORM.getChatLocation(),
			ResourceLocation.fromNamespaceAndPath(MOD_ID, "hud_elements"),
			(graphics, deltaTracker) -> {
				LivingEntityHeadClientAudit.runIfRequested(MINECRAFT);
				hudElements.forEach(module -> render(module, graphics, deltaTracker));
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
