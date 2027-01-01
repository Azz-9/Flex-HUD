package me.azz_9.flex_hud.screen.crosshair;

import me.azz_9.flex_hud.client.gui.undoManager.Action;
import me.azz_9.flex_hud.module.vanilla.CrosshairTexture;
import me.azz_9.flex_lib.client.config.ConfigOption;
import me.azz_9.flex_lib.config.ConfigEntry;

/** A {@link CrosshairTexture} that the player draws in a {@link CrosshairEditorScreen}. */
public final class CrosshairOption extends ConfigOption<int[][]> {

	private CrosshairOption(Builder builder) {
		super(builder);
	}

	public static Builder builder(ConfigEntry<int[][]> entry) {
		return new Builder(entry);
	}

	public static final class Builder extends ConfigOption.Builder<int[][], CrosshairOption, Builder> {

		private Builder(ConfigEntry<int[][]> entry) {
			super(entry);
			control(CrosshairControl::new);
		}

		@Override
		public CrosshairOption build() {
			return new CrosshairOption(this);
		}
	}

	/** A change of the texture, that the player can undo. */
	record Change(CrosshairOption option, int[][] before, int[][] after) implements Action {

		@Override
		public void redo() {
			option.setWorkingValue(after);
		}

		@Override
		public void undo() {
			option.setWorkingValue(before);
		}
	}
}
