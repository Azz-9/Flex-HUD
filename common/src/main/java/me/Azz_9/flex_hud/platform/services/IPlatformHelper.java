package me.Azz_9.flex_hud.platform.services;

import static me.Azz_9.flex_hud.Constants.FABRIC;
import static me.Azz_9.flex_hud.Constants.NEOFORGE;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;

import java.nio.file.Path;
import java.util.function.BiConsumer;

public interface IPlatformHelper {

	/**
	 * Gets the name of the current platform
	 *
	 * @return The name of the current platform.
	 */
	String getPlatformName();

	default boolean isFabric() {
		return getPlatformName().equals(FABRIC);
	}

	default boolean isNeoForge() {
		return getPlatformName().equals(NEOFORGE);
	}

	/**
	 * Checks if a mod with the given id is loaded.
	 *
	 * @param modId The mod to check if it is loaded.
	 * @return True if the mod is loaded, false otherwise.
	 */
	boolean isModLoaded(String modId);

	/**
	 * Check if the game is currently in a development environment.
	 *
	 * @return True if in a development environment, false otherwise.
	 */
	boolean isDevelopmentEnvironment();

	/**
	 * Gets the name of the environment type as a string.
	 *
	 * @return The name of the environment type.
	 */
	default String getEnvironmentName() {
		return isDevelopmentEnvironment() ? "development" : "production";
	}

	Path getConfigDir();

	/**
	 * @return The version of this mod, as declared in its metadata.
	 */
	String getModVersion();

	void registerClientStartEvent(Runnable runnable);

	void registerClientStopEvent(Runnable runnable);

	void registerEndClientTickEvent(Runnable runnable);

	void registerJoinEvent(Runnable runnable);

	void registerDisconnectEvent(Runnable runnable);

	void registerHudElement(ResourceLocation beforeThis, ResourceLocation location, BiConsumer<GuiGraphics, DeltaTracker> hudElement);

	void registerReloadListener(ResourceLocation location, PreparableReloadListener listener);

	ResourceLocation getChatLocation();

	KeyMapping registerKeyMapping(KeyMapping keyMapping);
}
