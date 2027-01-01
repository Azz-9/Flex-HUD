package me.azz_9.flex_hud.module.hud;

import net.minecraft.client.gui.GuiGraphicsExtractor;

import me.azz_9.flex_hud.client.gui.render.FontState;
import me.azz_9.flex_lib.client.FlexColors;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexRoot;
import me.azz_9.flex_lib.client.screen.FlexOverlay;
import me.azz_9.flex_lib.client.style.Sides;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.AlignItems;
import me.azz_9.flex_lib.client.style.property.Display;
import me.azz_9.flex_lib.config.ConfigGroup;

/** A box that holds a tree of elements, and is as large as what is in it. */
public final class HudBox extends MovableBox {

	private final FlexOverlay overlay = new FlexOverlay();
	private final Div content = new Div();
	private final AppliedColor textColor = new AppliedColor(content.declaredStyle());
	// what the style has, not to look for it at each frame
	private int background = FlexColors.TRANSPARENT;
	private float opacity = 1;
	private int fontState;

	HudBox(ConfigGroup config, String keySuffix, HudPlacement defaultPlacement) {
		super(config, keySuffix, defaultPlacement);

		overlay.root().declaredStyle()
				.set(StyleProperties.DISPLAY, Display.FLEX)
				.set(StyleProperties.ALIGN_ITEMS, AlignItems.START);
		// the background goes around the box: it does not move what is in it
		content.declaredStyle()
				.set(StyleProperties.FLEX_SHRINK, 0f)
				.set(StyleProperties.PADDING, Sides.of(Length.px(BackgroundLook.PADDING)))
				.set(StyleProperties.MARGIN, Sides.of(Length.px(-BackgroundLook.PADDING)));
		overlay.root().add(content);
	}

	/** The element to fill. */
	public Div content() {
		return content;
	}

	/** Fills the box, and a little around it. {@link FlexColors#TRANSPARENT} for no background. */
	public void setBackground(int argb) {
		if (argb == background) return;
		background = argb;
		content.declaredStyle().set(StyleProperties.BACKGROUND_COLOR, argb);
	}

	/** The color of the texts that have none of their own. */
	void setTextColor(int argb, boolean withShadow) {
		textColor.set(argb, withShadow);
	}

	public void setOpacity(float newOpacity) {
		if (newOpacity == opacity) return;
		opacity = newOpacity;
		content.declaredStyle().set(StyleProperties.OPACITY, newOpacity);
	}

	/** Gives the box the size of its content, without drawing it. */
	public void layout(int windowWidth, int windowHeight) {
		FlexRoot root = overlay.root();
		if (root.borderBox().width() != windowWidth || root.borderBox().height() != windowHeight) {
			root.resize(windowWidth, windowHeight);
		}
		root.updateLayout();
	}

	void render(GuiGraphicsExtractor graphics) {
		int newFontState = FontState.current();
		if (fontState != newFontState) {
			fontState = newFontState;
			overlay.root().refreshText();
		}
		// before the drawing: the anchors need the size
		layout(graphics.guiWidth(), graphics.guiHeight());
		if (opacity <= 0 || getWidth() == 0 || getHeight() == 0) return;

		pushPose(graphics);
		overlay.render(graphics, graphics.guiWidth(), graphics.guiHeight());
		graphics.pose().popMatrix();
	}

	@Override
	public int getWidth() {
		return Math.round(content.contentBox().width());
	}

	@Override
	public int getHeight() {
		return Math.round(content.contentBox().height());
	}
}
