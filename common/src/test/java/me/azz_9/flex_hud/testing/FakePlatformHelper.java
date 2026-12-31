package me.azz_9.flex_hud.testing;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;

import java.nio.file.Path;
import java.util.function.BiConsumer;

import me.azz_9.flex_hud.platform.services.IPlatformHelper;

/** The loader of the tests: no other mod is loaded, nothing is registered, and the config is in the build directory. */
public final class FakePlatformHelper implements IPlatformHelper {

	public static final Path CONFIG_DIRECTORY = Path.of("build", "tmp", "test-config").toAbsolutePath();

	@Override
	public String getPlatformName() {
		return "test";
	}

	@Override
	public boolean isModLoaded(String modId) {
		return false;
	}

	@Override
	public boolean isDevelopmentEnvironment() {
		return true;
	}

	@Override
	public Path getConfigDir() {
		return CONFIG_DIRECTORY;
	}

	@Override
	public String getModVersion() {
		return "test";
	}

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
	public void registerHudElement(Identifier beforeThis, Identifier identifier, BiConsumer<GuiGraphicsExtractor, DeltaTracker> hudElement) {
	}

	@Override
	public void registerReloadListener(Identifier id, PreparableReloadListener listener) {
	}

	@Override
	public Identifier getChatIdentifier() {
		return Identifier.withDefaultNamespace("chat");
	}

	@Override
	public KeyMapping registerKeyMapping(KeyMapping keyMapping) {
		return keyMapping;
	}
}
