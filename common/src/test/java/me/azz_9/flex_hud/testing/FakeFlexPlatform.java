package me.azz_9.flex_hud.testing;

import net.minecraft.client.gui.screens.Screen;

import java.nio.file.Path;
import java.util.Optional;
import java.util.function.UnaryOperator;

import me.azz_9.flex_lib.platform.services.IPlatformHelper;

/** The loader of the tests, for Flex Lib: no other mod is loaded, and the config is in the build directory. */
public final class FakeFlexPlatform implements IPlatformHelper {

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
	public Optional<String> getModVersion(String modId) {
		return Optional.empty();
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
	public void registerConfigScreen(String modId, UnaryOperator<Screen> factory) {
	}
}
