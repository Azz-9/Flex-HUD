package me.azz_9.flex_hud.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.Reader;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.AccessDeniedException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.HashSet;
import java.util.Set;

import me.azz_9.flex_hud.FlexHudLogger;

/**
 * Reads and writes the config files without losing what the player saved: a crash never leaves a truncated file, and a
 * file that could not be read is copied before it is replaced.
 */
public final class ConfigFiles {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	/** On Windows an antivirus may hold a file for a few milliseconds: the waits before trying again, in milliseconds. */
	private static final int[] RETRY_DELAYS = {10, 20, 40, 80, 160};

	/** The files that could be neither read nor copied. They must not be replaced. */
	private static final Set<Path> NOT_COPIED = new HashSet<>();

	private ConfigFiles() {
	}

	public static JsonObject read(Path file) throws IOException {
		try (Reader reader = Files.newBufferedReader(file)) {
			return JsonParser.parseReader(reader).getAsJsonObject();
		}
	}

	/** Writes {@code json} next to {@code file}, then puts it in its place: the file is either the old one or the new one. */
	public static void write(Path file, JsonObject json) throws IOException {
		ByteBuffer content = ByteBuffer.wrap(GSON.toJson(json).getBytes(StandardCharsets.UTF_8));

		checkReplaceable(file);
		Files.createDirectories(file.toAbsolutePath().getParent());

		Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
		try (FileChannel channel = FileChannel.open(
				temporary, StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING
		)) {
			while (content.hasRemaining()) channel.write(content);
			// on the disk before the move, or a power cut could leave an empty file
			channel.force(true);
		}
		replace(temporary, file);
	}

	/** Deletes {@code file}, unless it is one that could be neither read nor copied. */
	public static void delete(Path file) throws IOException {
		checkReplaceable(file);
		Files.deleteIfExists(file);
	}

	/** Copies a file that could not be read, entirely or in part, to a {@code .broken} file that the player can repair. */
	public static void keepCopy(Path file) {
		try {
			Path copy = file.resolveSibling(file.getFileName() + ".broken");
			for (int i = 1; Files.exists(copy); i++) {
				// the config may be loaded several times
				if (Files.mismatch(file, copy) == -1) {
					NOT_COPIED.remove(file);
					return;
				}
				copy = file.resolveSibling(file.getFileName() + ".broken-" + i);
			}
			Files.copy(file, copy);
			NOT_COPIED.remove(file);
			FlexHudLogger.warn("{} could not be read entirely, a copy was saved to {}", file.getFileName(), copy.getFileName());
		} catch (IOException e) {
			NOT_COPIED.add(file);
			FlexHudLogger.error("{} could be neither read nor copied, it will not be replaced: {}", file.getFileName(), e.toString());
		}
	}

	private static void checkReplaceable(Path file) throws IOException {
		if (!NOT_COPIED.contains(file)) return;

		if (Files.exists(file)) keepCopy(file);
		else NOT_COPIED.remove(file);

		if (NOT_COPIED.contains(file)) throw new IOException(file.getFileName() + " could not be read, and there is no copy of it");
	}

	private static void replace(Path from, Path to) throws IOException {
		for (int delay : RETRY_DELAYS) {
			try {
				move(from, to);
				return;
			} catch (AccessDeniedException e) {
				try {
					Thread.sleep(delay);
				} catch (InterruptedException interrupted) {
					Thread.currentThread().interrupt();
					throw e;
				}
			}
		}
		move(from, to);
	}

	private static void move(Path from, Path to) throws IOException {
		try {
			Files.move(from, to, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
		} catch (AtomicMoveNotSupportedException e) {
			Files.move(from, to, StandardCopyOption.REPLACE_EXISTING);
		}
	}
}
