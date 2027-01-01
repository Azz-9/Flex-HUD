package me.azz_9.flex_hud.platform;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.event.lifecycle.ClientStartedEvent;
import net.neoforged.neoforge.client.event.lifecycle.ClientStoppingEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
import net.neoforged.neoforge.common.NeoForge;

import java.util.function.BiConsumer;

import me.azz_9.flex_hud.platform.services.IPlatformHelper;

public class NeoForgePlatformHelper implements IPlatformHelper {

	public static IEventBus eventBus;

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
		Identifier beforeThis,
		Identifier identifier,
		BiConsumer<GuiGraphicsExtractor, DeltaTracker> hudElement
	) {
		eventBus.addListener((RegisterHudLayersEvent event) -> event.registerBelow(beforeThis, identifier, graphics -> hudElement.accept(graphics, graphics.deltaTracker())));
	}

	@Override
	public void registerReloadListener(Identifier id, PreparableReloadListener listener) {
		eventBus.addListener((AddClientReloadListenersEvent event) -> event.addListener(id, listener));
	}

	@Override
	public Identifier getChatIdentifier() {
		return VanillaHudLayers.CHAT;
	}
}
