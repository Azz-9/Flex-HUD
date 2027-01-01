package me.azz_9.flex_hud.module.hud;

import net.minecraft.client.gui.GuiGraphicsExtractor;

import org.joml.Matrix3x2fStack;

import me.azz_9.flex_hud.client.gui.render.FontState;
import me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition;
import me.azz_9.flex_hud.client.modules.hud.MovableModule;
import me.azz_9.flex_lib.client.FlexColors;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexRoot;
import me.azz_9.flex_lib.client.screen.FlexOverlay;
import me.azz_9.flex_lib.client.style.Sides;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;
import me.azz_9.flex_lib.client.style.property.AlignItems;
import me.azz_9.flex_lib.client.style.property.Display;
import me.azz_9.flex_lib.config.ConfigEntry;
import me.azz_9.flex_lib.config.ConfigGroup;

/**
 * A box of the HUD that the player can move and resize: a tree of elements, as large as what is in it, and its place in
 * the config.
 */
public final class HudBox implements MovableModule {

	private static final int BACKGROUND_PADDING = 2;

	private final ConfigEntry<Double> offsetX;
	private final ConfigEntry<Double> offsetY;
	private final ConfigEntry<AnchorPosition> anchorX;
	private final ConfigEntry<AnchorPosition> anchorY;
	private final ConfigEntry<Float> scale;

	private final FlexOverlay overlay = new FlexOverlay();
	private final Div content = new Div();
	private int fontState;
	private boolean visible = true;

	/** @param keySuffix what the keys of this box end with in the config, for a module that has several */
	HudBox(ConfigGroup config, String keySuffix, HudPlacement defaultPlacement) {
		offsetX = config.doubleEntry("offsetX" + keySuffix, defaultPlacement.offsetX());
		offsetY = config.doubleEntry("offsetY" + keySuffix, defaultPlacement.offsetY());
		anchorX = config.enumEntry("anchorX" + keySuffix, defaultPlacement.anchorX());
		anchorY = config.enumEntry("anchorY" + keySuffix, defaultPlacement.anchorY());
		scale = config.floatEntry("scale" + keySuffix, defaultPlacement.scale());

		overlay.root().declaredStyle()
				.set(StyleProperties.DISPLAY, Display.FLEX)
				.set(StyleProperties.ALIGN_ITEMS, AlignItems.START);
		// the background goes around the box: it does not move what is in it
		content.declaredStyle()
				.set(StyleProperties.FLEX_SHRINK, 0f)
				.set(StyleProperties.PADDING, Sides.of(Length.px(BACKGROUND_PADDING)))
				.set(StyleProperties.MARGIN, Sides.of(Length.px(-BACKGROUND_PADDING)));
		overlay.root().add(content);
	}

	/** The element to fill. */
	public Div content() {
		return content;
	}

	/** Fills the box, and a little around it. {@link FlexColors#TRANSPARENT} for no background. */
	public void setBackground(int argb) {
		content.declaredStyle().set(StyleProperties.BACKGROUND_COLOR, argb);
	}

	public void setOpacity(float opacity) {
		content.declaredStyle().set(StyleProperties.OPACITY, opacity);
		visible = opacity > 0;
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
		if (!visible || getWidth() == 0 || getHeight() == 0) return;

		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(getRoundedX(), getRoundedY());
		pose.scale(getScale());
		overlay.render(graphics, graphics.guiWidth(), graphics.guiHeight());
		pose.popMatrix();
	}

	public HudPlacement placement() {
		return new HudPlacement(getOffsetX(), getOffsetY(), getAnchorX(), getAnchorY(), getScale());
	}

	public void setPlacement(HudPlacement placement) {
		setPos(placement.offsetX(), placement.offsetY(), placement.anchorX(), placement.anchorY());
		setScale(placement.scale());
	}

	@Override
	public int getWidth() {
		return Math.round(content.contentBox().width());
	}

	@Override
	public int getHeight() {
		return Math.round(content.contentBox().height());
	}

	@Override
	public double getOffsetX() {
		return offsetX.value();
	}

	@Override
	public double getOffsetY() {
		return offsetY.value();
	}

	@Override
	public AnchorPosition getAnchorX() {
		return anchorX.value();
	}

	@Override
	public AnchorPosition getAnchorY() {
		return anchorY.value();
	}

	@Override
	public void setPos(double offsetX, double offsetY, AnchorPosition anchorX, AnchorPosition anchorY) {
		this.offsetX.setValue(offsetX);
		this.offsetY.setValue(offsetY);
		this.anchorX.setValue(anchorX);
		this.anchorY.setValue(anchorY);
	}

	@Override
	public float getScale() {
		return scale.value();
	}

	@Override
	public void setScale(float scale) {
		this.scale.setValue(scale);
	}
}
