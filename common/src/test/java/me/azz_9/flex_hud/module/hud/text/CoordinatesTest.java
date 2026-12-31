package me.azz_9.flex_hud.module.hud.text;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.world.phys.Vec3;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;

import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.client.modules.hud.DisplayMode;
import me.azz_9.flex_hud.module.hud.HudBox;
import me.azz_9.flex_hud.testing.FakeMinecraft;
import me.azz_9.flex_lib.client.component.Div;
import me.azz_9.flex_lib.client.component.FlexNode;
import me.azz_9.flex_lib.client.component.FlexText;
import me.azz_9.flex_lib.config.ConfigEntry;
import me.azz_9.flex_lib.config.ConfigGroup;

/** With characters of 6 pixels, and the translation keys as texts: there is no language in the tests. */
class CoordinatesTest {

	private static final Vec3 POSITION = new Vec3(12.98, 73, -48.02);

	private final Coordinates coordinates = Modules.getInstance(false).coordinates;
	private final HudBox box = (HudBox) coordinates.getMovableBoxes().getFirst();
	private final ConfigGroup config = FlexHudConfig.FILE.group("coordinates");

	@BeforeEach
	void openAWindow() {
		FakeMinecraft.install(640, 360);
	}

	@AfterEach
	void restoreTheDefaultValues() {
		config.allEntries().forEach(ConfigEntry::resetToDefault);
	}

	@Test
	void eachCoordinateHasItsLine() {
		coordinates.show(POSITION, 45);

		assertEquals(List.of("X: 12 @0,0", "Y: 73 @0,10", "Z: -49 @0,20",
				"- @60,0", "flex_hud.coordinates.hud.direction_abbr.south_west @60,10", "+ @60,20"), texts());
		assertEquals(30, box.getHeight());
	}

	@Test
	void theDirectionIsBetweenTheTwoLinesWithoutY() {
		set("showY", false);
		coordinates.show(POSITION, 0);

		assertEquals(List.of("X: 12 @0,0", "Z: -49 @0,10",
				" @60,0", "flex_hud.coordinates.hud.direction_abbr.south @68,5", "+ @60,10"), texts());
		assertEquals(20, box.getHeight());
	}

	@Test
	void everythingIsOnOneLineInTheHorizontalMode() {
		set("displayMode", DisplayMode.HORIZONTAL);
		set("numberOfDigits", 1);
		set("directionAbbreviation", false);
		coordinates.show(POSITION, 0);
		assertEquals(List.of("(X: 12.9; Y: 73.0; Z: -48.1) flex_hud.coordinates.hud.direction.south @0,0"), texts());
		assertEquals(9, box.getHeight());

		set("showY", false);
		set("showDirection", false);
		coordinates.show(POSITION, 0);
		assertEquals(List.of("(X: 12.9; Z: -48.1) @0,0"), texts());
	}

	@ParameterizedTest
	@CsvSource({"0, south", "22.4, south", "22.5, south_west", "90, west", "135, north_west", "180, north", "-180, north",
			"225, north_east", "-90, east", "-45, south_east", "359, south", "765, south_west"})
	void theDirectionIsTheClosestOne(float yaw, String direction) {
		set("displayMode", DisplayMode.HORIZONTAL);
		coordinates.show(Vec3.ZERO, yaw);
		assertEquals("(X: 0; Y: 0; Z: 0) flex_hud.coordinates.hud.direction_abbr." + direction + " @0,0", texts().getFirst());
	}

	/** The texts, with where they are in the box. */
	private List<String> texts() {
		box.layout(640, 360);
		List<String> texts = new ArrayList<>();
		collect(box.content(), texts);
		return texts;
	}

	private static void collect(Div parent, List<String> texts) {
		for (FlexNode child : parent.children()) {
			if (child instanceof FlexText text) {
				texts.add(text + " @" + text.contentBox().roundedX() + "," + text.contentBox().roundedY());
			} else if (child instanceof Div div) {
				collect(div, texts);
			}
		}
	}

	@SuppressWarnings("unchecked")
	private <T> void set(String option, T value) {
		((ConfigEntry<T>) config.entries().get(option)).setValue(value);
	}
}
