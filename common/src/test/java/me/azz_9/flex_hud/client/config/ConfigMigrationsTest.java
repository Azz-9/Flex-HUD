package me.azz_9.flex_hud.client.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.jupiter.api.Test;

public class ConfigMigrationsTest {

	@Test
	void valueOfARenamedKeyIsKept() {
		assertMigrated(
				"{\"coordinates\": {\"showY\": true, \"directionAbreviation\": false}}",
				"{\"coordinates\": {\"showY\": true, \"directionAbbreviation\": false}}"
		);
	}

	@Test
	void newKeyWinsOverTheOldOne() {
		assertMigrated(
				"{\"coordinates\": {\"directionAbreviation\": false, \"directionAbbreviation\": true}}",
				"{\"coordinates\": {\"directionAbbreviation\": true}}"
		);
	}

	@Test
	void configWithoutTheOldKeyIsUnchanged() {
		assertMigrated("{}", "{}");
		assertMigrated("{\"coordinates\": {\"showY\": true}}", "{\"coordinates\": {\"showY\": true}}");
	}

	@Test
	void thePositionOfTheArmorIsKept() {
		assertMigrated(
				"{\"armor_status\": {\"offsetX\": 5.0, \"scale\": 2.0}, \"cps\": {\"offsetX\": 1.0}}",
				"{\"armor_status\": {\"offsetX-0\": 5.0, \"scale-0\": 2.0}, \"cps\": {\"offsetX\": 1.0}}"
		);
	}

	@Test
	void aFileThatIsNotInTheOldFormatIsNotConverted() {
		assertNull(ConfigMigrations.convertOldFormat(JsonParser.parseString("{\"cps\": {\"scale\": 1.0}}").getAsJsonObject()));
	}

	private static void assertMigrated(String saved, String expected) {
		JsonObject root = JsonParser.parseString(saved).getAsJsonObject();
		ConfigMigrations.renameOldKeys(root);
		assertEquals(JsonParser.parseString(expected), root);
	}
}
