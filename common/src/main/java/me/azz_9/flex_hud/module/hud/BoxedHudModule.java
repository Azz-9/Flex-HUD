package me.azz_9.flex_hud.module.hud;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;

import java.util.List;
import java.util.stream.IntStream;

import me.azz_9.flex_hud.client.modules.hud.MovableHud;
import me.azz_9.flex_hud.client.modules.hud.MovableModule;
import me.azz_9.flex_hud.module.Module;
import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_lib.client.config.TrackableChanges;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.client.config.options.EnumOption;
import me.azz_9.flex_lib.config.ConfigEntry;
import me.azz_9.flex_lib.config.ConfigGroup;

/** A module shown in the HUD, in a box that the player can move, or in several ones. */
public abstract class BoxedHudModule<B extends MovableBox> extends Module implements MovableHud {

	@FunctionalInterface
	interface BoxFactory<B> {
		B create(ConfigGroup config, String keySuffix, HudPlacement defaultPlacement);
	}

	private final ConfigEntry<Boolean> hideInF3;
	private final ConfigEntry<AnchorMode> anchorModeX;
	private final ConfigEntry<AnchorMode> anchorModeY;
	private final List<B> boxes;

	/** One box for each placement. Their order is the one of the config file: it cannot change. */
	BoxedHudModule(String id, List<HudPlacement> defaultPlacements, boolean enabledByDefault, boolean hiddenInF3ByDefault, BoxFactory<B> factory) {
		super(id, enabledByDefault);
		hideInF3 = config().boolEntry("hideInF3", hiddenInF3ByDefault);
		anchorModeX = config().enumEntry("anchorModeX", AnchorMode.AUTO);
		anchorModeY = config().enumEntry("anchorModeY", AnchorMode.AUTO);
		boxes = IntStream.range(0, defaultPlacements.size())
				.mapToObj(i -> factory.create(config(), defaultPlacements.size() == 1 ? "" : "-" + i, defaultPlacements.get(i)))
				.toList();
	}

	/** The box of the module, or the first one. */
	public final B box() {
		return boxes.getFirst();
	}

	protected final List<B> boxes() {
		return boxes;
	}

	/** Those that are used with the current options, for a module that does not always need them all. */
	protected List<B> usedBoxes() {
		return boxes;
	}

	/** Whether there is something to show. Overrides call it: it is false while the player hides the module. */
	protected boolean isShown(HudContext context) {
		return isActive() && (context.preview() || !hideInF3.value() || !MINECRAFT.debugEntries.isOverlayVisible());
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		options.add(BooleanOption.builder(hideInF3).label("flex_hud.global.config.hide_in_f3"));
		// the boxes stay where they are, but are measured from another side of the window
		options.add(EnumOption.builder(anchorModeX).label("flex_hud.global.config.anchor_mode_x"))
				.addWorkingValueListener(mode -> boxes.forEach(box -> box.setX(box.getX(), mode)));
		options.add(EnumOption.builder(anchorModeY).label("flex_hud.global.config.anchor_mode_y"))
				.addWorkingValueListener(mode -> boxes.forEach(box -> box.setY(box.getY(), mode)));
		for (B box : boxes) options.track(new PlacementChanges(box));
	}

	/** Puts the box back where it was. After the anchor modes, that change its placement when they are undone. */
	private static final class PlacementChanges implements TrackableChanges {
		private final MovableBox box;
		private HudPlacement saved;

		private PlacementChanges(MovableBox box) {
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
	public boolean shouldShowInEditLayoutScreen() {
		return isActive();
	}

	@Override
	public final List<? extends MovableModule> getMovableBoxes() {
		return usedBoxes();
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
