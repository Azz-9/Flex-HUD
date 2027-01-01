package me.azz_9.flex_hud.testing;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;

import java.util.function.BiConsumer;

import me.azz_9.flex_hud.platform.services.IPlatformHelper;

/** The loader of the tests, for the mod: nothing is registered. */
public final class FakePlatformHelper implements IPlatformHelper {

	@Override
	public void registerClientStartEvent(Runnable runnable) {
	}

	@Override
	public void registerClientStopEvent(Runnable runnable) {
	}

	@Override
	public void registerEndClientTickEvent(Runnable runnable) {
	}

	@Override
	public void registerJoinEvent(Runnable runnable) {
	}

	@Override
	public void registerDisconnectEvent(Runnable runnable) {
	}

	@Override
	public void registerHudElement(ResourceLocation beforeThis, ResourceLocation identifier, BiConsumer<GuiGraphics, DeltaTracker> hudElement) {
	}

	@Override
	public void registerReloadListener(ResourceLocation id, PreparableReloadListener listener) {
	}

	@Override
	public ResourceLocation getChatLocation() {
		return ResourceLocation.withDefaultNamespace("chat");
	}
}
