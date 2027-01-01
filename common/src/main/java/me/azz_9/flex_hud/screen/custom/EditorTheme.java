package me.azz_9.flex_hud.screen.custom;

import net.minecraft.network.chat.Component;

import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.component.FlexNode;
import me.azz_9.flex_lib.client.component.FocusPolicy;
import me.azz_9.flex_lib.client.component.input.TextInput;
import me.azz_9.flex_lib.client.event.mouse.MouseDownEvent;
import me.azz_9.flex_lib.client.style.Sides;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.Border;
import me.azz_9.flex_lib.client.style.property.Display;
import me.azz_9.flex_lib.client.style.property.FlexDirection;
import me.azz_9.flex_lib.client.style.property.LineStyle;
import me.azz_9.flex_lib.client.style.property.ScrollbarColor;

/** What the popups of the editor have in common. */
final class EditorTheme {

	static final int BACKGROUND = 0xff1e1f22;
	static final int BORDER = 0xff4a4f59;
	static final int ERROR_COLOR = 0xffff7070;
	static final int SECONDARY_COLOR = 0xff8a8f98;
	static final ScrollbarColor SCROLLBAR = ScrollbarColor.of(0xff636360, 0);

	static final int PADDING = 6;
	static final int GAP = 4;
	/** Between the popups and what they change. */
	static final int OVERLAY_GAP = 6;
	static final int FIELD_HEIGHT = 18;

	private EditorTheme() {
	}

	/** Makes a column of {@code panel}, in the box of the popups. */
	static void applyPanel(Div panel) {
		// a press between its buttons does not take the keyboard out of it
		panel.setFocusPolicy(FocusPolicy.CLICK);
		panel.declaredStyle()
				.set(StyleProperties.DISPLAY, Display.FLEX)
				.set(StyleProperties.FLEX_DIRECTION, FlexDirection.COLUMN)
				.set(StyleProperties.ROW_GAP, Length.px(GAP))
				.set(StyleProperties.PADDING, Sides.of(Length.px(PADDING - 1)))
				.set(StyleProperties.BORDER, Sides.of(Border.of(Length.px(1), LineStyle.SOLID, BORDER)))
				.set(StyleProperties.BACKGROUND_COLOR, BACKGROUND);
	}

	static Div row(FlexNode... children) {
		Div row = new Div();
		row.declaredStyle()
				.set(StyleProperties.DISPLAY, Display.FLEX)
				.set(StyleProperties.COLUMN_GAP, Length.px(GAP));
		row.addAll(children);
		return row;
	}

	static Div label(Component text) {
		Div label = new Div();
		label.addTextLiteral(text.getString());
		return label;
	}

	static TextInput input(String value, int maxLength, int width) {
		TextInput input = new TextInput();
		input.setMaxLength(maxLength);
		input.setValue(value);
		input.declaredStyle()
				.set(StyleProperties.WIDTH, Length.px(width))
				.set(StyleProperties.HEIGHT, Length.px(FIELD_HEIGHT));
		return input;
	}

	/** A press on {@code button} does what it does, but the field that has the keyboard keeps it. */
	static void keepFocus(FlexElement button) {
		button.events().addEventListener(MouseDownEvent.class, event -> {
			event.preventDefault();
			button.defaultAction(event);
		});
	}
}
