package me.azz_9.flex_hud.screen;

import static me.azz_9.flex_hud.Constants.MOD_ID;

import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.function.Consumer;

import me.azz_9.flex_hud.client.gui.Colors;
import me.azz_9.flex_lib.client.animation.Ease;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexClickableDiv;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.config.ConfigOption;
import me.azz_9.flex_lib.client.config.gui.AbstractOptionControl;
import me.azz_9.flex_lib.client.config.gui.Clicks;
import me.azz_9.flex_lib.client.config.gui.ConfigTheme;
import me.azz_9.flex_lib.client.config.gui.OptionBinder;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.client.event.mouse.MouseDownEvent;
import me.azz_9.flex_lib.client.style.PseudoState;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.Transition;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.AlignItems;
import me.azz_9.flex_lib.client.style.property.BackgroundImage;
import me.azz_9.flex_lib.client.style.property.BoxShadow;
import me.azz_9.flex_lib.client.style.property.Cursor;
import me.azz_9.flex_lib.client.style.property.Display;
import me.azz_9.flex_lib.client.style.property.Overflow;

/** The look of the options of a module: a label, its control and a button to reset it, on a line as high as a button. */
final class ModuleConfigTheme {

	static final int BUTTON_SIZE = 20;

	private static final int CONTROL_WIDTH = 80;
	private static final int LABEL_PADDING = 6;
	private static final int GAP = 8;
	private static final int LABEL_COLOR_DISABLED = 0xffafafaf;
	private static final int HOVER_COLOR = 0x55c5c5c5;
	private static final long HOVER_DURATION = 300;
	private static final float DISABLED_OPACITY = 0.35f;

	private static final Identifier RESET = sprite("reset/unfocused");
	private static final Identifier RESET_HOVERED = sprite("reset/focused");

	static final ConfigTheme THEME = ConfigTheme.builder(ConfigTheme.vanilla())
			.control(BooleanOption.class, ToggleControl::new)
			.row(ModuleConfigTheme::createRow)
			.build();

	private ModuleConfigTheme() {
	}

	private static Identifier sprite(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, "widget/" + path);
	}

	private static FlexElement createRow(OptionBinder.Binding binding, FlexElement control) {
		ConfigOption<?> option = binding.option();

		Div label = new Div();
		label.addText(option.labelKey());
		label.declaredStyle()
				.set(StyleProperties.FLEX_GROW, 1f)
				.set(StyleProperties.MIN_WIDTH, Length.zero())
				.set(StyleProperties.OVERFLOW_X, Overflow.AUTO_CONTENT_MINECRAFT_SCROLL);

		control.declaredStyle().set(StyleProperties.FLEX_SHRINK, 0f);

		Div main = new Div();
		main.declaredStyle()
				.set(StyleProperties.DISPLAY, Display.FLEX)
				.set(StyleProperties.ALIGN_ITEMS, AlignItems.CENTER)
				.set(StyleProperties.FLEX_GROW, 1f)
				.set(StyleProperties.MIN_WIDTH, Length.zero())
				.set(StyleProperties.COLUMN_GAP, Length.px(GAP))
				.set(StyleProperties.PADDING_LEFT, Length.px(LABEL_PADDING));
		main.addAll(label, control);
		if (control instanceof ToggleButton toggle) {
			extendToRow(toggle, main);
		} else {
			control.declaredStyle().set(StyleProperties.WIDTH, Length.px(CONTROL_WIDTH));
		}

		FlexClickableDiv reset = iconButton(RESET, RESET_HOVERED);
		reset.setTooltip("flex_lib.config.reset_to_default");
		Clicks.onPress(reset, option::resetToDefault);

		Div row = new Div();
		row.declaredStyle()
				.set(StyleProperties.DISPLAY, Display.FLEX)
				.set(StyleProperties.ALIGN_ITEMS, AlignItems.CENTER)
				.set(StyleProperties.FLEX_SHRINK, 0f)
				.set(StyleProperties.COLUMN_GAP, Length.px(GAP));
		row.addAll(main, reset);

		Runnable restyle = () -> {
			label.declaredStyle().set(StyleProperties.MINECRAFT_COLOR, labelColor(option));
			main.setDisabled(!option.isEnabled());
			reset.setDisabled(!option.isEnabled() || !option.isModifiedFromDefault());
		};
		binding.onRefresh(restyle);
		restyle.run();
		return row;
	}

	private static int labelColor(ConfigOption<?> option) {
		if (!option.isEnabled()) return LABEL_COLOR_DISABLED;
		return option.isValid() ? Colors.WHITE : Colors.RED;
	}

	/** The label of a switch can be clicked too, and the two light up together. */
	private static void extendToRow(ToggleButton toggle, Div main) {
		main.events().addEventListener(MouseDownEvent.class, event -> {
			// a press on the switch itself comes here too
			if (event.leftClick() && event.target() != toggle) toggle.activate();
		});
		main.declaredStyle()
				.set(StyleProperties.CURSOR, Cursor.POINTER)
				.transition(new Transition<>(StyleProperties.BACKGROUND_COLOR, HOVER_DURATION, Ease.EASE_OUT_QUAD));
		main.declaredStyle().on(PseudoState.HOVER).set(StyleProperties.BACKGROUND_COLOR, HOVER_COLOR);
		main.declaredStyle().on(PseudoState.DISABLED)
				.set(StyleProperties.CURSOR, Cursor.NOT_ALLOWED)
				.set(StyleProperties.BACKGROUND_COLOR, 0);
	}

	private static FlexClickableDiv iconButton(Identifier sprite, Identifier hoveredSprite) {
		FlexClickableDiv button = new FlexClickableDiv();
		styleIconButton(button);
		setSprites(button, sprite, hoveredSprite);
		return button;
	}

	private static void styleIconButton(FlexClickableDiv button) {
		button.declaredStyle()
				.set(StyleProperties.WIDTH, Length.px(BUTTON_SIZE))
				.set(StyleProperties.HEIGHT, Length.px(BUTTON_SIZE))
				.set(StyleProperties.FLEX_SHRINK, 0f)
				.set(StyleProperties.CURSOR, Cursor.POINTER);
		button.declaredStyle().on(PseudoState.FOCUS_VISIBLE).set(StyleProperties.BOX_SHADOW, new BoxShadow(0, 0, 0, 1, Colors.WHITE));
		button.declaredStyle().on(PseudoState.DISABLED)
				.set(StyleProperties.CURSOR, Cursor.NOT_ALLOWED)
				.set(StyleProperties.OPACITY, DISABLED_OPACITY);
	}

	private static void setSprites(FlexClickableDiv button, Identifier sprite, Identifier hoveredSprite) {
		button.declaredStyle().set(StyleProperties.BACKGROUND_IMAGE, BackgroundImage.of(sprite));
		button.declaredStyle().on(PseudoState.HOVER).set(StyleProperties.BACKGROUND_IMAGE, BackgroundImage.of(hoveredSprite));
	}

	private static final class ToggleControl extends AbstractOptionControl<Boolean> {

		private final ToggleButton button;

		private ToggleControl(BooleanOption option) {
			this(new ToggleButton(option.workingValue()));
		}

		private ToggleControl(ToggleButton button) {
			super(button);
			this.button = button;
			button.onToggle(this::userInput);
		}

		@Override
		public void showValue(Boolean value) {
			button.show(value);
		}
	}

	/** A check mark or a cross. */
	private static final class ToggleButton extends FlexClickableDiv {

		private static final Identifier ON = sprite("toggle/unfocused_enabled");
		private static final Identifier ON_HOVERED = sprite("toggle/focused_enabled");
		private static final Identifier OFF = sprite("toggle/unfocused_disabled");
		private static final Identifier OFF_HOVERED = sprite("toggle/focused_disabled");

		private Consumer<Boolean> onToggle = _ -> {
		};
		private boolean on;

		private ToggleButton(boolean on) {
			styleIconButton(this);
			show(on);
		}

		private void onToggle(Consumer<Boolean> onToggle) {
			this.onToggle = onToggle;
		}

		private void show(boolean on) {
			this.on = on;
			setSprites(this, on ? ON : OFF, on ? ON_HOVERED : OFF_HOVERED);
		}

		@Override
		protected void activate() {
			super.activate();
			show(!on);
			onToggle.accept(on);
		}

		/** The narrator reads the label, then the state. */
		@Override
		protected Component ownName() {
			String label = narrationLabel();
			Component state = on ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF;
			return label == null ? state : Component.translatable("options.generic_value", Component.translatable(label), state);
		}
	}
}
