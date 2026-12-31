package me.azz_9.flex_hud;

import static me.azz_9.flex_hud.Constants.DEBUG;

import net.minecraft.client.Minecraft;

import me.azz_9.flex_hud.client.ClientEvents;
import me.azz_9.flex_hud.client.HudLayers;
import me.azz_9.flex_hud.client.Keybinds;
import me.azz_9.flex_hud.client.ReloadListeners;
import me.azz_9.flex_hud.compat.CompatManager;

/** Starts the mod, on both loaders. */
public class CommonClass {

	@SuppressWarnings("NullAway.Init") // set when the game has started
	public static Minecraft MINECRAFT;

	public static boolean isEditingLayout;

	private static long launchTime;

	public static void init() {
		launchTime = System.currentTimeMillis();

		FlexHudLogger.info("Flex HUD has started up.");

		if (DEBUG) {
			FlexHudLogger.info("Debug mode enabled.");
		}

		FlexHudLogger.info("Xaeros Minimap {}found !", CompatManager.isXaeroMinimapLoaded() ? "" : "not ");
		FlexHudLogger.info("JourneyMap {}found !", CompatManager.isJourneyMapLoaded() ? "" : "not ");

		ClientEvents.register();
		HudLayers.register();
		ReloadListeners.register();
		Keybinds.register();
	}

	public static long getLaunchTime() {
		return launchTime;
	}
}
