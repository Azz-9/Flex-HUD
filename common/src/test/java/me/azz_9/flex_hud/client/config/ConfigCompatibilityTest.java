package me.azz_9.flex_hud.client.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.client.modules.customModules.CustomModule;
import me.azz_9.flex_hud.client.modules.customModules.CustomModuleFiles;
import me.azz_9.flex_hud.client.modules.customModules.CustomModuleRegistry;
import me.azz_9.flex_hud.client.profiles.Profile;
import me.azz_9.flex_hud.client.profiles.Profiles;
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
	private static final Path MOD_DIRECTORY = FakeFlexPlatform.CONFIG_DIRECTORY.resolve("flex_hud");
	/** Where the versions without profiles had it. */
	private static final Path OLD_CONFIG = MOD_DIRECTORY.resolve("flex_hud.json");
	private static final Path OLDEST_CONFIG = FakeFlexPlatform.CONFIG_DIRECTORY.resolve("flex_hud.json");
	private static final Path GLOBAL_CONFIG = MOD_DIRECTORY.resolve("global.json");
	private static final Path CONFIG = MOD_DIRECTORY.resolve("profiles").resolve("default").resolve("flex_hud.json");
	private static final String CUSTOM_MODULE = "custom_module-my_cpu.json";
	private static final Path CUSTOM_MODULES = CONFIG.resolveSibling("custom_modules");
	private static final Path OLD_CUSTOM_MODULES = OLD_CONFIG.resolveSibling("custom_modules");

	private static JsonObject defaults;

	@BeforeAll
	static void readTheDefaultValues() throws IOException {
		FakeMinecraft.install(640, 360);
		Modules.getInstance(false);

		deleteConfigDirectory();
		Profiles.load();
		defaults = read(CONFIG);
	}

	@BeforeEach
	void emptyTheConfigDirectory() throws IOException {
		deleteConfigDirectory();
		Files.createDirectories(OLD_CUSTOM_MODULES);
		Files.copy(REFERENCES.resolve("custom_modules").resolve(CUSTOM_MODULE), OLD_CUSTOM_MODULES.resolve(CUSTOM_MODULE));
	}

	/** In the order of the game. */
	private static void start() {
		Profiles.load();
		CustomModuleFiles.load(CUSTOM_MODULES);
	}

	private static void startWith(String reference) throws IOException {
		Files.copy(REFERENCES.resolve(reference), OLD_CONFIG);
		start();
	}

	/** The modules are the same for all the tests. */
	@AfterEach
	void restoreTheDefaultValues() throws IOException {
		for (CustomModule module : List.copyOf(Modules.getCustomModules())) CustomModuleRegistry.unregister(module);
		FlexHudConfig.FILE.allEntries().forEach(ConfigEntry::resetToDefault);
		GlobalConfig.ENABLED.resetToDefault();
		GlobalConfig.NUMBER_OF_COLUMNS.resetToDefault();
		deleteConfigDirectory();
	}

	@Test
	void aConfigOfThe14BecomesTheFirstProfile() throws IOException {
		startWith("1.4.json");
		Files.delete(CONFIG);
		FlexHudConfig.save();

		JsonObject expected = reference("1.4.json");
		JsonObject global = expected.remove("global").getAsJsonObject();
		assertSameValues(expected, read(CONFIG));
		global.addProperty("activeProfile", "default");
		assertSameValues(global, read(GLOBAL_CONFIG));
		assertEquals(List.of("Default"), Profiles.all().stream().map(Profile::name).toList());
	}

	/** For the players who go back to an older version. */
	@Test
	void theFilesOfThe14AreLeftAsTheyWere() throws IOException {
		startWith("1.4.json");
		CustomModuleRegistry.unregister(customModule());
		CustomModuleFiles.save();
		FlexHudConfig.save();

		assertEquals(Files.readString(REFERENCES.resolve("1.4.json")), Files.readString(OLD_CONFIG));
		assertEquals(reference("custom_modules/" + CUSTOM_MODULE), read(OLD_CUSTOM_MODULES.resolve(CUSTOM_MODULE)));
	}

	@Test
	void theFilesOfThe14AreReadOnlyOnce() throws IOException {
		startWith("1.4.json");
		GlobalConfig.ENABLED.setValue(true);
		FlexHudConfig.FILE.allEntries().forEach(ConfigEntry::resetToDefault);
		FlexHudConfig.save();
		CustomModuleRegistry.unregister(customModule());
		CustomModuleFiles.save();

		start();

		assertTrue(GlobalConfig.ENABLED.value());
		assertEquals(defaults.get("fps"), read(CONFIG).get("fps"));
		assertEquals(List.of(), Modules.getCustomModules());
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
		start();
		Files.delete(CUSTOM_MODULES.resolve(CUSTOM_MODULE));
		CustomModuleFiles.save();

		assertEquals(reference("custom_modules/" + CUSTOM_MODULE), read(CUSTOM_MODULES.resolve(CUSTOM_MODULE)));
	}

	@Test
	void theKeyRenamedInThe14KeepsItsValue() throws IOException {
		startWith("1.3.1-renamed-key.json");
		FlexHudConfig.save();

		assertSameValues(reference("1.4.json").getAsJsonObject("coordinates"), read(CONFIG).getAsJsonObject("coordinates"));
	}

	/** The first format of the file, with the translation keys, where it was then. */
	@Test
	void theOldFormatIsConverted() throws IOException {
		Files.copy(REFERENCES.resolve("old-format.json"), OLDEST_CONFIG);
		start();
		FlexHudConfig.save();

		assertTrue(Files.exists(OLDEST_CONFIG));
		JsonObject saved = read(CONFIG);
		assertFalse(saved.has("global"));
		saved.add("global", read(GLOBAL_CONFIG));
		for (Map.Entry<String, JsonElement> module : reference("old-format-expected.json").entrySet()) {
			for (Map.Entry<String, JsonElement> value : module.getValue().getAsJsonObject().entrySet()) {
				String name = module.getKey() + "." + value.getKey();
				assertSameValue(value.getValue(), saved.getAsJsonObject(module.getKey()).get(value.getKey()), name);
			}
		}
	}

	@Test
	void aRenamedCustomModuleKeepsItsOptions() throws IOException {
		startWith("1.4.json");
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
		startWith("1.4.json");

		CustomModuleRegistry.unregister(customModule());
		CustomModuleFiles.save();
		FlexHudConfig.save();

		assertFalse(read(CONFIG).has("custom_module-my_cpu"));
		assertEquals(List.of(), customModuleFiles());
	}

	@Test
	void aCustomModuleThatCannotBeReadIsLeftInPlace() throws IOException {
		// no name, and a second module with the same name
		Files.writeString(OLD_CUSTOM_MODULES.resolve("nameless.json"), "{\"text\": \"a\"}");
		Files.copy(REFERENCES.resolve("custom_modules").resolve(CUSTOM_MODULE), OLD_CUSTOM_MODULES.resolve("z_copy.json"));

		start();
		CustomModuleFiles.save();

		assertEquals(1, Modules.getCustomModules().size());
		assertEquals(List.of(CUSTOM_MODULE, "nameless.json", "z_copy.json"), customModuleFiles());
	}

	@Test
	void anInvalidValueIsReplacedByTheDefaultAndTheFileIsCopied() throws IOException {
		String content = "{\"coordinates\": {\"numberOfDigits\": \"many\", \"showY\": false}, \"clock\": 3}";
		Files.writeString(OLD_CONFIG, content);
		start();
		FlexHudConfig.save();

		JsonObject coordinates = read(CONFIG).getAsJsonObject("coordinates");
		assertEquals(defaults.getAsJsonObject("coordinates").get("numberOfDigits"), coordinates.get("numberOfDigits"));
		assertFalse(coordinates.get("showY").getAsBoolean());
		assertEquals(defaults.get("clock"), read(CONFIG).get("clock"));
		assertEquals(JsonParser.parseString(content), read(CONFIG.resolveSibling("flex_hud.json.broken")));
	}

	/** The arrays that are given and returned are copies. */
	@Test
	void theCrosshairGoesBackToItsDefault() {
		ConfigEntry<int[][]> pixels = crosshairPixels();
		int[][] drawn = pixels.value();
		drawn[0][0] = 123;
		assertEquals(0, pixels.value()[0][0]);

		pixels.setValue(drawn);
		assertEquals(123, pixels.value()[0][0]);
		assertEquals(0, pixels.defaultValue()[0][0]);

		pixels.resetToDefault();

		assertEquals(0, pixels.value()[0][0]);
	}

	@Test
	void aCrosshairOfAnotherSizeIsCompleted() throws IOException {
		Files.writeString(OLD_CONFIG, "{\"crosshair\": {\"pixels\": [[5, 6], []]}}");
		start();

		int[][] pixels = crosshairPixels().value();
		assertEquals(15, pixels.length);
		assertEquals(15, pixels[0].length);
		assertEquals(6, pixels[0][1]);
		assertEquals(0xffffffff, pixels[7][7]);
	}

	@SuppressWarnings("unchecked")
	private static ConfigEntry<int[][]> crosshairPixels() {
		return (ConfigEntry<int[][]>) FlexHudConfig.FILE.group("crosshair").entries().get("pixels");
	}

	/** They are opaque in the game, and still written as the older versions do. */
	@Test
	void theColorsHaveNoAlphaInTheFile() throws IOException {
		start();
		FlexHudConfig.save();

		assertEquals(0xffffff, read(CONFIG).getAsJsonObject("fps").get("color").getAsInt());
		assertEquals(0x313131, read(CONFIG).getAsJsonObject("fps").get("backgroundColor").getAsInt());
	}

	/** Another module is still saved when the name of one cannot be the name of a file. */
	@Test
	void aNameThatCannotBeAFileDoesNotPreventTheOthersFromBeingSaved() throws IOException {
		start();
		assertFalse(CustomModuleRegistry.isValidName("cpu/gpu?"));
		CustomModuleRegistry.register(CustomModule.fromText("cpu/gpu?", "a"));
		CustomModuleRegistry.register(CustomModule.fromText("Last", "b"));

		// another profile can still be used
		assertTrue(CustomModuleFiles.save());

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
