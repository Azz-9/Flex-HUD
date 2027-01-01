package me.azz_9.flex_hud.module;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.config.ConfigEntry;
import me.azz_9.flex_lib.config.ConfigGroup;

class ModuleOptionsTest {

	private final ConfigGroup config = FlexHudConfig.FILE.group("test_options");
	private final ConfigEntry<Boolean> enabled = config.boolEntry("enabled", false);
	private final ConfigEntry<Boolean> flag = config.boolEntry("flag", false);

	@AfterEach
	void removeConfig() {
		config.remove();
	}

	/** The entries already have their new value then, also when the player leaves without saving. */
	@Test
	void theModuleKnowsWhenAnyOptionChanges() {
		ModuleOptions options = new ModuleOptions(enabled, "enabled");
		AtomicInteger seen = new AtomicInteger();
		options.onChange(() -> seen.set(seen.get() * 10 + (enabled.value() ? 2 : 1) + (flag.value() ? 2 : 0)));
		BooleanOption flagOption = options.add(BooleanOption.builder(flag).label("flag"));

		((BooleanOption) options.session().options().getFirst()).setWorkingValue(true);
		flagOption.setWorkingValue(true);
		assertEquals(24, seen.get());

		options.session().options().forEach(option -> option.revertChanges());
		assertEquals(2431, seen.get());
	}
}
