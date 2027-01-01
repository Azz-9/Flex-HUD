package me.azz_9.flex_hud.platform;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.IdentifiedLayer;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.BiConsumer;

import me.azz_9.flex_hud.platform.services.IPlatformHelper;

public class FabricPlatformHelper implements IPlatformHelper {

	@Override
	public void registerClientStartEvent(Runnable runnable) {
		ClientLifecycleEvents.CLIENT_STARTED.register(client -> runnable.run());
	}

	@Override
	public void registerClientStopEvent(Runnable runnable) {
		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> runnable.run());
	}

	@Override
	public void registerEndClientTickEvent(Runnable runnable) {
		ClientTickEvents.END_CLIENT_TICK.register(client -> runnable.run());
	}

	@Override
	public void registerJoinEvent(Runnable runnable) {
		ClientPlayConnectionEvents.JOIN.register((listener, sender, minecraft) -> runnable.run());
	}

	@Override
	public void registerDisconnectEvent(Runnable runnable) {
		ClientPlayConnectionEvents.DISCONNECT.register((listener, minecraft) -> runnable.run());
	}

	@Override
	public void registerHudElement(ResourceLocation beforeThis, ResourceLocation location, BiConsumer<GuiGraphics, DeltaTracker> hudElement) {
		HudLayerRegistrationCallback.EVENT.register(layers ->
			layers.attachLayerBefore(beforeThis, location, hudElement::accept)
		);
	}

	@Override
	public void registerReloadListener(ResourceLocation id, PreparableReloadListener listener) {
		ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new IdentifiableResourceReloadListener() {
			@Override
			public ResourceLocation getFabricId() {
				return id;
			}

			@Override
			public CompletableFuture<Void> reload(PreparationBarrier barrier, ResourceManager resources, Executor prepareExecutor, Executor applyExecutor) {
				return listener.reload(barrier, resources, prepareExecutor, applyExecutor);
			}
		});
	}

	@Override
	public ResourceLocation getChatLocation() {
		return IdentifiedLayer.CHAT;
	}
}
