package me.azz_9.flex_hud.client.profiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_hud.client.config.GlobalConfig;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.client.modules.customModules.CustomModule;
import me.azz_9.flex_hud.client.modules.customModules.CustomModuleFiles;
import me.azz_9.flex_hud.client.modules.customModules.CustomModuleRegistry;
import me.azz_9.flex_hud.module.hud.text.Fps;
import me.azz_9.flex_hud.testing.FakeFlexPlatform;
import me.azz_9.flex_hud.testing.FakeMinecraft;
import me.azz_9.flex_lib.config.ConfigEntry;

class ProfilesTest {

	private static final Path DIRECTORY = FakeFlexPlatform.CONFIG_DIRECTORY.resolve("flex_hud").resolve("profiles");

	@BeforeEach
	void startTheGame() throws IOException {
		FakeMinecraft.install(640, 360);
		Modules.getInstance(false);
		ProfileFolders.deleteAll(FakeFlexPlatform.CONFIG_DIRECTORY);
		start();
	}

	/** The modules are the same for all the tests. */
	@AfterEach
	void restoreTheDefaultValues() throws IOException {
		unregisterCustomModules();
		FlexHudConfig.FILE.allEntries().forEach(ConfigEntry::resetToDefault);
		ProfileFolders.deleteAll(FakeFlexPlatform.CONFIG_DIRECTORY);
		Profiles.load();
		ProfileFolders.deleteAll(FakeFlexPlatform.CONFIG_DIRECTORY);
	}

	private static void start() {
		unregisterCustomModules();
		Profiles.load();
		CustomModuleFiles.load(Profiles.active().customModulesDirectory());
	}

	private static void unregisterCustomModules() {
		List.copyOf(Modules.getCustomModules()).forEach(CustomModuleRegistry::unregister);
	}

	private static Fps fps() {
		return Modules.getInstance().fps;
	}

	private static void makeModule(String name, String text, float scale) {
		CustomModule module = CustomModule.fromText(name, text);
		CustomModuleRegistry.register(module);
		module.box().setScale(scale);
	}

	private static List<String> names() {
		return Profiles.all().stream().map(Profile::name).toList();
	}

	private static List<String> texts() {
		return Modules.getCustomModules().stream().map(CustomModule::getText).toList();
	}

	@Test
	void theFirstStartMakesOneProfile() {
		assertEquals(List.of("Default"), names());
		assertEquals("default", Profiles.active().id());
		assertTrue(Files.exists(DIRECTORY.resolve("default").resolve("flex_hud.json")));
	}

	@Test
	void eachProfileHasItsOptionsAndItsCustomModules() throws IOException {
		Profile first = Profiles.active();
		fps().box().setScale(2);
		makeModule("Same", "one", 1.5f);
		makeModule("Other", "only here", 1);

		Profile second = Profiles.create("PvP");
		assertEquals(first, Profiles.active());
		Profiles.activate(second);
		// those of a new profile, not of the previous one
		assertEquals(1, fps().box().getScale());
		assertEquals(List.of(), texts());
		fps().box().setScale(3);
		makeModule("Same", "two", 2.5f);

		Profiles.activate(first);
		assertEquals(2, fps().box().getScale());
		assertEquals(List.of("only here", "one"), texts());
		assertEquals(1.5f, Modules.getCustomModules().getLast().box().getScale());

		Profiles.activate(second);
		assertEquals(3, fps().box().getScale());
		assertEquals(List.of("two"), texts());
		assertEquals(2.5f, Modules.getCustomModules().getFirst().box().getScale());
	}

	@Test
	void theActiveProfileIsTheSameAtTheNextStart() throws IOException {
		Profiles.activate(Profiles.create("PvP"));
		fps().box().setScale(3);
		makeModule("Mine", "text", 2);
		CustomModuleFiles.save();
		FlexHudConfig.save();

		start();

		assertEquals("PvP", Profiles.active().name());
		assertEquals(3, fps().box().getScale());
		assertEquals(List.of("text"), texts());
		assertEquals(2, Modules.getCustomModules().getFirst().box().getScale());
	}

	/** Neither turns the mod off. */
	@Test
	void someOptionsAreTheSameForAllTheProfiles() throws IOException {
		GlobalConfig.NUMBER_OF_COLUMNS.setValue(4);
		Profiles.activate(Profiles.create("PvP"));
		assertEquals(4, Modules.getInstance().numberOfColumns.value());
		GlobalConfig.NUMBER_OF_COLUMNS.resetToDefault();
	}

	@Test
	void aCopyHasWhatIsNotSavedYetAndChangesAlone() throws IOException {
		Profile original = Profiles.active();
		fps().box().setScale(2);
		makeModule("Mine", "text", 2);

		Profile copy = Profiles.duplicate(original, "Copy");
		assertEquals(original, Profiles.active());
		Profiles.activate(copy);
		assertEquals(2, fps().box().getScale());
		assertEquals(List.of("text"), texts());
		assertEquals(2, Modules.getCustomModules().getFirst().box().getScale());

		fps().box().setScale(3);
		CustomModuleRegistry.unregister(Modules.getCustomModules().getFirst());
		Profiles.activate(original);
		assertEquals(2, fps().box().getScale());
		assertEquals(List.of("text"), texts());
	}

	@Test
	void aProfileNeverUsedCanBeCopied() throws IOException {
		Profiles.activate(Profiles.duplicate(Profiles.create("New"), "Copy"));

		assertEquals(1, fps().box().getScale());
		assertEquals(List.of("Copy", "Default", "New"), names());
	}

	@Test
	void anotherProfileTakesThePlaceOfTheActiveOneWhenItIsDeleted() throws IOException {
		Profile first = Profiles.active();
		Profile second = Profiles.create("PvP");
		Profiles.activate(second);

		Profiles.delete(second);

		assertEquals(first, Profiles.active());
		assertEquals(List.of("Default"), names());
		assertFalse(Files.exists(DIRECTORY.resolve("pvp")));
		assertThrows(IllegalStateException.class, () -> Profiles.delete(first));
		start();
		assertEquals(List.of("Default"), names());
	}

	@Test
	void aRenamedProfileKeepsItsFolder() throws IOException {
		Profiles.rename(Profiles.active(), " Élevage ");
		start();

		assertEquals(List.of("Élevage"), names());
		assertEquals("default", Profiles.active().id());
		assertTrue(Profiles.isNameTaken("élevage", null));
		assertFalse(Profiles.isNameTaken("élevage", Profiles.active()));
	}

	@Test
	void anyNameGivesAFolder() throws IOException {
		assertEquals("elevage_de_poules", Profiles.toId("Élevage de poules"));
		assertEquals("profile", Profiles.toId("con"));
		assertEquals("profile", Profiles.toId("../.."));
		assertEquals("profile", Profiles.toId("建築"));

		assertEquals("profile", Profiles.create("建築").id());
		assertEquals("profile-2", Profiles.create("戦闘").id());
		start();
		assertEquals(List.of("Default", "建築", "戦闘"), names());
	}

	/** One that the player copied, or that they got from someone else. */
	@Test
	void aFolderIsAProfile() throws IOException {
		Path folder = Files.createDirectories(DIRECTORY.resolve("From a friend"));
		Files.copy(Profiles.active().configFile(), folder.resolve("flex_hud.json"));
		Files.createDirectories(DIRECTORY.resolve("half.tmp"));
		Files.createDirectories(DIRECTORY.resolve("old.deleted"));

		start();

		assertEquals(List.of("Default", "From a friend"), names());
		assertFalse(Files.exists(DIRECTORY.resolve("half.tmp")));
		assertFalse(Files.exists(DIRECTORY.resolve("old.deleted")));
	}

	@Test
	void anActiveProfileThatIsGoneIsReplaced() throws IOException {
		Profiles.activate(Profiles.create("PvP"));
		ProfileFolders.deleteAll(DIRECTORY.resolve("pvp"));

		start();
		assertEquals("Default", Profiles.active().name());

		ProfileFolders.deleteAll(DIRECTORY.resolve("default"));
		start();
		assertEquals(List.of("Default"), names());
	}

	@Test
	void nothingChangesWhenTheOtherProfileCannotBeRead() throws IOException {
		Profile first = Profiles.active();
		fps().box().setScale(2);
		makeModule("Mine", "text", 2);
		Profile second = Profiles.create("PvP");
		// a folder cannot be read as a file
		Files.createDirectories(second.configFile());

		assertThrows(IOException.class, () -> Profiles.activate(second));

		assertEquals(first, Profiles.active());
		assertEquals(first.configFile(), FlexHudConfig.FILE.file());
		assertEquals(2, fps().box().getScale());
		assertEquals(List.of("text"), texts());
		assertEquals(2, Modules.getCustomModules().getFirst().box().getScale());
	}

	@Test
	void nothingChangesWhenTheActiveProfileCannotBeSaved() throws IOException {
		Profile first = Profiles.active();
		Profile second = Profiles.create("PvP");
		fps().box().setScale(2);
		Files.delete(first.configFile());
		Files.createDirectories(first.configFile().resolve("not empty"));

		assertThrows(IOException.class, () -> Profiles.activate(second));

		assertEquals(first, Profiles.active());
		assertEquals(2, fps().box().getScale());
	}

	/** Its file is left alone: it may be readable at the next start. */
	@Test
	void aConfigThatCannotBeReadAtTheStartIsNotReplaced() throws IOException {
		Path config = Profiles.active().configFile();
		Files.delete(config);
		Files.createDirectories(config);

		start();
		FlexHudConfig.save();

		assertTrue(Files.isDirectory(config));
		assertEquals("Default", Profiles.active().name());
	}

	@Test
	void theOldFilesAreUsedWhenTheProfilesCannotBeMade() throws IOException {
		fps().box().setScale(2);
		FlexHudConfig.save();
		Path old = Files.copy(Profiles.active().configFile(), DIRECTORY.resolveSibling("flex_hud.json"));
		ProfileFolders.deleteAll(DIRECTORY);
		Path blocked = DIRECTORY.resolveSibling("profiles.tmp");
		Files.createDirectories(blocked);

		try (var held = new RandomAccessFile(blocked.resolve("held").toFile(), "rw")) {
			start();
			// only Windows keeps a file in use from being deleted
			if (Files.exists(DIRECTORY)) return;
			assertFalse(Profiles.areAvailable());
			assertEquals(old, FlexHudConfig.FILE.file());
			assertEquals(2, fps().box().getScale());
		}

		start();
		assertTrue(Profiles.areAvailable());
		assertEquals(2, fps().box().getScale());
		assertEquals(List.of("Default"), names());
	}
}
