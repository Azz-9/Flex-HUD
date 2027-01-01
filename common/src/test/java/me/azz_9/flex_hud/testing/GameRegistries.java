package me.azz_9.flex_hud.testing;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;

import org.junit.platform.launcher.LauncherSession;
import org.junit.platform.launcher.LauncherSessionListener;

/** Fills the registries of the game before the first test: most of its classes cannot be loaded without them. */
public final class GameRegistries implements LauncherSessionListener {

	@Override
	public void launcherSessionOpened(LauncherSession session) {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}
}
