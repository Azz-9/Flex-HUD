package me.azz_9.flex_hud.client;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.Constants.MOD_ID;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Unit;

import me.azz_9.flex_hud.client.gui.render.FontState;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.client.modules.customModules.Variables;
import me.azz_9.flex_hud.client.tickables.LivingEntitiesTickable;
import me.azz_9.flex_hud.module.hud.strip.Compass;
import me.azz_9.flex_hud.platform.Services;
import me.azz_9.flex_hud.screen.custom.CustomModuleScreen;

/** What to do again when the resource packs or the language change. */
public final class ReloadListeners {

	private ReloadListeners() {
	}

	public static void register() {
		// init variables when the languages are loaded
		register("variables_init", () -> {
			Variables.init();
			Modules.recompileCustomModules();
			if (MINECRAFT.screen instanceof CustomModuleScreen screen) screen.onVariablesReloaded();
		});

		// forget what was read from the previous resource packs
		register("render_caches", () -> {
			FontState.onResourceReload();
			LivingEntitiesTickable.clearCache();
			Compass.clearResourceCache();
		});
	}

	/** Runs on the client thread, once every resource is loaded. */
	private static void register(String name, Runnable onReload) {
		Services.PLATFORM.registerReloadListener(
			ResourceLocation.fromNamespaceAndPath(MOD_ID, name),
			(store, prepareExecutor, reloadSynchronizer, applyExecutor) ->
				reloadSynchronizer.wait(Unit.INSTANCE).thenRunAsync(onReload, applyExecutor)
		);
	}
}
