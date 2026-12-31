package me.azz_9.flex_hud.client;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.Constants.DEBUG;
import static me.azz_9.flex_hud.Constants.MOD_ID;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

import org.jspecify.annotations.Nullable;

import me.azz_9.flex_hud.client.debug.PerfTester;
import me.azz_9.flex_hud.client.gui.screens.OptionsScreen;
import me.azz_9.flex_hud.platform.Services;

/** The keybinds of the mod, in the controls of the game. */
public final class Keybinds {

	@SuppressWarnings("NullAway.Init") // set by register()
	private static KeyMapping openMenu;
	private static @Nullable KeyMapping printPerfTesterTimes;

	private Keybinds() {
	}

	public static void register() {
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "flex-hud"));

		openMenu = Services.PLATFORM.registerKeyMapping(new KeyMapping("flex_hud.controls.open_menu", InputConstants.Type.KEYBOARD, InputConstants.KEY_RSHIFT, category));
		if (DEBUG) {
			printPerfTesterTimes = Services.PLATFORM.registerKeyMapping(new KeyMapping("Perf tester", InputConstants.Type.KEYBOARD, InputConstants.KEY_I, category));
		}
	}

	/** Called when the game handles its own keybinds, see MinecraftMixin. */
	public static void handle() {
		while (openMenu.consumeClick()) {
			MINECRAFT.gui.setScreen(new OptionsScreen());
		}

		if (printPerfTesterTimes != null) {
			while (printPerfTesterTimes.consumeClick()) {
				PerfTester.print();
			}
		}
	}

	public static KeyMapping openMenu() {
		return openMenu;
	}
}
