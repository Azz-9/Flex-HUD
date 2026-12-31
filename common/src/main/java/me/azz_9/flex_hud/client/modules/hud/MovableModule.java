package me.azz_9.flex_hud.client.modules.hud;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;

import me.azz_9.flex_hud.client.gui.components.MovableWidget;
import me.azz_9.flex_hud.module.hud.HudPlacement;

public interface MovableModule {
	int getWidth();

	int getHeight();

	default double getScaledWidth() {
		return getWidth() * getScale();
	}

	default double getScaledHeight() {
		return getHeight() * getScale();
	}

	double getOffsetX();

	double getOffsetY();

	AbstractMovableModule.AnchorPosition getAnchorX();

	AbstractMovableModule.AnchorPosition getAnchorY();

	default float getX() {
		return HudPlacement.clampedPosition(getOffsetX(), getAnchorX(), getScaledWidth(), MINECRAFT.getWindow().getGuiScaledWidth());
	}

	default float getY() {
		return HudPlacement.clampedPosition(getOffsetY(), getAnchorY(), getScaledHeight(), MINECRAFT.getWindow().getGuiScaledHeight());
	}

	default void setX(double x, AbstractMovableModule.AnchorMode modeX) {
		int screenWidth = MINECRAFT.getWindow().getGuiScaledWidth();
		AbstractMovableModule.AnchorPosition anchor = modeX.isFixed()
				? modeX.toAnchorPosition()
				: HudPlacement.closestAnchor(x, getScaledWidth(), screenWidth);

		setPos(HudPlacement.offsetOf(x, anchor, getScaledWidth(), screenWidth), getOffsetY(), anchor, getAnchorY());
	}

	default void setY(double y, AbstractMovableModule.AnchorMode modeY) {
		int screenHeight = MINECRAFT.getWindow().getGuiScaledHeight();
		AbstractMovableModule.AnchorPosition anchor = modeY.isFixed()
				? modeY.toAnchorPosition()
				: HudPlacement.closestAnchor(y, getScaledHeight(), screenHeight);

		setPos(getOffsetX(), HudPlacement.offsetOf(y, anchor, getScaledHeight(), screenHeight), getAnchorX(), anchor);
	}

	default int getRoundedX() {
		return Math.round(getX());
	}

	default int getRoundedY() {
		return Math.round(getY());
	}

	void setPos(double offsetX, double offsetY, AbstractMovableModule.AnchorPosition anchorX, AbstractMovableModule.AnchorPosition anchorY);

	float getScale();

	default float computeMaxScale() {
		float maxWidthScale = HudPlacement.maxScale(getOffsetX(), getAnchorX(), getWidth(), MINECRAFT.getWindow().getGuiScaledWidth());
		float maxHeightScale = HudPlacement.maxScale(getOffsetY(), getAnchorY(), getHeight(), MINECRAFT.getWindow().getGuiScaledHeight());

		return Math.max(MovableWidget.MIN_SCALE, Math.min(maxWidthScale, maxHeightScale));
	}

	void setScale(float scale);
}
