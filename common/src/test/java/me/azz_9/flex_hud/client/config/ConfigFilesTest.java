package me.azz_9.flex_hud.client.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.gson.JsonObject;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ConfigFilesTest {

	@TempDir
	private Path directory;

	@Test
	void writtenFileIsReadBack() throws IOException {
		Path file = directory.resolve("new folder").resolve("config.json");
		ConfigFiles.write(file, json("é"));
		ConfigFiles.write(file, json("ü"));

		assertEquals(json("ü"), ConfigFiles.read(file));
		assertEquals(Set.of("config.json"), filesIn(file.getParent()));
	}

	@Test
	void fileIsUntouchedWhenTheNewOneCannotBeWritten() throws IOException {
		Path file = directory.resolve("config.json");
		ConfigFiles.write(file, json("saved"));

		// a folder where the new file is written first
		Files.createDirectories(directory.resolve("config.json.tmp"));
		assertThrows(IOException.class, () -> ConfigFiles.write(file, json("new")));

		assertEquals(json("saved"), ConfigFiles.read(file));
	}

	@Test
	void everyDifferentBrokenFileIsKeptOnce() throws IOException {
		Path file = directory.resolve("config.json");
		Files.writeString(file, "{\"first");
		ConfigFiles.keepCopy(file);
		ConfigFiles.keepCopy(file);
		Files.writeString(file, "{\"second");
		ConfigFiles.keepCopy(file);
		ConfigFiles.keepCopy(file);

		assertEquals(Set.of("config.json", "config.json.broken", "config.json.broken-1"), filesIn(directory));
		assertEquals("{\"first", Files.readString(directory.resolve("config.json.broken")));
		assertEquals("{\"second", Files.readString(directory.resolve("config.json.broken-1")));
	}

	@Test
	void fileThatCannotBeCopiedIsNotReplaced() throws IOException {
		// a folder that is not empty: it can be neither compared nor replaced
		Path file = directory.resolve("config.json");
		Files.writeString(file, "{\"broken");
		Files.createDirectories(directory.resolve("config.json.broken").resolve("folder"));

		ConfigFiles.keepCopy(file);
		assertThrows(IOException.class, () -> ConfigFiles.write(file, json("default")));
		assertThrows(IOException.class, () -> ConfigFiles.delete(file));
		assertEquals("{\"broken", Files.readString(file));

		// and it is once a copy can be made
		Files.delete(directory.resolve("config.json.broken").resolve("folder"));
		Files.delete(directory.resolve("config.json.broken"));
		ConfigFiles.write(file, json("default"));
		assertEquals(json("default"), ConfigFiles.read(file));
		assertEquals("{\"broken", Files.readString(directory.resolve("config.json.broken")));
	}

	private static JsonObject json(String value) {
		JsonObject json = new JsonObject();
		json.addProperty("value", value);
		return json;
	}

	private static Set<String> filesIn(Path directory) throws IOException {
		try (Stream<Path> files = Files.list(directory)) {
			return files.map(file -> file.getFileName().toString()).collect(Collectors.toSet());
		}
	}
}
