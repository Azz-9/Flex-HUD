package me.Azz_9.flex_hud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

/**
 * Nothing is null unless it is {@code @Nullable}: this is what {@code @NullMarked} says, but only for the package it is
 * on, not for those inside it. A new package without it fails here. Runs from {@code common}.
 */
class NullMarkedTest {

	private static final List<Path> PROJECTS = List.of(Path.of("src"), Path.of("../jade/src"), Path.of("../fabric/src"), Path.of("../neoforge/src"));

	@Test
	void everyPackageIsNullMarked() throws IOException {
		Set<String> packages = new TreeSet<>();
		Set<String> marked = new TreeSet<>();
		for (Path file : sources()) {
			String source = Files.readString(file);
			String name = source.lines().filter(line -> line.startsWith("package ")).findFirst().orElseThrow();
			packages.add(name);
			if (file.endsWith("package-info.java") && source.contains("@NullMarked")) marked.add(name);
		}

		assertFalse(packages.isEmpty(), "the sources were not found");
		packages.removeAll(marked);
		assertEquals(Set.of(), packages, "without a package-info.java with @NullMarked");
	}

	@Test
	void onlyOneNullableIsUsed() throws IOException {
		Set<String> files = new TreeSet<>();
		for (Path file : sources()) {
			String source = Files.readString(file);
			if (source.contains("org.jetbrains.annotations.Nullable") || source.contains("org.jetbrains.annotations.NotNull")) {
				files.add(file.getFileName().toString());
			}
		}

		assertEquals(Set.of(), files, "with the annotations of JetBrains instead of those of JSpecify");
	}

	/** The sources of the mod on both loaders, without the tests. */
	private static List<Path> sources() {
		Path tests = Path.of("src/test");
		try (Stream<Path> files = PROJECTS.stream().filter(Files::isDirectory).flatMap(NullMarkedTest::walk)) {
			return files.filter(file -> file.toString().endsWith(".java") && !file.startsWith(tests)).toList();
		}
	}

	private static Stream<Path> walk(final Path directory) {
		try {
			return Files.walk(directory);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}
