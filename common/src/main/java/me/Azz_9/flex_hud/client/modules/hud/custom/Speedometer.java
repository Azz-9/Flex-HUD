package me.Azz_9.flex_hud.client.modules.hud.custom;

import static me.Azz_9.flex_hud.CommonClass.MINECRAFT;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.vehicle.Boat;

import org.jetbrains.annotations.NotNull;

import me.Azz_9.flex_hud.CommonClass;
import me.Azz_9.flex_hud.client.Translatable;
import me.Azz_9.flex_hud.client.config.ConfigRegistry;
import me.Azz_9.flex_hud.client.config.option.ConfigBoolean;
import me.Azz_9.flex_hud.client.config.option.ConfigEnum;
import me.Azz_9.flex_hud.client.config.option.ConfigInteger;
import me.Azz_9.flex_hud.client.gui.Colors;
import me.Azz_9.flex_hud.client.gui.components.config.entries.ColorButtonEntry;
import me.Azz_9.flex_hud.client.gui.components.config.entries.CyclingButtonEntry;
import me.Azz_9.flex_hud.client.gui.components.config.entries.IntFieldEntry;
import me.Azz_9.flex_hud.client.gui.components.config.entries.ToggleButtonEntry;
import me.Azz_9.flex_hud.client.gui.screens.AbstractConfigurationScreen;
import me.Azz_9.flex_hud.client.modules.TickableModule;
import me.Azz_9.flex_hud.client.modules.hud.AbstractTextModule;
import me.Azz_9.flex_hud.client.tickables.SpeedTickable;

public class Speedometer extends AbstractTextModule implements TickableModule {

	private static final long HIDE_DELAY_MS = 2000L;
	private static final long FADE_OUT_DURATION_MS = 2000L;
	private static final long FADE_IN_DURATION_MS = 100L;

	public ConfigInteger digits = new ConfigInteger(1, "flex_hud.speedometer.config.number_of_digits", 0, 16);
	public ConfigBoolean ignoreYSpeed = new ConfigBoolean(false, "flex_hud.speedometer.config.ignore_y_speed");
	public ConfigEnum<SpeedometerUnits> units = new ConfigEnum<>(SpeedometerUnits.class, SpeedometerUnits.MPS, "flex_hud.speedometer.config.selected_unit");
	public ConfigBoolean useKnotInBoat = new ConfigBoolean(false, "flex_hud.speedometer.config.use_knot_when_in_boat");
	public ConfigBoolean hideWhenNotMoving = new ConfigBoolean(false, "flex_hud.speedometer.config.hide_when_not_moving");

	private String formattedSpeed = "";
	private float fadeAlpha = 1.0f;
	private long lastMoveTime = 0;
	private long fadeInStartTime = 0;

	public Speedometer(double defaultOffsetX, double defaultOffsetY, @NotNull AnchorPosition defaultAnchorX, @NotNull AnchorPosition defaultAnchorY) {
		super("speedometer", defaultOffsetX, defaultOffsetY, defaultAnchorX, defaultAnchorY);
		this.enabled.setConfigTextTranslationKey("flex_hud.speedometer.config.enable");

		ConfigRegistry.register(getID(), "digits", digits);
		ConfigRegistry.register(getID(), "units", units);
		ConfigRegistry.register(getID(), "useKnotInBoat", useKnotInBoat);
		ConfigRegistry.register(getID(), "ignoreYSpeed", ignoreYSpeed);
		ConfigRegistry.register(getID(), "hideWhenNotMoving", hideWhenNotMoving);
	}

	@Override
	public void init() {
		setHeight(MINECRAFT.font.lineHeight);
	}

	@Override
	public Component getName() {
		return Component.translatable("flex_hud.speedometer");
	}

	@Override
	public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
		if (shouldNotRender()) {
			return;
		}

		setWidth(formattedSpeed);

		if (hideWhenNotMoving.getValue() && !CommonClass.isEditingLayout) {
			long timeSinceLastMove = System.currentTimeMillis() - lastMoveTime;
			boolean wasHidden = fadeAlpha <= 0.0f;
			if (timeSinceLastMove <= HIDE_DELAY_MS) {
				if (wasHidden) {
					if (fadeInStartTime == 0) {
						fadeInStartTime = System.currentTimeMillis();
					}
					fadeAlpha = Math.min(1.0f, (System.currentTimeMillis() - fadeInStartTime) / (float) FADE_IN_DURATION_MS);
				} else {
					fadeAlpha = Math.min(1.0f, (System.currentTimeMillis() - fadeInStartTime) / (float) FADE_IN_DURATION_MS);
				}
			} else {
				float fadeProgress = (timeSinceLastMove - HIDE_DELAY_MS) / (float) FADE_OUT_DURATION_MS;
				fadeAlpha = Math.max(0.0f, 1.0f - fadeProgress);
				if (fadeAlpha <= 0.0f) {
					fadeInStartTime = 0;
				}
			}

			if (fadeAlpha <= 0.0f) {
				return;
			}
		} else {
			fadeAlpha = 1.0f;
		}

		PoseStack matrices = graphics.pose();
		matrices.pushPose();
		matrices.translate(getRoundedX(), getRoundedY(), 0);
		matrices.scale(getScale(), getScale(), 1);

		drawBackground(0, graphics, getWidth(), getHeight(), fadeAlpha);

		graphics.drawString(MINECRAFT.font, formattedSpeed, 0, 0, Colors.multiplyAlpha(getColor(), fadeAlpha), this.shadow.getValue());

		matrices.popPose();
	}

	@Override
	public AbstractConfigurationScreen getConfigScreen(Screen parent) {
		return new AbstractConfigurationScreen(getName(), parent) {
			@Override
			protected void initContent() {
				if (MINECRAFT.getLanguageManager().getSelected().equals("fr_fr")) {
					buttonWidth = 250;
				} else {
					buttonWidth = 170;
				}

				super.initContent();

				this.addAllEntries(
						new ToggleButtonEntry.Builder()
								.setToggleButtonWidth(buttonWidth)
								.setVariable(enabled)
								.build()
				);
				this.addAllEntries(
						new ToggleButtonEntry.Builder()
								.setToggleButtonWidth(buttonWidth)
								.setVariable(shadow)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.build(),
						new ToggleButtonEntry.Builder()
								.setToggleButtonWidth(buttonWidth)
								.setVariable(chromaColor)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.build()
				);
				this.addAllEntries(
						new ColorButtonEntry.Builder()
								.setColorButtonWidth(buttonWidth)
								.setVariable(color)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.addDependency(this.getConfigList().getLastEntry(), true)
								.build(),
						new ToggleButtonEntry.Builder()
								.setToggleButtonWidth(buttonWidth)
								.setVariable(drawBackground)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.build()
				);
				this.addAllEntries(
						new ColorButtonEntry.Builder()
								.setColorButtonWidth(buttonWidth)
								.setVariable(backgroundColor)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.addDependency(this.getConfigList().getLastEntry(), false)
								.build(),
						new ToggleButtonEntry.Builder()
								.setToggleButtonWidth(buttonWidth)
								.setVariable(hideInF3)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.build(),
						new CyclingButtonEntry.Builder<AnchorMode>()
								.setCyclingButtonWidth(80)
								.setVariable(anchorModeX)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.addObserver((getter) -> setAnchorModeX(anchorModeX.getValue()))
								.build(),
						new CyclingButtonEntry.Builder<AnchorMode>()
								.setCyclingButtonWidth(80)
								.setVariable(anchorModeY)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.addObserver((getter) -> setAnchorModeY(anchorModeY.getValue()))
								.build(),
						new IntFieldEntry.Builder()
								.setIntFieldWidth(20)
								.setVariable(digits)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.build(),
						new ToggleButtonEntry.Builder()
								.setToggleButtonWidth(buttonWidth)
								.setVariable(ignoreYSpeed)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.build(),
						new ToggleButtonEntry.Builder()
								.setToggleButtonWidth(buttonWidth)
								.setVariable(useKnotInBoat)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.build(),
						new CyclingButtonEntry.Builder<SpeedometerUnits>()
								.setCyclingButtonWidth(80)
								.setVariable(units)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.setGetTooltip(
										value -> switch (value) {
											case KPH ->
													Tooltip.create(Component.translatable("flex_hud.speedometer.config.tooltip.kph"));
											case MPH ->
													Tooltip.create(Component.translatable("flex_hud.speedometer.config.tooltip.mph"));
											case MPS ->
													Tooltip.create(Component.translatable("flex_hud.speedometer.config.tooltip.mps"));
											default -> null;
										}
								)
								.build(),
						new ToggleButtonEntry.Builder()
								.setToggleButtonWidth(buttonWidth)
								.setVariable(hideWhenNotMoving)
								.addDependency(this.getConfigList().getFirstEntry(), false)
								.build()
				);
			}
		};
	}

	@Override
	public void tick() {
		LocalPlayer player = MINECRAFT.player;

		double speedBlocksPerTicks = 0;
		if (player != null && !CommonClass.isEditingLayout) {
			if (ignoreYSpeed.getValue()) {
				speedBlocksPerTicks = SpeedTickable.getHorizontalSpeedMeterPerTicks();
			} else {
				speedBlocksPerTicks = SpeedTickable.getSpeedMeterPerTicks();
			}

			if (speedBlocksPerTicks > 0) {
				lastMoveTime = System.currentTimeMillis();
			}
		}

		SpeedometerUnits usedUnit = getUsedUnit();

		String format = "%." + this.digits.getValue() + "f";
		formattedSpeed = String.format(format, usedUnit.convert(speedBlocksPerTicks)) + " " + Component.translatable(usedUnit.getTranslationKey()).getString();
	}

	private SpeedometerUnits getUsedUnit() {
		if (useKnotInBoat.getValue() && MINECRAFT.player != null && MINECRAFT.player.getVehicle() instanceof Boat) {
			return SpeedometerUnits.KNOT;
		}
		return units.getValue();
	}


	public enum SpeedometerUnits implements Translatable {
		MPS("flex_hud.enum.speedometer.units.mps"),
		KPH("flex_hud.enum.speedometer.units.kph"),
		MPH("flex_hud.enum.speedometer.units.mph"),
		KNOT("flex_hud.enum.speedometer.units.knots");

		private static final double MPT_TO_MPS = 20;
		private static final double MPT_TO_KNOT = MPT_TO_MPS * 1.9438452492;
		private static final double MPT_TO_KPH = MPT_TO_MPS * 3.6;
		private static final double MPT_TO_MPH = MPT_TO_MPS * 2.2369362921;

		private final String translationKey;

		SpeedometerUnits(String translationKey) {
			this.translationKey = translationKey;
		}

		@Override
		public String getTranslationKey() {
			return translationKey;
		}

		public double convert(double speedMetersPerTicks) {
			return switch (this) {
				case MPS -> speedMetersPerTicks * MPT_TO_MPS;
				case KPH -> speedMetersPerTicks * MPT_TO_KPH;
				case MPH -> speedMetersPerTicks * MPT_TO_MPH;
				case KNOT -> speedMetersPerTicks * MPT_TO_KNOT;
				default -> throw new IllegalStateException("Unknown speed unit");
			};
		}
	}
}
