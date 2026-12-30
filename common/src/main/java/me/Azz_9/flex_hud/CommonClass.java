package me.Azz_9.flex_hud;

import static me.Azz_9.flex_hud.Constants.DEBUG;
import static me.Azz_9.flex_hud.Constants.MOD_ID;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import me.Azz_9.flex_hud.client.config.ConfigLoader;
import me.Azz_9.flex_hud.client.debug.PerfTester;
import me.Azz_9.flex_hud.client.gui.render.CachedLabel;
import me.Azz_9.flex_hud.client.gui.screens.OptionsScreen;
import me.Azz_9.flex_hud.client.modules.AbstractModule;
import me.Azz_9.flex_hud.client.modules.Modules;
import me.Azz_9.flex_hud.client.modules.TickableModule;
import me.Azz_9.flex_hud.client.modules.customModules.CustomModule;
import me.Azz_9.flex_hud.client.modules.customModules.CustomModulePreview;
import me.Azz_9.flex_hud.client.modules.customModules.CustomModulesPersistence;
import me.Azz_9.flex_hud.client.modules.customModules.Variables;
import me.Azz_9.flex_hud.client.modules.customModules.modifiers.Modifiers;
import me.Azz_9.flex_hud.client.modules.hud.HudElement;
import me.Azz_9.flex_hud.client.modules.hud.custom.Compass;
import me.Azz_9.flex_hud.client.tickables.LivingEntitiesTickable;
import me.Azz_9.flex_hud.client.tickables.LivingEntityHeadClientAudit;
import me.Azz_9.flex_hud.client.tickables.TickRegistry;
import me.Azz_9.flex_hud.compat.CompatManager;
import me.Azz_9.flex_hud.compat.waypointsCollectors.Collector;
import me.Azz_9.flex_hud.compat.waypointsCollectors.JourneyMapWaypointCollector;
import me.Azz_9.flex_hud.compat.waypointsCollectors.XaeroWaypointCollector;
import me.Azz_9.flex_hud.platform.Services;
import me.Azz_9.flex_hud.utils.FaviconUtils;
import me.Azz_9.flex_hud.utils.PingUtils;
import me.Azz_9.flex_hud.utils.TpsUtils;
import me.Azz_9.flex_hud.utils.UpdateChecker;

// This class is part of the common project meaning it is shared between all supported loaders. Code written here can only
// import and access the vanilla codebase, libraries used by vanilla, and optionally third party libraries that provide
// common compatible binaries. This means common code can not directly use loader specific concepts such as NeoForge events
// however it will be compatible with all supported mod loaders.
public class CommonClass {

	@SuppressWarnings("NullAway.Init") // set by init()
	public static Minecraft MINECRAFT;

	@SuppressWarnings("NullAway.Init") // set when the keybinds are registered
	public static KeyMapping openOptionScreenKeyBind;
	public static @Nullable KeyMapping printPerfTesterTimesKeyBind;

	public static boolean isEditingLayout;

	private static long launchTime;
	private static boolean layersRegistered = false;

	private static final List<Collector<?>> waypointCollectors = new ArrayList<>();

	public static void init() {
		launchTime = System.currentTimeMillis();

		FlexHudLogger.info("Flex HUD has started up.");

		if (DEBUG) {
			FlexHudLogger.info("Debug mode enabled.");
		}

		FlexHudLogger.info("Xaeros Minimap {}found !", CompatManager.isXaeroMinimapLoaded() ? "" : "not ");
		FlexHudLogger.info("JourneyMap {}found !", CompatManager.isJourneyMapLoaded() ? "" : "not ");

		initCollectors();

		initHudElements();

		Services.PLATFORM.registerClientStartEvent(() -> {
			MINECRAFT = Minecraft.getInstance();

			Modifiers.init();

			if (layersRegistered) return;
			layersRegistered = true;

			UpdateChecker.checkForUpdate();

			for (AbstractModule module : Modules.getModules()) {
				module.init();
			}

			CustomModulesPersistence.loadConfig();
			if (!Modules.getCustomModules().isEmpty()) {
				ConfigLoader.loadConfig();
				ConfigLoader.saveConfig();
			}
		});

		Services.PLATFORM.registerClientStopEvent(PingUtils::shutdown);

		// init variables when the languages are loaded
		Services.PLATFORM.registerReloadListener(
				ResourceLocation.fromNamespaceAndPath(MOD_ID, "variables_init"),
				(store, prepareExecutor, reloadSynchronizer, applyExecutor) ->
						store.wait(null).thenRunAsync(() -> {
							Variables.init();
							Modules.recompileCustomModules();
							CustomModulePreview.recompile();
						}, applyExecutor));

		// forget what was read from the previous resource packs
		Services.PLATFORM.registerReloadListener(
				ResourceLocation.fromNamespaceAndPath(MOD_ID, "render_caches"),
				(store, prepareExecutor, reloadSynchronizer, applyExecutor) ->
						store.wait(null).thenRunAsync(() -> {
							CachedLabel.invalidateAll();
							LivingEntitiesTickable.clearCache();
							Compass.clearResourceCache();
						}, applyExecutor));

		Services.PLATFORM.registerEndClientTickEvent(() -> {
			if (Modules.getInstance().isEnabled.getValue()) {
				Variables.tick();

				TickRegistry.tickAll(MINECRAFT);

				for (TickableModule tickableModule : Modules.getTickables()) {
					if (tickableModule.shouldTick()) {
						if (DEBUG) {
							tickableModule.tickWithPerfTest();
						} else {
							tickableModule.tick();
						}
					}
				}
			}
		});

		Services.PLATFORM.registerJoinEvent(() -> {
			Variables.onJoinWorld();
			LivingEntityHeadClientAudit.requestIfEnabled();

			if (!MINECRAFT.isLocalServer()) {
				PingUtils.connection = MINECRAFT.getConnection();
				PingUtils.startPinging();
			}

			if (MINECRAFT.getCurrentServer() != null) { // joined a multiplayer server
				FaviconUtils.registerServerIcon(MINECRAFT.getCurrentServer().getIconBytes());
			}

			waypointCollectors.forEach(Collector::onJoinWorld);
		});

		Services.PLATFORM.registerDisconnectEvent(() -> {
			PingUtils.stopPinging();
			PingUtils.connection = null;
			TpsUtils.reset();
			waypointCollectors.forEach(Collector::onLeaveWorld);
		});

		// see KeyBindingMixin
		openOptionScreenKeyBind = Services.PLATFORM.registerKeyMapping(new KeyMapping("flex_hud.controls.open_menu", InputConstants.Type.KEYSYM, InputConstants.KEY_RSHIFT, Component.translatable("key.category.flex_hud.flex-hud").getString()));
		if (DEBUG) {
			printPerfTesterTimesKeyBind = Services.PLATFORM.registerKeyMapping(new KeyMapping("Perf tester", InputConstants.Type.KEYSYM, InputConstants.KEY_I, Component.translatable("key.category.flex_hud.flex-hud").getString()));
		}
	}

	private static void initCollectors() {
		if (CompatManager.isXaeroMinimapLoaded()) {
			waypointCollectors.add(new XaeroWaypointCollector());
		}

		if (CompatManager.isJourneyMapLoaded()) {
			waypointCollectors.add(new JourneyMapWaypointCollector());
		}

		waypointCollectors.forEach(Collector::initCompassList);
	}

	private static void initHudElements() {
		// All elements share a single layer: each layer adds 200 to the GUI z-depth (LayeredDraw.Z_SEPARATION) and
		// the GUI projection only has ~10000 of depth on 1.21.4/1.21.5, so one layer per module pushed later layers
		// (like Jade's overlay) past the far plane where they were clipped. Snapshot taken now so that custom modules,
		// added later, are only rendered by the loop below.
		List<HudElement> hudElements = List.copyOf(Modules.getHudElements());

		Services.PLATFORM.registerHudElement(
				Services.PLATFORM.getChatLocation(),
				ResourceLocation.fromNamespaceAndPath(MOD_ID, "hud_elements"),
				(graphics, deltaTracker) -> {
					for (HudElement hudElement : hudElements) {
						if (DEBUG) {
							hudElement.renderWithPerfTest(graphics, deltaTracker);
						} else {
							hudElement.render(graphics, deltaTracker);
						}
					}

					LivingEntityHeadClientAudit.runIfRequested(MINECRAFT);

					for (CustomModule module : Modules.getCustomModules()) {
						if (DEBUG) {
							module.renderWithPerfTest(graphics, deltaTracker);
						} else {
							module.render(graphics, deltaTracker);
						}
					}
				}
		);
	}

	public static void handleKeybindsHook() {
		while (openOptionScreenKeyBind.consumeClick()) {
			MINECRAFT.setScreen(new OptionsScreen());
		}

		if (printPerfTesterTimesKeyBind != null) {
			while (printPerfTesterTimesKeyBind.consumeClick()) {
				PerfTester.print();
			}
		}
	}

	public static long getLaunchTime() {
		return launchTime;
	}
}
