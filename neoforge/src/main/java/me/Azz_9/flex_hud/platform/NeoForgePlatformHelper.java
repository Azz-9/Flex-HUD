package me.Azz_9.flex_hud.platform;

import static me.Azz_9.flex_hud.Constants.MOD_ID;
import static me.Azz_9.flex_hud.Constants.NEOFORGE;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.event.lifecycle.ClientStartedEvent;
import net.neoforged.neoforge.client.event.lifecycle.ClientStoppingEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

import java.nio.file.Path;
import java.util.function.BiConsumer;

import me.Azz_9.flex_hud.platform.services.IPlatformHelper;

public class NeoForgePlatformHelper implements IPlatformHelper {

	public static IEventBus eventBus;

	@Override
	public String getPlatformName() {
		return NEOFORGE;
	}

	@Override
	public boolean isModLoaded(String modId) {
		return ModList.get().isLoaded(modId);
	}

	@Override
	public boolean isDevelopmentEnvironment() {
		return !FMLLoader.getCurrent().isProduction();
	}

	@Override
	public Path getConfigDir() {
		return FMLPaths.CONFIGDIR.get();
	}

	@Override
	public String getModVersion() {
		return ModList.get().getModContainerById(MOD_ID).orElseThrow()
				.getModInfo().getVersion().toString();
	}

	@Override
	public void registerClientStartEvent(Runnable runnable) {
		NeoForge.EVENT_BUS.addListener((ClientStartedEvent event) -> runnable.run());
	}

	@Override
	public void registerClientStopEvent(Runnable runnable) {
		NeoForge.EVENT_BUS.addListener((ClientStoppingEvent event) -> runnable.run());
	}

	@Override
	public void registerEndClientTickEvent(Runnable runnable) {
		NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> runnable.run());
	}

	@Override
	public void registerJoinEvent(Runnable runnable) {
		NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingIn event) -> runnable.run());
	}

	@Override
	public void registerDisconnectEvent(Runnable runnable) {
		NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> runnable.run());
	}

	@Override
	public void registerHudElement(
			ResourceLocation beforeThis,
			ResourceLocation location,
			BiConsumer<GuiGraphics, DeltaTracker> hudElement
	) {
		eventBus.addListener((RegisterGuiLayersEvent event) -> event.registerBelow(beforeThis, location, hudElement::accept));
	}

	@Override
	public void registerReloadListener(ResourceLocation location, PreparableReloadListener listener) {
		eventBus.addListener((AddClientReloadListenersEvent event) -> event.addListener(location, listener));
	}

	@Override
	public ResourceLocation getChatLocation() {
		return VanillaGuiLayers.CHAT;
	}

	@Override
	public KeyMapping registerKeyMapping(KeyMapping keyMapping) {
		eventBus.addListener((RegisterKeyMappingsEvent event) -> event.register(keyMapping));
		return keyMapping;
	}
}
