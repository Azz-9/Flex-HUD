package me.azz_9.flex_hud.module.hud.text;

import static me.azz_9.flex_hud.module.hud.AnchorPosition.START;

import net.minecraft.network.chat.Component;

import me.azz_9.flex_hud.CommonClass;
import me.azz_9.flex_hud.client.modules.TickableModule;
import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.LineHudModule;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.config.ConfigEntry;

/** The time since the game was started. */
public final class Playtime extends LineHudModule implements TickableModule {

	private final ConfigEntry<Boolean> showPrefix = config().boolEntry("showPrefix", true);

	private long shownSeconds = -1;
	private boolean shownPrefix;
	private String playtime = "";

	public Playtime() {
		super("playtime", HudPlacement.at(2, 100, START, START));
	}

	@Override
	public void tick() {
		long seconds = (System.currentTimeMillis() - CommonClass.getLaunchTime()) / 1000;
		if (seconds == shownSeconds && showPrefix.value() == shownPrefix) return;
		shownSeconds = seconds;
		shownPrefix = showPrefix.value();
		String elapsed = format(seconds);
		playtime = showPrefix.value() ? Component.translatable("flex_hud.playtime.hud.format", elapsed).getString() : elapsed;
	}

	static String format(long seconds) {
		return String.format("%d:%02d:%02d", seconds / 3600, seconds / 60 % 60, seconds % 60);
	}

	@Override
	protected String text(HudContext context) {
		return playtime;
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		super.addOptions(options);
		options.add(BooleanOption.builder(showPrefix).label(label("show_prefix")));
	}
}
