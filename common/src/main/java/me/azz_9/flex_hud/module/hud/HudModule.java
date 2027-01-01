package me.azz_9.flex_hud.module.hud;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.List;

import me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorMode;
import me.azz_9.flex_hud.client.modules.hud.MovableHud;
import me.azz_9.flex_hud.client.modules.hud.MovableModule;
import me.azz_9.flex_hud.module.Module;
import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_lib.client.config.TrackableChanges;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.client.config.options.EnumOption;
import me.azz_9.flex_lib.config.ConfigEntry;

/** A module shown in the HUD, in a {@link HudBox} that the player can move. */
public abstract class HudModule extends Module implements MovableHud {

	private final HudBox box;
	private final ConfigEntry<Boolean> hideInF3 = config().boolEntry("hideInF3", true);
	private final ConfigEntry<AnchorMode> anchorModeX = config().enumEntry("anchorModeX", AnchorMode.AUTO);
	private final ConfigEntry<AnchorMode> anchorModeY = config().enumEntry("anchorModeY", AnchorMode.AUTO);

	protected HudModule(String id, HudPlacement defaultPlacement) {
		this(id, defaultPlacement, false);
	}

	protected HudModule(String id, HudPlacement defaultPlacement, boolean enabledByDefault) {
		super(id, enabledByDefault);
		box = new HudBox(config(), defaultPlacement);
	}

	protected final HudBox box() {
		return box;
	}

	/** Whether there is something to show. Overrides call it: it is false while the player hides the module. */
	protected boolean isShown(HudContext context) {
		return isActive() && (context.preview() || !hideInF3.value() || !MINECRAFT.debugEntries.isOverlayVisible());
	}

	/** Puts the current values in the box, before each frame. An element that is given what it already has costs nothing. */
	protected abstract void update(HudContext context);

	@Override
	public final void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		HudContext context = HudContext.current();
		if (!isShown(context)) return;
		update(context);
		box.render(graphics);
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		options.add(BooleanOption.builder(hideInF3).label("flex_hud.global.config.hide_in_f3"));
		// the box stays where it is, but is measured from another side of the window
		options.add(EnumOption.builder(anchorModeX).label("flex_hud.global.config.anchor_mode_x"))
				.addWorkingValueListener(mode -> box.setX(box.getX(), mode));
		options.add(EnumOption.builder(anchorModeY).label("flex_hud.global.config.anchor_mode_y"))
				.addWorkingValueListener(mode -> box.setY(box.getY(), mode));
		options.track(new PlacementChanges(box));
	}

	/** Puts the box back where it was. After the anchor modes, that change its placement when they are undone. */
	private static final class PlacementChanges implements TrackableChanges {
		private final HudBox box;
		private HudPlacement saved;

		private PlacementChanges(HudBox box) {
			this.box = box;
			this.saved = box.placement();
		}

		/** Never by itself: the anchor modes tell it. */
		@Override
		public boolean hasChanged() {
			return false;
		}

		@Override
		public void revertChanges() {
			box.setPlacement(saved);
		}

		@Override
		public void commitChanges() {
			saved = box.placement();
		}
	}

	@Override
	public final boolean shouldShowInEditLayoutScreen() {
		return isActive();
	}

	@Override
	public final List<? extends MovableModule> getMovableBoxes() {
		return List.of(box);
	}

	@Override
	public final AnchorMode getAnchorModeX() {
		return anchorModeX.value();
	}

	@Override
	public final AnchorMode getAnchorModeY() {
		return anchorModeY.value();
	}
}
