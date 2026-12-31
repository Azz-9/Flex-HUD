package me.azz_9.flex_hud.platform.services;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;

import java.util.function.BiConsumer;

/** What the mod needs from the loader, and Flex Lib does not give: see {@code FlexPlatform}. */
public interface IPlatformHelper {

	void registerClientStartEvent(Runnable runnable);

	void registerClientStopEvent(Runnable runnable);

	void registerEndClientTickEvent(Runnable runnable);

	void registerJoinEvent(Runnable runnable);

	void registerDisconnectEvent(Runnable runnable);

	void registerHudElement(Identifier beforeThis, Identifier identifier, BiConsumer<GuiGraphicsExtractor, DeltaTracker> hudElement);

	void registerReloadListener(Identifier id, PreparableReloadListener listener);

	Identifier getChatIdentifier();
}
