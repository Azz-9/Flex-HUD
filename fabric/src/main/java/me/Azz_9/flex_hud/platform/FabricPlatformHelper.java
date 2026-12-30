package me.Azz_9.flex_hud.platform;

import static me.Azz_9.flex_hud.Constants.FABRIC;
import static me.Azz_9.flex_hud.Constants.MOD_ID;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.IdentifiedLayer;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.BiConsumer;

import me.Azz_9.flex_hud.platform.services.IPlatformHelper;

public class FabricPlatformHelper implements IPlatformHelper {

	@Override
	public String getPlatformName() {
		return FABRIC;
	}

	@Override
	public boolean isModLoaded(String modId) {
		return FabricLoader.getInstance().isModLoaded(modId);
	}

	@Override
	public boolean isDevelopmentEnvironment() {
		return FabricLoader.getInstance().isDevelopmentEnvironment();
	}

	@Override
	public Path getConfigDir() {
		return FabricLoader.getInstance().getConfigDir();
	}

	@Override
	public String getModVersion() {
		return FabricLoader.getInstance().getModContainer(MOD_ID).orElseThrow()
				.getMetadata().getVersion().getFriendlyString();
	}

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
	public void registerReloadListener(ResourceLocation location, PreparableReloadListener listener) {
		ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new IdentifiableResourceReloadListener() {
			@Override
			public ResourceLocation getFabricId() {
				return location;
			}

			@Override
			public CompletableFuture<Void> reload(
					PreparationBarrier preparationBarrier,
					ResourceManager resourceManager,
					Executor preparationExecutor,
					Executor reloadExecutor
			) {
				return listener.reload(preparationBarrier, resourceManager, preparationExecutor, reloadExecutor);
			}
		});
	}

	@Override
	public ResourceLocation getChatLocation() {
		return IdentifiedLayer.CHAT;
	}

	@Override
	public KeyMapping registerKeyMapping(KeyMapping keyMapping) {
		return KeyBindingHelper.registerKeyBinding(keyMapping);
	}
}
