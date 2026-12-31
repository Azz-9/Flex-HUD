package me.azz_9.flex_hud.module.hud.text;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.START;

import net.minecraft.world.level.LightLayer;

import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.LineHudModule;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.config.ConfigEntry;

/** The light of the blocks where the player is: the monsters appear where there is none. */
public final class LightLevel extends LineHudModule {

	private static final int PREVIEW_LEVEL = 7;

	private final ConfigEntry<Boolean> dynamicColor = config().boolEntry("colorDependsOnLightLevel", true);

	public LightLevel() {
		super("light_level", HudPlacement.at(2, 112, START, START));
	}

	@Override
	protected boolean isShown(HudContext context) {
		return super.isShown(context) && (context.preview() || MINECRAFT.level != null && MINECRAFT.player != null);
	}

	private static int level(HudContext context) {
		if (context.preview() || MINECRAFT.level == null || MINECRAFT.player == null) return PREVIEW_LEVEL;
		return MINECRAFT.level.getBrightness(LightLayer.BLOCK, MINECRAFT.player.blockPosition());
	}

	@Override
	protected String text(HudContext context) {
		return translate("flex_hud.light_level") + ": " + level(context);
	}

	@Override
	protected int textColor(HudContext context) {
		return dynamicColor.value() ? colorOf(level(context)) : super.textColor(context);
	}

	static int colorOf(int level) {
		if (level <= 0) return 0xffff0000;
		if (level <= 7) return 0xffff7f00;
		if (level <= 11) return 0xffffff00;
		return 0xffffffff;
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		super.addOptions(options);
		options.add(BooleanOption.builder(dynamicColor).label("flex_hud.light_level.color_depends_on_light_level"));
	}
}
