package me.azz_9.flex_hud.module.hud.item;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

import me.azz_9.flex_hud.client.gui.render.FontState;
import me.azz_9.flex_lib.client.FlexColors;
import me.azz_9.flex_lib.client.component.FlexElement;
import me.azz_9.flex_lib.client.graphics.FlexGraphics;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;

/** A text written by someone else, that keeps its own colors and styles. What does not fit ends with an ellipsis. */
final class StyledText extends FlexElement {

	private final int maxWidth;
	private final int maxLines;

	private Component text = Component.empty();
	private int measuredFontState = -1;
	private List<FormattedCharSequence> lines = List.of();
	private int color;
	private boolean shadow;

	StyledText(int maxWidth, int maxLines) {
		this.maxWidth = maxWidth;
		this.maxLines = maxLines;
		declaredStyle().set(StyleProperties.FLEX_SHRINK, 0f);
	}

	void setText(Component newText) {
		text = newText;
		measuredFontState = -1;
	}

	/** To call before the layout: the text can be given before the font is loaded, and the font can change after. */
	void measure() {
		int fontState = FontState.current();
		if (fontState == measuredFontState) return;
		measuredFontState = fontState;

		Font font = MINECRAFT.font;
		// a single line is cut between two letters, not between two words
		List<FormattedText> split = maxLines == 1 && font.width(text) > maxWidth
			? List.of(text, FormattedText.EMPTY)
			: font.getSplitter().splitLines(text, maxWidth, Style.EMPTY);
		List<FormattedText> shown = new ArrayList<>(split.subList(0, Math.min(split.size(), maxLines)));
		if (split.size() > maxLines) {
			int width = maxWidth - font.width(CommonComponents.ELLIPSIS);
			shown.add(FormattedText.composite(font.substrByWidth(shown.removeLast(), width), CommonComponents.ELLIPSIS));
		}
		lines = Language.getInstance().getVisualOrder(shown);

		declaredStyle()
			.set(StyleProperties.WIDTH, Length.px(lines.stream().mapToInt(font::width).max().orElse(0)))
			.set(StyleProperties.HEIGHT, Length.px(lines.size() * font.lineHeight));
	}

	/** The color of what has none in the text. */
	void setColor(int newColor, boolean withShadow) {
		color = newColor;
		shadow = withShadow;
	}

	@Override
	public void render(GuiGraphics graphics, float opacity) {
		super.render(graphics, opacity);
		Font font = MINECRAFT.font;
		int y = contentBox().roundedY();
		for (FormattedCharSequence line : lines) {
			FlexGraphics.text(graphics, font, line, contentBox().roundedX(), y, FlexColors.multiplyAlpha(opacity, color), shadow);
			y += font.lineHeight;
		}
	}
}
