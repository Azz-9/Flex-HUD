package me.azz_9.flex_hud.screen.custom;

import net.minecraft.client.Minecraft;

import java.util.Locale;
import java.util.function.Consumer;

import me.azz_9.flex_hud.client.gui.Colors;
import me.azz_9.flex_hud.client.modules.customModules.Variable;
import me.azz_9.flex_hud.client.modules.customModules.Variables;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexClickableDiv;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.component.input.TextInput;
import me.azz_9.flex_lib.client.config.gui.Clicks;
import me.azz_9.flex_lib.client.event.input.InputEvent;
import me.azz_9.flex_lib.client.style.PseudoState;
import me.azz_9.flex_lib.client.style.Sides;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.Transition;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.AlignItems;
import me.azz_9.flex_lib.client.style.property.Border;
import me.azz_9.flex_lib.client.style.property.Cursor;
import me.azz_9.flex_lib.client.style.property.Display;
import me.azz_9.flex_lib.client.style.property.FlexDirection;
import me.azz_9.flex_lib.client.style.property.LineStyle;
import me.azz_9.flex_lib.client.style.property.Overflow;
import me.azz_9.flex_lib.client.style.property.ScrollBehavior;

/** All the variables, to put them in the content. */
final class VariablesPanel extends Div {

	private static final int MARGIN = 1;
	private static final int SEARCH_HEIGHT = 21;
	private static final int ENTRY_HEIGHT = 13;
	private static final int ENTRY_GAP = 2;
	private static final int ENTRY_PADDING = 3;
	private static final int SCROLLBAR_SPACE = 10;
	private static final int LIST_BACKGROUND = 0x70000000;
	private static final int ENTRY_COLOR = 0xff2b2d31;
	private static final int ENTRY_BORDER = 0xff3c3f41;
	private static final int ENTRY_BORDER_HOVERED = 0xff8a8f98;

	private final Consumer<Variable<?>> onPick;
	private final TextInput search = new TextInput();
	private final Div list = new Div();

	VariablesPanel(Consumer<Variable<?>> onPick) {
		this.onPick = onPick;
		search.setHint("flex_hud.create_module_screen.searchbar_placeholder");
		search.events().addEventListener(InputEvent.class, event -> showVariables());
		search.declaredStyle()
				.set(StyleProperties.WIDTH, Length.percent(100))
				.set(StyleProperties.HEIGHT, Length.px(SEARCH_HEIGHT))
				.set(StyleProperties.FLEX_SHRINK, 0f);

		list.declaredStyle()
				.set(StyleProperties.DISPLAY, Display.FLEX)
				.set(StyleProperties.FLEX_DIRECTION, FlexDirection.COLUMN)
				.set(StyleProperties.ALIGN_ITEMS, AlignItems.START)
				.set(StyleProperties.ROW_GAP, Length.px(ENTRY_GAP))
				.set(StyleProperties.PADDING, Sides.of(Length.px(ENTRY_GAP), Length.px(MARGIN)))
				.set(StyleProperties.FLEX_GROW, 1f)
				.set(StyleProperties.FLEX_BASIS, Length.zero())
				.set(StyleProperties.MIN_HEIGHT, Length.zero())
				.set(StyleProperties.OVERFLOW_Y, Overflow.AUTO)
				.set(StyleProperties.SCROLL_BEHAVIOR, ScrollBehavior.SMOOTH)
				.set(StyleProperties.BACKGROUND_COLOR, LIST_BACKGROUND);

		declaredStyle()
				.set(StyleProperties.DISPLAY, Display.FLEX)
				.set(StyleProperties.FLEX_DIRECTION, FlexDirection.COLUMN)
				.set(StyleProperties.ROW_GAP, Length.px(MARGIN))
				.set(StyleProperties.FLEX_SHRINK, 0f)
				.set(StyleProperties.PADDING, Sides.of(Length.px(MARGIN), Length.zero(), Length.zero(), Length.px(MARGIN)));
		addAll(search, list);
		reload();
	}

	/** To call when the variables are not the same anymore, nor their names. */
	void reload() {
		// always the one of the whole list, whatever is searched
		int width = 0;
		for (Variable<?> variable : Variables.getAllVariables().values()) {
			width = Math.max(width, Minecraft.getInstance().font.width(variable.getName()));
		}
		declaredStyle().set(StyleProperties.WIDTH, Length.px(width + 2 * (ENTRY_PADDING + MARGIN) + SCROLLBAR_SPACE + MARGIN));
		showVariables();
	}

	private void showVariables() {
		String query = search.value().strip().toLowerCase(Locale.ROOT);
		list.removeAll();
		for (Variable<?> variable : Variables.getAllVariables().values()) {
			if (matches(variable, query)) list.add(createEntry(variable));
		}
	}

	private static boolean matches(Variable<?> variable, String query) {
		String key = variable.getKey().toLowerCase(Locale.ROOT);
		return key.contains(query)
				|| key.replace(".", "").contains(query)
				|| variable.getName().getString().toLowerCase(Locale.ROOT).contains(query)
				|| variable.getDescription().getString().toLowerCase(Locale.ROOT).contains(query);
	}

	private FlexElement createEntry(Variable<?> variable) {
		FlexClickableDiv entry = new FlexClickableDiv();
		entry.addTextLiteral(variable.getName().getString());
		entry.setTooltip(variable.getDescription());
		entry.declaredStyle()
				.set(StyleProperties.DISPLAY, Display.FLEX)
				.set(StyleProperties.ALIGN_ITEMS, AlignItems.CENTER)
				.set(StyleProperties.FLEX_SHRINK, 0f)
				.set(StyleProperties.HEIGHT, Length.px(ENTRY_HEIGHT))
				.set(StyleProperties.PADDING, Sides.of(Length.zero(), Length.px(ENTRY_PADDING - 1)))
				.set(StyleProperties.BACKGROUND_COLOR, ENTRY_COLOR)
				.set(StyleProperties.BORDER, Sides.of(Border.of(Length.px(1), LineStyle.SOLID, ENTRY_BORDER)))
				.set(StyleProperties.CURSOR, Cursor.POINTER)
				.transition(
					new Transition<>(StyleProperties.BORDER_TOP_COLOR, 200),
					new Transition<>(StyleProperties.BORDER_RIGHT_COLOR, 200),
					new Transition<>(StyleProperties.BORDER_BOTTOM_COLOR, 200),
					new Transition<>(StyleProperties.BORDER_LEFT_COLOR, 200)
				);
		entry.declaredStyle().on(PseudoState.HOVER).set(StyleProperties.BORDER_COLOR, Sides.of(ENTRY_BORDER_HOVERED));
		entry.declaredStyle().on(PseudoState.FOCUS_VISIBLE).set(StyleProperties.BORDER_COLOR, Sides.of(Colors.WHITE));
		Clicks.onPress(entry, () -> onPick.accept(variable));
		// the next letters go after the variable
		EditorTheme.keepFocus(entry);
		return entry;
	}
}
