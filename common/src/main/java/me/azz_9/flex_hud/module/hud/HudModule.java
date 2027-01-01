package me.azz_9.flex_hud.module.hud;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.List;

/** A module that draws itself, with the elements it puts in its boxes. */
public abstract class HudModule extends BoxedHudModule<HudBox> {

	protected HudModule(String id, HudPlacement defaultPlacement) {
		this(id, defaultPlacement, false);
	}

	protected HudModule(String id, HudPlacement defaultPlacement, boolean enabledByDefault) {
		this(id, List.of(defaultPlacement), enabledByDefault);
	}

	/** A module with one box for each placement. Their order is the one of the config file: it cannot change. */
	protected HudModule(String id, List<HudPlacement> defaultPlacements, boolean enabledByDefault) {
		super(id, defaultPlacements, enabledByDefault, true, HudBox::new);
	}

	/** Gives a box the look the player chose for the module, before {@link #update}. */
	protected void applyLook(HudBox box, HudContext context) {
	}

	/** Puts the current values in the boxes, before each frame. An element that is given what it already has costs nothing. */
	protected abstract void update(HudContext context);

	/** Makes the boxes ready to be drawn. */
	final void prepare(HudContext context) {
		for (HudBox box : usedBoxes()) applyLook(box, context);
		update(context);
	}

	@Override
	public final void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		HudContext context = HudContext.current();
		if (!isShown(context)) return;
		prepare(context);
		for (HudBox box : usedBoxes()) box.render(graphics);
	}
}
