package me.azz_9.flex_hud.module.hud.text;

import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.END;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.START;

import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.IdleFade;
import me.azz_9.flex_hud.module.hud.LineHudModule;
import me.azz_9.flex_hud.utils.CpsUtils;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.config.ConfigEntry;

/** How many times the player clicked in the last second. */
public final class Cps extends LineHudModule {

	private final ConfigEntry<Boolean> showLeftClick = config().boolEntry("showLeftClick", true);
	private final ConfigEntry<Boolean> showRightClick = config().boolEntry("showRightClick", true);
	private final ConfigEntry<Boolean> showSuffix = config().boolEntry("showSuffix", true);
	private final ConfigEntry<Boolean> hideWhenNotClicking = config().boolEntry("hideWhenNotClicking", false);

	private final IdleFade fade = new IdleFade();
	private long lastClick;

	public Cps() {
		super("cps", HudPlacement.at(-80, 2, END, START));
	}

	@Override
	protected String text(HudContext context) {
		boolean left = showLeftClick.value();
		boolean right = showRightClick.value();
		if (!left && !right) return "";
		return (left ? CpsUtils.getLeftCps() : "")
				+ (left && right ? " | " : "")
				+ (right ? CpsUtils.getRightCps() : "")
				+ (showSuffix.value() ? " CPS" : "");
	}

	@Override
	protected float opacity(HudContext context) {
		if (context.preview() || !hideWhenNotClicking.value()) return 1;
		// the clicks are forgotten after a second
		if (showLeftClick.value()) lastClick = Math.max(lastClick, CpsUtils.getLastLeftClickTime());
		if (showRightClick.value()) lastClick = Math.max(lastClick, CpsUtils.getLastRightClickTime());
		return fade.opacity(System.currentTimeMillis(), lastClick);
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		super.addOptions(options);
		options.add(BooleanOption.builder(showLeftClick).label(label("show_left_click")));
		options.add(BooleanOption.builder(showRightClick).label(label("show_right_click")));
		options.add(BooleanOption.builder(showSuffix).label(label("show_suffix")));
		options.add(BooleanOption.builder(hideWhenNotClicking).label(label("hide_when_not_clicking")));
	}
}
