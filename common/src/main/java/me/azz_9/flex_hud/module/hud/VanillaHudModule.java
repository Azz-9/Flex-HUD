package me.azz_9.flex_hud.module.hud;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.List;

/**
 * A module that moves and changes something the game already shows. The game still draws it: a mixin does it in the box
 * of the module, and gives the box its size.
 */
public abstract class VanillaHudModule extends BoxedHudModule<VanillaBox> {

	/** A module with one box for each placement. Their order is the one of the config file: it cannot change. */
	protected VanillaHudModule(String id, HudPlacement... defaultPlacements) {
		// the game shows all of them with the debug screen
		super(id, List.of(defaultPlacements), false, false, VanillaBox::new);
	}

	/** Whether the game must not draw it. */
	public final boolean isHidden() {
		return isActive() && !isShown(HudContext.current());
	}

	/** Whether the game must draw an example, for the layout editor, rather than what there is in the world. */
	public final boolean isExample() {
		HudContext context = HudContext.current();
		return context.preview() && isShown(context);
	}

	@Override
	public final boolean shouldShowInEditLayoutScreen() {
		return isShown(new HudContext(true));
	}

	/** Nothing in a world, where the game draws it by itself. */
	@Override
	public final void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		if (MINECRAFT.level == null) renderOutsideWorld(graphics);
	}

	/** Draws the example of the layout editor when it is opened from the main menu. */
	protected abstract void renderOutsideWorld(GuiGraphicsExtractor graphics);

	@Override
	public final boolean shouldRunSpeedTest() {
		return MINECRAFT.level == null;
	}
}
