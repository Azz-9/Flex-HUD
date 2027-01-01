package me.azz_9.flex_hud.client.gui.render;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import org.jspecify.annotations.Nullable;

import me.azz_9.flex_lib.client.graphics.FlexGraphics;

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

	public void draw(GuiGraphics graphics, int color, boolean shadow) {
		FlexGraphics.text(graphics, MINECRAFT.font, component.getVisualOrderText(), 0, 0, color, shadow);
	}

	public void draw(GuiGraphics graphics, float x, float y, float scale, int color, boolean shadow) {
		PoseStack pose = graphics.pose();
		pose.pushPose();
		pose.translate(x, y, 0);
		pose.scale(scale, scale, 1);
		draw(graphics, color, shadow);
		pose.popPose();
	}
}
