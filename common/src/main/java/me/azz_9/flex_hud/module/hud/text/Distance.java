package me.azz_9.flex_hud.module.hud.text;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.CENTER;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.START;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import me.azz_9.flex_hud.client.modules.TickableModule;
import me.azz_9.flex_hud.client.tickables.RaycastTickable;
import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.LineHudModule;
import me.azz_9.flex_lib.client.config.options.IntSliderOption;
import me.azz_9.flex_lib.config.ConfigEntry;

/** How far the block that the player looks at is. */
public final class Distance extends LineHudModule implements TickableModule {

	private static final double PREVIEW_DISTANCE = 20;

	private final ConfigEntry<Integer> digits = config().intEntry("digits", 0, 0, 16);

	private String distance = "";

	public Distance() {
		super("distance", HudPlacement.at(0, 50, CENTER, START));
	}

	@Override
	protected boolean isShown(HudContext context) {
		return super.isShown(context) && (context.preview() || MINECRAFT.getCameraEntity() != null);
	}

	@Override
	public void tick() {
		HitResult hit = RaycastTickable.getHitResult();
		Entity camera = MINECRAFT.getCameraEntity();
		if (camera == null || MINECRAFT.player == null || hit == null) return;

		if (hit.getType() == HitResult.Type.MISS) {
			distance = "[∞]";
		} else if (hit.getType() == HitResult.Type.BLOCK) {
			Vec3 eyes = camera.getPosition(0).add(0, camera.getEyeHeight(MINECRAFT.player.getPose()), 0);
			distance = format(hit.getLocation().distanceTo(eyes));
		}
	}

	private String format(double blocks) {
		return String.format("[%." + digits.value() + "f]", blocks);
	}

	@Override
	protected String text(HudContext context) {
		return context.preview() ? format(PREVIEW_DISTANCE) : distance;
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		super.addOptions(options);
		options.add(IntSliderOption.builder(digits).label(label("number_of_digits")));
	}
}
