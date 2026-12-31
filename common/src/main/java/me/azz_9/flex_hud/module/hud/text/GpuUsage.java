package me.azz_9.flex_hud.module.hud.text;

import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.START;

import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

import me.azz_9.flex_hud.client.tickables.GpuUsageTickable;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.LineHudModule;

/** How busy the graphics card is with the game. */
public final class GpuUsage extends LineHudModule {

	public GpuUsage() {
		super("gpu_usage", HudPlacement.at(75, 22, START, START));
	}

	@Override
	public Tooltip getTooltip() {
		return Tooltip.create(Component.translatable("flex_hud.gpu_usage.tooltip"));
	}

	@Override
	protected String text(HudContext context) {
		return "GPU: " + Math.round(GpuUsageTickable.getGpuUsagePercentage()) + "%";
	}
}
