package me.azz_9.flex_hud.client.profiles;

import static me.azz_9.flex_hud.Constants.MOD_ID;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import me.azz_9.flex_lib.config.ConfigEntry;
import me.azz_9.flex_lib.config.ModConfig;

/** A folder with a config and custom modules. Its id, the name of the folder, never changes: the player renames what they see. */
public final class Profile {

	static final String PROFILE_FILE = "profile.json";
	static final String CONFIG_FILE = MOD_ID + ".json";
	static final String CUSTOM_MODULES = "custom_modules";

	private final Path directory;
	private final Path configFile;
	private final ModConfig file;
	private final ConfigEntry<String> name;

	private Profile(Path directory, Path configFile) {
		this.directory = directory;
		this.configFile = configFile;
		file = ModConfig.at(MOD_ID, directory.resolve(PROFILE_FILE));
		name = file.stringEntry("name", id());
	}

	/** The one of this folder, that may not exist yet. Without a file that names it, it has the name of the folder. */
	static Profile in(Path directory) {
		Profile profile = new Profile(directory, directory.resolve(CONFIG_FILE));
		// it would be created
		if (Files.exists(profile.file.file())) profile.file.tryLoad();
		return profile;
	}

	/** What the versions without profiles used, where they left it. */
	static Profile ofOldVersions(Path directory, Path configFile) {
		return new Profile(directory, configFile);
	}

	public String id() {
		return directory.getFileName().toString();
	}

	public String name() {
		return name.value().isBlank() ? id() : name.value();
	}

	void rename(String newName) throws IOException {
		String oldName = name.value();
		name.setValue(newName);
		try {
			file.save();
		} catch (IOException e) {
			name.setValue(oldName);
			throw e;
		}
	}

	Path directory() {
		return directory;
	}

	public Path configFile() {
		return configFile;
	}

	public Path customModulesDirectory() {
		return directory.resolve(CUSTOM_MODULES);
	}
}
