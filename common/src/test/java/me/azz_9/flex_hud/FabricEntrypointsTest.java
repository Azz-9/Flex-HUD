package me.azz_9.flex_hud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

/** On Fabric, the other mods only find the classes that {@code fabric.mod.json} names: nothing fails when one is missing. */
class FabricEntrypointsTest {

	private static final Path FABRIC = Path.of("..", "fabric", "src", "main");

	private static JsonObject entrypoints;

	@BeforeAll
	static void readThem() throws IOException {
		String json = Files.readString(FABRIC.resolve("resources").resolve("fabric.mod.json"));
		entrypoints = JsonParser.parseString(json).getAsJsonObject().getAsJsonObject("entrypoints");
	}

	/** NeoForge finds it with its annotation. */
	@Test
	void journeyMapFindsThePluginThatGivesItsWaypoints() {
		JsonArray expected = new JsonArray();
		expected.add("me.azz_9.flex_hud.compat.waypointsCollectors.JourneyMapIntegration");

		assertEquals(expected, entrypoints.get("journeymap"));
	}

	@Test
	void everyEntrypointIsAClassOfTheMod() {
		for (JsonElement classes : entrypoints.asMap().values()) {
			for (JsonElement name : classes.getAsJsonArray()) {
				String file = name.getAsString().replace('.', '/') + ".java";
				boolean exists = Stream.of(FABRIC, Path.of("src", "main")).anyMatch(sources -> Files.exists(sources.resolve("java").resolve(file)));
				assertTrue(exists, name.getAsString());
			}
		}
	}
}
