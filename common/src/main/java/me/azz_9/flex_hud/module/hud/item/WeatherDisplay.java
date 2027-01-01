package me.azz_9.flex_hud.module.hud.item;

import static me.azz_9.flex_hud.CommonClass.MINECRAFT;
import static me.azz_9.flex_hud.Constants.MOD_ID;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.END;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import org.jspecify.annotations.Nullable;

import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.module.hud.BackgroundHudModule;
import me.azz_9.flex_hud.module.hud.HudContext;
import me.azz_9.flex_hud.module.hud.HudPlacement;
import me.azz_9.flex_lib.client.component.image.SpriteImg;
import me.azz_9.flex_lib.client.style.StyleProperties;
import me.azz_9.flex_lib.client.style.length.Length;

/** An icon of the weather, by day or by night. Nothing where there is no sky. */
public final class WeatherDisplay extends BackgroundHudModule {

	private static final int ICON_SIZE = 16;

	private static final int DAY_LENGTH = 24000;
	private static final int NIGHT_START = 12750;
	private static final int NIGHT_END = 23250;

	private final SpriteImg icon = new SpriteImg(Weather.DAY_CLEAR.sprite);
	private Weather shown = Weather.DAY_CLEAR;

	public WeatherDisplay() {
		super("weather_display", HudPlacement.at(-4, -4, END, END));
		icon.declaredStyle()
				.set(StyleProperties.WIDTH, Length.px(ICON_SIZE))
				.set(StyleProperties.HEIGHT, Length.px(ICON_SIZE));
		box().content().add(icon);
	}

	@Override
	protected boolean isShown(HudContext context) {
		if (!super.isShown(context)) return false;
		ClientLevel level = MINECRAFT.level;
		return context.preview() || level != null && level.dimensionType().hasSkyLight() && !level.dimensionType().hasCeiling();
	}

	@Override
	protected void update(HudContext context) {
		ClientLevel level = MINECRAFT.level;
		Weather weather = context.preview() || level == null
				? Weather.DAY_CLEAR
				: Weather.of(level.getOverworldClockTime(), level.isRaining(), level.isThundering());
		if (weather == shown) return;
		shown = weather;
		icon.setSprite(weather.sprite);
	}

	@Override
	public @Nullable Tooltip getTooltip() {
		if (!Modules.getInstance().weatherChanger.enabled.getValue()) return null;
		return Tooltip.create(Component.translatable(
				"flex_hud.configuration_screen.module_compatibility_warning",
				Component.translatable("flex_hud.weather_changer")
		).withStyle(ChatFormatting.RED));
	}

	enum Weather {
		DAY_CLEAR("day_clear"),
		DAY_RAIN("day_rainy"),
		DAY_THUNDER("day_thunder"),
		NIGHT_CLEAR("night_clear"),
		NIGHT_RAIN("night_rainy"),
		NIGHT_THUNDER("night_thunder");

		private final Identifier sprite;

		Weather(String icon) {
			sprite = Identifier.fromNamespaceAndPath(MOD_ID, "hud/weather_icons/" + icon);
		}

		static Weather of(long clockTime, boolean raining, boolean thundering) {
			long timeOfDay = clockTime % DAY_LENGTH;
			boolean night = timeOfDay >= NIGHT_START && timeOfDay <= NIGHT_END;
			if (thundering) return night ? NIGHT_THUNDER : DAY_THUNDER;
			if (raining) return night ? NIGHT_RAIN : DAY_RAIN;
			return night ? NIGHT_CLEAR : DAY_CLEAR;
		}
	}
}
