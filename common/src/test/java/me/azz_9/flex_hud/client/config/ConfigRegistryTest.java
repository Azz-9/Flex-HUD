package me.azz_9.flex_hud.client.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import me.azz_9.flex_hud.client.config.option.ConfigDouble;
import me.azz_9.flex_hud.client.config.option.ConfigInteger;

public class ConfigRegistryTest {

	private final ConfigInteger number = new ConfigInteger(1);
	private final ConfigDouble scale = new ConfigDouble(1.0);
	private final ConfigInteger other = new ConfigInteger(1);

	@BeforeEach
	void register() {
		ConfigRegistry.register("test_a", "number", number);
		ConfigRegistry.register("test_a", "scale", scale);
		ConfigRegistry.register("test_b", "other", other);
	}

	@AfterEach
	void unregister() {
		ConfigRegistry.unregisterModule("test_a");
		ConfigRegistry.unregisterModule("test_b");
	}

	@Test
	void savedValuesAreApplied() {
		assertTrue(apply("{\"test_a\": {\"number\": 5, \"scale\": 2.5, \"unknown\": []}, \"test_b\": {\"other\": 7}, \"unknown\": 3}"));
		assertValues(5, 2.5, 7);
	}

	@Test
	void missingValuesKeepTheirDefault() {
		assertTrue(apply("{\"test_a\": {\"number\": null}, \"test_b\": null}"));
		assertValues(1, 1.0, 1);
	}

	@Test
	void invalidValueDoesNotPreventTheOthersFromBeingRead() {
		assertFalse(apply("{\"test_a\": {\"number\": \"many\", \"scale\": 2.5}, \"test_b\": {\"other\": 7}}"));
		assertValues(1, 2.5, 7);
	}

	@Test
	void invalidModuleDoesNotPreventTheOthersFromBeingRead() {
		assertFalse(apply("{\"test_a\": true, \"test_b\": {\"other\": 7}}"));
		assertValues(1, 1.0, 7);
	}

	private static boolean apply(String saved) {
		return ConfigRegistry.applyValues(JsonParser.parseString(saved).getAsJsonObject());
	}

	private void assertValues(int number, double scale, int other) {
		assertEquals(number, this.number.getValue());
		assertEquals(scale, this.scale.getValue());
		assertEquals(other, this.other.getValue());
	}
}
