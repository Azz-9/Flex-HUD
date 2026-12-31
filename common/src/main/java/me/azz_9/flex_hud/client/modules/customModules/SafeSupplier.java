package me.azz_9.flex_hud.client.modules.customModules;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;

import java.util.function.Supplier;

import me.azz_9.flex_hud.client.gui.screens.CreateModuleScreen;

public class SafeSupplier<T> implements Supplier<T> {

	private final Supplier<T> supplier;
	private final T fallbackValue;
	private final T placeholderValue;

	private SafeSupplier(Supplier<T> supplier, T fallbackValue, T placeholderValue) {
		this.supplier = supplier;
		this.fallbackValue = fallbackValue;
		this.placeholderValue = placeholderValue;
	}

	public static <T> SafeSupplier<T> create(Supplier<T> supplier, T fallbackValue, T placeholderValue) {
		return new SafeSupplier<>(supplier, fallbackValue, placeholderValue);
	}

	public static <T> SafeSupplier<T> create(Supplier<T> supplier, T fallbackValue) {
		return new SafeSupplier<>(supplier, fallbackValue, fallbackValue);
	}

	@Override
	public T get() {
		try {
			return supplier.get();
		} catch (Exception e) {
			if (MINECRAFT.gui.screen() instanceof CreateModuleScreen) {
				return placeholderValue;
			}
			return fallbackValue;
		}
	}
}
