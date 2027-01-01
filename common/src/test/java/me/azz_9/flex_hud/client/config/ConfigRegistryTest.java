package me.azz_9.flex_hud.client.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import me.azz_9.flex_hud.client.config.option.ConfigBoolean;
import me.azz_9.flex_hud.client.config.option.ConfigInteger;

public class ConfigRegistryTest {

	private final ConfigInteger number = new ConfigInteger(1);
	private final ConfigBoolean flag = new ConfigBoolean(false);

	@BeforeEach
	void register() {
		ConfigRegistry.register("test_a", "number", number);
		ConfigRegistry.register("test_a", "flag", flag);
	}

	@AfterEach
	void unregister() {
		ConfigRegistry.unregisterModule("test_a");
	}

	@Test
	void aDefaultValueCanChangeUntilTheOptionIsBound() {
		number.setValue(4);
		number.setDefaultValue(4);
		ConfigRegistry.bindAll();

		assertEquals(4, number.getValue());
		assertThrows(IllegalStateException.class, () -> number.setDefaultValue(5));
	}

	@Test
	void anOptionTakenOutIsNotInTheFile() {
		ConfigRegistry.unregister("test_a", "flag");
		ConfigRegistry.bindAll();

		assertFalse(ConfigRegistry.isRegistered("test_a", "flag"));
		assertEquals(List.of("number"), List.copyOf(FlexHudConfig.FILE.group("test_a").entries().keySet()));
		assertThrows(IllegalStateException.class, () -> ConfigRegistry.unregister("test_a", "number"));
	}

	@Test
	void theCallbackIsCalledOnceTheOptionHasItsNewValue() {
		ConfigRegistry.bindAll();
		List<Integer> seen = new ArrayList<>();
		number.setOnChange(value -> {
			assertEquals(value, number.getValue());
			seen.add(value);
		});

		number.setValue(3);
		number.setValue(3);
		number.setToDefault();

		assertEquals(List.of(3, 1), seen);
	}
}
