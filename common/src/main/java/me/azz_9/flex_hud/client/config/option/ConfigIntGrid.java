package me.azz_9.flex_hud.client.config.option;

import org.jspecify.annotations.Nullable;

import java.util.Arrays;

import me.azz_9.flex_lib.config.ConfigCodecs;
import me.azz_9.flex_lib.config.ConfigEntry;
import me.azz_9.flex_lib.config.ConfigGroup;

/** A grid of integers that always has the size of its default value. The arrays given and returned are copies. */
public class ConfigIntGrid extends AbstractConfigObject<int[][]> {

	public ConfigIntGrid(final int[][] defaultValue, @Nullable final String configTextTranslationKey) {
		super(copyOf(defaultValue), configTextTranslationKey);
	}

	@Override
	protected ConfigEntry<int[][]> createEntry(final ConfigGroup group, final String key, final int[][] defaultValue) {
		return group.builder(key, ConfigCodecs.INT_GRID, defaultValue)
				.equality(Arrays::deepEquals)
				.copier(ConfigIntGrid::copyOf)
				.sanitizer(grid -> withSizeOf(defaultValue, grid))
				.build();
	}

	/** {@code grid} without the cells that {@code model} does not have, and with those of {@code model} for the missing ones. */
	private static int[][] withSizeOf(final int[][] model, final int[][] grid) {
		int[][] result = copyOf(model);
		for (int y = 0; y < Math.min(grid.length, result.length); y++) {
			System.arraycopy(grid[y], 0, result[y], 0, Math.min(grid[y].length, result[y].length));
		}
		return result;
	}

	private static int[][] copyOf(final int[][] grid) {
		return Arrays.stream(grid).map(int[]::clone).toArray(int[][]::new);
	}

	@Override
	protected boolean sameValue(final int[][] a, final int[][] b) {
		return Arrays.deepEquals(a, b);
	}

	@Override
	public int[][] getValue() {
		return copyOf(super.getValue());
	}

	@Override
	public int[][] getDefaultValue() {
		return copyOf(super.getDefaultValue());
	}

	public int getLength() {
		return super.getValue().length;
	}

	public int getRowLength(int index) {
		return super.getValue()[index].length;
	}

	public int getIntValue(int x, int y) {
		return super.getValue()[y][x];
	}

	public void setIntValue(int x, int y, int value) {
		int[][] grid = getValue();
		grid[y][x] = value;
		setValue(grid);
	}

	public int getIntDefaultValue(int x, int y) {
		return super.getDefaultValue()[y][x];
	}
}
