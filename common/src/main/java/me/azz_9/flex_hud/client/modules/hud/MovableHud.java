package me.azz_9.flex_hud.client.modules.hud;

import java.util.List;

import me.azz_9.flex_hud.module.hud.AnchorMode;
import me.azz_9.flex_hud.module.hud.MovableBox;

/** A module of the HUD whose boxes are moved in the layout editor. */
public interface MovableHud extends HudElement {

	boolean shouldShowInEditLayoutScreen();

	/** Those that are shown with the current options. */
	List<? extends MovableBox> getMovableBoxes();

	AnchorMode getAnchorModeX();

	AnchorMode getAnchorModeY();
}
