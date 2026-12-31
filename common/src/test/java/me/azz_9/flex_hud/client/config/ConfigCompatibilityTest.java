package me.azz_9.flex_hud.client.config;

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

import me.azz_9.flex_hud.client.config.option.ConfigIntGrid;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.client.modules.customModules.CustomModule;
import me.azz_9.flex_hud.client.modules.customModules.CustomModuleFiles;
import me.azz_9.flex_hud.client.modules.customModules.CustomModuleRegistry;
import me.azz_9.flex_hud.testing.FakeFlexPlatform;
import me.azz_9.flex_hud.testing.FakeMinecraft;
import me.azz_9.flex_lib.config.ConfigEntry;

/**
 * The files the players have, in {@code src/test/resources/config}: they must be read, and written back the same.
 * {@code 1.4.json} has every option of the 1.4, none with its default value. Do not change it when an option is added or
 * renamed: it stays what the 1.4 wrote.
 */
class ConfigCompatibilityTest {

	private static final Path REFERENCES = Path.of("src", "test", "resources", "config");
	private static final Path CONFIG = FakeFlexPlatform.CONFIG_DIRECTORY.resolve("flex_hud").resolve("flex_hud.json");
	private static final Path OLD_LOCATION = FakeFlexPlatform.CONFIG_DIRECTORY.resolve("flex_hud.json");
	private static final String CUSTOM_MODULE = "custom_module-my_cpu.json";
	private static final Path CUSTOM_MODULES = CONFIG.resolveSibling("custom_modules");

	private static JsonObject defaults;

	@BeforeAll
	static void readTheDefaultValues() throws IOException {
		FakeMinecraft.install(640, 360);
		Modules.getInstance(false);

		deleteConfigDirectory();
		FlexHudConfig.save();
		defaults = read(CONFIG);
	}

	@BeforeEach
	void emptyTheConfigDirectory() throws IOException {
		deleteConfigDirectory();
		Files.createDirectories(CUSTOM_MODULES);
		Files.copy(REFERENCES.resolve("custom_modules").resolve(CUSTOM_MODULE), CUSTOM_MODULES.resolve(CUSTOM_MODULE));
		CustomModuleFiles.load();
	}

	/** The modules are the same for all the tests. */
	@AfterEach
	void restoreTheDefaultValues() throws IOException {
		for (CustomModule module : List.copyOf(Modules.getCustomModules())) CustomModuleRegistry.unregister(module);
		FlexHudConfig.FILE.allEntries().forEach(ConfigEntry::resetToDefault);
		deleteConfigDirectory();
	}

	@Test
	void aConfigOfThe14IsWrittenBackTheSame() throws IOException {
		Files.copy(REFERENCES.resolve("1.4.json"), CONFIG);
		FlexHudConfig.load();
		Files.delete(CONFIG);
		FlexHudConfig.save();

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
		CustomModuleFiles.save();

		assertEquals(reference("custom_modules/" + CUSTOM_MODULE), read(CUSTOM_MODULES.resolve(CUSTOM_MODULE)));
	}

	@Test
	void theKeyRenamedInThe14KeepsItsValue() throws IOException {
		Files.copy(REFERENCES.resolve("1.3.1-renamed-key.json"), CONFIG);
		FlexHudConfig.load();
		FlexHudConfig.save();

		assertSameValues(reference("1.4.json").getAsJsonObject("coordinates"), read(CONFIG).getAsJsonObject("coordinates"));
	}

	/** The first format of the file, with the translation keys, where it was then. */
	@Test
	void theOldFormatIsConvertedAndMoved() throws IOException {
		Files.copy(REFERENCES.resolve("old-format.json"), OLD_LOCATION);
		FlexHudConfig.load();
		FlexHudConfig.save();

		assertFalse(Files.exists(OLD_LOCATION));
		JsonObject saved = read(CONFIG);
		for (Map.Entry<String, JsonElement> module : reference("old-format-expected.json").entrySet()) {
			for (Map.Entry<String, JsonElement> value : module.getValue().getAsJsonObject().entrySet()) {
				String name = module.getKey() + "." + value.getKey();
				assertSameValue(value.getValue(), saved.getAsJsonObject(module.getKey()).get(value.getKey()), name);
			}
		}
	}

	/** The game reads the custom modules after the config. */
	@Test
	void aCustomModuleTakesItsOptionsFromTheConfigAlreadyRead() throws IOException {
		CustomModuleRegistry.unregister(customModule());
		Files.copy(REFERENCES.resolve("1.4.json"), CONFIG);

		FlexHudConfig.load();
		CustomModuleFiles.load();
		FlexHudConfig.save();

		assertSameValues(reference("1.4.json"), read(CONFIG));
	}

	@Test
	void aRenamedCustomModuleKeepsItsOptions() throws IOException {
		Files.copy(REFERENCES.resolve("1.4.json"), CONFIG);
		FlexHudConfig.load();
		JsonElement options = read(CONFIG).get(customModule().getID());

		CustomModuleRegistry.update(customModule(), "Other name", "text");
		CustomModuleFiles.save();
		FlexHudConfig.save();

		assertSameValue(options, read(CONFIG).get("custom_module-other_name"), "options");
		assertFalse(read(CONFIG).has("custom_module-my_cpu"));
		assertEquals(List.of("custom_module-other_name.json"), customModuleFiles());
	}

	@Test
	void aDeletedCustomModuleLeavesNothing() throws IOException {
		Files.copy(REFERENCES.resolve("1.4.json"), CONFIG);
		FlexHudConfig.load();

		CustomModuleRegistry.unregister(customModule());
		CustomModuleFiles.save();
		FlexHudConfig.save();

		assertFalse(read(CONFIG).has("custom_module-my_cpu"));
		assertEquals(List.of(), customModuleFiles());
	}

	@Test
	void aCustomModuleThatCannotBeReadIsLeftInPlace() throws IOException {
		CustomModuleRegistry.unregister(customModule());
		// no name, and a second module with the same name
		Files.writeString(CUSTOM_MODULES.resolve("nameless.json"), "{\"text\": \"a\"}");
		Files.copy(REFERENCES.resolve("custom_modules").resolve(CUSTOM_MODULE), CUSTOM_MODULES.resolve("z_copy.json"));

		CustomModuleFiles.load();
		CustomModuleFiles.save();

		assertEquals(1, Modules.getCustomModules().size());
		assertEquals(List.of(CUSTOM_MODULE, "nameless.json", "z_copy.json"), customModuleFiles());
	}

	@Test
	void anInvalidValueIsReplacedByTheDefaultAndTheFileIsCopied() throws IOException {
		String content = "{\"coordinates\": {\"numberOfDigits\": \"many\", \"showY\": false}, \"clock\": 3}";
		Files.writeString(CONFIG, content);
		FlexHudConfig.load();
		FlexHudConfig.save();

		JsonObject coordinates = read(CONFIG).getAsJsonObject("coordinates");
		assertEquals(defaults.getAsJsonObject("coordinates").get("numberOfDigits"), coordinates.get("numberOfDigits"));
		assertFalse(coordinates.get("showY").getAsBoolean());
		assertEquals(defaults.get("clock"), read(CONFIG).get("clock"));
		assertEquals(content, Files.readString(CONFIG.resolveSibling("flex_hud.json.broken")));
	}

	@Test
	void theCrosshairGoesBackToItsDefault() {
		ConfigIntGrid pixels = Modules.getInstance().crosshair.pixels;
		int color = pixels.getIntValue(0, 0);
		pixels.setIntValue(0, 0, 123);
		assertEquals(123, pixels.getIntValue(0, 0));
		assertEquals(color, pixels.getIntDefaultValue(0, 0));

		pixels.setToDefault();

		assertEquals(color, pixels.getIntValue(0, 0));
	}

	@Test
	void aCrosshairOfAnotherSizeIsCompleted() throws IOException {
		Files.writeString(CONFIG, "{\"crosshair\": {\"pixels\": [[5, 6], []]}}");
		FlexHudConfig.load();

		ConfigIntGrid pixels = Modules.getInstance().crosshair.pixels;
		assertEquals(15, pixels.getLength());
		assertEquals(15, pixels.getRowLength(0));
		assertEquals(6, pixels.getIntValue(1, 0));
		assertEquals(pixels.getIntDefaultValue(7, 7), pixels.getIntValue(7, 7));
	}

	@Test
	void theCompassHasTheHeightOfItsSavedOptions() throws IOException {
		Files.writeString(CONFIG, "{\"compass\": {\"iconsSize\": \"LARGE\", \"showDegrees\": true}}");
		FlexHudConfig.load();

		assertEquals(50, Modules.getInstance().compass.getHeight());
	}

	/** They are opaque in the game, and still written as the older versions do. */
	@Test
	void theColorsHaveNoAlphaInTheFile() throws IOException {
		FlexHudConfig.save();

		assertEquals(0xffffff, read(CONFIG).getAsJsonObject("fps").get("color").getAsInt());
		assertEquals(0x313131, read(CONFIG).getAsJsonObject("fps").get("backgroundColor").getAsInt());
	}

	/** Another module is still saved when the name of one cannot be the name of a file. */
	@Test
	void aNameThatCannotBeAFileDoesNotPreventTheOthersFromBeingSaved() throws IOException {
		assertFalse(CustomModuleRegistry.isValidName("cpu/gpu?"));
		CustomModuleRegistry.register(CustomModule.fromText("cpu/gpu?", "a"));
		CustomModuleRegistry.register(CustomModule.fromText("Last", "b"));

		CustomModuleFiles.save();

		assertEquals(List.of("custom_module-last.json", CUSTOM_MODULE), customModuleFiles());
	}

	private static CustomModule customModule() {
		return Modules.getCustomModules().getFirst();
	}

	private static List<String> customModuleFiles() throws IOException {
		try (Stream<Path> files = Files.list(CUSTOM_MODULES)) {
			return files.map(file -> file.getFileName().toString()).sorted().toList();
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
		if (!Files.exists(FakeFlexPlatform.CONFIG_DIRECTORY)) return;
		try (Stream<Path> files = Files.walk(FakeFlexPlatform.CONFIG_DIRECTORY)) {
			for (Path file : files.sorted(Comparator.reverseOrder()).toList()) Files.delete(file);
		}
	}
}
