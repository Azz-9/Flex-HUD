package me.Azz_9.flex_hud.platform;

import static me.Azz_9.flex_hud.Constants.FABRIC;
import static me.Azz_9.flex_hud.Constants.MOD_ID;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.PreparableReloadListener;

import java.nio.file.Path;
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
	public void registerHudElement(Identifier beforeThis, Identifier identifier, BiConsumer<GuiGraphicsExtractor, DeltaTracker> hudElement) {
		HudElementRegistry.attachElementBefore(
				beforeThis,
				identifier,
				graphics -> hudElement.accept(graphics, graphics.deltaTracker())
		);
	}

	@Override
	public void registerReloadListener(Identifier id, PreparableReloadListener listener) {
		ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(id, listener);
	}

	@Override
	public Identifier getChatIdentifier() {
		return VanillaHudElements.CHAT;
	}

	@Override
	public KeyMapping registerKeyMapping(KeyMapping keyMapping) {
		return KeyMappingHelper.registerKeyMapping(keyMapping);
	}
}
