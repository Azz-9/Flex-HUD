package me.azz_9.flex_hud.client;

import static me.azz_9.flex_hud.Constants.MOD_ID;

import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;

import me.azz_9.flex_hud.client.gui.render.CachedLabel;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.client.modules.customModules.CustomModulePreview;
import me.azz_9.flex_hud.client.modules.customModules.Variables;
import me.azz_9.flex_hud.client.modules.hud.custom.Compass;
import me.azz_9.flex_hud.client.tickables.LivingEntitiesTickable;
import me.azz_9.flex_hud.platform.Services;

/** What to do again when the resource packs or the language change. */
public final class ReloadListeners {

	private ReloadListeners() {
	}

	public static void register() {
		// init variables when the languages are loaded
		register("variables_init", () -> {
			Variables.init();
			Modules.recompileCustomModules();
			CustomModulePreview.recompile();
		});

		// forget what was read from the previous resource packs
		register("render_caches", () -> {
			CachedLabel.invalidateAll();
			LivingEntitiesTickable.clearCache();
			Compass.clearResourceCache();
		});
	}

	/** Runs on the client thread, once every resource is loaded. */
	private static void register(String name, Runnable onReload) {
		Services.PLATFORM.registerReloadListener(
				Identifier.fromNamespaceAndPath(MOD_ID, name),
				(store, prepareExecutor, reloadSynchronizer, applyExecutor) ->
						reloadSynchronizer.wait(Unit.INSTANCE).thenRunAsync(onReload, applyExecutor)
		);
	}
}
