package me.azz_9.flex_hud.module.vanilla;

import net.minecraft.util.ARGB;

import java.util.Arrays;
import java.util.List;

import me.azz_9.flex_hud.client.gui.render.QuadBatch;
import me.azz_9.flex_lib.client.FlexColors;
import me.azz_9.flex_lib.config.ConfigCodecs;
import me.azz_9.flex_lib.config.ConfigEntry;
import me.azz_9.flex_lib.config.ConfigGroup;

/** The pixels of a crosshair: {@link #SIZE} rows of as many ARGB colors. */
public final class CrosshairTexture {

	public static final int SIZE = 15;

	/** Those to start from, the first one being that of the game. To copy before changing them. */
	public static final List<int[][]> PRESETS = List.of(
			fromDrawing("""
					....#....
					....#....
					....#....
					....#....
					#########
					....#....
					....#....
					....#....
					....#....
					"""),
			fromDrawing("""
					.........
					....#....
					....#....
					....#....
					.#######.
					....#....
					....#....
					....#....
					.........
					"""),
			fromDrawing("""
					....#....
					....#....
					....#....
					.........
					###.#.###
					.........
					....#....
					....#....
					....#....
					"""),
			fromDrawing("""
					.........
					.........
					.........
					.........
					....#....
					.........
					.........
					.........
					.........
					"""),
			fromDrawing("""
					...###...
					.##...##.
					.#.....#.
					#.......#
					#.......#
					#.......#
					.#.....#.
					.##...##.
					...###...
					"""),
			fromDrawing("""
					...###...
					.##...##.
					.#.....#.
					#.......#
					#...#...#
					#.......#
					.#.....#.
					.##...##.
					...###...
					"""),
			fromDrawing("""
					.........
					.#######.
					.#.....#.
					.#.....#.
					.#.....#.
					.#.....#.
					.#.....#.
					.#######.
					.........
					"""),
			fromDrawing("""
					.........
					.#######.
					.#.....#.
					.#.....#.
					.#..#..#.
					.#.....#.
					.#.....#.
					.#######.
					.........
					"""),
			fromDrawing("""
					....#....
					.##.#.##.
					.#..#..#.
					....#....
					#########
					....#....
					.#..#..#.
					.##.#.##.
					....#....
					"""),
			fromDrawing("""
					....#....
					.##.#.##.
					.#..#..#.
					.........
					###.#.###
					.........
					.#..#..#.
					.##.#.##.
					....#....
					"""),
			fromDrawing("""
					.........
					.#.....#.
					..#...#..
					.........
					.........
					.........
					..#...#..
					.#.....#.
					.........
					"""),
			fromDrawing("""
					.........
					.#.....#.
					..#...#..
					.........
					....#....
					.........
					..#...#..
					.#.....#.
					.........
					"""),
			fromDrawing("""
					.........
					.........
					.........
					.........
					....#....
					...#.#...
					..#...#..
					.#.....#.
					.........
					"""),
			fromDrawing("""
					..##.##..
					.#..#..#.
					#.......#
					#.......#
					#.......#
					.#.....#.
					..#...#..
					...#.#...
					....#....
					""")
	);

	private CrosshairTexture() {
	}

	/** One that always has the right size, whatever is in the file. */
	static ConfigEntry<int[][]> entry(ConfigGroup group, String key) {
		return group.builder(key, ConfigCodecs.INT_GRID, PRESETS.getFirst())
				.equality(Arrays::deepEquals)
				.copier(CrosshairTexture::copyOf)
				.sanitizer(CrosshairTexture::withRightSize)
				.build();
	}

	public static int[][] empty() {
		return new int[SIZE][SIZE];
	}

	public static int[][] copyOf(int[][] texture) {
		// without a stream: the config gives a copy each time it is read, which is at each frame
		int[][] copy = new int[texture.length][];
		for (int y = 0; y < texture.length; y++) copy[y] = texture[y].clone();
		return copy;
	}

	/** Without the pixels that are out of a crosshair, and with those of the first preset for the missing ones. */
	private static int[][] withRightSize(int[][] texture) {
		int[][] result = copyOf(PRESETS.getFirst());
		for (int y = 0; y < Math.min(texture.length, SIZE); y++) {
			System.arraycopy(texture[y], 0, result[y], 0, Math.min(texture[y].length, SIZE));
		}
		return result;
	}

	/** @param drawing the white pixels as {@code #}, without what is empty around them, which has the same width everywhere */
	private static int[][] fromDrawing(String drawing) {
		int[][] texture = empty();
		List<String> rows = drawing.lines().toList();
		int margin = (SIZE - rows.size()) / 2;
		for (int y = 0; y < rows.size(); y++) {
			for (int x = 0; x < rows.size(); x++) {
				if (rows.get(y).charAt(x) == '#') texture[margin + y][margin + x] = FlexColors.WHITE;
			}
		}
		return texture;
	}

	/** Adds the pixels to {@code shapes}, as squares of {@code pixelSize}. */
	public static void draw(QuadBatch shapes, int[][] texture, int left, int top, int pixelSize, float opacity) {
		for (int y = 0; y < SIZE; y++) {
			for (int x = 0; x < SIZE; x++) {
				if (ARGB.alpha(texture[y][x]) == 0) continue;
				int color = ARGB.multiplyAlpha(texture[y][x], opacity);
				int pixelLeft = left + x * pixelSize;
				int pixelTop = top + y * pixelSize;
				shapes.rect(pixelLeft, pixelTop, pixelLeft + pixelSize, pixelTop + pixelSize, color, false, 0, 0);
			}
		}
	}
}
