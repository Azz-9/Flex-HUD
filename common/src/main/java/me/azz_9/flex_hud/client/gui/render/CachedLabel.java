package me.azz_9.flex_hud.client.gui.render;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import org.joml.Matrix3x2fStack;
import org.jspecify.annotations.Nullable;


/**
 * A label drawn every frame whose width is only measured when it may have changed.
 */
public final class CachedLabel {

	private final Component component;

	private @Nullable FormattedCharSequence measuredText;
	private int measuredState = -1;
	private int width;

	public CachedLabel(Component component) {
		this.component = component;
	}

	public int width() {
		// Component already caches its visual order until the language changes
		FormattedCharSequence text = component.getVisualOrderText();
		int state = FontState.current();

		if (text != measuredText || state != measuredState) {
			measuredText = text;
			measuredState = state;
			width = MINECRAFT.font.width(text);
		}
		return width;
	}

	public void draw(GuiGraphicsExtractor graphics, int color, boolean shadow) {
		graphics.text(MINECRAFT.font, component.getVisualOrderText(), 0, 0, color, shadow);
	}

	public void draw(GuiGraphicsExtractor graphics, float x, float y, float scale, int color, boolean shadow) {
		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(x, y);
		pose.scale(scale);
		draw(graphics, color, shadow);
		pose.popMatrix();
	}
}
