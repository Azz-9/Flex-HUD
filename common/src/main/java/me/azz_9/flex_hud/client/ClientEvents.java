package me.azz_9.flex_hud.client;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.Constants.DEBUG;

import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;

import me.azz_9.flex_hud.CommonClass;
import me.azz_9.flex_hud.client.config.ConfigLoader;
import me.azz_9.flex_hud.client.modules.AbstractModule;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.client.modules.TickableModule;
import me.azz_9.flex_hud.client.modules.customModules.CustomModulesPersistence;
import me.azz_9.flex_hud.client.modules.customModules.Variables;
import me.azz_9.flex_hud.client.modules.customModules.modifiers.Modifiers;
import me.azz_9.flex_hud.client.tickables.ChromaColorTickable;
import me.azz_9.flex_hud.client.tickables.CpuUsageTickable;
import me.azz_9.flex_hud.client.tickables.GpuUsageTickable;
import me.azz_9.flex_hud.client.tickables.LivingEntitiesTickable;
import me.azz_9.flex_hud.client.tickables.LivingEntityHeadClientAudit;
import me.azz_9.flex_hud.client.tickables.MemoryUsageTickable;
import me.azz_9.flex_hud.client.tickables.RaycastTickable;
import me.azz_9.flex_hud.client.tickables.ReachTickable;
import me.azz_9.flex_hud.client.tickables.TickRegistry;
import me.azz_9.flex_hud.compat.CompatManager;
import me.azz_9.flex_hud.compat.waypointsCollectors.Collector;
import me.azz_9.flex_hud.compat.waypointsCollectors.JourneyMapWaypointCollector;
import me.azz_9.flex_hud.compat.waypointsCollectors.XaeroWaypointCollector;
import me.azz_9.flex_hud.platform.Services;
import me.azz_9.flex_hud.utils.FaviconUtils;
import me.azz_9.flex_hud.utils.PingUtils;
import me.azz_9.flex_hud.utils.TpsUtils;
import me.azz_9.flex_hud.utils.UpdateChecker;

/** What the mod does when the game starts and stops, at each tick, and when a world is joined and left. */
public final class ClientEvents {

	private static final List<Collector<?>> waypointCollectors = new ArrayList<>();

	private static boolean started;

	private ClientEvents() {
	}

	public static void register() {
		initWaypointCollectors();
		registerTickables();

		Services.PLATFORM.registerClientStartEvent(ClientEvents::onStart);
		Services.PLATFORM.registerClientStopEvent(PingUtils::shutdown);
		Services.PLATFORM.registerEndClientTickEvent(ClientEvents::onEndTick);
		Services.PLATFORM.registerJoinEvent(ClientEvents::onJoin);
		Services.PLATFORM.registerDisconnectEvent(ClientEvents::onDisconnect);
	}

	private static void initWaypointCollectors() {
		if (CompatManager.isXaeroMinimapLoaded()) {
			waypointCollectors.add(new XaeroWaypointCollector());
		}

		if (CompatManager.isJourneyMapLoaded()) {
			waypointCollectors.add(new JourneyMapWaypointCollector());
		}

		waypointCollectors.forEach(Collector::initCompassList);
	}

	/** What reads the values that the modules and the variables show. */
	private static void registerTickables() {
		TickRegistry.register(new ChromaColorTickable());
		TickRegistry.register(new CpuUsageTickable());
		TickRegistry.register(new GpuUsageTickable());
		TickRegistry.register(new MemoryUsageTickable());
		TickRegistry.register(new LivingEntitiesTickable());
		TickRegistry.register(new RaycastTickable());
		TickRegistry.register(new ReachTickable());
		waypointCollectors.forEach(TickRegistry::register);
	}

	private static void onStart() {
		CommonClass.MINECRAFT = Minecraft.getInstance();

		Modifiers.init();

		if (started) return;
		started = true;

		UpdateChecker.checkForUpdate();

		for (AbstractModule module : Modules.getModules()) {
			module.init();
		}

		CustomModulesPersistence.loadConfig();
		if (!Modules.getCustomModules().isEmpty()) {
			ConfigLoader.loadConfig();
			ConfigLoader.saveConfig();
		}
	}

	private static void onEndTick() {
		if (!Modules.getInstance().isEnabled.getValue()) return;

		Variables.tick();

		TickRegistry.tickAll(MINECRAFT);

		for (TickableModule module : Modules.getTickables()) {
			if (!module.shouldTick()) continue;

			if (DEBUG) {
				module.tickWithPerfTest();
			} else {
				module.tick();
			}
		}
	}

	private static void onJoin() {
		Variables.onJoinWorld();
		LivingEntityHeadClientAudit.runIfEnabled(MINECRAFT);

		if (!MINECRAFT.isLocalServer()) {
			PingUtils.connection = MINECRAFT.getConnection();
			PingUtils.startPinging();
		}

		if (MINECRAFT.getCurrentServer() != null) { // joined a multiplayer server
			FaviconUtils.registerServerIcon(MINECRAFT.getCurrentServer().getIconBytes());
		}

		waypointCollectors.forEach(Collector::onJoinWorld);
	}

	private static void onDisconnect() {
		PingUtils.stopPinging();
		PingUtils.connection = null;
		TpsUtils.reset();
		waypointCollectors.forEach(Collector::onLeaveWorld);
	}
}
