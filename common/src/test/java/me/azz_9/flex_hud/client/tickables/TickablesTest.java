package me.azz_9.flex_hud.client.tickables;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.client.modules.hud.custom.Compass;
import me.azz_9.flex_hud.client.modules.hud.custom.MemoryUsage;
import me.azz_9.flex_hud.testing.FakeMinecraft;

/** They are all registered when the game starts: those that cost something only work for a module that shows them. */
class TickablesTest {

	private Compass compass;
	private MemoryUsage memoryUsage;

	@BeforeEach
	void turnTheModulesOff() {
		FakeMinecraft.install(640, 360);
		compass = Modules.getInstance(false).compass;
		memoryUsage = Modules.getInstance(false).memoryUsage;
		compass.enabled.setValue(false);
		memoryUsage.enabled.setValue(false);
	}

	@AfterEach
	void restoreTheDefaultValues() {
		compass.enabled.setToDefault();
		compass.showMobs.setToDefault();
		memoryUsage.enabled.setToDefault();
	}

	@Test
	void theMemoryIsReadForItsModule() {
		MemoryUsageTickable tickable = new MemoryUsageTickable();
		assertFalse(tickable.shouldTick());

		memoryUsage.enabled.setValue(true);
		assertTrue(tickable.shouldTick());
	}

	@Test
	void theMobsAreLookedForWhenTheCompassShowsThem() {
		LivingEntitiesTickable tickable = new LivingEntitiesTickable();
		compass.showMobs.setValue(true);
		assertFalse(tickable.shouldTick());

		compass.enabled.setValue(true);
		assertTrue(tickable.shouldTick());

		compass.showMobs.setValue(false);
		assertFalse(tickable.shouldTick());
	}
}
