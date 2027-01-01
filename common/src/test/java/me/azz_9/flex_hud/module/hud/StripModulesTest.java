package me.azz_9.flex_hud.module.hud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.testing.FakeMinecraft;
import me.azz_9.flex_lib.config.ConfigEntry;

/** The size of the modules that draw themselves, in the layout editor: nothing in them gives it to the box. */
class StripModulesTest {

	private static final HudContext PREVIEW = new HudContext(true);

	private HudModule module;

	/** The wood of the sign has sounds. */
	@BeforeAll
	static void loadRegistries() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@BeforeEach
	void openWindow() {
		FakeMinecraft.install(640, 360);
	}

	@AfterEach
	void restoreTheDefaultValues() {
		FlexHudConfig.FILE.group(module.getID()).entries().values().forEach(ConfigEntry::resetToDefault);
	}

	private void choose(HudModule chosen) {
		module = chosen;
	}

	private String size() {
		module.prepare(PREVIEW);
		module.box().layout(640, 360);
		return module.box().getWidth() + "x" + module.box().getHeight();
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private void set(String option, String value) {
		ConfigEntry entry = FlexHudConfig.FILE.group(module.getID()).entries().get(option);
		Object current = entry.value();
		entry.setValue(current instanceof Enum<?> e ? Enum.valueOf(e.getDeclaringClass(), value) : (Object) Boolean.valueOf(value));
	}

	@ParameterizedTest
	@CsvSource({
			"SMALL, false, 210x30",
			"SMALL, true, 210x38",
			"MEDIUM, false, 210x38",
			"LARGE, false, 210x42",
			"LARGE, true, 210x50"
	})
	void theCompassIsAsHighAsWhatItShows(String iconsSize, String showDegrees, String expected) {
		choose(Modules.getInstance(false).compass);
		set("iconsSize", iconsSize);
		set("showDegrees", showDegrees);

		assertEquals(expected, size());
	}

	@ParameterizedTest
	@CsvSource({
			"true, false, 42x150",
			"false, false, 34x150",
			"true, true, 49x150",
			"false, true, 40x150"
	})
	void thePitchDisplayIsAsWideAsWhatItShows(String showMarker, String showDegrees, String expected) {
		choose(Modules.getInstance(false).pitchDisplay);
		set("showMarker", showMarker);
		set("showDegrees", showDegrees);

		assertEquals(expected, size());
	}

	/** The player is not wearing any in the layout editor: the module would be a frame with nothing in it. */
	@Test
	void thePitchDisplayIsInTheLayoutEditorWithoutAnElytra() {
		choose(Modules.getInstance(false).pitchDisplay);
		set("enabled", "true");
		set("displayWhenElytraIsEquipped", "true");

		assertTrue(module.isShown(PREVIEW));
	}

	@Test
	void theSignHasTheSizeOfItsTexture() {
		choose(Modules.getInstance(false).signReader);

		assertEquals("96x48", size());
	}
}
