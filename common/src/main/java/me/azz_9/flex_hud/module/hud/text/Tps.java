package me.azz_9.flex_hud.module.hud.text;

import static me.azz_9.flex_hud.module.hud.AnchorPosition.START;

import net.minecraft.util.ARGB;

import me.azz_9.flex_hud.client.gui.Colors;
import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.LineHudModule;
import me.azz_9.flex_hud.utils.TpsUtils;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.client.config.options.IntSliderOption;
import me.azz_9.flex_lib.config.ConfigEntry;

/** How many ticks the server runs per second. */
public final class Tps extends LineHudModule {

	private static final double FULL_SPEED = 20;

	private final ConfigEntry<Integer> digits = config().intEntry("digits", 1, 0, 16);
	private final ConfigEntry<Boolean> dynamicColor = config().boolEntry("dynamicColor", true);

	private double shownTps = Double.NaN;
	private int shownDigits;
	private String text = "";

	public Tps() {
		super("tps", HudPlacement.at(200, 12, START, START));
	}

	private static double tps(HudContext context) {
		return context.preview() ? FULL_SPEED : TpsUtils.getAverageTps();
	}

	@Override
	protected String text(HudContext context) {
		double tps = tps(context);
		if (tps != shownTps || digits.value() != shownDigits) {
			shownTps = tps;
			shownDigits = digits.value();
			text = String.format("%." + shownDigits + "f TPS", tps);
		}
		return text;
	}

	@Override
	protected int textColor(HudContext context) {
		if (!dynamicColor.value()) return super.textColor(context);
		return ARGB.srgbLerp((float) (tps(context) / FULL_SPEED), Colors.RED, Colors.GREEN);
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		super.addOptions(options);
		options.add(IntSliderOption.builder(digits).label("flex_hud.speedometer.config.number_of_digits"));
		options.add(BooleanOption.builder(dynamicColor).label(label("dynamic_color")));
	}
}
