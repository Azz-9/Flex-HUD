package me.azz_9.flex_hud.screen.custom;

import net.minecraft.network.chat.Component;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

import me.azz_9.flex_hud.screen.custom.ContentModel.ColorSummaryKind;
import me.azz_9.flex_hud.screen.custom.ContentModel.SelectionSummary;
import me.azz_9.flex_hud.screen.custom.ContentModel.StyleFlag;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FocusPolicy;
import me.azz_9.flex_lib.client.event.Event;
import me.azz_9.flex_lib.client.event.mouse.MouseDownEvent;
import me.azz_9.flex_lib.client.geometry.Box;
import me.azz_9.flex_lib.client.geometry.Rect;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.FlexDirection;
import me.azz_9.flex_lib.client.style.property.Position;

/** The styles of the selection. The buttons leave the keyboard to the field. */
final class StyleToolbar extends Div {

	private static final int BUTTON_WIDTH = 18;
	private static final int COLOR_BUTTON_WIDTH = 30;
	private static final int BUTTON_HEIGHT = 16;
	private static final int ACTIVE_COLOR = 0xff365277;
	private static final int MIXED_COLOR = 0xff675a32;
	private static final int SCREEN_MARGIN = 4;
	/** With the popups, which come after it and so above it. */
	private static final int Z_INDEX = 2000;

	private final Map<StyleFlag, EditorButton> styleButtons = new EnumMap<>(StyleFlag.class);
	private final EditorButton colorButton;
	private final EditorButton gradientButton;

	StyleToolbar(Consumer<StyleFlag> onToggle, Runnable onColor, Runnable onGradient) {
		for (StyleFlag style : StyleFlag.values()) {
			styleButtons.put(style, createButton(Component.literal(letterOf(style)), style.name().toLowerCase(Locale.ROOT), BUTTON_WIDTH, () -> onToggle.accept(style)));
		}
		colorButton = createButton(Component.translatable(key("color_short")), "color", COLOR_BUTTON_WIDTH, onColor);
		gradientButton = createButton(Component.translatable(key("gradient_short")), "gradient", COLOR_BUTTON_WIDTH, onGradient);

		EditorTheme.applyPanel(this);
		setFocusPolicy(FocusPolicy.NONE);
		declaredStyle()
				.set(StyleProperties.FLEX_DIRECTION, FlexDirection.ROW)
				.set(StyleProperties.COLUMN_GAP, Length.px(EditorTheme.GAP))
				.set(StyleProperties.POSITION, Position.FIXED)
				.set(StyleProperties.Z_INDEX, Z_INDEX);
		styleButtons.values().forEach(this::add);
		addAll(colorButton, gradientButton);
		// nor does what is between them
		events().addEventListener(MouseDownEvent.class, Event::preventDefault);
	}

	private static String key(String name) {
		return "flex_hud.create_module_screen.editor.toolbar." + name;
	}

	private static String letterOf(StyleFlag style) {
		return switch (style) {
			case BOLD -> "B";
			case ITALIC -> "I";
			case UNDERLINE -> "U";
			case STRIKETHROUGH -> "S";
			case OBFUSCATED -> "O";
		};
	}

	private static EditorButton createButton(Component label, String name, int width, Runnable action) {
		EditorButton button = new EditorButton(label, action).withSize(width, BUTTON_HEIGHT);
		button.setTooltip(key(name));
		button.setFocusPolicy(FocusPolicy.NONE);
		EditorTheme.keepFocus(button);
		return button;
	}

	/** Shows the styles that the selection has. */
	void show(SelectionSummary summary) {
		styleButtons.forEach((style, button) -> button.setColor(switch (summary.of(style)) {
			case ON -> ACTIVE_COLOR;
			case MIXED -> MIXED_COLOR;
			case OFF -> EditorButton.COLOR;
		}));
		ColorSummaryKind color = summary.colorSummary().kind();
		colorButton.setColor(colorOf(color, color == ColorSummaryKind.STATIC || color == ColorSummaryKind.CHROMA));
		gradientButton.setColor(colorOf(color, color == ColorSummaryKind.GRADIENT));
	}

	private static int colorOf(ColorSummaryKind kind, boolean active) {
		if (kind == ColorSummaryKind.MIXED) return MIXED_COLOR;
		return active ? ACTIVE_COLOR : EditorButton.COLOR;
	}

	/** Above the selection, or under it at the top of the screen. */
	void placeNextTo(Rect selection) {
		Box box = borderBox();
		float above = selection.top() - EditorTheme.OVERLAY_GAP - box.height();
		float centered = (selection.left() + selection.right() - box.width()) / 2;
		float maxLeft = root().viewportWidth() - box.width() - SCREEN_MARGIN;
		declaredStyle()
				.set(StyleProperties.LEFT, Length.px(Math.round(Math.max(SCREEN_MARGIN, Math.min(centered, maxLeft)))))
				.set(StyleProperties.TOP, Length.px(Math.round(above >= SCREEN_MARGIN ? above : selection.bottom() + EditorTheme.OVERLAY_GAP)));
	}
}
