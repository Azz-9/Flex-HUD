package me.Azz_9.flex_hud.platform.services;

import static me.Azz_9.flex_hud.Constants.FABRIC;
import static me.Azz_9.flex_hud.Constants.NEOFORGE;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;

import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.function.BiConsumer;

public interface IPlatformHelper {

	/**
	 * Gets the name of the current platform
	 *
	 * @return The name of the current platform.
	 */
	@NotNull String getPlatformName();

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
	boolean isModLoaded(@NotNull String modId);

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
	default @NotNull String getEnvironmentName() {
		return isDevelopmentEnvironment() ? "development" : "production";
	}

	@NotNull Path getConfigDir();

	/**
	 * @return The version of this mod, as declared in its metadata.
	 */
	@NotNull String getModVersion();

	void registerClientStartEvent(@NotNull Runnable runnable);

	void registerClientStopEvent(@NotNull Runnable runnable);

	void registerEndClientTickEvent(@NotNull Runnable runnable);

	void registerJoinEvent(@NotNull Runnable runnable);

	void registerDisconnectEvent(@NotNull Runnable runnable);

	void registerHudElement(@NotNull ResourceLocation beforeThis, @NotNull ResourceLocation location, @NotNull BiConsumer<GuiGraphics, DeltaTracker> hudElement);

	void registerReloadListener(@NotNull ResourceLocation location, @NotNull PreparableReloadListener listener);

	@NotNull ResourceLocation getChatLocation();

	@NotNull KeyMapping registerKeyMapping(@NotNull KeyMapping keyMapping);
}