package me.azz_9.flex_hud.screen.custom;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import me.azz_9.flex_hud.client.modules.customModules.modifiers.Modifier;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.component.input.TextInput;
import me.azz_9.flex_lib.client.event.input.InputEvent;
import me.azz_9.flex_lib.client.style.Sides;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.Display;
import me.azz_9.flex_lib.client.style.property.FlexDirection;
import me.azz_9.flex_lib.client.style.property.JustifyContent;
import me.azz_9.flex_lib.client.style.property.Overflow;
import me.azz_9.flex_lib.client.style.property.ScrollBehavior;
import me.azz_9.flex_lib.client.style.property.ScrollbarWidth;

/** The modifiers that can be added to a variable. */
final class ModifierPicker extends Div {

	private static final int MIN_WIDTH = 120;
	private static final int LIST_HEIGHT = 133;
	private static final int SCROLLBAR_WIDTH = 7;
	private static final int ENTRY_PADDING = 2;
	private static final int ENTRY_HEIGHT = 13;
	private static final int MAX_SEARCH_LENGTH = 64;

	private final List<Modifier<?, ?>> modifiers;
	private final Consumer<Modifier<?, ?>> onPick;
	private final TextInput search;
	private final Div list = new Div();

	ModifierPicker(List<Modifier<?, ?>> modifiers, Consumer<Modifier<?, ?>> onPick) {
		this.modifiers = modifiers;
		this.onPick = onPick;

		// always the one of the whole list, whatever is searched
		int width = MIN_WIDTH;
		for (Modifier<?, ?> modifier : modifiers) {
			width = Math.max(width, Minecraft.getInstance().font.width(nameOf(modifier)) + 2 * ENTRY_PADDING);
		}
		width += SCROLLBAR_WIDTH;

		search = EditorTheme.input("", MAX_SEARCH_LENGTH, width);
		search.setHint("flex_hud.create_module_screen.searchbar_placeholder");
		search.events().addEventListener(InputEvent.class, event -> showModifiers());

		list.declaredStyle()
				.set(StyleProperties.DISPLAY, Display.FLEX)
				.set(StyleProperties.FLEX_DIRECTION, FlexDirection.COLUMN)
				.set(StyleProperties.ROW_GAP, Length.px(1))
				.set(StyleProperties.WIDTH, Length.px(width))
				.set(StyleProperties.MAX_HEIGHT, Length.px(LIST_HEIGHT))
				.set(StyleProperties.OVERFLOW_Y, Overflow.AUTO)
				.set(StyleProperties.PADDING_RIGHT, Length.px(1))
				.set(StyleProperties.SCROLL_BEHAVIOR, ScrollBehavior.SMOOTH)
				.set(StyleProperties.SCROLLBAR_WIDTH, ScrollbarWidth.THIN)
				.set(StyleProperties.SCROLLBAR_COLOR, EditorTheme.SCROLLBAR);

		EditorTheme.applyPanel(this);
		addAll(EditorTheme.label(Component.translatable("flex_hud.create_module_screen.editor.add_modifier")), search, list);
		showModifiers();
	}

	FlexElement firstField() {
		return search;
	}

	private void showModifiers() {
		String query = search.value().strip().toLowerCase(Locale.ROOT);
		list.removeAll();
		for (Modifier<?, ?> modifier : modifiers) {
			if (matches(modifier, query)) list.add(createEntry(modifier));
		}
		if (!list.children().isEmpty()) return;

		Div nothing = EditorTheme.label(Component.translatable("flex_hud.create_module_screen.editor.no_modifier_available"));
		nothing.declaredStyle().set(StyleProperties.COLOR, EditorTheme.SECONDARY_COLOR);
		list.add(nothing);
	}

	private static boolean matches(Modifier<?, ?> modifier, String query) {
		return nameOf(modifier).getString().toLowerCase(Locale.ROOT).contains(query) || modifier.key().toLowerCase(Locale.ROOT).contains(query);
	}

	private static Component nameOf(Modifier<?, ?> modifier) {
		return modifier.uiMetadata().getName(modifier.key());
	}

	private FlexElement createEntry(Modifier<?, ?> modifier) {
		EditorButton entry = new EditorButton(nameOf(modifier), () -> onPick.accept(modifier));
		entry.setTooltip(modifier.uiMetadata().getDescription(modifier.key()));
		entry.declaredStyle()
				.set(StyleProperties.HEIGHT, Length.px(ENTRY_HEIGHT))
				.set(StyleProperties.JUSTIFY_CONTENT, JustifyContent.START)
				.set(StyleProperties.PADDING, Sides.of(Length.zero(), Length.px(ENTRY_PADDING - 1)));
		return entry;
	}
}
