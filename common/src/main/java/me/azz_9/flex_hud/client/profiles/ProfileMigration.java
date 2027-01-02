package me.azz_9.flex_hud.client.profiles;

import static me.azz_9.flex_hud.Constants.MOD_ID;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;

import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.file.Files;
import java.nio.file.Path;

import me.azz_9.flex_hud.client.config.ConfigMigrations;
import me.azz_9.flex_hud.client.config.GlobalConfig;

/** Makes the first profile out of the config of the versions that had none. Its files stay where they are, for who goes back to them. */
final class ProfileMigration {

	private ProfileMigration() {
	}

	/** Creates {@code profiles} with one profile in it. To call when there is no such folder. */
	static void run(Path profiles, String id, String name) throws IOException {
		Path unfinished = profiles.resolveSibling(profiles.getFileName() + ProfileFolders.UNFINISHED);
		ProfileFolders.deleteAll(unfinished);
		Profile profile = Profile.in(unfinished.resolve(id));
		profile.rename(name);

		Profile old = oldProfile();
		if (Files.exists(old.configFile())) copyConfig(old.configFile(), profile.configFile());
		ProfileFolders.copyCustomModules(old.customModulesDirectory(), profile.customModulesDirectory());

		// before the folder is there: after a crash between the two, all of it is done again
		GlobalConfig.ACTIVE_PROFILE.setValue(id);
		GlobalConfig.save();
		ProfileFolders.move(unfinished, profiles);
	}

	static Profile oldProfile() {
		Path directory = GlobalConfig.directory();
		Path file = directory.resolve(Profile.CONFIG_FILE);
		Path olderFile = directory.resolveSibling(MOD_ID + ".json");
		return Profile.ofOldVersions(directory, !Files.exists(file) && Files.exists(olderFile) ? olderFile : file);
	}

	/** Without what the profiles share, that goes to its own config. */
	private static void copyConfig(Path from, Path to) throws IOException {
		JsonObject root = read(from);
		if (root == null) {
			// the config puts it aside when it reads it
			Files.copy(from, to);
			return;
		}
		if (root.remove("global") instanceof JsonObject global) {
			if (global.get("enabled") instanceof JsonPrimitive enabled && enabled.isBoolean()) {
				GlobalConfig.ENABLED.setValue(enabled.getAsBoolean());
			}
			if (global.get("numberOfColumns") instanceof JsonPrimitive columns && columns.isNumber()) {
				GlobalConfig.NUMBER_OF_COLUMNS.setValue(columns.getAsInt());
			}
		}
		Files.writeString(to, new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(root));
	}

	/** In the current format. Null when it is not valid. */
	private static @Nullable JsonObject read(Path file) throws IOException {
		try {
			if (!(JsonParser.parseString(Files.readString(file)) instanceof JsonObject root)) return null;
			JsonObject converted = ConfigMigrations.convertOldFormat(root);
			return converted == null ? root : converted;
		} catch (JsonParseException | CharacterCodingException e) {
			return null;
		}
	}
}
