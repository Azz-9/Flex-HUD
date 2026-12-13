package me.Azz_9.flex_hud.client.gui.render;

import static me.Azz_9.flex_hud.CommonClass.MINECRAFT;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import org.jetbrains.annotations.NotNull;

/**
 * A label drawn every frame whose width is only measured when it may have changed.
 */
public final class CachedLabel {
	private static int reloadCount;

	private final Component component;

	private FormattedCharSequence measuredText;
	private int measuredState = -1;
	private int width;

	public CachedLabel(@NotNull Component component) {
		this.component = component;
	}

	/**
	 * Forces every label to be measured again, the fonts may have changed.
	 */
	public static void invalidateAll() {
		reloadCount++;
	}

	public int width() {
		// Component already caches its visual order until the language changes
		FormattedCharSequence text = component.getVisualOrderText();
		// these two options change the glyph widths without reloading the resources
		int state = reloadCount << 2
				| (MINECRAFT.options.forceUnicodeFont().get() ? 1 : 0)
				| (MINECRAFT.options.japaneseGlyphVariants().get() ? 2 : 0);

		if (text != measuredText || state != measuredState) {
			measuredText = text;
			measuredState = state;
			width = MINECRAFT.font.width(text);
		}
		return width;
	}

	public void draw(@NotNull GuiGraphicsExtractor graphics, int color, boolean shadow) {
		graphics.text(MINECRAFT.font, component.getVisualOrderText(), 0, 0, color, shadow);
	}
}
