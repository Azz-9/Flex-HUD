package me.Azz_9.flex_hud.client.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import me.Azz_9.flex_hud.client.config.option.AbstractConfigObject;
import me.Azz_9.flex_hud.client.modules.Modules;
import me.Azz_9.flex_hud.client.modules.customModules.CustomModule;
import me.Azz_9.flex_hud.client.modules.customModules.CustomModuleRegistry;
import me.Azz_9.flex_hud.client.modules.customModules.CustomModulesPersistence;
import me.Azz_9.flex_hud.testing.FakeMinecraft;
import me.Azz_9.flex_hud.testing.FakePlatformHelper;

/**
 * The files the players have, in {@code src/test/resources/config}: they must be read, and written back the same.
 * {@code 1.4.json} has every option of the 1.4, none with its default value. Do not change it when an option is added or
 * renamed: it stays what the 1.4 wrote.
 */
class ConfigCompatibilityTest {

	private static final Path REFERENCES = Path.of("src", "test", "resources", "config");
	private static final Path CONFIG = FakePlatformHelper.CONFIG_DIRECTORY.resolve("flex_hud").resolve("flex_hud.json");
	private static final Path OLD_LOCATION = FakePlatformHelper.CONFIG_DIRECTORY.resolve("flex_hud.json");
	private static final String CUSTOM_MODULE = "custom_module-my_cpu.json";
	private static final Path CUSTOM_MODULES = CONFIG.resolveSibling("custom_modules");

	private static JsonObject defaults;

	@BeforeAll
	static void readTheDefaultValues() {
		FakeMinecraft.install(640, 360);
		Modules.getInstance(false);

		defaults = new JsonObject();
		for (String module : ConfigRegistry.getModuleNames()) {
			JsonObject values = new JsonObject();
			options(module).forEach((key, option) -> values.add(key, option.toJsonValue()));
			defaults.add(module, values);
		}
	}

	@BeforeEach
	void emptyTheConfigDirectory() throws IOException {
		deleteConfigDirectory();
		Files.createDirectories(CUSTOM_MODULES);
		Files.copy(REFERENCES.resolve("custom_modules").resolve(CUSTOM_MODULE), CUSTOM_MODULES.resolve(CUSTOM_MODULE));
		CustomModulesPersistence.loadConfig();
	}

	/** The modules are the same for all the tests. */
	@AfterEach
	void restoreTheDefaultValues() throws IOException {
		for (CustomModule module : List.copyOf(Modules.getCustomModules())) CustomModuleRegistry.unregister(module);
		ConfigRegistry.applyValues(defaults);
		deleteConfigDirectory();
	}

	@Test
	void aConfigOfThe14IsWrittenBackTheSame() throws IOException {
		Files.copy(REFERENCES.resolve("1.4.json"), CONFIG);
		ConfigLoader.loadConfig();
		Files.delete(CONFIG);
		ConfigLoader.saveConfig();

		assertSameValues(reference("1.4.json"), read(CONFIG));
	}

	@Test
	void theConfigOfThe14HasNoDefaultValue() {
		for (Map.Entry<String, JsonElement> module : reference("1.4.json").entrySet()) {
			// a custom module: the player made it
			if (!defaults.has(module.getKey())) continue;

			for (Map.Entry<String, JsonElement> value : module.getValue().getAsJsonObject().entrySet()) {
				String name = module.getKey() + "." + value.getKey();
				JsonElement defaultValue = defaults.getAsJsonObject(module.getKey()).get(value.getKey());
				assertNotEquals(defaultValue, value.getValue(), name);
			}
		}
	}

	@Test
	void aCustomModuleIsWrittenBackTheSame() throws IOException {
		Files.delete(CUSTOM_MODULES.resolve(CUSTOM_MODULE));
		CustomModulesPersistence.saveConfig();

		assertEquals(reference("custom_modules/" + CUSTOM_MODULE), read(CUSTOM_MODULES.resolve(CUSTOM_MODULE)));
	}

	@Test
	void theKeyRenamedInThe14KeepsItsValue() throws IOException {
		Files.copy(REFERENCES.resolve("1.3.1-renamed-key.json"), CONFIG);
		ConfigLoader.loadConfig();
		ConfigLoader.saveConfig();

		assertSameValues(reference("1.4.json").getAsJsonObject("coordinates"), read(CONFIG).getAsJsonObject("coordinates"));
	}

	/** The first format of the file, with the translation keys, where it was then. */
	@Test
	void theOldFormatIsConvertedAndMoved() throws IOException {
		Files.copy(REFERENCES.resolve("old-format.json"), OLD_LOCATION);
		ConfigLoader.loadConfig();
		ConfigLoader.saveConfig();

		assertFalse(Files.exists(OLD_LOCATION));
		JsonObject saved = read(CONFIG);
		for (Map.Entry<String, JsonElement> module : reference("old-format-expected.json").entrySet()) {
			for (Map.Entry<String, JsonElement> value : module.getValue().getAsJsonObject().entrySet()) {
				String name = module.getKey() + "." + value.getKey();
				assertSameValue(value.getValue(), saved.getAsJsonObject(module.getKey()).get(value.getKey()), name);
			}
		}
	}

	private static void assertSameValues(JsonObject expected, JsonObject actual) {
		assertEquals(expected.keySet(), actual.keySet());
		for (String key : expected.keySet()) assertSameValue(expected.get(key), actual.get(key), key);
	}

	private static void assertSameValue(JsonElement expected, JsonElement actual, String name) {
		if (expected instanceof JsonObject object) {
			assertEquals(object.keySet(), actual.getAsJsonObject().keySet(), name);
			object.keySet().forEach(key -> assertSameValue(object.get(key), actual.getAsJsonObject().get(key), name + "." + key));
		} else {
			assertEquals(expected, actual, name);
		}
	}

	private static Map<String, AbstractConfigObject<?>> options(String module) {
		Map<String, AbstractConfigObject<?>> options = ConfigRegistry.getModule(module);
		return options == null ? Map.of() : options;
	}

	private static JsonObject reference(String name) {
		try {
			return read(REFERENCES.resolve(name));
		} catch (IOException e) {
			throw new AssertionError(e);
		}
	}

	private static JsonObject read(Path file) throws IOException {
		return JsonParser.parseString(Files.readString(file)).getAsJsonObject();
	}

	private static void deleteConfigDirectory() throws IOException {
		if (!Files.exists(FakePlatformHelper.CONFIG_DIRECTORY)) return;
		try (Stream<Path> files = Files.walk(FakePlatformHelper.CONFIG_DIRECTORY)) {
			for (Path file : files.sorted(Comparator.reverseOrder()).toList()) Files.delete(file);
		}
	}
}
