package me.azz_9.flex_hud.module.hud.text;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.START;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.phys.Vec3;

import me.azz_9.flex_hud.client.modules.TickableModule;
import me.azz_9.flex_hud.module.ModuleOptions;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_hud.module.hud.IdleFade;
import me.azz_9.flex_hud.module.hud.LineHudModule;
import me.azz_9.flex_lib.client.config.options.BooleanOption;
import me.azz_9.flex_lib.client.config.options.EnumOption;
import me.azz_9.flex_lib.client.config.options.IntSliderOption;
import me.azz_9.flex_lib.config.ConfigEntry;

/** How fast the player moves. */
public final class Speedometer extends LineHudModule implements TickableModule {

	private final ConfigEntry<Integer> digits = config().intEntry("digits", 1, 0, 16);
	private final ConfigEntry<SpeedUnit> units = config().enumEntry("units", SpeedUnit.MPS);
	private final ConfigEntry<Boolean> useKnotInBoat = config().boolEntry("useKnotInBoat", false);
	private final ConfigEntry<Boolean> ignoreYSpeed = config().boolEntry("ignoreYSpeed", false);
	private final ConfigEntry<Boolean> hideWhenNotMoving = config().boolEntry("hideWhenNotMoving", false);

	private final IdleFade fade = new IdleFade();
	private String speed = "";
	private long lastMove;

	public Speedometer() {
		super("speedometer", HudPlacement.at(2, 70, START, START));
	}

	@Override
	public void tick() {
		LocalPlayer player = MINECRAFT.player;
		if (player == null) return;

		Vec3 movement = player.getKnownSpeed();
		double blocksPerTick = ignoreYSpeed.value() ? movement.horizontalDistance() : movement.length();
		if (blocksPerTick > 0) lastMove = System.currentTimeMillis();
		speed = format(blocksPerTick);
	}

	private String format(double blocksPerTick) {
		boolean inBoat = MINECRAFT.player != null && MINECRAFT.player.getVehicle() instanceof Boat;
		SpeedUnit unit = useKnotInBoat.value() && inBoat ? SpeedUnit.KNOT : units.value();
		return String.format("%." + digits.value() + "f ", unit.convert(blocksPerTick)) + translate(unit.getTranslationKey());
	}

	@Override
	protected String text(HudContext context) {
		return context.preview() ? format(0) : speed;
	}

	@Override
	protected float opacity(HudContext context) {
		if (context.preview() || !hideWhenNotMoving.value()) return 1;
		return fade.opacity(System.currentTimeMillis(), lastMove);
	}

	@Override
	protected void addOptions(ModuleOptions options) {
		super.addOptions(options);
		options.add(IntSliderOption.builder(digits).label(label("number_of_digits")));
		options.add(BooleanOption.builder(ignoreYSpeed).label(label("ignore_y_speed")));
		options.add(BooleanOption.builder(useKnotInBoat).label(label("use_knot_when_in_boat")));
		options.add(EnumOption.builder(units).label(label("selected_unit")).tooltip(SpeedUnit::tooltipKey));
		options.add(BooleanOption.builder(hideWhenNotMoving).label(label("hide_when_not_moving")));
	}
}
