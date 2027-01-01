package me.azz_9.flex_hud.module.hud.text;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.resources.ResourceLocation;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalTime;

import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_hud.client.modules.Modules;
import me.azz_9.flex_hud.module.hud.HudBox;
import me.azz_9.flex_hud.testing.FakeMinecraft;
import me.azz_9.flex_lib.client.component.FlexNode;
import me.azz_9.flex_lib.config.ConfigEntry;
import me.azz_9.flex_lib.config.ConfigGroup;

class TextModulesTest {

	private static final ResourceLocation ICON = ResourceLocation.withDefaultNamespace("textures/misc/unknown_server.png");

	private final ServerAddress serverAddress = Modules.getInstance(false).serverAddress;
	private final HudBox box = (HudBox) serverAddress.getMovableBoxes().getFirst();
	private final ConfigGroup config = FlexHudConfig.FILE.group("server_address");

	@BeforeEach
	void openAWindow() {
		FakeMinecraft.install(640, 360);
	}

	@AfterEach
	void restoreTheDefaultValues() {
		config.allEntries().forEach(ConfigEntry::resetToDefault);
	}

	@Test
	void theAddressIsInTheMiddleOfTheIcon() {
		serverAddress.show("example", ICON);
		box.layout(640, 360);

		FlexNode address = box.content().child(1);
		assertEquals(16, address.contentBox().roundedX());
		assertEquals(2, address.contentBox().roundedY());
		assertEquals(16 + 7 * FakeMinecraft.CHAR_WIDTH, box.getWidth());
		assertEquals(14, box.getHeight());
	}

	/** The box had no size in the 1.4: no background was drawn, and it could not be selected in the editor. */
	@Test
	void theBoxIsAsLargeAsTheAddressWithoutTheIcon() {
		serverAddress.show("example", ICON);
		box.layout(640, 360);
		serverAddress.show("Offline", null);
		box.layout(640, 360);
		assertEquals(7 * FakeMinecraft.CHAR_WIDTH, box.getWidth());
		assertEquals(9, box.getHeight());

		hideTheIcon();
		serverAddress.show("example", ICON);
		box.layout(640, 360);
		assertEquals(0, box.content().child(1).contentBox().roundedX());
		assertEquals(9, box.getHeight());
	}

	@SuppressWarnings("unchecked")
	private void hideTheIcon() {
		((ConfigEntry<Boolean>) config.entries().get("showServerIcon")).setValue(false);
	}

	@ParameterizedTest
	@CsvSource({"0, 0:00:00", "59, 0:00:59", "3600, 1:00:00", "90061, 25:01:01"})
	void thePlaytimeHasNoDays(long seconds, String expected) {
		assertEquals(expected, Playtime.format(seconds));
	}

	@ParameterizedTest
	@CsvSource({"0, 06:00", "6000, 12:00", "17999, 23:59:56", "18000, 00:00", "23999, 05:59:56", "24000, 06:00", "1200000, 06:00"})
	void theDayOfTheWorldStartsAtSix(long worldTicks, LocalTime expected) {
		assertEquals(expected, InGameTime.timeOf(worldTicks));
	}

	@ParameterizedTest
	@CsvSource({"15.9, -0.1, false, Nether: 1 -1", "-8, 8, false, Nether: -1 1", "1.5, -0.1, true, Overworld: 12 -1"})
	void aBlockOfTheNetherIsEightOfTheOverworld(double x, double z, boolean inNether, String expected) {
		assertEquals(expected, NetherCoordinates.text(x, z, inNether));
	}

	@ParameterizedTest
	@CsvSource({"MPS, 5.612", "KPH, 20.2032", "MPH, 12.553686", "KNOT, 10.908859"})
	void theSpeedIsConverted(SpeedUnit unit, double expected) {
		assertEquals(expected, unit.convert(0.2806), 0.00001);
	}

	@ParameterizedTest
	@CsvSource({"0, 0xffff0000", "1, 0xffff7f00", "7, 0xffff7f00", "8, 0xffffff00", "11, 0xffffff00", "12, 0xffffffff", "15, 0xffffffff"})
	void theColorTellsWhereTheMonstersAppear(int level, String expected) {
		assertEquals(Integer.toHexString(Long.decode(expected).intValue()), Integer.toHexString(LightLevel.colorOf(level)));
	}
}
