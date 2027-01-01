package me.azz_9.flex_hud.client;

import net.minecraft.client.gui.screens.Screen;

import java.util.function.BooleanSupplier;

/** The modifier keys that are held. The next versions of Minecraft tell them without reading those of the window. */
public final class HeldKeys {

	private static BooleanSupplier shift = Screen::hasShiftDown;
	private static BooleanSupplier control = Screen::hasControlDown;

	private HeldKeys() {
	}

	public static boolean hasShift() {
		return shift.getAsBoolean();
	}

	public static boolean hasControl() {
		return control.getAsBoolean();
	}

	/** For the tests, which have no window. */
	public static void set(BooleanSupplier shift, BooleanSupplier control) {
		HeldKeys.shift = shift;
		HeldKeys.control = control;
	}
}
