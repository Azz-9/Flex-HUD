package me.azz_9.flex_hud.module.hud.text;

import org.jspecify.annotations.Nullable;

import me.azz_9.flex_lib.client.ITranslatable;

/** In what a speed is written. The names are those of the config file. */
public enum SpeedUnit implements ITranslatable {
	MPS("mps", "mps", 1),
	KPH("kph", "kph", 3.6),
	MPH("mph", "mph", 2.2369362921),
	KNOT("knots", null, 1.9438452492);

	private static final int TICKS_PER_SECOND = 20;

	private final String translationKey;
	private final @Nullable String tooltipKey;
	private final double perMeterPerSecond;

	SpeedUnit(String key, @Nullable String tooltip, double perMeterPerSecond) {
		this.translationKey = "flex_hud.enum.speedometer.units." + key;
		this.tooltipKey = tooltip == null ? null : "flex_hud.speedometer.config.tooltip." + tooltip;
		this.perMeterPerSecond = perMeterPerSecond;
	}

	@Override
	public String getTranslationKey() {
		return translationKey;
	}

	/** Null when the name of the unit is already in full. */
	@Nullable String tooltipKey() {
		return tooltipKey;
	}

	public double convert(double blocksPerTick) {
		return blocksPerTick * TICKS_PER_SECOND * perMeterPerSecond;
	}
}
