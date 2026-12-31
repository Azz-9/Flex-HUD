package me.azz_9.flex_hud.module.hud.text;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.END;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.START;

import net.minecraft.util.ARGB;

import me.azz_9.flex_hud.client.gui.Colors;
import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.LineHudModule;
import me.azz_9.flex_hud.utils.PingUtils;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.config.ConfigEntry;

/** How long a message takes to go to the server and back. */
public final class Ping extends LineHudModule {

	private final ConfigEntry<Boolean> hideWhenOffline = config().boolEntry("hideWhenOffline", true);
	private final ConfigEntry<Boolean> dynamicColor = config().boolEntry("dynamicColor", true);

	public Ping() {
		super("ping", HudPlacement.at(-129, 2, END, START));
	}

	@Override
	protected boolean isShown(HudContext context) {
		if (!super.isShown(context)) return false;
		return context.preview() || MINECRAFT.player != null && (isOnline() || !hideWhenOffline.value());
	}

	private static boolean isOnline() {
		return MINECRAFT.getCurrentServer() != null;
	}

	@Override
	protected String text(HudContext context) {
		if (context.preview()) return "20 ms";
		return isOnline() ? PingUtils.getPing() + " ms" : translate("flex_hud.ping.hud.offline");
	}

	@Override
	protected int textColor(HudContext context) {
		if (context.preview() || !isOnline() || !dynamicColor.value()) return super.textColor(context);
		return ARGB.srgbLerp(PingUtils.getPing() / 1000f, Colors.GREEN, Colors.RED);
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		super.addOptions(options);
		options.add(BooleanOption.builder(hideWhenOffline).label(label("hide_when_offline")));
		options.add(BooleanOption.builder(dynamicColor).label(label("dynamic_color")));
	}
}
