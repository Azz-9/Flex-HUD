package me.azz_9.flex_hud.module.vanilla;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import me.azz_9.flex_hud.CommonClass;
import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.module.hud.VanillaHudModule;
import me.azz_9.flex_hud.testing.FakeMinecraft;
import me.azz_9.flex_lib.config.ConfigEntry;

/** What the mixins ask to the modules that change something of the game. */
class VanillaModulesTest {

	private static final List<String> IDS = List.of("boss_bar", "hotbar", "scoreboard", "titles");

	@BeforeEach
	void openLayoutEditor() {
		FakeMinecraft.install(640, 360);
		// the debug screen is not asked for there
		CommonClass.isEditingLayout = true;
	}

	@AfterEach
	void restoreTheDefaultValues() {
		CommonClass.isEditingLayout = false;
		for (String id : IDS) FlexHudConfig.FILE.group(id).entries().values().forEach(ConfigEntry::resetToDefault);
	}

	private static VanillaHudModule module(String id) {
		Modules.getInstance(false);
		return (VanillaHudModule) Modules.getConfigurableModules().stream().filter(module -> module.getID().equals(id)).findFirst().orElseThrow();
	}

	@SuppressWarnings("unchecked")
	private static void set(String id, String option, boolean value) {
		((ConfigEntry<Boolean>) FlexHudConfig.FILE.group(id).entries().get(option)).setValue(value);
	}

	@ParameterizedTest
	@CsvSource({"boss_bar, showBossBar", "hotbar, showHotbar", "scoreboard, showScoreboard"})
	void theGameHidesWhatThePlayerDoesNotWant(String id, String shownOption) {
		VanillaHudModule module = module(id);
		set(id, shownOption, false);
		assertFalse(module.isHidden(), "the module is off: the game does what it wants");

		set(id, "enabled", true);
		assertTrue(module.isHidden());
		assertFalse(module.isExample());
		assertFalse(module.shouldShowInEditLayoutScreen());

		set(id, shownOption, true);
		assertFalse(module.isHidden());
		assertTrue(module.isExample());
		assertTrue(module.shouldShowInEditLayoutScreen());

		CommonClass.isEditingLayout = false;
		assertFalse(module.isExample());
	}

	@Test
	void theLayoutEditorOnlyHasTheBoxesOfTheTitlesThatAreShown() {
		Titles titles = Modules.getInstance(false).titles;
		set("titles", "enabled", true);
		assertEquals(List.of(titles.titleBox(), titles.subtitleBox()), titles.getMovableBoxes());

		set("titles", "showTitle", false);
		assertEquals(List.of(titles.subtitleBox()), titles.getMovableBoxes());
		assertFalse(titles.isHidden());

		set("titles", "showSubtitle", false);
		assertTrue(titles.isHidden());
		assertFalse(titles.shouldShowInEditLayoutScreen());
	}

	@Test
	void theBoxOfTheBossBarsEndsWithTheLastOne() {
		BossBar bossBar = Modules.getInstance(false).bossBar;
		bossBar.fitLastBar(31);

		assertEquals(182, bossBar.box().getWidth());
		assertEquals(41, bossBar.box().getHeight());
	}

	/** The debug screen only hides them if the player asks for it, as in the game. */
	@ParameterizedTest
	@CsvSource({"boss_bar", "hotbar", "scoreboard", "titles"})
	void theDebugScreenDoesNotHideThemByDefault(String id) {
		module(id);
		assertEquals(false, FlexHudConfig.FILE.group(id).entries().get("hideInF3").value());
	}
}
