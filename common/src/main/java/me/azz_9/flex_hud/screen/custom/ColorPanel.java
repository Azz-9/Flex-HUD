package me.azz_9.flex_hud.screen.custom;

import com.demonwav.mcdev.annotations.Translatable;

import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

import me.azz_9.flex_hud.client.gui.Colors;
import me.azz_9.flex_hud.screen.custom.ContentModel.ChromaColorLayer;
import me.azz_9.flex_hud.screen.custom.ContentModel.ColorLayer;
import me.azz_9.flex_hud.screen.custom.ContentModel.ColorSummary;
import me.azz_9.flex_hud.screen.custom.ContentModel.GradientColorLayer;
import me.azz_9.flex_hud.screen.custom.ContentModel.StaticColorLayer;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.input.FlexColorPicker;
import me.azz_9.flex_lib.client.event.input.InputEvent;
import me.azz_9.flex_lib.client.style.Sides;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Dimension;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.Position;

/** The color of the selection, or the two colors of its gradient. */
final class ColorPanel extends Div {

	private static final int DEFAULT_START = 0xffffff;
	private static final int DEFAULT_END = 0x55ffff;
	private static final int RGB = 0xffffff;
	private static final int PICKER_WIDTH = 119;
	private static final int SWATCH_HEIGHT = 2;
	private static final int ACTIVE_COLOR = 0xff404651;

	private final Consumer<List<ColorLayer>> onChange;
	private @Nullable FlexColorPicker picker;

	private ColorPanel(Consumer<List<ColorLayer>> onChange) {
		this.onChange = onChange;
		EditorTheme.applyPanel(this);
	}

	/** @param onDone called when there is nothing left to choose */
	static ColorPanel color(ColorSummary current, Consumer<List<ColorLayer>> onChange, Runnable onDone) {
		ColorPanel panel = new ColorPanel(onChange);
		panel.add(buttonRow(
				panel.createNoColorButton(onDone),
				new EditorButton("flex_hud.create_module_screen.editor.chroma", () -> {
					onChange.accept(List.of(ChromaColorLayer.INSTANCE));
					onDone.run();
				})
		));
		panel.showPicker(primary(current), color -> onChange.accept(List.of(new StaticColorLayer(color))));
		return panel;
	}

	/** The selection has the gradient at once. */
	static ColorPanel gradient(ColorSummary current, Consumer<List<ColorLayer>> onChange, Runnable onDone) {
		ColorPanel panel = new ColorPanel(onChange);
		Integer end = current.secondaryColor();
		new Gradient(panel, primary(current), end == null ? DEFAULT_END : end, onDone);
		return panel;
	}

	private static int primary(ColorSummary summary) {
		Integer color = summary.primaryColor();
		return color == null ? DEFAULT_START : color;
	}

	/** Its buttons take the whole width of the panel. */
	private static Div buttonRow(EditorButton... buttons) {
		for (EditorButton button : buttons) button.declaredStyle().set(StyleProperties.FLEX_GROW, 1f);
		return EditorTheme.row(buttons);
	}

	private EditorButton createNoColorButton(Runnable onDone) {
		return new EditorButton("flex_hud.create_module_screen.editor.no_color", () -> {
			onChange.accept(List.of());
			onDone.run();
		});
	}

	private void showPicker(int color, IntConsumer onPick) {
		if (picker != null) remove(picker);
		FlexColorPicker newPicker = new FlexColorPicker(Colors.BLACK | color, false);
		// as wide as the buttons above it, when they need more than it does
		newPicker.declaredStyle()
				.set(StyleProperties.PADDING, Sides.of(Length.zero()))
				.set(StyleProperties.WIDTH, Dimension.auto())
				.set(StyleProperties.MIN_WIDTH, Length.px(PICKER_WIDTH));
		newPicker.events().addEventListener(InputEvent.class, event -> onPick.accept(newPicker.color() & RGB));
		picker = add(newPicker);
	}

	/** The two ends of a gradient, one of which is being changed. */
	private static final class Gradient {
		private final ColorPanel panel;
		private final End start;
		private final End end;

		private Gradient(ColorPanel panel, int startColor, int endColor, Runnable onDone) {
			this.panel = panel;
			start = new End("flex_hud.create_module_screen.editor.gradient_start", startColor);
			end = new End("flex_hud.create_module_screen.editor.gradient_end", endColor);
			panel.add(buttonRow(start.button, end.button, panel.createNoColorButton(onDone)));
			apply();
			edit(start);
		}

		private void apply() {
			panel.onChange.accept(List.of(new GradientColorLayer(start.color, end.color)));
		}

		private void edit(End edited) {
			start.button.setColor(edited == start ? ACTIVE_COLOR : EditorButton.COLOR);
			end.button.setColor(edited == end ? ACTIVE_COLOR : EditorButton.COLOR);
			panel.showPicker(edited.color, color -> {
				edited.setColor(color);
				apply();
			});
		}

		private final class End {
			private final EditorButton button;
			private final Div swatch = new Div();
			private int color;

			private End(@Translatable String label, int color) {
				button = new EditorButton(label, () -> edit(this));
				swatch.declaredStyle()
						.set(StyleProperties.POSITION, Position.ABSOLUTE)
						.set(StyleProperties.LEFT, Length.px(1))
						.set(StyleProperties.RIGHT, Length.px(1))
						.set(StyleProperties.BOTTOM, Length.px(1))
						.set(StyleProperties.HEIGHT, Length.px(SWATCH_HEIGHT));
				button.declaredStyle().set(StyleProperties.POSITION, Position.RELATIVE);
				button.add(swatch);
				setColor(color);
			}

			private void setColor(int color) {
				this.color = color;
				swatch.declaredStyle().set(StyleProperties.BACKGROUND_COLOR, Colors.BLACK | color);
			}
		}
	}
}
