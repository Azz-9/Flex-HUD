package me.azz_9.flex_hud.screen;

import net.minecraft.network.chat.Component;

import java.util.List;

import me.azz_9.flex_hud.client.gui.Colors;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.style.Sides;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.AlignItems;
import me.azz_9.flex_lib.client.style.property.Border;
import me.azz_9.flex_lib.client.style.property.Display;
import me.azz_9.flex_lib.client.style.property.FlexDirection;
import me.azz_9.flex_lib.client.style.property.JustifyContent;
import me.azz_9.flex_lib.client.style.property.LineStyle;
import me.azz_9.flex_lib.client.style.property.TextAlign;

/** What the screen of a module is in: a panel in the middle, with its name at the top and the buttons at the bottom. */
final class ModulePanel extends Div {

	static final int MIN_WIDTH = 280;
	static final int SPACING = 8;
	private static final int SCREEN_MARGIN = 12;
	private static final Border SEPARATOR = Border.of(Length.px(1), LineStyle.SOLID, Colors.GRAY);

	ModulePanel() {
		declaredStyle()
				.set(StyleProperties.DISPLAY, Display.FLEX)
				.set(StyleProperties.FLEX_DIRECTION, FlexDirection.COLUMN)
				.set(StyleProperties.MIN_WIDTH, Length.px(MIN_WIDTH))
				.set(StyleProperties.MAX_WIDTH, Length.percent(100))
				.set(StyleProperties.MIN_HEIGHT, Length.zero())
				.set(StyleProperties.BACKGROUND_COLOR, Colors.BLACK_SEMI_TRANSPARENT);
	}

	/** Puts the panel in the middle of {@code screen}. */
	void addTo(Div screen) {
		screen.declaredStyle()
				.set(StyleProperties.DISPLAY, Display.FLEX)
				.set(StyleProperties.FLEX_DIRECTION, FlexDirection.COLUMN)
				.set(StyleProperties.ALIGN_ITEMS, AlignItems.CENTER)
				.set(StyleProperties.JUSTIFY_CONTENT, JustifyContent.CENTER)
				.set(StyleProperties.PADDING, Sides.of(Length.px(SCREEN_MARGIN)));
		screen.add(this);
	}

	void addHeader(Component title) {
		Div header = new Div();
		header.addTextLiteral(title.getString());
		header.declaredStyle()
				.set(StyleProperties.FLEX_SHRINK, 0f)
				.set(StyleProperties.TEXT_ALIGN, TextAlign.CENTER)
				.set(StyleProperties.MINECRAFT_COLOR, Colors.WHITE)
				.set(StyleProperties.PADDING, Sides.of(Length.px(SPACING)))
				.set(StyleProperties.BORDER_BOTTOM, SEPARATOR);
		add(header);
	}

	void addFooter(FlexElement... buttons) {
		Div footer = createButtonRow(List.of(buttons));
		footer.declaredStyle()
				.set(StyleProperties.PADDING, Sides.of(Length.px(SPACING)))
				.set(StyleProperties.BORDER_TOP, SEPARATOR);
		add(footer);
	}

	/** Buttons of the same width, that fill the line. */
	static Div createButtonRow(List<? extends FlexElement> buttons) {
		Div row = new Div();
		row.declaredStyle()
				.set(StyleProperties.DISPLAY, Display.FLEX)
				.set(StyleProperties.FLEX_SHRINK, 0f)
				.set(StyleProperties.COLUMN_GAP, Length.px(SPACING));
		for (FlexElement button : buttons) {
			button.declaredStyle()
					.set(StyleProperties.FLEX_GROW, 1f)
					.set(StyleProperties.WIDTH, Length.zero());
			row.add(button);
		}
		return row;
	}
}
