package me.azz_9.flex_hud.module.other;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;

import net.minecraft.ChatFormatting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.PrimedTnt;

import me.azz_9.flex_hud.client.modules.TickableModule;
import me.azz_9.flex_hud.module.Module;
import me.azz_9.flex_hud.module.ModuleOptions;

/** Writes above each primed TNT around the player how long it has left. */
public final class TntCountdown extends Module implements TickableModule {

	private static final int DISTANCE = 20;
	private static final int TICKS_PER_SECOND = 20;

	public TntCountdown() {
		super("tnt_countdown", false);
	}

	@Override
	public void tick() {
		LocalPlayer player = MINECRAFT.player;
		if (player == null) return;

		for (PrimedTnt tnt : player.level().getEntitiesOfClass(PrimedTnt.class, player.getBoundingBox().inflate(DISTANCE))) {
			tnt.setCustomName(timeLeft(tnt.getFuse()));
			if (!tnt.isCustomNameVisible()) tnt.setCustomNameVisible(true);
		}
	}

	static Component timeLeft(int fuse) {
		int seconds = fuse / TICKS_PER_SECOND;
		int hundredths = fuse % TICKS_PER_SECOND * 100 / TICKS_PER_SECOND;
		return Component.literal(seconds + String.format(".%02d", hundredths)).withStyle(switch (seconds) {
			case 0 -> ChatFormatting.RED;
			case 1 -> ChatFormatting.GOLD;
			case 2 -> ChatFormatting.YELLOW;
			default -> ChatFormatting.WHITE;
		});
	}

	@Override
	protected void addOptions(ModuleOptions options) {
	}
}
