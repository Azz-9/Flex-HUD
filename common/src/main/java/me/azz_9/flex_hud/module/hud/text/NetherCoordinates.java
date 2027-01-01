package me.azz_9.flex_hud.module.hud.text;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.START;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.LineHudModule;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.config.ConfigEntry;

/** Where a nether portal leads to: the coordinates of the player on the other side. */
public final class NetherCoordinates extends LineHudModule {

	private static final int NETHER_SCALE = 8;

	private final ConfigEntry<Boolean> onlyInOverworld = config().boolEntry("onlyWhenInOverworld", false);

	public NetherCoordinates() {
		super("nether_coordinates", HudPlacement.at(2, 60, START, START));
	}

	@Override
	protected boolean isShown(HudContext context) {
		if (!super.isShown(context)) return false;
		if (context.preview()) return true;
		if (MINECRAFT.player == null) return false;
		ResourceKey<Level> dimension = MINECRAFT.player.level().dimension();
		return dimension.equals(Level.OVERWORLD) || dimension.equals(Level.NETHER) && !onlyInOverworld.value();
	}

	@Override
	protected String text(HudContext context) {
		LocalPlayer player = MINECRAFT.player;
		if (context.preview() || player == null) return "Nether: 1 -6";
		return text(player.getX(), player.getZ(), player.level().dimension().equals(Level.NETHER));
	}

	static String text(double x, double z, boolean inNether) {
		double scale = inNether ? NETHER_SCALE : 1.0 / NETHER_SCALE;
		return (inNether ? "Overworld: " : "Nether: ") + (int) Math.floor(x * scale) + " " + (int) Math.floor(z * scale);
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		super.addOptions(options);
		options.add(BooleanOption.builder(onlyInOverworld).label(label("only_show_in_overworld")));
	}
}
