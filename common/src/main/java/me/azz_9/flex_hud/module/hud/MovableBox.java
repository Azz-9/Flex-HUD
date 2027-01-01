package me.azz_9.flex_hud.module.hud;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;

import net.minecraft.client.gui.GuiGraphicsExtractor;

import org.joml.Matrix3x2fStack;

import me.azz_9.flex_lib.config.ConfigEntry;
import me.azz_9.flex_lib.config.ConfigGroup;

/** A box of the HUD that the player can move and resize, and its place in the config. */
public abstract class MovableBox {

	public static final float MIN_SCALE = 0.5f;
	public static final float MAX_SCALE = 3;
	/** Scales closer than this look the same. */
	private static final float SCALE_EPSILON = 0.0001f;

	private final ConfigEntry<Double> offsetX;
	private final ConfigEntry<Double> offsetY;
	private final ConfigEntry<AnchorPosition> anchorX;
	private final ConfigEntry<AnchorPosition> anchorY;
	private final ConfigEntry<Float> scale;

	/** @param keySuffix what the keys of this box end with in the config, for a module that has several */
	MovableBox(ConfigGroup config, String keySuffix, HudPlacement defaultPlacement) {
		offsetX = config.doubleEntry("offsetX" + keySuffix, defaultPlacement.offsetX());
		offsetY = config.doubleEntry("offsetY" + keySuffix, defaultPlacement.offsetY());
		anchorX = config.enumEntry("anchorX" + keySuffix, defaultPlacement.anchorX());
		anchorY = config.enumEntry("anchorY" + keySuffix, defaultPlacement.anchorY());
		scale = config.floatEntry("scale" + keySuffix, defaultPlacement.scale());
	}

	/** Until the pose is popped, what is drawn is measured from the corner of the box, and has its scale. */
	public final void pushPose(GuiGraphicsExtractor graphics) {
		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(getRoundedX(), getRoundedY());
		pose.scale(getScale());
	}

	public final HudPlacement placement() {
		return new HudPlacement(getOffsetX(), getOffsetY(), getAnchorX(), getAnchorY(), getScale());
	}

	public final void setPlacement(HudPlacement placement) {
		setPos(placement.offsetX(), placement.offsetY(), placement.anchorX(), placement.anchorY());
		setScale(placement.scale());
	}

	/** Without the scale. */
	public abstract int getWidth();

	/** Without the scale. */
	public abstract int getHeight();

	public final double getScaledWidth() {
		return getWidth() * getScale();
	}

	public final double getScaledHeight() {
		return getHeight() * getScale();
	}

	/** In the window, even when the offset is not. */
	public final float getX() {
		return HudPlacement.clampedPosition(getOffsetX(), getAnchorX(), getScaledWidth(), windowWidth());
	}

	/** In the window, even when the offset is not. */
	public final float getY() {
		return HudPlacement.clampedPosition(getOffsetY(), getAnchorY(), getScaledHeight(), windowHeight());
	}

	public final int getRoundedX() {
		return Math.round(getX());
	}

	public final int getRoundedY() {
		return Math.round(getY());
	}

	public final void setX(double x, AnchorMode mode) {
		AnchorPosition anchor = mode.isFixed()
				? mode.toAnchorPosition()
				: HudPlacement.closestAnchor(x, getScaledWidth(), windowWidth());
		offsetX.setValue(HudPlacement.offsetOf(x, anchor, getScaledWidth(), windowWidth()));
		anchorX.setValue(anchor);
	}

	public final void setY(double y, AnchorMode mode) {
		AnchorPosition anchor = mode.isFixed()
				? mode.toAnchorPosition()
				: HudPlacement.closestAnchor(y, getScaledHeight(), windowHeight());
		offsetY.setValue(HudPlacement.offsetOf(y, anchor, getScaledHeight(), windowHeight()));
		anchorY.setValue(anchor);
	}

	/** Whether the player would see the box at the same place and as large with {@code other}. */
	public final boolean looksLike(HudPlacement other) {
		float otherX = HudPlacement.clampedPosition(other.offsetX(), other.anchorX(), getWidth() * other.scale(), windowWidth());
		float otherY = HudPlacement.clampedPosition(other.offsetY(), other.anchorY(), getHeight() * other.scale(), windowHeight());
		return Math.round(otherX) == getRoundedX()
				&& Math.round(otherY) == getRoundedY()
				&& Math.abs(other.scale() - getScale()) <= SCALE_EPSILON;
	}

	/** The scale at which the box reaches a side of the window. */
	public final float computeMaxScale() {
		float maxWidthScale = HudPlacement.maxScale(getOffsetX(), getAnchorX(), getWidth(), windowWidth());
		float maxHeightScale = HudPlacement.maxScale(getOffsetY(), getAnchorY(), getHeight(), windowHeight());
		return Math.max(MIN_SCALE, Math.min(maxWidthScale, maxHeightScale));
	}

	private static int windowWidth() {
		return MINECRAFT.getWindow().getGuiScaledWidth();
	}

	private static int windowHeight() {
		return MINECRAFT.getWindow().getGuiScaledHeight();
	}

	public final double getOffsetX() {
		return offsetX.value();
	}

	public final double getOffsetY() {
		return offsetY.value();
	}

	public final AnchorPosition getAnchorX() {
		return anchorX.value();
	}

	public final AnchorPosition getAnchorY() {
		return anchorY.value();
	}

	public final void setPos(double offsetX, double offsetY, AnchorPosition anchorX, AnchorPosition anchorY) {
		this.offsetX.setValue(offsetX);
		this.offsetY.setValue(offsetY);
		this.anchorX.setValue(anchorX);
		this.anchorY.setValue(anchorY);
	}

	public final float getScale() {
		return scale.value();
	}

	public final void setScale(float scale) {
		this.scale.setValue(scale);
	}
}
