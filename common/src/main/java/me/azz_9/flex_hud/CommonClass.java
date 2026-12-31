package me.azz_9.flex_hud;

import static me.azz_9.flex_hud.Constants.DEBUG;
import static me.azz_9.flex_hud.Constants.MOD_ID;

import net.minecraft.client.Minecraft;

import me.azz_9.flex_hud.client.ClientEvents;
import me.azz_9.flex_hud.client.HudLayers;
import me.azz_9.flex_hud.client.Keybinds;
import me.azz_9.flex_hud.client.ReloadListeners;
import me.azz_9.flex_hud.client.gui.screens.OptionsScreen;
import me.azz_9.flex_lib.client.config.gui.FlexConfigs;
import me.azz_9.flex_lib.platform.FlexMods;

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

		FlexHudLogger.info("Xaeros Minimap {}found !", FlexMods.isXaeroMinimapLoaded() ? "" : "not ");
		FlexHudLogger.info("JourneyMap {}found !", FlexMods.isJourneyMapLoaded() ? "" : "not ");

		ClientEvents.register();
		HudLayers.register();
		ReloadListeners.register();
		Keybinds.register();
		FlexConfigs.registerScreen(MOD_ID, OptionsScreen::new);
	}

	public static long getLaunchTime() {
		return launchTime;
	}
}
