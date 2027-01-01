package me.azz_9.flex_hud.module.hud;

import me.azz_9.flex_hud.CommonClass;

/**
 * For what a module is drawn.
 *
 * @param preview whether it shows example values, in the layout editor: the same ones each time, even outside of a world
 */
public record HudContext(boolean preview) {

	/** What the game shows now. */
	static HudContext current() {
		return new HudContext(CommonClass.isEditingLayout);
	}
}
