package me.azz_9.flex_hud.module.hud.text;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.CENTER;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.START;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;

import org.jspecify.annotations.Nullable;

import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.LineHudModule;

/** The number of days since the world was created. */
public final class DayCounter extends LineHudModule {

	private static final int TICKS_PER_DAY = 24000;

	public DayCounter() {
		super("day_counter", HudPlacement.at(148, 2, CENTER, START));
	}

	@Override
	public @Nullable Tooltip getTooltip() {
		if (!Modules.getInstance().timeChanger.isEnabled()) return null;
		return Tooltip.create(Component.translatable(
				"flex_hud.configuration_screen.module_compatibility_warning",
				Component.translatable("flex_hud.time_changer")
		).withStyle(ChatFormatting.RED));
	}

	@Override
	protected boolean isShown(HudContext context) {
		return super.isShown(context) && (context.preview() || MINECRAFT.level != null);
	}

	@Override
	protected String text(HudContext context) {
		ClientLevel level = context.preview() ? null : MINECRAFT.level;
		long day = level == null ? 5 : level.getOverworldClockTime() / TICKS_PER_DAY;
		return translate("flex_hud.day_counter.hud.prefix") + " " + day;
	}
}
