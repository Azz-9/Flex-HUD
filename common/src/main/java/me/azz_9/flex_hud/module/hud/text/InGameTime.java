package me.azz_9.flex_hud.module.hud.text;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.END;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.START;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

import org.jspecify.annotations.Nullable;

import java.time.LocalTime;

import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;

/** The time of the world: a day of the overworld, from the sunrise at 6. */
public final class InGameTime extends TimeHudModule {

	private static final int TICKS_PER_DAY = 24000;
	private static final int TICKS_PER_HOUR = 1000;
	private static final int SUNRISE_HOUR = 6;
	private static final double SECONDS_PER_TICK = 3.6;

	public InGameTime() {
		super("in_game_time", HudPlacement.at(-5, 2, END, START), "hh:mm");
	}

	@Override
	LocalTime time(HudContext context) {
		if (context.preview() || MINECRAFT.level == null) return LocalTime.NOON;
		return timeOf(MINECRAFT.level.getOverworldClockTime());
	}

	static LocalTime timeOf(long worldTicks) {
		long ticks = (worldTicks + SUNRISE_HOUR * TICKS_PER_HOUR) % TICKS_PER_DAY;
		return LocalTime.MIDNIGHT.plusSeconds(Math.round(ticks * SECONDS_PER_TICK));
	}

	@Override
	public @Nullable Tooltip getTooltip() {
		if (!Modules.getInstance().timeChanger.isEnabled()) return null;
		return Tooltip.create(Component.translatable(
				"flex_hud.configuration_screen.module_compatibility_warning",
				Component.translatable("flex_hud.time_changer")
		).withStyle(ChatFormatting.RED));
	}
}
