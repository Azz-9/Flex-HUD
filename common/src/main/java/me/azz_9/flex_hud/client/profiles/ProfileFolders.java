package me.azz_9.flex_hud.client.profiles;

import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.nio.file.FileSystemException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.List;
import java.util.stream.Stream;

import me.azz_9.flex_hud.FlexHudLogger;

/**
 * What is done to the folders of the profiles. One that is being made, or deleted, has another name meanwhile: after a
 * crash, no profile is there by half.
 */
final class ProfileFolders {

	static final String UNFINISHED = ".tmp";
	private static final String DELETED = ".deleted";
	/** The waits between the tries, in milliseconds. */
	private static final int[] DELAYS = {10, 20, 40, 80, 160};

	private ProfileFolders() {
	}

	/** Those of the profiles that are in {@code parent}. */
	static List<Path> list(Path parent) throws IOException {
		if (!Files.isDirectory(parent)) return List.of();
		try (Stream<Path> files = Files.list(parent)) {
			return files.filter(Files::isDirectory)
				.filter(folder -> !folder.getFileName().toString().startsWith(".") && !isLeftover(folder))
				.toList();
		}
	}

	private static boolean isLeftover(Path folder) {
		String name = folder.getFileName().toString();
		return name.endsWith(UNFINISHED) || name.endsWith(DELETED);
	}

	/** Removes what a crash, or a file in use, left behind. */
	static void deleteLeftovers(Path parent) {
		if (!Files.isDirectory(parent)) return;
		try (Stream<Path> files = Files.list(parent)) {
			for (Path folder : files.filter(Files::isDirectory).filter(ProfileFolders::isLeftover).toList()) tryDeleteAll(folder);
		} catch (IOException e) {
			FlexHudLogger.warn("Failed to clean {}: {}", parent, e.toString());
		}
	}

	/** Once it returns, the profile is gone, even if some of its files are still there until the next start. */
	static void delete(Path folder) throws IOException {
		if (!Files.exists(folder)) return;
		Path deleted = folder.resolveSibling(folder.getFileName() + DELETED);
		for (int i = 2; Files.exists(deleted); i++) deleted = folder.resolveSibling(folder.getFileName() + "." + i + DELETED);
		move(folder, deleted);
		tryDeleteAll(deleted);
	}

	private static void tryDeleteAll(Path folder) {
		try {
			deleteAll(folder);
		} catch (IOException e) {
			FlexHudLogger.warn("Failed to delete {}, it will be at the next start: {}", folder, e.toString());
		}
	}

	static void deleteAll(Path folder) throws IOException {
		if (!Files.exists(folder)) return;
		// it does not follow the links
		Files.walkFileTree(folder, new SimpleFileVisitor<>() {
			@Override
			public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) throws IOException {
				Files.delete(file);
				return FileVisitResult.CONTINUE;
			}

			@Override
			public FileVisitResult postVisitDirectory(Path directory, @Nullable IOException e) throws IOException {
				if (e != null) throw e;
				Files.delete(directory);
				return FileVisitResult.CONTINUE;
			}
		});
	}

	/** Copies the custom modules of a folder to another one. */
	static void copyCustomModules(Path from, Path to) throws IOException {
		if (!Files.isDirectory(from)) return;
		Files.createDirectories(to);
		try (Stream<Path> files = Files.list(from)) {
			for (Path file : files.filter(Files::isRegularFile).filter(file -> file.toString().endsWith(".json")).toList()) {
				Files.copy(file, to.resolve(file.getFileName()), StandardCopyOption.REPLACE_EXISTING);
			}
		}
	}

	/** Tries again for a moment: on Windows, a folder cannot be moved while an antivirus reads one of its new files. */
	static void move(Path from, Path to) throws IOException {
		for (int delay : DELAYS) {
			try {
				Files.move(from, to);
				return;
			} catch (NoSuchFileException e) {
				throw e;
			} catch (FileSystemException e) {
				try {
					Thread.sleep(delay);
				} catch (InterruptedException interrupted) {
					Thread.currentThread().interrupt();
					throw e;
				}
			}
		}
		Files.move(from, to);
	}
}
