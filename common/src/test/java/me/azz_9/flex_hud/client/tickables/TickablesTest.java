package me.azz_9.flex_hud.client.tickables;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.testing.FakeMinecraft;
import me.azz_9.flex_lib.config.ConfigEntry;

/** They are all registered when the game starts: those that cost something only work for a module that shows them. */
class TickablesTest {

	private ConfigEntry<Boolean> compass;
	private ConfigEntry<Boolean> mobs;
	private ConfigEntry<Boolean> memoryUsage;

	@BeforeEach
	void turnTheModulesOff() {
		FakeMinecraft.install(640, 360);
		Modules.getInstance(false);
		compass = option("compass", "enabled");
		mobs = option("compass", "showMobs");
		memoryUsage = option("memory_usage", "enabled");
		compass.setValue(false);
		memoryUsage.setValue(false);
	}

	@AfterEach
	void restoreTheDefaultValues() {
		compass.resetToDefault();
		mobs.resetToDefault();
		memoryUsage.resetToDefault();
	}

	@SuppressWarnings("unchecked")
	private static ConfigEntry<Boolean> option(String module, String option) {
		return (ConfigEntry<Boolean>) FlexHudConfig.FILE.group(module).entries().get(option);
	}

	@Test
	void theMemoryIsReadForItsModule() {
		MemoryUsageTickable tickable = new MemoryUsageTickable();
		assertFalse(tickable.shouldTick());

		memoryUsage.setValue(true);
		assertTrue(tickable.shouldTick());
	}

	@Test
	void theMobsAreLookedForWhenTheCompassShowsThem() {
		LivingEntitiesTickable tickable = new LivingEntitiesTickable();
		mobs.setValue(true);
		assertFalse(tickable.shouldTick());

		compass.setValue(true);
		assertTrue(tickable.shouldTick());

		mobs.setValue(false);
		assertFalse(tickable.shouldTick());
	}
}
