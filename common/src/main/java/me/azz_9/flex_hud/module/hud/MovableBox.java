package me.azz_9.flex_hud.module.hud;

import net.minecraft.client.gui.GuiGraphicsExtractor;

import org.joml.Matrix3x2fStack;

import me.azz_9.flex_hud.client.modules.hud.MovableModule;
import me.azz_9.flex_lib.config.ConfigEntry;
import me.azz_9.flex_lib.config.ConfigGroup;

/** A box of the HUD that the player can move and resize, and its place in the config. */
public abstract class MovableBox implements MovableModule {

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

	@Override
	public final double getOffsetX() {
		return offsetX.value();
	}

	@Override
	public final double getOffsetY() {
		return offsetY.value();
	}

	@Override
	public final AnchorPosition getAnchorX() {
		return anchorX.value();
	}

	@Override
	public final AnchorPosition getAnchorY() {
		return anchorY.value();
	}

	@Override
	public final void setPos(double offsetX, double offsetY, AnchorPosition anchorX, AnchorPosition anchorY) {
		this.offsetX.setValue(offsetX);
		this.offsetY.setValue(offsetY);
		this.anchorX.setValue(anchorX);
		this.anchorY.setValue(anchorY);
	}

	@Override
	public final float getScale() {
		return scale.value();
	}

	@Override
	public final void setScale(float scale) {
		this.scale.setValue(scale);
	}
}
