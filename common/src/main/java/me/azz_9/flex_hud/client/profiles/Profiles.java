package me.azz_9.flex_hud.client.profiles;

import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import me.azz_9.flex_hud.FlexHudLogger;
import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_hud.client.config.GlobalConfig;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.client.modules.customModules.CustomModuleFiles;
import me.azz_9.flex_hud.client.modules.customModules.CustomModuleRegistry;
import me.azz_9.flex_hud.module.other.Sky;

/**
 * The profiles of the player: each has its own options, layout and custom modules. The modules are the same for all of
 * them, and read their options in the files of the active one.
 */
public final class Profiles {

	private static final String DEFAULT_ID = "default";
	private static final String DEFAULT_NAME = "Default";
	/** Windows has no file of that name. */
	private static final Pattern RESERVED = Pattern.compile("con|prn|aux|nul|(com|lpt)\\d");
	private static final Comparator<Profile> ORDER = Comparator.comparing(Profile::name, String.CASE_INSENSITIVE_ORDER).thenComparing(Profile::id);

	private static final Path DIRECTORY = GlobalConfig.directory().resolve("profiles");
	/** What is saved instead of a config that could not be read, and that would be lost. */
	private static final Path UNREAD_CONFIG = GlobalConfig.directory().resolve("unsaved.json");

	private static final List<Profile> PROFILES = new ArrayList<>();
	private static Profile active = Profile.in(DIRECTORY.resolve(DEFAULT_ID));
	private static boolean available = true;

	private Profiles() {
	}

	/** Finds the profiles, and gives every option its value in the active one. The custom modules are read later. */
	public static void load() {
		GlobalConfig.load();
		PROFILES.clear();
		available = true;
		try {
			if (!Files.exists(DIRECTORY)) ProfileMigration.run(DIRECTORY, DEFAULT_ID, DEFAULT_NAME);
		} catch (IOException e) {
			FlexHudLogger.error("Failed to create the profiles, they will be at the next start: {}", e.toString());
			available = false;
		}

		if (available) {
			ProfileFolders.deleteLeftovers(DIRECTORY);
			findProfiles();
			active = PROFILES.stream().filter(profile -> profile.id().equals(GlobalConfig.ACTIVE_PROFILE.value())).findFirst().orElse(PROFILES.getFirst());
			GlobalConfig.ACTIVE_PROFILE.setValue(active.id());
		} else {
			active = ProfileMigration.oldProfile();
			PROFILES.add(active);
		}
		readConfig();
	}

	private static void findProfiles() {
		try {
			ProfileFolders.list(DIRECTORY).forEach(folder -> PROFILES.add(Profile.in(folder)));
		} catch (IOException e) {
			FlexHudLogger.error("Failed to list the profiles: {}", e.toString());
		}
		PROFILES.sort(ORDER);
		if (!PROFILES.isEmpty()) return;

		Profile profile = Profile.in(DIRECTORY.resolve(DEFAULT_ID));
		try {
			profile.rename(DEFAULT_NAME);
		} catch (IOException e) {
			FlexHudLogger.error("Failed to save the default profile: {}", e.toString());
		}
		PROFILES.add(profile);
	}

	private static void readConfig() {
		try {
			FlexHudConfig.FILE.switchTo(active.configFile());
		} catch (IOException e) {
			FlexHudLogger.error("Failed to read the profile {}, it is not saved until the next start: {}", active.id(), e.toString());
			try {
				FlexHudConfig.FILE.switchTo(UNREAD_CONFIG);
			} catch (IOException e2) {
				FlexHudLogger.error("Failed to create {}: {}", UNREAD_CONFIG, e2.toString());
			}
			return;
		}
		try {
			Files.deleteIfExists(UNREAD_CONFIG);
		} catch (IOException e) {
			FlexHudLogger.warn("Failed to delete {}: {}", UNREAD_CONFIG, e.toString());
		}
	}

	/** False when the config of an older version could not be made a profile: it is still used where it is. */
	public static boolean areAvailable() {
		return available;
	}

	/** By name. */
	public static List<Profile> all() {
		return List.copyOf(PROFILES);
	}

	public static Profile active() {
		return active;
	}

	/** @param renamed the profile that gets this name, if it is not a new one */
	public static boolean isNameTaken(String name, @Nullable Profile renamed) {
		return PROFILES.stream().anyMatch(profile -> profile != renamed && profile.name().equalsIgnoreCase(name.strip()));
	}

	// what the player does

	/** A profile whose options have their default values. */
	public static Profile create(String name) throws IOException {
		Path folder = freeFolder(name);
		Profile profile = Profile.in(folder);
		try {
			profile.rename(name.strip());
		} catch (IOException e) {
			ProfileFolders.deleteAll(folder);
			throw e;
		}
		return add(profile);
	}

	public static Profile duplicate(Profile source, String name) throws IOException {
		if (source == active) saveActive();

		Path folder = freeFolder(name);
		Path unfinished = folder.resolveSibling(folder.getFileName() + ProfileFolders.UNFINISHED);
		ProfileFolders.deleteAll(unfinished);
		Profile copy = Profile.in(unfinished);
		copy.rename(name.strip());
		// a new profile has none until it is used
		if (Files.exists(source.configFile())) Files.copy(source.configFile(), copy.configFile());
		ProfileFolders.copyCustomModules(source.customModulesDirectory(), copy.customModulesDirectory());
		ProfileFolders.move(unfinished, folder);
		return add(Profile.in(folder));
	}

	private static Profile add(Profile profile) {
		PROFILES.add(profile);
		PROFILES.sort(ORDER);
		return profile;
	}

	public static void rename(Profile profile, String name) throws IOException {
		profile.rename(name.strip());
		PROFILES.sort(ORDER);
	}

	/** Another profile takes its place when it is the active one. The last one cannot be deleted. */
	public static void delete(Profile profile) throws IOException {
		if (PROFILES.size() == 1) throw new IllegalStateException("The last profile cannot be deleted");
		if (profile == active) activate(PROFILES.get(PROFILES.getFirst() == profile ? 1 : 0));
		ProfileFolders.delete(profile.directory());
		PROFILES.remove(profile);
	}

	/**
	 * Saves the active profile, and gives the modules the options of another one.
	 *
	 * @throws IOException when one of them cannot be saved or read: the active profile is still the same
	 */
	public static void activate(Profile profile) throws IOException {
		if (profile == active) return;
		saveActive();

		// they take their options out of the config: it must still be the one of their profile
		List.copyOf(Modules.getCustomModules()).forEach(CustomModuleRegistry::unregister);
		try {
			FlexHudConfig.FILE.switchTo(profile.configFile());
		} catch (IOException e) {
			// with the options of the custom modules
			FlexHudConfig.FILE.tryLoad();
			CustomModuleFiles.load(active.customModulesDirectory());
			throw e;
		}
		active = profile;
		CustomModuleFiles.load(profile.customModulesDirectory());

		GlobalConfig.ACTIVE_PROFILE.setValue(profile.id());
		GlobalConfig.save();
		Sky.refresh();
	}

	private static void saveActive() throws IOException {
		if (!CustomModuleFiles.save()) throw new IOException("The custom modules of " + active.id() + " could not be saved");
		FlexHudConfig.FILE.save();
	}

	// the folders

	private static Path freeFolder(String name) {
		String id = toId(name);
		Path folder = DIRECTORY.resolve(id);
		for (int i = 2; Files.exists(folder); i++) folder = DIRECTORY.resolve(id + "-" + i);
		return folder;
	}

	/** The name of a folder, on any system: what it cannot have is left out. */
	static String toId(String name) {
		String id = Normalizer.normalize(name, Normalizer.Form.NFD)
			.toLowerCase(Locale.ROOT)
			.strip()
			.replaceAll("\\s+", "_")
			.replaceAll("[^a-z0-9_-]", "");
		return id.isEmpty() || RESERVED.matcher(id).matches() ? "profile" : id;
	}
}
