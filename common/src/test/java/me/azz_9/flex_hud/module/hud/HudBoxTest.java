package me.azz_9.flex_hud.module.hud;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.END;
import static me.azz_9.flex_hud.client.modules.hud.AbstractMovableModule.AnchorPosition.START;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import me.azz_9.flex_hud.client.config.FlexHudConfig;
import me.azz_9.flex_hud.testing.FakeMinecraft;
import me.azz_9.flex_lib.client.component.FlexText;
import me.azz_9.flex_lib.config.ConfigGroup;

/** The box of a module, in a window of 640x360. */
class HudBoxTest {

	private ConfigGroup config;
	private HudBox box;
	private FlexText text;

	@BeforeEach
	void createBox() {
		FakeMinecraft.install(640, 360);
		config = FlexHudConfig.FILE.group("test_box");
		box = new HudBox(config, "", HudPlacement.at(-10, 5, END, START));
		text = box.content().addTextLiteral("12345");
		box.layout(640, 360);
	}

	@AfterEach
	void removeConfig() {
		config.remove();
	}

	@Test
	void theBoxHasTheSizeOfItsContent() {
		assertEquals(30, box.getWidth());
		assertEquals(9, box.getHeight());

		text.setTextLiteral("123456789");
		box.layout(640, 360);
		assertEquals(54, box.getWidth());
	}

	/** The background goes around the box, that must not move when the player turns it on. */
	@Test
	void theContentStartsAtTheOriginOfTheBox() {
		assertEquals(0, box.content().contentBox().x());
		assertEquals(0, box.content().contentBox().y());
		assertEquals(-2, box.content().borderBox().x());
		assertEquals(34, box.content().borderBox().width());
	}

	@Test
	void aBoxAtTheEndOfTheWindowGrowsTowardsItsStart() {
		assertEquals(640 - 10 - 30, box.getRoundedX());
		text.setTextLiteral("123456789");
		box.layout(640, 360);
		assertEquals(640 - 10 - 54, box.getRoundedX());
	}

	@Test
	void theContentCanBeWiderThanTheWindow() {
		text.setTextLiteral("1".repeat(200));
		box.layout(640, 360);
		assertEquals(1200, box.getWidth());
		assertEquals(0, box.getRoundedX());
	}

	@Test
	void anEmptyBoxHasNoWidth() {
		text.setTextLiteral("");
		box.layout(640, 360);
		assertEquals(0, box.getWidth());
	}

	@Test
	void thePlacementIsSaved() {
		HudPlacement placement = new HudPlacement(1.5, -2, START, END, 2);
		box.setPlacement(placement);
		assertEquals(placement, box.placement());
		assertEquals(1.5, config.entries().get("offsetX").value());
		assertEquals(END, config.entries().get("anchorY").value());
		assertEquals(2f, config.entries().get("scale").value());
	}
}
