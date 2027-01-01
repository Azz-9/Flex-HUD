package me.azz_9.flex_hud.client.modules;

import me.azz_9.flex_hud.client.config.Activable;
import me.azz_9.flex_hud.client.debug.PerfTester;

public interface TickableModule extends Activable {

	default boolean shouldTick() {
		return isEnabled();
	}

	void tick();

	default void tickWithPerfTest() {
		PerfTester.testTick(getClass().getSimpleName(), this::tick);
	}
}
