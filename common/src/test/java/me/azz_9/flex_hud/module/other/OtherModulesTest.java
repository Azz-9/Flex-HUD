package me.azz_9.flex_hud.module.other;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.Bootstrap;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalTime;
import java.util.List;

import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.module.Module;
import me.azz_9.flex_hud.screen.ModuleConfigScreen;
import me.azz_9.flex_hud.screen.MovedModuleScreen;
import me.azz_9.flex_hud.testing.FakeMinecraft;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexNode;
import me.azz_9.flex_lib.client.component.button.FlexButton;
import me.azz_9.flex_lib.client.config.ConfigOption;
import me.azz_9.flex_lib.client.screen.FlexScreen;
import me.azz_9.flex_lib.config.ConfigEntry;

/** The modules that are not on the HUD. */
class OtherModulesTest {

	private final Modules modules = Modules.getInstance(false);

	/** The sound of the buttons is in a registry. */
	@BeforeAll
	static void loadRegistries() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@BeforeEach
	void openAWindow() {
		FakeMinecraft.install(640, 360);
	}

	@AfterEach
	void restoreTheDefaultValues() {
		for (String id : List.of("weather_changer", "time_changer", "tnt_countdown")) {
			FlexHudConfig.FILE.group(id).entries().values().forEach(ConfigEntry::resetToDefault);
		}
	}

	private static List<ConfigOption<?>> options(Module module) {
		ModuleConfigScreen screen = (ModuleConfigScreen) module.getConfigScreen(null);
		screen.init(Minecraft.getInstance(), 640, 360);
		return screen.session().options();
	}

	@SuppressWarnings("unchecked")
	private static <T> void choose(ConfigOption<?> option, T value) {
		((ConfigOption<T>) option).setWorkingValue(value);
	}

	@ParameterizedTest
	@CsvSource({
		"00:00, 18000",
		"05:59, 23983",
		"06:00, 0",
		"12:00, 6000",
		"12:30, 6500",
		"23:59, 17983"
	})
	void theRealTimeIsInTicks(LocalTime time, long ticks) {
		assertEquals(ticks, TimeChanger.toTicks(time));
	}

	/** In the order of the screen: the module, the real time, the slider. */
	@Test
	void theSliderOfTheTimeIsOffWithTheRealTime() {
		List<ConfigOption<?>> options = options(modules.timeChanger);
		choose(options.get(0), true);
		choose(options.get(2), 13000);
		assertTrue(modules.timeChanger.isActive());
		assertEquals(13000, modules.timeChanger.time());

		choose(options.get(1), true);
		assertFalse(options.get(2).isEnabled());
	}

	@Test
	void eachWeatherHasItsRainAndItsThunder() {
		ConfigOption<?> weather = options(modules.weatherChanger).get(1);
		Object[] values = weather.defaultValue().getClass().getEnumConstants();
		float[][] expected = {{0, 0}, {1, 0}, {1, 1}};
		for (int i = 0; i < values.length; i++) {
			choose(weather, values[i]);
			assertEquals(expected[i][0], modules.weatherChanger.rainLevel(), values[i].toString());
			assertEquals(expected[i][1], modules.weatherChanger.thunderLevel(), values[i].toString());
		}
	}

	@ParameterizedTest
	@CsvSource({
		"80, 4.00, WHITE",
		"59, 2.95, YELLOW",
		"39, 1.95, GOLD",
		"1,  0.05, RED",
		"0,  0.00, RED"
	})
	void theTimeLeftTurnsRed(int fuse, String text, ChatFormatting color) {
		Component timeLeft = TntCountdown.timeLeft(fuse);
		assertEquals(text, timeLeft.getString());
		assertEquals(TextColor.fromLegacyFormat(color), timeLeft.getStyle().getColor());
	}

	@Test
	void theModuleThatMovedShowsItsLinks() {
		FlexScreen screen = (FlexScreen) modules.durabilityPing.getConfigScreen(null);
		screen.init(Minecraft.getInstance(), 640, 360);
		screen.root().updateFrame();

		assertFalse(modules.durabilityPing.isEnabled());
		// two links, and the button that closes the screen
		assertEquals(3, countButtons(screen.root()));
		assertFalse(FlexHudConfig.FILE.groups().containsKey("durability_ping"));
	}

	@Test
	void theMessageOfTheModuleThatMovedStaysInThePanel() {
		MovedModuleScreen screen = new MovedModuleScreen(Component.literal("Title"), null, Component.literal("a long message ".repeat(8)), List.of());
		screen.init(Minecraft.getInstance(), 640, 360);
		screen.root().updateFrame();

		Div panel = (Div) screen.root().children().getFirst();
		Div message = (Div) panel.children().get(1);
		assertEquals(280, panel.borderBox().width());
		// 720 px of text, in lines of 264 at most
		assertEquals(3 * 9 + 2 * 8, message.borderBox().height());
	}

	private static int countButtons(Div parent) {
		int count = 0;
		for (FlexNode child : parent.children()) {
			if (child instanceof FlexButton) count++;
			else if (child instanceof Div div) count += countButtons(div);
		}
		return count;
	}
}
